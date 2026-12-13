package pt.ubi.di.pdm.projetogrupopdm.frontoffice.map;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import pt.ubi.di.pdm.projetogrupopdm.R;
import pt.ubi.di.pdm.projetogrupopdm.common.model.Report;

public class ReportDetailBottomSheet extends BottomSheetDialogFragment {

    private static final String ARG_REPORT_ID = "report_id";

    public static ReportDetailBottomSheet newInstance(Report report) {
        ReportDetailBottomSheet sheet = new ReportDetailBottomSheet();
        Bundle args = new Bundle();
        if (report != null) {
            args.putLong(ARG_REPORT_ID, report.getId());
        }
        sheet.setArguments(args);
        return sheet;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.bottomsheet_fo_report_detail, container, false);
    }
}