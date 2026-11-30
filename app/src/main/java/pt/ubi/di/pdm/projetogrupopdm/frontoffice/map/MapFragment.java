package pt.ubi.di.pdm.projetogrupopdm.frontoffice.map;

import static org.maplibre.android.style.expressions.Expression.get;
import static org.maplibre.android.style.expressions.Expression.interpolate;
import static org.maplibre.android.style.expressions.Expression.linear;
import static org.maplibre.android.style.expressions.Expression.stop;
import static org.maplibre.android.style.expressions.Expression.zoom;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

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
import org.maplibre.android.style.layers.Property;
import org.maplibre.android.style.layers.PropertyFactory;
import org.maplibre.android.style.layers.SymbolLayer;
import org.maplibre.android.style.sources.GeoJsonSource;
import org.maplibre.geojson.Feature;
import org.maplibre.geojson.FeatureCollection;
import org.maplibre.geojson.Point;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import pt.ubi.di.pdm.projetogrupopdm.R;
import pt.ubi.di.pdm.projetogrupopdm.common.SessionManager;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.model.Paragens;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.repository.MapRepository;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.repository.RepoCallback;

public class MapFragment extends Fragment {

    private static final long DURACAO_ANIMACAO = 250;

    private static final String STYLE_URL = "https://tiles.openfreemap.org/styles/liberty";
    private static final String SOURCE_STOPS = "source-paragens";
    private static final String LAYER_STOPS = "layer-paragens";
    private static final String ICON_STOP = "icon-stop";

    private MapView mapView;
    private MapLibreMap mapLibreMap;
    private MapRepository mapRepository;
    private List<Paragens> paragensAtuais = new ArrayList<>();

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
        mapView.onCreate(savedInstanceState);

        aplicarInsetsTopo(view);
        inicializarMapa();
        carregarParagens();
        mostrarPontos(view);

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

    /** Garante que a pílula dos pontos não fica colada à barra de estado/notificações. */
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

                style.addSource(new GeoJsonSource(SOURCE_STOPS));
                style.addLayer(new SymbolLayer(LAYER_STOPS, SOURCE_STOPS)
                        .withProperties(
                                PropertyFactory.iconImage(ICON_STOP),
                                PropertyFactory.iconAllowOverlap(true),
                                PropertyFactory.iconIgnorePlacement(true),
                                // Nome da paragem por baixo do ícone (aparece a partir do zoom 14.5)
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

                desenharParagensNoMapa();
            });
        });
    }

    private void carregarParagens() {
        mapRepository.getStops(new RepoCallback<List<Paragens>>() {
            @Override
            public void onSuccess(List<Paragens> stops) {
                if (!isAdded()) return;
                paragensAtuais = stops;
                desenharParagensNoMapa();
            }

            @Override
            public void onError(String message) {
            }
        });
    }

    private void desenharParagensNoMapa() {
        if (mapLibreMap == null || mapLibreMap.getStyle() == null) return;
        GeoJsonSource source = mapLibreMap.getStyle().getSourceAs(SOURCE_STOPS);
        if (source == null) return;

        List<Feature> features = new ArrayList<>();
        LatLngBounds.Builder boundsBuilder = new LatLngBounds.Builder();
        int count = 0;

        for (Paragens p : paragensAtuais) {
            if (!p.hasCoordinates()) continue;

            Feature feature = Feature.fromGeometry(Point.fromLngLat(p.getLongitude(), p.getLatitude()));
            feature.addStringProperty("nome", p.getNome());
            features.add(feature);

            boundsBuilder.include(new LatLng(p.getLatitude(), p.getLongitude()));
            count++;
        }

        source.setGeoJson(FeatureCollection.fromFeatures(features));

        if (count >= 2) {
            mapLibreMap.moveCamera(CameraUpdateFactory.newLatLngBounds(boundsBuilder.build(), 120));
        } else if (count == 1) {
            Paragens p = paragensAtuais.get(0);
            mapLibreMap.moveCamera(CameraUpdateFactory.newLatLngZoom(
                    new LatLng(p.getLatitude(), p.getLongitude()), 15.0));
        }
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
        root.findViewById(idCartao).setOnClickListener(v ->
                CreateReportBottomSheet.newInstance(tipo).show(getChildFragmentManager(), "create_report"));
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
    }

    @Override
    public void onPause() {
        super.onPause();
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
        if (mapView != null) mapView.onDestroy();
    }
}