package com.beta.expedition.android.ui.statistics;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.beta.expedition.android.ExpeditionApp;
import com.beta.expedition.android.R;
import com.beta.expedition.android.api.ApiClient;
import com.beta.expedition.android.databinding.FragmentStatisticsBinding;
import com.beta.expedition.android.model.OrderDto;
import com.beta.expedition.android.model.OrderStatus;
import com.beta.expedition.android.model.StatItem;
import com.beta.expedition.android.model.TableDto;
import com.beta.expedition.android.util.CsvWriter;
import com.beta.expedition.android.util.ExportHelper;
import com.beta.expedition.android.util.XlsxWriter;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StatisticsFragment extends Fragment {

    private FragmentStatisticsBinding binding;
    private ApiClient apiClient;

    private LocalDate fromDate = null;
    private LocalDate toDate = null;
    private final List<StatItem> orderStats = new ArrayList<>();
    private final List<StatItem> companyStats = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentStatisticsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        apiClient = ExpeditionApp.getInstance().getApiClient();

        binding.etFrom.setOnClickListener(v -> pickDate(d -> {
            fromDate = d;
            binding.etFrom.setText(d.toString());
        }));
        binding.etTo.setOnClickListener(v -> pickDate(d -> {
            toDate = d;
            binding.etTo.setText(d.toString());
        }));

        binding.btnApply.setOnClickListener(v -> loadAll());
        binding.btnReset.setOnClickListener(v -> {
            fromDate = null;
            toDate = null;
            binding.etFrom.setText("");
            binding.etTo.setText("");
            loadAll();
        });
        binding.btnExport.setOnClickListener(v -> showExportDialog());
        binding.swipeRefresh.setOnRefreshListener(this::loadAll);

        loadAll();
    }

    private void loadAll() {
        binding.swipeRefresh.setRefreshing(true);
        apiClient.getApi().searchOrders(
                null, null,
                fromDate != null ? fromDate.toString() : null,
                toDate != null ? toDate.toString() : null,
                null, false, "DATE", true
        ).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<OrderDto>> call, Response<List<OrderDto>> response) {
                if (!isAdded() || binding == null) return;
                binding.swipeRefresh.setRefreshing(false);
                if (response.isSuccessful() && response.body() != null) {
                    computeOrderStats(response.body());
                    renderStatRows(binding.layoutOrderStats, orderStats);
                } else {
                    Toast.makeText(requireContext(), apiClient.extractError(response), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<OrderDto>> call, Throwable t) {
                if (!isAdded() || binding == null) return;
                binding.swipeRefresh.setRefreshing(false);
                Toast.makeText(requireContext(), apiClient.extractThrowable(t), Toast.LENGTH_SHORT).show();
            }
        });

        apiClient.getApi().getStats().enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<StatItem>> call, Response<List<StatItem>> response) {
                if (!isAdded() || binding == null) return;
                if (response.isSuccessful() && response.body() != null) {
                    companyStats.clear();
                    companyStats.addAll(response.body());
                    renderStatRows(binding.layoutCompanyStats, companyStats);
                }
            }

            @Override
            public void onFailure(Call<List<StatItem>> call, Throwable t) {
            }
        });
    }

    private void computeOrderStats(List<OrderDto> orders) {
        orderStats.clear();
        orderStats.add(new StatItem("Всего заявок", String.valueOf(orders.size())));
        for (OrderStatus status : OrderStatus.values()) {
            long count = orders.stream().filter(o -> o.status() == status).count();
            orderStats.add(new StatItem("Статус: " + status.getLabel(), String.valueOf(count)));
        }

        OffsetDateTime thirtyDaysAgo = OffsetDateTime.now().minusDays(30);
        long recent = orders.stream()
                .filter(o -> o.createdAt() != null && o.createdAt().isAfter(thirtyDaysAgo))
                .count();
        orderStats.add(new StatItem("За последние 30 дней", String.valueOf(recent)));

        if (!orders.isEmpty()) {
            BigDecimal minW = orders.stream().map(OrderDto::weightKg).filter(java.util.Objects::nonNull)
                    .min(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
            BigDecimal maxW = orders.stream().map(OrderDto::weightKg).filter(java.util.Objects::nonNull)
                    .max(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
            BigDecimal sumW = orders.stream().map(OrderDto::weightKg).filter(java.util.Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal avgW = sumW.divide(BigDecimal.valueOf(orders.size()), 2, RoundingMode.HALF_UP);

            orderStats.add(new StatItem("Вес (мин / макс / ср), кг",
                    minW + " / " + maxW + " / " + avgW));
        }
    }

    private void renderStatRows(LinearLayout container, List<StatItem> items) {
        container.removeAllViews();
        int padV = (int) (6 * getResources().getDisplayMetrics().density);
        for (int i = 0; i < items.size(); i++) {
            StatItem item = items.get(i);
            LinearLayout row = new LinearLayout(requireContext());
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(0, padV, 0, padV);

            TextView tvName = new TextView(requireContext());
            tvName.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            tvName.setText(item.name());
            tvName.setTextColor(requireContext().getColor(R.color.text_muted));
            tvName.setTextSize(14f);

            TextView tvVal = new TextView(requireContext());
            tvVal.setText(item.value());
            tvVal.setTextColor(requireContext().getColor(R.color.text_primary));
            tvVal.setTextSize(14f);
            tvVal.setTypeface(null, android.graphics.Typeface.BOLD);

            row.addView(tvName);
            row.addView(tvVal);
            container.addView(row);
        }
    }

    private void showExportDialog() {
        List<StatItem> combined = new ArrayList<>();
        combined.addAll(orderStats);
        combined.addAll(companyStats);
        if (combined.isEmpty()) {
            Toast.makeText(requireContext(), "Нет данных для экспорта", Toast.LENGTH_SHORT).show();
            return;
        }
        List<List<Object>> rows = new ArrayList<>();
        for (StatItem s : combined) {
            rows.add(List.of(s.name(), s.value()));
        }
        TableDto table = new TableDto("Статистика", List.of("Показатель", "Значение"), rows);

        String[] formats = {"CSV (.csv)", "Excel (.xlsx)"};
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Экспорт статистики")
                .setItems(formats, (d, which) -> {
                    if (which == 0) {
                        ExportHelper.shareFile(requireContext(), "statistics.csv", "text/csv", CsvWriter.write(table));
                    } else {
                        ExportHelper.shareFile(requireContext(), "statistics.xlsx",
                                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                                XlsxWriter.write(List.of(table)));
                    }
                })
                .show();
    }

    private interface DateCallback {
        void onDate(LocalDate date);
    }

    private void pickDate(DateCallback cb) {
        LocalDate now = LocalDate.now();
        new DatePickerDialog(requireContext(), (view, y, m, d) ->
                cb.onDate(LocalDate.of(y, m + 1, d)),
                now.getYear(), now.getMonthValue() - 1, now.getDayOfMonth()).show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
