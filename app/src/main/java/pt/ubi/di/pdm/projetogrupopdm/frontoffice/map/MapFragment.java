package pt.ubi.di.pdm.projetogrupopdm.frontoffice.map;

import static org.maplibre.android.style.expressions.Expression.get;
import static org.maplibre.android.style.expressions.Expression.interpolate;
import static org.maplibre.android.style.expressions.Expression.linear;
import static org.maplibre.android.style.expressions.Expression.stop;
import static org.maplibre.android.style.expressions.Expression.zoom;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PointF;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import org.maplibre.android.MapLibre;
import org.maplibre.android.camera.CameraUpdateFactory;
import org.maplibre.android.geometry.LatLng;
import org.maplibre.android.geometry.LatLngBounds;
import org.maplibre.android.maps.MapLibreMap;
import org.maplibre.android.maps.MapView;
import org.maplibre.android.maps.Style;
import org.maplibre.android.style.layers.Layer;
import org.maplibre.android.style.layers.LineLayer;
import org.maplibre.android.style.layers.Property;
import org.maplibre.android.style.layers.PropertyFactory;
import org.maplibre.android.style.layers.SymbolLayer;
import org.maplibre.android.style.sources.GeoJsonSource;
import org.maplibre.geojson.Feature;
import org.maplibre.geojson.FeatureCollection;
import org.maplibre.geojson.LineString;
import org.maplibre.geojson.Point;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import pt.ubi.di.pdm.projetogrupopdm.R;
import pt.ubi.di.pdm.projetogrupopdm.api.ReportsApi;
import pt.ubi.di.pdm.projetogrupopdm.api.SupabaseClient;
import pt.ubi.di.pdm.projetogrupopdm.common.SessionManager;
import pt.ubi.di.pdm.projetogrupopdm.common.model.Report;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.model.Horario;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.model.Linha;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.model.LinhaParagem;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.model.Paragens;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.repository.MapRepository;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.repository.RepoCallback;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MapFragment extends Fragment {

    private static final long DURACAO_ANIMACAO = 250;
    private static final long INTERVALO_ATUALIZACAO_AUTOCARROS_MS = 2000L;

    private static final String STYLE_URL = "https://tiles.openfreemap.org/styles/liberty";
    private static final String SOURCE_STOPS = "source-paragens";
    private static final String LAYER_STOPS = "layer-paragens";
    private static final String SOURCE_ROUTE = "source-rota";
    private static final String LAYER_ROUTE = "layer-rota";
    private static final String SOURCE_BUSES = "source-autocarros";
    private static final String LAYER_BUSES = "layer-autocarros";
    private static final String SOURCE_REPORTS = "source-reportes";
    private static final String LAYER_REPORTS = "layer-reportes";
    private static final String ICON_STOP = "icon-stop";
    private static final String ICON_REPORT = "icon-report";

    private static Linha linhaPendente = null;

    public static void abrirComLinha(Linha linha) {
        linhaPendente = linha;
    }

    private MapView mapView;
    private MapLibreMap mapLibreMap;
    private MapRepository mapRepository;
    private View btnFilterLines;
    private View viewLineDot;
    private TextView tvSelectedLine;
    private TextView tvCurrentStop;

    private List<Linha> linhasDisponiveis = new ArrayList<>();
    private List<Paragens> todasParagens = new ArrayList<>();
    private List<Paragens> paragensVisiveis = new ArrayList<>();
    private List<Report> reportesAtivos = new ArrayList<>();
    private List<Point> pontosRotaAtual = new ArrayList<>();
    private String corRotaAtual = "#0F172A";
    private Long linhaSelecionadaId = null;
    private long paragemSelecionadaId = -1L;

    private final Map<Long, List<LinhaParagem>> percursosPorLinha = new HashMap<>();
    private final Map<Long, List<Horario>> horariosPorLinha = new HashMap<>();
    private final Set<String> iconesAutocarroRegistados = new HashSet<>();

    private final Handler busTickerHandler = new Handler(Looper.getMainLooper());

    private final Runnable busTickerRunnable = new Runnable() {
        @Override
        public void run() {
            atualizarPosicaoAutocarrosPelosHorarios();
            busTickerHandler.postDelayed(this, INTERVALO_ATUALIZACAO_AUTOCARROS_MS);
        }
    };

    public MapFragment() {
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        MapLibre.getInstance(requireContext());
        return inflater.inflate(R.layout.fragment_map, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        mapRepository = new MapRepository(requireContext());
        mapView = view.findViewById(R.id.mapView);
        btnFilterLines = view.findViewById(R.id.btn_filter_lines);
        viewLineDot = view.findViewById(R.id.view_line_dot);
        tvSelectedLine = view.findViewById(R.id.tv_selected_line);
        tvCurrentStop = view.findViewById(R.id.tv_current_stop);
        mapView.onCreate(savedInstanceState);

        btnFilterLines.setOnClickListener(this::abrirMenuLinhas);

        aplicarInsetsTopo(view);
        inicializarMapa();
        carregarParagens();
        carregarLinhas();
        carregarReportes();
        mostrarPontos(view);

        getChildFragmentManager().setFragmentResultListener("reporte_criado", getViewLifecycleOwner(), (requestKey, result) -> {
            carregarReportes();
        });

        view.findViewById(R.id.card_points).setOnClickListener(v -> {
            BottomNavigationView nav = requireActivity().findViewById(R.id.fo_bottom_nav);
            if (nav != null) nav.setSelectedItemId(R.id.nav_fo_wallet);
        });

        ligarCartao(view, R.id.card_report_atraso, CreateReportBottomSheet.TIPO_ATRASO);
        ligarCartao(view, R.id.card_report_lotacao, CreateReportBottomSheet.TIPO_LOTACAO);
        ligarCartao(view, R.id.card_report_inseguranca, CreateReportBottomSheet.TIPO_INSEGURANCA);
        ligarCartao(view, R.id.card_report_limpeza, CreateReportBottomSheet.TIPO_LIMPEZA);
        ligarCartao(view, R.id.card_report_conducao, CreateReportBottomSheet.TIPO_CONDUCAO);

        configurarReporteRapido(view);
    }

    private void aplicarInsetsTopo(View rootView) {
        View topBar = rootView.findViewById(R.id.top_bar);
        int basePadding = topBar.getPaddingTop();
        ViewCompat.setOnApplyWindowInsetsListener(topBar, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.statusBars());
            v.setPadding(v.getPaddingLeft(), basePadding + bars.top, v.getPaddingRight(), v.getPaddingBottom());
            return insets;
        });
    }

    private void inicializarMapa() {
        mapView.getMapAsync(map -> {
            this.mapLibreMap = map;
            iconesAutocarroRegistados.clear();

            map.setStyle(new Style.Builder().fromUri(STYLE_URL), style -> {
                for (Layer l : style.getLayers()) {
                    if (l.getId().contains("poi") || l.getId().contains("transit")) {
                        l.setProperties(PropertyFactory.visibility(Property.NONE));
                    }
                }

                Bitmap iconBitmap = drawableToBitmap(R.drawable.ic_paragem);
                if (iconBitmap != null) {
                    style.addImage(ICON_STOP, iconBitmap);
                }

                // 1) Camada do traçado da linha
                style.addSource(new GeoJsonSource(SOURCE_ROUTE));
                style.addLayer(new LineLayer(LAYER_ROUTE, SOURCE_ROUTE)
                        .withProperties(
                                PropertyFactory.lineColor(Color.parseColor(corRotaAtual)),
                                PropertyFactory.lineWidth(5.0f),
                                PropertyFactory.lineCap(Property.LINE_CAP_ROUND),
                                PropertyFactory.lineJoin(Property.LINE_JOIN_ROUND),
                                PropertyFactory.lineOpacity(0.85f)
                        ));

                // 2) Camada dos ícones das paragens
                style.addSource(new GeoJsonSource(SOURCE_STOPS));
                style.addLayer(new SymbolLayer(LAYER_STOPS, SOURCE_STOPS)
                        .withProperties(
                                PropertyFactory.iconImage(ICON_STOP),
                                PropertyFactory.iconAllowOverlap(true),
                                PropertyFactory.iconIgnorePlacement(true),
                                PropertyFactory.textField(get("nome")),
                                PropertyFactory.textFont(new String[]{"Noto Sans Bold"}),
                                PropertyFactory.textSize(11.5f),
                                PropertyFactory.textAnchor(Property.TEXT_ANCHOR_TOP),
                                PropertyFactory.textOffset(new Float[]{0f, 1.15f}),
                                PropertyFactory.textMaxWidth(9.0f),
                                PropertyFactory.textColor(Color.parseColor("#1E293B")),
                                PropertyFactory.textHaloColor(Color.WHITE),
                                PropertyFactory.textHaloWidth(2.0f),
                                PropertyFactory.textOpacity(
                                        interpolate(linear(), zoom(),
                                                stop(14.2, 0f),
                                                stop(14.6, 1f)
                                        )
                                )
                        ));

                // 3) Camada dos autocarros em movimento
                style.addSource(new GeoJsonSource(SOURCE_BUSES));
                style.addLayer(new SymbolLayer(LAYER_BUSES, SOURCE_BUSES)
                        .withProperties(
                                PropertyFactory.iconImage(get("icon_id")),
                                PropertyFactory.iconAnchor(Property.ICON_ANCHOR_BOTTOM),
                                PropertyFactory.iconOffset(new Float[]{0f, -4f}),
                                PropertyFactory.iconAllowOverlap(true),
                                PropertyFactory.iconIgnorePlacement(true),
                                PropertyFactory.textField(get("label")),
                                PropertyFactory.textFont(new String[]{"Noto Sans Bold"}),
                                PropertyFactory.textSize(10.5f),
                                PropertyFactory.textAnchor(Property.TEXT_ANCHOR_BOTTOM),
                                PropertyFactory.textOffset(new Float[]{0f, -3.3f}),
                                PropertyFactory.textColor(Color.WHITE),
                                PropertyFactory.textHaloColor(Color.parseColor("#0F172A")),
                                PropertyFactory.textHaloWidth(2.2f),
                                PropertyFactory.textAllowOverlap(true)
                        ));

                // 4) Camada dos reportes ativos
                Bitmap reportBitmap = criarIconeAutocarro("#EA580C");
                if (reportBitmap != null) {
                    style.addImage(ICON_REPORT, reportBitmap);
                }
                style.addSource(new GeoJsonSource(SOURCE_REPORTS));
                style.addLayer(new SymbolLayer(LAYER_REPORTS, SOURCE_REPORTS)
                        .withProperties(
                                PropertyFactory.iconImage(ICON_REPORT),
                                PropertyFactory.iconSize(0.75f),
                                PropertyFactory.iconOffset(new Float[]{16f, -16f}),
                                PropertyFactory.iconAllowOverlap(true),
                                PropertyFactory.iconIgnorePlacement(true)
                        ));

                desenharNoMapa();
                desenharReportesNoMapa();
                atualizarPosicaoAutocarrosPelosHorarios();
            });

            map.addOnMapClickListener(point -> {
                PointF screenPoint = map.getProjection().toScreenLocation(point);

                List<Feature> reportFeatures = map.queryRenderedFeatures(screenPoint, LAYER_REPORTS);
                if (!reportFeatures.isEmpty()) {
                    Feature clickedReport = reportFeatures.get(0);
                    if (clickedReport.hasProperty("id")) {
                        long reportId = clickedReport.getNumberProperty("id").longValue();
                        for (Report r : reportesAtivos) {
                            if (r.getId() == reportId) {
                                ReportDetailBottomSheet.newInstance(r)
                                        .show(getChildFragmentManager(), "report_detail");
                                return true;
                            }
                        }
                    }
                }

                List<Feature> busFeatures = map.queryRenderedFeatures(screenPoint, LAYER_BUSES);
                if (!busFeatures.isEmpty()) {
                    Feature bus = busFeatures.get(0);
                    String titulo = bus.hasProperty("titulo")
                            ? bus.getStringProperty("titulo")
                            : "Autocarro em circulação";
                    Toast.makeText(requireContext(), titulo, Toast.LENGTH_SHORT).show();
                    return true;
                }

                List<Feature> features = map.queryRenderedFeatures(screenPoint, LAYER_STOPS);
                if (!features.isEmpty()) {
                    Feature clicked = features.get(0);
                    if (clicked.hasProperty("id")) {
                        long paragemId = clicked.getNumberProperty("id").longValue();
                        paragemSelecionadaId = paragemId;
                        String nome = clicked.getStringProperty("nome");
                        if (tvCurrentStop != null && nome != null) {
                            tvCurrentStop.setText(nome);
                        }
                        abrirChegadasParagem(paragemId, nome);
                        return true;
                    }
                }
                return false;
            });
        });
    }

    private void abrirChegadasParagem(long paragemId, String nome) {
        ArrivalsBottomSheet sheet = ArrivalsBottomSheet.newInstance(paragemId, nome);
        sheet.show(getChildFragmentManager(), "arrivals_sheet");
    }

    private void carregarParagens() {
        mapRepository.getStops(new RepoCallback<List<Paragens>>() {
            @Override
            public void onSuccess(List<Paragens> stops) {
                if (!isAdded()) return;
                todasParagens = stops != null ? stops : new ArrayList<>();
                if (paragemSelecionadaId <= 0 && !todasParagens.isEmpty()) {
                    paragemSelecionadaId = todasParagens.get(0).getId();
                }
                if (linhaPendente == null && pontosRotaAtual.isEmpty()) {
                    paragensVisiveis = todasParagens;
                    desenharNoMapa();
                }
                desenharReportesNoMapa();
            }

            @Override
            public void onError(String message) {
            }
        });
    }

    private void carregarReportes() {
        ReportsApi api = SupabaseClient.getClient(requireContext()).create(ReportsApi.class);
        api.getReportes("eq.true", null, "*", "id.desc", 50).enqueue(new Callback<List<Report>>() {
            @Override
            public void onResponse(@NonNull Call<List<Report>> call, @NonNull Response<List<Report>> response) {
                if (!isAdded()) return;
                if (response.isSuccessful() && response.body() != null) {
                    reportesAtivos = response.body();
                    desenharReportesNoMapa();
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Report>> call, @NonNull Throwable t) {
            }
        });
    }

    private void desenharReportesNoMapa() {
        if (mapLibreMap == null || mapLibreMap.getStyle() == null) return;
        GeoJsonSource reportsSource = mapLibreMap.getStyle().getSourceAs(SOURCE_REPORTS);
        if (reportsSource == null) return;

        Map<Long, Paragens> mapaParagens = new HashMap<>();
        for (Paragens p : todasParagens) {
            mapaParagens.put(p.getId(), p);
        }

        List<Feature> features = new ArrayList<>();
        for (Report r : reportesAtivos) {
            Paragens p = mapaParagens.get(r.getParagemId());
            if (p != null && p.hasCoordinates()) {
                Feature f = Feature.fromGeometry(Point.fromLngLat(p.getLongitude(), p.getLatitude()));
                f.addNumberProperty("id", r.getId());
                features.add(f);
            }
        }

        reportsSource.setGeoJson(FeatureCollection.fromFeatures(features));
    }

    private void carregarLinhas() {
        mapRepository.getLines(new RepoCallback<List<Linha>>() {
            @Override
            public void onSuccess(List<Linha> linhas) {
                if (!isAdded()) return;
                linhasDisponiveis = linhas != null ? linhas : new ArrayList<>();
                verificarLinhaPendente();

                for (Linha l : linhasDisponiveis) {
                    mapRepository.getLineStops(l.getId(), "IDA", new RepoCallback<List<LinhaParagem>>() {
                        @Override
                        public void onSuccess(List<LinhaParagem> percurso) {
                            if (!isAdded()) return;
                            percursosPorLinha.put(l.getId(), percurso);
                            atualizarPosicaoAutocarrosPelosHorarios();
                        }

                        @Override
                        public void onError(String message) {
                        }
                    });

                    mapRepository.getLineSchedules(l.getId(), "IDA", new RepoCallback<List<Horario>>() {
                        @Override
                        public void onSuccess(List<Horario> horarios) {
                            if (!isAdded()) return;
                            horariosPorLinha.put(l.getId(), horarios);
                            atualizarPosicaoAutocarrosPelosHorarios();
                        }

                        @Override
                        public void onError(String message) {
                        }
                    });
                }
            }

            @Override
            public void onError(String message) {
            }
        });
    }

    private void atualizarPosicaoAutocarrosPelosHorarios() {
        if (mapLibreMap == null || mapLibreMap.getStyle() == null) return;
        Style style = mapLibreMap.getStyle();
        GeoJsonSource busSource = style.getSourceAs(SOURCE_BUSES);
        if (busSource == null) return;

        Calendar now = Calendar.getInstance();
        double agoraMinutos = now.get(Calendar.HOUR_OF_DAY) * 60.0
                + now.get(Calendar.MINUTE)
                + now.get(Calendar.SECOND) / 60.0;

        List<Feature> features = new ArrayList<>();

        for (Linha linha : linhasDisponiveis) {
            if (linhaSelecionadaId != null && linha.getId() != linhaSelecionadaId) continue;

            List<LinhaParagem> percurso = percursosPorLinha.get(linha.getId());
            List<Horario> horarios = horariosPorLinha.get(linha.getId());
            if (percurso == null || percurso.size() < 2 || horarios == null || horarios.isEmpty()) {
                continue;
            }

            int duracaoTotal = Math.max(1, percurso.get(percurso.size() - 1).getMinutosDesdeInicio());

            for (Horario h : horarios) {
                int partidaMin = parseHoraParaMinutos(h.getHoraPartida());
                if (partidaMin < 0) continue;

                double decorrido = agoraMinutos - partidaMin;
                if (decorrido >= 0 && decorrido <= duracaoTotal) {
                    Feature f = criarFeatureAutocarroNaLinha(
                            style,
                            linha,
                            percurso,
                            decorrido,
                            "Linha " + linha.getCodigo() + " · Partida " + formatarHoraCurta(h.getHoraPartida())
                    );
                    if (f != null) {
                        features.add(f);
                    }
                }
            }
        }

        busSource.setGeoJson(FeatureCollection.fromFeatures(features));
    }

    @Nullable
    private Feature criarFeatureAutocarroNaLinha(Style style, Linha linha,
                                                 List<LinhaParagem> percurso,
                                                 double minutosDecorridos,
                                                 String titulo) {
        double lat = 0;
        double lng = 0;
        boolean encontrado = false;

        for (int i = 0; i < percurso.size() - 1; i++) {
            LinhaParagem a = percurso.get(i);
            LinhaParagem b = percurso.get(i + 1);
            Paragens pA = a.getParagem();
            Paragens pB = b.getParagem();
            if (pA == null || pB == null || !pA.hasCoordinates() || !pB.hasCoordinates()) continue;

            double tA = a.getMinutosDesdeInicio();
            double tB = Math.max(tA + 0.1, b.getMinutosDesdeInicio());

            if (minutosDecorridos >= tA && minutosDecorridos <= tB) {
                double frac = (minutosDecorridos - tA) / (tB - tA);
                lat = pA.getLatitude() + (pB.getLatitude() - pA.getLatitude()) * frac;
                lng = pA.getLongitude() + (pB.getLongitude() - pA.getLongitude()) * frac;
                encontrado = true;
                break;
            }
        }

        if (!encontrado) {
            Paragens ultima = percurso.get(percurso.size() - 1).getParagem();
            if (ultima == null || !ultima.hasCoordinates()) return null;
            lat = ultima.getLatitude();
            lng = ultima.getLongitude();
        }

        String codigo = linha.getCodigo() != null ? linha.getCodigo() : "?";
        String corHex = (linha.getCor() != null && !linha.getCor().isEmpty()) ? linha.getCor() : "#047857";
        String iconId = "bus-icon-" + corHex.replace("#", "");

        if (!iconesAutocarroRegistados.contains(iconId)) {
            Bitmap bmp = criarIconeAutocarro(corHex);
            if (bmp != null) {
                style.addImage(iconId, bmp);
                iconesAutocarroRegistados.add(iconId);
            }
        }

        Feature f = Feature.fromGeometry(Point.fromLngLat(lng, lat));
        f.addStringProperty("icon_id", iconId);
        f.addStringProperty("label", codigo);
        f.addStringProperty("titulo", titulo);
        return f;
    }

    private int parseHoraParaMinutos(String hora) {
        if (hora == null || !hora.contains(":")) return -1;
        try {
            String[] parts = hora.split(":");
            return Integer.parseInt(parts[0].trim()) * 60 + Integer.parseInt(parts[1].trim());
        } catch (Exception e) {
            return -1;
        }
    }

    private String formatarHoraCurta(String hora) {
        if (hora == null) return "";
        return hora.length() >= 5 ? hora.substring(0, 5) : hora;
    }

    private void verificarLinhaPendente() {
        if (linhaPendente != null) {
            Linha alvo = linhaPendente;
            linhaPendente = null;
            aplicarLinhaEscolhida(alvo);
        }
    }

    private void aplicarLinhaEscolhida(Linha escolhida) {
        if (escolhida == null) return;
        linhaSelecionadaId = escolhida.getId();
        String cor = (escolhida.getCor() != null && !escolhida.getCor().isEmpty())
                ? escolhida.getCor() : "#0F172A";

        if (tvSelectedLine != null) {
            tvSelectedLine.setText(escolhida.getCodigo());
        }
        if (viewLineDot != null) {
            viewLineDot.setVisibility(View.VISIBLE);
            if (viewLineDot.getBackground() instanceof GradientDrawable) {
                ((GradientDrawable) viewLineDot.getBackground().mutate())
                        .setColor(Color.parseColor(cor));
            }
        }
        selecionarLinha(escolhida);
        atualizarPosicaoAutocarrosPelosHorarios();
    }

    private void abrirMenuLinhas(View anchor) {
        float density = getResources().getDisplayMetrics().density;

        LinearLayout container = new LinearLayout(requireContext());
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding((int) (6 * density), (int) (6 * density), (int) (6 * density), (int) (6 * density));

        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(ContextCompat.getColor(requireContext(), R.color.fo_surface));
        cardBg.setCornerRadius(16 * density);
        container.setBackground(cardBg);

        int popupWidth = (int) (112 * density);
        PopupWindow popup = new PopupWindow(
                container,
                popupWidth,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                true
        );
        popup.setElevation(10 * density);
        popup.setOutsideTouchable(true);

        container.addView(criarItemMenuLinha("Todas", null, () -> {
            linhaSelecionadaId = null;
            tvSelectedLine.setText("Linhas");
            viewLineDot.setVisibility(View.GONE);
            paragensVisiveis = todasParagens;
            pontosRotaAtual = new ArrayList<>();
            desenharNoMapa();
            atualizarPosicaoAutocarrosPelosHorarios();
            popup.dismiss();
        }));

        for (Linha l : linhasDisponiveis) {
            String cor = (l.getCor() != null && !l.getCor().isEmpty()) ? l.getCor() : "#0F172A";
            container.addView(criarItemMenuLinha(l.getCodigo(), cor, () -> {
                aplicarLinhaEscolhida(l);
                popup.dismiss();
            }));
        }

        int xOff = anchor.getWidth() - popupWidth;
        int yOff = (int) (6 * density);
        popup.showAsDropDown(anchor, xOff, yOff);
    }

    private View criarItemMenuLinha(String texto, @Nullable String hexCor, Runnable onClick) {
        float density = getResources().getDisplayMetrics().density;

        LinearLayout row = new LinearLayout(requireContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding((int) (10 * density), (int) (7 * density), (int) (10 * density), (int) (7 * density));

        TypedValue outValue = new TypedValue();
        requireContext().getTheme().resolveAttribute(android.R.attr.selectableItemBackground, outValue, true);
        row.setBackgroundResource(outValue.resourceId);

        if (hexCor != null) {
            View dot = new View(requireContext());
            LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(
                    (int) (7 * density), (int) (7 * density));
            dotLp.setMarginEnd((int) (8 * density));
            dot.setLayoutParams(dotLp);

            GradientDrawable dotBg = new GradientDrawable();
            dotBg.setShape(GradientDrawable.OVAL);
            dotBg.setColor(Color.parseColor(hexCor));
            dot.setBackground(dotBg);
            row.addView(dot);
        }

        TextView tv = new TextView(requireContext());
        tv.setText(texto);
        tv.setTextSize(12f);
        tv.setTypeface(null, android.graphics.Typeface.BOLD);
        tv.setTextColor(ContextCompat.getColor(requireContext(), R.color.fo_text));
        row.addView(tv);

        row.setOnClickListener(v -> onClick.run());
        return row;
    }

    private void selecionarLinha(Linha linha) {
        corRotaAtual = (linha.getCor() != null && !linha.getCor().isEmpty())
                ? linha.getCor() : "#0F172A";

        mapRepository.getLineStops(linha.getId(), "IDA", new RepoCallback<List<LinhaParagem>>() {
            @Override
            public void onSuccess(List<LinhaParagem> percurso) {
                if (!isAdded()) return;
                percursosPorLinha.put(linha.getId(), percurso);

                List<Paragens> paragensDaLinha = new ArrayList<>();
                List<Point> pontos = new ArrayList<>();

                for (LinhaParagem lp : percurso) {
                    Paragens p = lp.getParagem();
                    if (p != null && p.hasCoordinates()) {
                        paragensDaLinha.add(p);
                        pontos.add(Point.fromLngLat(p.getLongitude(), p.getLatitude()));
                    }
                }

                paragensVisiveis = paragensDaLinha;
                pontosRotaAtual = pontos;
                desenharNoMapa();
                atualizarPosicaoAutocarrosPelosHorarios();
            }

            @Override
            public void onError(String message) {
            }
        });
    }

    private void desenharNoMapa() {
        if (mapLibreMap == null || mapLibreMap.getStyle() == null) return;
        Style style = mapLibreMap.getStyle();

        GeoJsonSource routeSource = style.getSourceAs(SOURCE_ROUTE);
        LineLayer routeLayer = style.getLayerAs(LAYER_ROUTE);
        if (routeSource != null && routeLayer != null) {
            routeLayer.setProperties(PropertyFactory.lineColor(Color.parseColor(corRotaAtual)));
            if (pontosRotaAtual.size() >= 2) {
                routeSource.setGeoJson(Feature.fromGeometry(LineString.fromLngLats(pontosRotaAtual)));
            } else {
                routeSource.setGeoJson(FeatureCollection.fromFeatures(new ArrayList<>()));
            }
        }

        GeoJsonSource stopsSource = style.getSourceAs(SOURCE_STOPS);
        if (stopsSource == null) return;

        List<Feature> features = new ArrayList<>();
        LatLngBounds.Builder boundsBuilder = new LatLngBounds.Builder();
        int count = 0;

        for (Paragens p : paragensVisiveis) {
            if (!p.hasCoordinates()) continue;

            Feature feature = Feature.fromGeometry(Point.fromLngLat(p.getLongitude(), p.getLatitude()));
            feature.addNumberProperty("id", p.getId());
            feature.addStringProperty("nome", p.getNome());
            features.add(feature);

            boundsBuilder.include(new LatLng(p.getLatitude(), p.getLongitude()));
            count++;
        }

        stopsSource.setGeoJson(FeatureCollection.fromFeatures(features));

        if (count >= 2) {
            mapLibreMap.animateCamera(CameraUpdateFactory.newLatLngBounds(boundsBuilder.build(), 140), 500);
        } else if (count == 1) {
            Paragens p = paragensVisiveis.get(0);
            mapLibreMap.animateCamera(CameraUpdateFactory.newLatLngZoom(
                    new LatLng(p.getLatitude(), p.getLongitude()), 15.0), 500);
        }
    }

    private Bitmap criarIconeAutocarro(String corHex) {
        int size = 66;
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);

        float cx = size / 2f;
        float cy = size / 2f;
        float radius = (size / 2f) - 4f;

        Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        borderPaint.setColor(Color.WHITE);
        canvas.drawCircle(cx, cy, radius, borderPaint);

        Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        try {
            fillPaint.setColor(Color.parseColor(corHex));
        } catch (Exception e) {
            fillPaint.setColor(Color.parseColor("#047857"));
        }
        canvas.drawCircle(cx, cy, radius - 5f, fillPaint);

        Drawable busDrawable = ContextCompat.getDrawable(requireContext(), R.drawable.ic_fo_bus);
        if (busDrawable != null) {
            Drawable mutated = busDrawable.mutate();
            mutated.setTint(Color.WHITE);
            int pad = 21;
            mutated.setBounds(pad, pad, size - pad, size - pad);
            mutated.draw(canvas);
        }

        return bitmap;
    }

    private Bitmap drawableToBitmap(int drawableResId) {
        Drawable drawable = ContextCompat.getDrawable(requireContext(), drawableResId);
        if (drawable == null) return null;

        int width = drawable.getIntrinsicWidth() > 0 ? drawable.getIntrinsicWidth() : 64;
        int height = drawable.getIntrinsicHeight() > 0 ? drawable.getIntrinsicHeight() : 64;

        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
        drawable.draw(canvas);
        return bitmap;
    }

    private void configurarReporteRapido(View view) {
        View carrossel = view.findViewById(R.id.layout_quick_report);
        View fab = view.findViewById(R.id.fab_quick_report);

        carrossel.post(() -> fab.setTranslationY(-carrossel.getHeight()));

        fab.setOnClickListener(v -> {
            float altura = carrossel.getHeight();
            if (carrossel.getVisibility() == View.VISIBLE) {
                carrossel.animate().translationY(altura).setDuration(DURACAO_ANIMACAO)
                        .withEndAction(() -> carrossel.setVisibility(View.INVISIBLE)).start();
                fab.animate().translationY(0).setDuration(DURACAO_ANIMACAO).start();
            } else {
                carrossel.setVisibility(View.VISIBLE);
                carrossel.animate().translationY(0).setDuration(DURACAO_ANIMACAO).withEndAction(null).start();
                fab.animate().translationY(-altura).setDuration(DURACAO_ANIMACAO).start();
            }
        });
    }

    private void mostrarPontos(View view) {
        int pontos = new SessionManager(requireContext()).getPoints();
        NumberFormat fmt = NumberFormat.getIntegerInstance(Locale.forLanguageTag("pt-PT"));
        ((TextView) view.findViewById(R.id.tv_points)).setText(fmt.format(pontos));
    }

    private void ligarCartao(View root, int idCartao, String tipo) {
        root.findViewById(idCartao).setOnClickListener(v -> {
            long idParaEnviar = paragemSelecionadaId > 0 ? paragemSelecionadaId : 8L;
            CreateReportBottomSheet.newInstance(tipo, idParaEnviar)
                    .show(getChildFragmentManager(), "create_report");
        });
    }

    @Override
    public void onStart() {
        super.onStart();
        if (mapView != null) mapView.onStart();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (mapView != null) mapView.onResume();
        verificarLinhaPendente();
        busTickerHandler.removeCallbacks(busTickerRunnable);
        busTickerHandler.post(busTickerRunnable);
    }

    @Override
    public void onPause() {
        super.onPause();
        busTickerHandler.removeCallbacks(busTickerRunnable);
        if (mapView != null) mapView.onPause();
    }

    @Override
    public void onStop() {
        super.onStop();
        if (mapView != null) mapView.onStop();
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (mapView != null) mapView.onSaveInstanceState(outState);
    }

    @Override
    public void onLowMemory() {
        super.onLowMemory();
        if (mapView != null) mapView.onLowMemory();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        busTickerHandler.removeCallbacks(busTickerRunnable);
        if (mapView != null) mapView.onDestroy();
    }
}