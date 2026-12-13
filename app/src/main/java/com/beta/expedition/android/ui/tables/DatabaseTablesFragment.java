package com.beta.expedition.android.ui.tables;

import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.beta.expedition.android.ExpeditionApp;
import com.beta.expedition.android.R;
import com.beta.expedition.android.api.ApiClient;
import com.beta.expedition.android.databinding.FragmentDatabaseTablesBinding;
import com.beta.expedition.android.model.TableDto;
import com.beta.expedition.android.util.CsvWriter;
import com.beta.expedition.android.util.ExportHelper;
import com.beta.expedition.android.util.XlsxWriter;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DatabaseTablesFragment extends Fragment {

    private FragmentDatabaseTablesBinding binding;
    private ApiClient apiClient;
    private String selectedTable;
    private TableDto currentData;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentDatabaseTablesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        apiClient = ExpeditionApp.getInstance().getApiClient();

        binding.swipeRefresh.setOnRefreshListener(() -> {
            if (selectedTable != null) {
                loadTable(selectedTable);
            } else {
                loadTableNames();
            }
        });

        binding.btnExport.setOnClickListener(v -> showExportDialog());

        loadTableNames();
    }

    private void loadTableNames() {
        binding.swipeRefresh.setRefreshing(true);
        apiClient.getApi().getTableNames().enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<String>> call, Response<List<String>> response) {
                if (!isAdded() || binding == null) return;
                binding.swipeRefresh.setRefreshing(false);
                if (response.isSuccessful() && response.body() != null) {
                    List<String> names = response.body();
                    binding.actvTable.setAdapter(new ArrayAdapter<>(requireContext(),
                            android.R.layout.simple_dropdown_item_1line, names));
                    binding.actvTable.setOnItemClickListener((p, v, pos, id) -> {
                        selectedTable = names.get(pos);
                        loadTable(selectedTable);
                    });
                    if (!names.isEmpty()) {
                        selectedTable = names.get(0);
                        binding.actvTable.setText(selectedTable, false);
                        loadTable(selectedTable);
                    }
                } else {
                    Toast.makeText(requireContext(), apiClient.extractError(response), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<String>> call, Throwable t) {
                if (!isAdded() || binding == null) return;
                binding.swipeRefresh.setRefreshing(false);
                Toast.makeText(requireContext(), apiClient.extractThrowable(t), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadTable(String tableName) {
        binding.swipeRefresh.setRefreshing(true);
        apiClient.getApi().getTableData(tableName).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<TableDto> call, Response<TableDto> response) {
                if (!isAdded() || binding == null) return;
                binding.swipeRefresh.setRefreshing(false);
                if (response.isSuccessful() && response.body() != null) {
                    currentData = response.body();
                    renderTable(currentData);
                } else {
                    Toast.makeText(requireContext(), apiClient.extractError(response), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<TableDto> call, Throwable t) {
                if (!isAdded() || binding == null) return;
                binding.swipeRefresh.setRefreshing(false);
                Toast.makeText(requireContext(), apiClient.extractThrowable(t), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void renderTable(TableDto table) {
        binding.tableLayout.removeAllViews();
        binding.tvRowCount.setText("Строк: " + table.rows().size());

        int padH = (int) (12 * getResources().getDisplayMetrics().density);
        int padV = (int) (10 * getResources().getDisplayMetrics().density);

        TableRow header = new TableRow(requireContext());
        header.setBackgroundResource(R.drawable.bg_table_header);
        for (String col : table.columns()) {
            TextView tv = new TextView(requireContext());
            tv.setText(col);
            tv.setTypeface(null, Typeface.BOLD);
            tv.setTextColor(requireContext().getColor(R.color.text_muted));
            tv.setTextSize(12f);
            tv.setPadding(padH, padV, padH, padV);
            header.addView(tv);
        }
        binding.tableLayout.addView(header);

        for (int i = 0; i < table.rows().size(); i++) {
            List<Object> rowValues = table.rows().get(i);
            TableRow tr = new TableRow(requireContext());
            tr.setBackgroundColor(requireContext().getColor(
                    i % 2 == 1 ? R.color.surface_subtle : R.color.bg_white));
            for (int c = 0; c < table.columns().size(); c++) {
                Object val = c < rowValues.size() ? rowValues.get(c) : null;
                TextView tv = new TextView(requireContext());
                tv.setText(val == null ? "" : val.toString());
                tv.setTextColor(requireContext().getColor(R.color.text_primary));
                tv.setTextSize(13f);
                tv.setPadding(padH, padV, padH, padV);
                tr.addView(tv);
            }
            binding.tableLayout.addView(tr);
        }
    }

    private void showExportDialog() {
        if (currentData == null) {
            Toast.makeText(requireContext(), "Таблица не загружена", Toast.LENGTH_SHORT).show();
            return;
        }
        String name = currentData.name() != null ? currentData.name() : "table";
        String[] formats = {"CSV (.csv)", "Excel (.xlsx)"};
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Экспорт таблицы " + name)
                .setItems(formats, (d, which) -> {
                    if (which == 0) {
                        ExportHelper.shareFile(requireContext(), name + ".csv", "text/csv", CsvWriter.write(currentData));
                    } else {
                        ExportHelper.shareFile(requireContext(), name + ".xlsx",
                                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                                XlsxWriter.write(List.of(currentData)));
                    }
                })
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
