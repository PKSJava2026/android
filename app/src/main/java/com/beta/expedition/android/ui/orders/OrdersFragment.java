package com.beta.expedition.android.ui.orders;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.beta.expedition.android.ExpeditionApp;
import com.beta.expedition.android.api.ApiClient;
import com.beta.expedition.android.data.SessionManager;
import com.beta.expedition.android.databinding.DialogOrderFiltersBinding;
import com.beta.expedition.android.databinding.DialogOrderFormBinding;
import com.beta.expedition.android.databinding.FragmentOrdersBinding;
import com.beta.expedition.android.databinding.ItemOrderBinding;
import com.beta.expedition.android.model.OrderDto;
import com.beta.expedition.android.model.OrderRequest;
import com.beta.expedition.android.model.OrderSort;
import com.beta.expedition.android.model.OrderStatus;
import com.beta.expedition.android.model.Role;
import com.beta.expedition.android.model.StatusRequest;
import com.beta.expedition.android.model.TableDto;
import com.beta.expedition.android.model.UserDto;
import com.beta.expedition.android.util.BadgeHelper;
import com.beta.expedition.android.util.CsvWriter;
import com.beta.expedition.android.util.DetailSheetHelper;
import com.beta.expedition.android.util.ExportHelper;
import com.beta.expedition.android.util.FormatUtils;
import com.beta.expedition.android.util.XlsxWriter;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OrdersFragment extends Fragment {

    private FragmentOrdersBinding binding;
    private SessionManager sessionManager;
    private ApiClient apiClient;
    private OrderAdapter adapter;
    private final List<OrderDto> displayedOrders = new ArrayList<>();
    private final List<OrderDto> rawCustomerOrders = new ArrayList<>();

    private boolean isStaff;
    private String searchQuery = "";
    private OrderStatus filterStatus = null;
    private LocalDate filterFrom = null;
    private LocalDate filterTo = null;
    private boolean filterActiveOnly = false;
    private OrderSort sortBy = OrderSort.DATE;
    private boolean sortDesc = true;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentOrdersBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        sessionManager = ExpeditionApp.getInstance().getSessionManager();
        apiClient = ExpeditionApp.getInstance().getApiClient();

        UserDto user = sessionManager.getUser();
        isStaff = user != null && user.role() != null && user.role().isStaff();

        boolean isCustomer = user != null && user.role() == Role.CUSTOMER;
        binding.layoutActions.setVisibility(isCustomer ? View.VISIBLE : View.GONE);
        binding.fabAdd.setVisibility(isCustomer ? View.VISIBLE : View.GONE);
        binding.fabAdd.setOnClickListener(v -> showOrderForm(null));

        adapter = new OrderAdapter(displayedOrders, isStaff, this::showOrderDetails);
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerView.setAdapter(adapter);

        binding.swipeRefresh.setOnRefreshListener(this::loadOrders);
        binding.btnFilter.setOnClickListener(v -> showFiltersDialog());
        binding.btnExport.setOnClickListener(v -> showExportDialog());

        binding.etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                searchQuery = textOf(binding.etSearch);
                loadOrders();
                return true;
            }
            return false;
        });
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                searchQuery = s == null ? "" : s.toString().trim();
                if (!isStaff) {
                    applyCustomerFilters();
                }
            }
        });

        loadOrders();
    }

    private void loadOrders() {
        binding.swipeRefresh.setRefreshing(true);
        if (isStaff) {
            apiClient.getApi().searchOrders(
                    searchQuery.isEmpty() ? null : searchQuery,
                    filterStatus != null ? filterStatus.name() : null,
                    filterFrom != null ? filterFrom.toString() : null,
                    filterTo != null ? filterTo.toString() : null,
                    null,
                    filterActiveOnly,
                    sortBy.name(),
                    sortDesc
            ).enqueue(new Callback<>() {
                @Override
                public void onResponse(Call<List<OrderDto>> call, Response<List<OrderDto>> response) {
                    if (!isAdded() || binding == null) return;
                    binding.swipeRefresh.setRefreshing(false);
                    if (response.isSuccessful() && response.body() != null) {
                        displayedOrders.clear();
                        displayedOrders.addAll(response.body());
                        adapter.notifyDataSetChanged();
                        binding.tvEmpty.setVisibility(displayedOrders.isEmpty() ? View.VISIBLE : View.GONE);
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
        } else {
            apiClient.getApi().getMyOrders().enqueue(new Callback<>() {
                @Override
                public void onResponse(Call<List<OrderDto>> call, Response<List<OrderDto>> response) {
                    if (!isAdded() || binding == null) return;
                    binding.swipeRefresh.setRefreshing(false);
                    if (response.isSuccessful() && response.body() != null) {
                        rawCustomerOrders.clear();
                        rawCustomerOrders.addAll(response.body());
                        applyCustomerFilters();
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
        }
    }

    private void applyCustomerFilters() {
        List<OrderDto> filtered = new ArrayList<>();
        String q = searchQuery.toLowerCase(Locale.ROOT);
        for (OrderDto o : rawCustomerOrders) {
            if (filterStatus != null && o.status() != filterStatus) continue;
            if (filterActiveOnly && (o.status() == OrderStatus.DELIVERED || o.status() == OrderStatus.CANCELLED)) continue;
            if (filterFrom != null && o.desiredDate() != null && o.desiredDate().isBefore(filterFrom)) continue;
            if (filterTo != null && o.desiredDate() != null && o.desiredDate().isAfter(filterTo)) continue;
            if (!q.isEmpty()) {
                String hay = (o.cargoDescription() + " " + o.origin() + " " + o.destination() + " " + o.id())
                        .toLowerCase(Locale.ROOT);
                if (!hay.contains(q)) continue;
            }
            filtered.add(o);
        }

        Comparator<OrderDto> cmp = switch (sortBy) {
            case STATUS -> Comparator.comparing(o -> o.status() != null ? o.status().ordinal() : 0);
            case WEIGHT -> Comparator.comparing(o -> o.weightKg() != null ? o.weightKg() : BigDecimal.ZERO);
            case DATE -> Comparator.comparing(o -> o.createdAt() != null ? o.createdAt().toInstant().toEpochMilli() : 0L);
        };
        if (sortDesc) cmp = cmp.reversed();
        filtered.sort(cmp);

        displayedOrders.clear();
        displayedOrders.addAll(filtered);
        adapter.notifyDataSetChanged();
        binding.tvEmpty.setVisibility(displayedOrders.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showOrderDetails(OrderDto order) {
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        LinearLayout root = DetailSheetHelper.createContainer(requireContext());
        DetailSheetHelper.addTitle(root, "Заявка #" + order.id());

        LinearLayout grid = DetailSheetHelper.createDetailsCard(root);
        if (isStaff && order.customerNickname() != null) {
            DetailSheetHelper.addRow(grid, "Заказчик", order.customerNickname());
        }
        DetailSheetHelper.addRow(grid, "Статус", order.status() != null ? order.status().getLabel() : "—");
        DetailSheetHelper.addRow(grid, "Груз", order.cargoDescription());
        DetailSheetHelper.addRow(grid, "Маршрут", order.origin() + " → " + order.destination());
        DetailSheetHelper.addRow(grid, "Вес", FormatUtils.decimal(order.weightKg()) + " кг");
        DetailSheetHelper.addRow(grid, "Объём", FormatUtils.decimal(order.volumeM3()) + " м³");
        DetailSheetHelper.addRow(grid, "Дата", FormatUtils.date(order.desiredDate()));
        DetailSheetHelper.addRow(grid, "Создана", FormatUtils.dateTime(order.createdAt()));

        if (isStaff) {
            DetailSheetHelper.addButton(root, "Изменить статус", 0, () -> {
                dialog.dismiss();
                showChangeStatusDialog(order);
            });
        } else {
            if (order.status() == OrderStatus.NEW) {
                DetailSheetHelper.addButton(root, "Редактировать", 0, () -> {
                    dialog.dismiss();
                    showOrderForm(order);
                });
                DetailSheetHelper.addButton(root, "Отменить заявку", 1, () -> {
                    dialog.dismiss();
                    confirmAction("Отменить заявку #" + order.id() + "?", () -> cancelOrder(order.id()));
                });
            }
            if (order.status() == OrderStatus.NEW || order.status() == OrderStatus.CANCELLED) {
                DetailSheetHelper.addButton(root, "Удалить заявку", 2, () -> {
                    dialog.dismiss();
                    confirmAction("Удалить заявку #" + order.id() + "?", () -> deleteOrder(order.id()));
                });
            }
        }

        dialog.setContentView(root);
        dialog.show();
    }

    private void showChangeStatusDialog(OrderDto order) {
        OrderStatus[] statuses = OrderStatus.values();
        String[] labels = new String[statuses.length];
        int checked = 0;
        for (int i = 0; i < statuses.length; i++) {
            labels[i] = statuses[i].getLabel();
            if (statuses[i] == order.status()) checked = i;
        }
        final int[] selected = {checked};
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Статус заявки #" + order.id())
                .setSingleChoiceItems(labels, checked, (d, which) -> selected[0] = which)
                .setPositiveButton("Сохранить", (d, w) -> {
                    OrderStatus next = statuses[selected[0]];
                    apiClient.getApi().changeOrderStatus(order.id(), new StatusRequest(next))
                            .enqueue(simpleCallback("Статус обновлён"));
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void showOrderForm(@Nullable OrderDto existing) {
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        DialogOrderFormBinding fb = DialogOrderFormBinding.inflate(getLayoutInflater());
        dialog.setContentView(fb.getRoot());

        if (existing != null) {
            fb.tvDialogTitle.setText("Редактировать заявку #" + existing.id());
            fb.etCargo.setText(existing.cargoDescription());
            fb.etWeight.setText(existing.weightKg() != null ? existing.weightKg().toPlainString() : "");
            fb.etVolume.setText(existing.volumeM3() != null ? existing.volumeM3().toPlainString() : "");
            fb.etOrigin.setText(existing.origin());
            fb.etDestination.setText(existing.destination());
            fb.etDesiredDate.setText(existing.desiredDate() != null ? existing.desiredDate().toString() : "");
        }

        fb.etDesiredDate.setOnClickListener(v -> pickDate(date -> fb.etDesiredDate.setText(date.toString())));

        fb.btnSave.setOnClickListener(v -> {
            String cargo = textOf(fb.etCargo);
            String weightStr = textOf(fb.etWeight);
            String volStr = textOf(fb.etVolume);
            String origin = textOf(fb.etOrigin);
            String dest = textOf(fb.etDestination);
            String dateStr = textOf(fb.etDesiredDate);

            if (cargo.isEmpty() || weightStr.isEmpty() || volStr.isEmpty() || origin.isEmpty() || dest.isEmpty() || dateStr.isEmpty()) {
                Toast.makeText(requireContext(), "Заполните все поля", Toast.LENGTH_SHORT).show();
                return;
            }
            BigDecimal weight, volume;
            LocalDate date;
            try {
                weight = new BigDecimal(weightStr.replace(',', '.'));
                volume = new BigDecimal(volStr.replace(',', '.'));
                date = LocalDate.parse(dateStr);
            } catch (Exception e) {
                Toast.makeText(requireContext(), "Проверьте числа и дату", Toast.LENGTH_SHORT).show();
                return;
            }

            OrderRequest req = new OrderRequest(cargo, weight, volume, origin, dest, date);
            fb.btnSave.setEnabled(false);
            Call<OrderDto> call = existing == null
                    ? apiClient.getApi().createOrder(req)
                    : apiClient.getApi().updateOrder(existing.id(), req);
            call.enqueue(new Callback<>() {
                @Override
                public void onResponse(Call<OrderDto> call, Response<OrderDto> response) {
                    fb.btnSave.setEnabled(true);
                    if (response.isSuccessful()) {
                        dialog.dismiss();
                        Toast.makeText(requireContext(), existing == null ? "Заявка создана" : "Заявка обновлена", Toast.LENGTH_SHORT).show();
                        loadOrders();
                    } else {
                        Toast.makeText(requireContext(), apiClient.extractError(response), Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<OrderDto> call, Throwable t) {
                    fb.btnSave.setEnabled(true);
                    Toast.makeText(requireContext(), apiClient.extractThrowable(t), Toast.LENGTH_SHORT).show();
                }
            });
        });

        dialog.show();
    }

    private void showFiltersDialog() {
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        DialogOrderFiltersBinding fb = DialogOrderFiltersBinding.inflate(getLayoutInflater());
        dialog.setContentView(fb.getRoot());

        List<String> statusLabels = new ArrayList<>();
        statusLabels.add("Все статусы");
        for (OrderStatus s : OrderStatus.values()) statusLabels.add(s.getLabel());
        fb.actvStatus.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, statusLabels));
        fb.actvStatus.setText(filterStatus == null ? "Все статусы" : filterStatus.getLabel(), false);
        final OrderStatus[] chosenStatus = {filterStatus};
        fb.actvStatus.setOnItemClickListener((p, v, pos, id) ->
                chosenStatus[0] = pos == 0 ? null : OrderStatus.values()[pos - 1]);

        List<String> sortLabels = new ArrayList<>();
        for (OrderSort s : OrderSort.values()) sortLabels.add(s.getLabel());
        fb.actvSort.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, sortLabels));
        fb.actvSort.setText(sortBy.getLabel(), false);
        final OrderSort[] chosenSort = {sortBy};
        fb.actvSort.setOnItemClickListener((p, v, pos, id) ->
                chosenSort[0] = OrderSort.values()[pos]);

        final LocalDate[] fromDate = {filterFrom};
        final LocalDate[] toDate = {filterTo};
        fb.etFrom.setText(fromDate[0] != null ? fromDate[0].toString() : "");
        fb.etTo.setText(toDate[0] != null ? toDate[0].toString() : "");
        fb.etFrom.setOnClickListener(v -> pickDate(d -> {
            fromDate[0] = d;
            fb.etFrom.setText(d.toString());
        }));
        fb.etTo.setOnClickListener(v -> pickDate(d -> {
            toDate[0] = d;
            fb.etTo.setText(d.toString());
        }));

        fb.swActiveOnly.setChecked(filterActiveOnly);
        fb.swDesc.setChecked(sortDesc);

        fb.btnReset.setOnClickListener(v -> {
            filterStatus = null;
            filterFrom = null;
            filterTo = null;
            filterActiveOnly = false;
            sortBy = OrderSort.DATE;
            sortDesc = true;
            dialog.dismiss();
            loadOrders();
        });

        fb.btnApply.setOnClickListener(v -> {
            filterStatus = chosenStatus[0];
            filterFrom = fromDate[0];
            filterTo = toDate[0];
            filterActiveOnly = fb.swActiveOnly.isChecked();
            sortBy = chosenSort[0];
            sortDesc = fb.swDesc.isChecked();
            dialog.dismiss();
            if (isStaff) {
                loadOrders();
            } else {
                applyCustomerFilters();
            }
        });

        dialog.show();
    }

    private void showExportDialog() {
        if (displayedOrders.isEmpty()) {
            Toast.makeText(requireContext(), "Нет данных для экспорта", Toast.LENGTH_SHORT).show();
            return;
        }
        String[] formats = {"CSV (.csv)", "Excel (.xlsx)"};
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Экспорт заявок")
                .setItems(formats, (d, which) -> {
                    TableDto table = buildExportTable();
                    if (which == 0) {
                        ExportHelper.shareFile(requireContext(), "orders.csv", "text/csv", CsvWriter.write(table));
                    } else {
                        ExportHelper.shareFile(requireContext(), "orders.xlsx",
                                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                                XlsxWriter.write(List.of(table)));
                    }
                })
                .show();
    }

    private TableDto buildExportTable() {
        List<String> cols = List.of("ID", "Заказчик", "Груз", "Откуда", "Куда", "Вес (кг)", "Объём (м³)", "Желаемая дата", "Статус", "Создана");
        List<List<Object>> rows = new ArrayList<>();
        for (OrderDto o : displayedOrders) {
            rows.add(List.of(
                    o.id(),
                    o.customerNickname() != null ? o.customerNickname() : "",
                    o.cargoDescription() != null ? o.cargoDescription() : "",
                    o.origin() != null ? o.origin() : "",
                    o.destination() != null ? o.destination() : "",
                    o.weightKg() != null ? o.weightKg() : BigDecimal.ZERO,
                    o.volumeM3() != null ? o.volumeM3() : BigDecimal.ZERO,
                    FormatUtils.date(o.desiredDate()),
                    o.status() != null ? o.status().getLabel() : "",
                    FormatUtils.dateTime(o.createdAt())
            ));
        }
        return new TableDto("Заявки", cols, rows);
    }

    private void cancelOrder(long id) {
        apiClient.getApi().cancelOrder(id).enqueue(simpleCallback("Заявка отменена"));
    }

    private void deleteOrder(long id) {
        apiClient.getApi().deleteOrder(id).enqueue(simpleCallback("Заявка удалена"));
    }

    private Callback<Void> simpleCallback(String successMsg) {
        return new Callback<>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (!isAdded()) return;
                if (response.isSuccessful()) {
                    Toast.makeText(requireContext(), successMsg, Toast.LENGTH_SHORT).show();
                    loadOrders();
                } else {
                    Toast.makeText(requireContext(), apiClient.extractError(response), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), apiClient.extractThrowable(t), Toast.LENGTH_SHORT).show();
            }
        };
    }

    private void confirmAction(String title, Runnable action) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(title)
                .setPositiveButton("Да", (d, w) -> action.run())
                .setNegativeButton("Нет", null)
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

    private static String textOf(android.widget.EditText et) {
        return et.getText() == null ? "" : et.getText().toString().trim();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private interface OnOrderClick {
        void onClick(OrderDto order);
    }

    private static class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.VH> {
        private final List<OrderDto> data;
        private final boolean showCustomer;
        private final OnOrderClick listener;

        OrderAdapter(List<OrderDto> data, boolean showCustomer, OnOrderClick listener) {
            this.data = data;
            this.showCustomer = showCustomer;
            this.listener = listener;
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            ItemOrderBinding b = ItemOrderBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
            return new VH(b);
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            OrderDto o = data.get(position);
            holder.b.tvOrderId.setText("#" + o.id());
            BadgeHelper.applyOrderStatus(holder.b.tvStatus, o.status());
            holder.b.tvCargo.setText(o.cargoDescription());
            holder.b.tvRoute.setText(o.origin() + " — " + o.destination());
            if (showCustomer && o.customerNickname() != null) {
                holder.b.colCustomer.setVisibility(View.VISIBLE);
                holder.b.tvCustomer.setText(o.customerNickname());
            } else {
                holder.b.colCustomer.setVisibility(View.GONE);
            }
            holder.b.tvDimensions.setText(FormatUtils.decimal(o.weightKg()) + " кг / "
                    + FormatUtils.decimal(o.volumeM3()) + " м³");
            holder.b.tvDate.setText(FormatUtils.date(o.desiredDate()));
            holder.b.getRoot().setOnClickListener(v -> listener.onClick(o));
        }

        @Override
        public int getItemCount() {
            return data.size();
        }

        static class VH extends RecyclerView.ViewHolder {
            final ItemOrderBinding b;

            VH(ItemOrderBinding b) {
                super(b.getRoot());
                this.b = b;
            }
        }
    }
}
