package pt.ubi.di.pdm.projetogrupopdm.backoffice.viewModel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import pt.ubi.di.pdm.projetogrupopdm.backoffice.model.HeatmapStats;
import pt.ubi.di.pdm.projetogrupopdm.backoffice.model.SummaryStats;
import pt.ubi.di.pdm.projetogrupopdm.backoffice.model.TokenStats;
import pt.ubi.di.pdm.projetogrupopdm.backoffice.repository.BackofficeRepository;

public class BackofficeViewModel extends AndroidViewModel {

    private final BackofficeRepository repository;

    // Filtros ativos
    private final MutableLiveData<Integer> selectedDays = new MutableLiveData<>(7);
    private final MutableLiveData<String> selectedTipoFilter = new MutableLiveData<>("Todas");
    private final MutableLiveData<Long> selectedParagemId = new MutableLiveData<>(null);

    // Dados observados pelos 3 Fragments
    private final MutableLiveData<SummaryStats> summaryStats = new MutableLiveData<>();
    private final MutableLiveData<HeatmapStats> heatmapStats = new MutableLiveData<>();
    private final MutableLiveData<TokenStats> tokenStats = new MutableLiveData<>();

    // Estado de carregamento e erros
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    public BackofficeViewModel(@NonNull Application application) {
        super(application);
        this.repository = new BackofficeRepository(application);
        loadAll();
    }

    // --- Getters de LiveData para os Fragments observarem ---

    public LiveData<Integer> getSelectedDays() {
        return selectedDays;
    }

    public LiveData<String> getSelectedTipoFilter() {
        return selectedTipoFilter;
    }

    public LiveData<Long> getSelectedParagemId() {
        return selectedParagemId;
    }

    public LiveData<SummaryStats> getSummaryStats() {
        return summaryStats;
    }

    public LiveData<HeatmapStats> getHeatmapStats() {
        return heatmapStats;
    }

    public LiveData<TokenStats> getTokenStats() {
        return tokenStats;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    // --- Ações chamadas pelos cliques nos botões ---

    /** Chamado pelos botões globais do topo: 7 dias (7), 30 dias (30), Semestre (180) */
    public void setDays(int days) {
        if (selectedDays.getValue() != null && selectedDays.getValue() == days) return;
        selectedDays.setValue(days);
        loadAll();
    }

    /** Chamado pelos filtros do Mapa de Calor: Todas, Atrasos, Lotação, Insegurança */
    public void setTipoFilter(String tipo) {
        String current = selectedTipoFilter.getValue();
        if (current != null && current.equals(tipo)) return;
        selectedTipoFilter.setValue(tipo);
        loadHeatmap();
    }

    /** Chamado quando o utilizador escolhe uma paragem no cartão "Horas críticas" */
    public void setParagemId(Long paragemId) {
        selectedParagemId.setValue(paragemId);
        loadHeatmap();
    }

    /** Atualiza os 3 separadores em simultâneo */
    public void loadAll() {
        loadSummary();
        loadHeatmap();
        loadTokens();
    }

    public void loadSummary() {
        int days = selectedDays.getValue() != null ? selectedDays.getValue() : 7;
        isLoading.setValue(true);

        repository.getSummary(days, new BackofficeRepository.Callback<SummaryStats>() {
            @Override
            public void onSuccess(SummaryStats result) {
                isLoading.setValue(false);
                summaryStats.setValue(result);
            }

            @Override
            public void onError(String message) {
                isLoading.setValue(false);
                errorMessage.setValue(message);
            }
        });
    }

    public void loadHeatmap() {
        int days = selectedDays.getValue() != null ? selectedDays.getValue() : 7;
        String tipo = selectedTipoFilter.getValue() != null ? selectedTipoFilter.getValue() : "Todas";
        Long paragemId = selectedParagemId.getValue();

        repository.getHeatmap(days, tipo, paragemId, new BackofficeRepository.Callback<HeatmapStats>() {
            @Override
            public void onSuccess(HeatmapStats result) {
                heatmapStats.setValue(result);
            }

            @Override
            public void onError(String message) {
                errorMessage.setValue(message);
            }
        });
    }

    public void loadTokens() {
        int days = selectedDays.getValue() != null ? selectedDays.getValue() : 7;

        repository.getTokens(days, new BackofficeRepository.Callback<TokenStats>() {
            @Override
            public void onSuccess(TokenStats result) {
                tokenStats.setValue(result);
            }

            @Override
            public void onError(String message) {
                errorMessage.setValue(message);
            }
        });
    }
}