package com.beta.expedition.android.ui.contracts;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.beta.expedition.android.ExpeditionApp;
import com.beta.expedition.android.R;
import com.beta.expedition.android.api.ApiClient;
import com.beta.expedition.android.data.SessionManager;
import com.beta.expedition.android.databinding.DialogContractFormBinding;
import com.beta.expedition.android.databinding.FragmentContractsBinding;
import com.beta.expedition.android.databinding.ItemContractBinding;
import com.beta.expedition.android.model.AmendmentRequest;
import com.beta.expedition.android.model.ChangeRequestDto;
import com.beta.expedition.android.model.ChangeRequestStatus;
import com.beta.expedition.android.model.ChangeRequestType;
import com.beta.expedition.android.model.ContractDto;
import com.beta.expedition.android.model.ContractKind;
import com.beta.expedition.android.model.ContractRequest;
import com.beta.expedition.android.model.ContractSort;
import com.beta.expedition.android.model.ContractStatus;
import com.beta.expedition.android.model.OrderDto;
import com.beta.expedition.android.model.OrderStatus;
import com.beta.expedition.android.model.Role;
import com.beta.expedition.android.model.UserDto;
import com.beta.expedition.android.util.BadgeHelper;
import com.beta.expedition.android.util.DetailSheetHelper;
import com.beta.expedition.android.util.FormatUtils;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.tabs.TabLayout;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ContractsFragment extends Fragment {

    private FragmentContractsBinding binding;
    private SessionManager sessionManager;
    private ApiClient apiClient;

    private UserDto currentUser;
    private boolean isStaff;
    private ContractKind currentKind = ContractKind.CUSTOMER;
    private boolean showingChangeRequests = false;

    private ContractStatus filterStatus = null;
    private ContractSort sortBy = ContractSort.DATE;
    private boolean sortDesc = true;

    private final List<ContractDto> contracts = new ArrayList<>();
    private final List<ChangeRequestDto> changeRequests = new ArrayList<>();
    private final ContractAdapter contractAdapter = new ContractAdapter(contracts, this::showContractDetails);
    private final ChangeRequestAdapter changeAdapter = new ChangeRequestAdapter(changeRequests, this::showChangeRequestDetails);

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentContractsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        sessionManager = ExpeditionApp.getInstance().getSessionManager();
        apiClient = ExpeditionApp.getInstance().getApiClient();
        currentUser = sessionManager.getUser();
        isStaff = currentUser != null && currentUser.role() != null && currentUser.role().isStaff();

        if (currentUser != null && currentUser.role() == Role.CARRIER) {
            currentKind = ContractKind.CARRIER;
            binding.tabKind.setVisibility(View.GONE);
        } else if (currentUser != null && currentUser.role() == Role.CUSTOMER) {
            currentKind = ContractKind.CUSTOMER;
            binding.tabKind.setVisibility(View.GONE);
        } else {
            binding.tabKind.setVisibility(View.VISIBLE);
            binding.tabKind.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
                @Override
                public void onTabSelected(TabLayout.Tab tab) {
                    currentKind = tab.getPosition() == 0 ? ContractKind.CUSTOMER : ContractKind.CARRIER;
                    loadData();
                }

                @Override public void onTabUnselected(TabLayout.Tab tab) {}
                @Override public void onTabReselected(TabLayout.Tab tab) {}
            });
        }

        binding.chipMode.setOnCheckedStateChangeListener((group, checkedIds) -> {
            showingChangeRequests = checkedIds.contains(R.id.chipRequests);
            updateControlsVisibility();
            loadData();
        });

        binding.btnFilter.setOnClickListener(v -> showFilterDialog());
        binding.fabAdd.setOnClickListener(v -> showOfferContractDialog());
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.swipeRefresh.setOnRefreshListener(this::loadData);

        updateControlsVisibility();
        loadData();
    }

    private void updateControlsVisibility() {
        binding.fabAdd.setVisibility(isStaff && !showingChangeRequests ? View.VISIBLE : View.GONE);
        binding.btnFilter.setVisibility(isStaff && !showingChangeRequests ? View.VISIBLE : View.GONE);
        binding.recyclerView.setAdapter(showingChangeRequests ? changeAdapter : contractAdapter);
    }

    private void loadData() {
        binding.swipeRefresh.setRefreshing(true);
        String kind = currentKind.pathSegment();
        if (showingChangeRequests) {
            apiClient.getApi().getOpenChangeRequests(kind).enqueue(new Callback<>() {
                @Override
                public void onResponse(Call<List<ChangeRequestDto>> call, Response<List<ChangeRequestDto>> response) {
                    if (!isAdded() || binding == null) return;
                    binding.swipeRefresh.setRefreshing(false);
                    if (response.isSuccessful() && response.body() != null) {
                        changeRequests.clear();
                        changeRequests.addAll(response.body());
                        changeAdapter.notifyDataSetChanged();
                        binding.tvEmpty.setVisibility(changeRequests.isEmpty() ? View.VISIBLE : View.GONE);
                    } else {
                        Toast.makeText(requireContext(), apiClient.extractError(response), Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<List<ChangeRequestDto>> call, Throwable t) {
                    if (!isAdded() || binding == null) return;
                    binding.swipeRefresh.setRefreshing(false);
                    Toast.makeText(requireContext(), apiClient.extractThrowable(t), Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            Call<List<ContractDto>> call = isStaff
                    ? apiClient.getApi().searchContracts(
                            kind,
                            filterStatus != null ? filterStatus.name() : null,
                            null, null, null, null,
                            sortBy.name(),
                            sortDesc)
                    : apiClient.getApi().getMyContracts(kind);

            call.enqueue(new Callback<>() {
                @Override
                public void onResponse(Call<List<ContractDto>> call, Response<List<ContractDto>> response) {
                    if (!isAdded() || binding == null) return;
                    binding.swipeRefresh.setRefreshing(false);
                    if (response.isSuccessful() && response.body() != null) {
                        contracts.clear();
                        contracts.addAll(response.body());
                        contractAdapter.notifyDataSetChanged();
                        binding.tvEmpty.setVisibility(contracts.isEmpty() ? View.VISIBLE : View.GONE);
                    } else {
                        Toast.makeText(requireContext(), apiClient.extractError(response), Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<List<ContractDto>> call, Throwable t) {
                    if (!isAdded() || binding == null) return;
                    binding.swipeRefresh.setRefreshing(false);
                    Toast.makeText(requireContext(), apiClient.extractThrowable(t), Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void showContractDetails(ContractDto c) {
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        LinearLayout root = DetailSheetHelper.createContainer(requireContext());
        DetailSheetHelper.addTitle(root, "Договор #" + c.id());

        LinearLayout grid = DetailSheetHelper.createDetailsCard(root);
        DetailSheetHelper.addRow(grid, "Статус", c.status() != null ? c.status().getLabel() : "—");
        DetailSheetHelper.addRow(grid, "Тип", c.kind() != null ? c.kind().getLabel() : "—");
        DetailSheetHelper.addRow(grid, "Заявка", "#" + c.orderId() + (c.orderStatus() != null ? " (" + c.orderStatus().getLabel() + ")" : ""));
        DetailSheetHelper.addRow(grid, "Контрагент", c.counterpartyNickname());
        DetailSheetHelper.addRow(grid, "Экспедитор", c.forwarderNickname());
        DetailSheetHelper.addRow(grid, "Стоимость", FormatUtils.decimal(c.price()));
        DetailSheetHelper.addRow(grid, "Период", FormatUtils.date(c.startDate()) + " — " + FormatUtils.date(c.endDate()));
        DetailSheetHelper.addRow(grid, "Условия", c.terms());
        DetailSheetHelper.addRow(grid, "Создан", FormatUtils.dateTime(c.createdAt()));

        String kind = c.kind() != null ? c.kind().pathSegment() : currentKind.pathSegment();
        boolean isCounterparty = currentUser != null && Objects.equals(currentUser.id(), c.counterpartyId());

        if (isCounterparty && c.status() == ContractStatus.PENDING) {
            DetailSheetHelper.addButton(root, "Принять договор", 0, () -> {
                dialog.dismiss();
                apiClient.getApi().acceptContract(kind, c.id()).enqueue(simpleCallback("Договор принят"));
            });
            DetailSheetHelper.addButton(root, "Отклонить договор", 2, () -> {
                dialog.dismiss();
                apiClient.getApi().rejectContract(kind, c.id()).enqueue(simpleCallback("Договор отклонён"));
            });
        }

        boolean canChange = c.status() == ContractStatus.ACTIVE
                && c.orderStatus() != OrderStatus.IN_TRANSIT
                && c.orderStatus() != OrderStatus.DELIVERED;
        if (canChange) {
            DetailSheetHelper.addButton(root, "Предложить изменение", 0, () -> {
                dialog.dismiss();
                showAmendmentDialog(c, kind);
            });
            DetailSheetHelper.addButton(root, "Запросить расторжение", 2, () -> {
                dialog.dismiss();
                new MaterialAlertDialogBuilder(requireContext())
                        .setTitle("Запросить расторжение договора #" + c.id() + "?")
                        .setPositiveButton("Да", (d, w) -> apiClient.getApi()
                                .proposeTermination(kind, c.id())
                                .enqueue(new Callback<>() {
                                    @Override
                                    public void onResponse(Call<ChangeRequestDto> call, Response<ChangeRequestDto> response) {
                                        if (!isAdded()) return;
                                        if (response.isSuccessful()) {
                                            Toast.makeText(requireContext(), "Запрос на расторжение отправлен", Toast.LENGTH_SHORT).show();
                                            loadData();
                                        } else {
                                            Toast.makeText(requireContext(), apiClient.extractError(response), Toast.LENGTH_SHORT).show();
                                        }
                                    }

                                    @Override
                                    public void onFailure(Call<ChangeRequestDto> call, Throwable t) {
                                        if (!isAdded()) return;
                                        Toast.makeText(requireContext(), apiClient.extractThrowable(t), Toast.LENGTH_SHORT).show();
                                    }
                                }))
                        .setNegativeButton("Нет", null)
                        .show();
            });
        }

        dialog.setContentView(root);
        dialog.show();
    }

    private void showChangeRequestDetails(ChangeRequestDto req) {
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        LinearLayout root = DetailSheetHelper.createContainer(requireContext());
        DetailSheetHelper.addTitle(root, "Запрос #" + req.id() + " (" + (req.type() != null ? req.type().getLabel() : "") + ")");

        LinearLayout grid = DetailSheetHelper.createDetailsCard(root);
        DetailSheetHelper.addRow(grid, "Договор", "#" + req.contractId());
        DetailSheetHelper.addRow(grid, "Инициатор", req.initiatorNickname());
        DetailSheetHelper.addRow(grid, "Статус", req.status() != null ? req.status().getLabel() : "—");
        if (req.type() == ChangeRequestType.AMEND) {
            DetailSheetHelper.addRow(grid, "Новая цена", FormatUtils.decimal(req.proposedPrice()));
            DetailSheetHelper.addRow(grid, "Новый период", FormatUtils.date(req.proposedStartDate()) + " — " + FormatUtils.date(req.proposedEndDate()));
            DetailSheetHelper.addRow(grid, "Новые условия", req.proposedTerms());
        }
        DetailSheetHelper.addRow(grid, "Создан", FormatUtils.dateTime(req.createdAt()));

        if (req.status() == ChangeRequestStatus.PENDING && currentUser != null) {
            String kind = req.kind() != null ? req.kind().pathSegment() : currentKind.pathSegment();
            if (Objects.equals(currentUser.id(), req.initiatedBy())) {
                DetailSheetHelper.addButton(root, "Отменить запрос", 2, () -> {
                    dialog.dismiss();
                    apiClient.getApi().cancelChangeRequest(kind, req.id()).enqueue(simpleCallback("Запрос отменён"));
                });
            } else {
                DetailSheetHelper.addButton(root, "Принять запрос", 0, () -> {
                    dialog.dismiss();
                    apiClient.getApi().acceptChangeRequest(kind, req.id()).enqueue(simpleCallback("Запрос принят"));
                });
                DetailSheetHelper.addButton(root, "Отклонить запрос", 2, () -> {
                    dialog.dismiss();
                    apiClient.getApi().rejectChangeRequest(kind, req.id()).enqueue(simpleCallback("Запрос отклонён"));
                });
            }
        }

        dialog.setContentView(root);
        dialog.show();
    }

    private void showOfferContractDialog() {
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        DialogContractFormBinding fb = DialogContractFormBinding.inflate(getLayoutInflater());
        dialog.setContentView(fb.getRoot());
        fb.tvDialogTitle.setText("Новый договор (" + currentKind.getLabel() + ")");

        final List<OrderDto> availableOrders = new ArrayList<>();
        final List<UserDto> counterparties = new ArrayList<>();
        final OrderDto[] selectedOrder = {null};
        final UserDto[] selectedUser = {null};

        apiClient.getApi().searchOrders(null, null, null, null, null, true, "DATE", true)
                .enqueue(new Callback<>() {
                    @Override
                    public void onResponse(Call<List<OrderDto>> call, Response<List<OrderDto>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            availableOrders.addAll(response.body());
                            List<String> labels = new ArrayList<>();
                            for (OrderDto o : availableOrders) {
                                labels.add("#" + o.id() + " — " + o.cargoDescription());
                            }
                            fb.actvOrder.setAdapter(new ArrayAdapter<>(requireContext(),
                                    android.R.layout.simple_dropdown_item_1line, labels));
                        }
                    }

                    @Override public void onFailure(Call<List<OrderDto>> call, Throwable t) {}
                });

        String targetRole = currentKind == ContractKind.CUSTOMER ? Role.CUSTOMER.name() : Role.CARRIER.name();
        apiClient.getApi().usersByRole(targetRole).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<UserDto>> call, Response<List<UserDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    counterparties.addAll(response.body());
                    List<String> labels = new ArrayList<>();
                    for (UserDto u : counterparties) {
                        labels.add(u.nickname() + " (#" + u.id() + ")");
                    }
                    fb.actvCounterparty.setAdapter(new ArrayAdapter<>(requireContext(),
                            android.R.layout.simple_dropdown_item_1line, labels));
                }
            }

            @Override public void onFailure(Call<List<UserDto>> call, Throwable t) {}
        });

        fb.actvOrder.setOnItemClickListener((p, v, pos, id) -> selectedOrder[0] = availableOrders.get(pos));
        fb.actvCounterparty.setOnItemClickListener((p, v, pos, id) -> selectedUser[0] = counterparties.get(pos));
        fb.etStartDate.setOnClickListener(v -> pickDate(d -> fb.etStartDate.setText(d.toString())));
        fb.etEndDate.setOnClickListener(v -> pickDate(d -> fb.etEndDate.setText(d.toString())));

        fb.btnSave.setOnClickListener(v -> {
            if (selectedOrder[0] == null || selectedUser[0] == null) {
                Toast.makeText(requireContext(), "Выберите заявку и контрагента", Toast.LENGTH_SHORT).show();
                return;
            }
            try {
                BigDecimal price = new BigDecimal(textOf(fb.etPrice).replace(',', '.'));
                String terms = textOf(fb.etTerms);
                LocalDate start = LocalDate.parse(textOf(fb.etStartDate));
                LocalDate end = LocalDate.parse(textOf(fb.etEndDate));
                ContractRequest req = new ContractRequest(selectedOrder[0].id(), selectedUser[0].id(), price, terms, start, end);
                fb.btnSave.setEnabled(false);
                apiClient.getApi().createContract(currentKind.pathSegment(), req).enqueue(new Callback<>() {
                    @Override
                    public void onResponse(Call<ContractDto> call, Response<ContractDto> response) {
                        fb.btnSave.setEnabled(true);
                        if (response.isSuccessful()) {
                            dialog.dismiss();
                            Toast.makeText(requireContext(), "Договор предложен", Toast.LENGTH_SHORT).show();
                            loadData();
                        } else {
                            Toast.makeText(requireContext(), apiClient.extractError(response), Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ContractDto> call, Throwable t) {
                        fb.btnSave.setEnabled(true);
                        Toast.makeText(requireContext(), apiClient.extractThrowable(t), Toast.LENGTH_SHORT).show();
                    }
                });
            } catch (Exception e) {
                Toast.makeText(requireContext(), "Проверьте цену, условия и даты", Toast.LENGTH_SHORT).show();
            }
        });

        dialog.show();
    }

    private void showAmendmentDialog(ContractDto c, String kind) {
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        DialogContractFormBinding fb = DialogContractFormBinding.inflate(getLayoutInflater());
        dialog.setContentView(fb.getRoot());
        fb.tvDialogTitle.setText("Изменение договора #" + c.id());
        fb.tilOrder.setVisibility(View.GONE);
        fb.tilCounterparty.setVisibility(View.GONE);
        fb.btnSave.setText("Отправить изменение");

        fb.etPrice.setText(c.price() != null ? c.price().toPlainString() : "");
        fb.etTerms.setText(c.terms());
        fb.etStartDate.setText(c.startDate() != null ? c.startDate().toString() : "");
        fb.etEndDate.setText(c.endDate() != null ? c.endDate().toString() : "");

        fb.etStartDate.setOnClickListener(v -> pickDate(d -> fb.etStartDate.setText(d.toString())));
        fb.etEndDate.setOnClickListener(v -> pickDate(d -> fb.etEndDate.setText(d.toString())));

        fb.btnSave.setOnClickListener(v -> {
            try {
                BigDecimal price = new BigDecimal(textOf(fb.etPrice).replace(',', '.'));
                String terms = textOf(fb.etTerms);
                LocalDate start = LocalDate.parse(textOf(fb.etStartDate));
                LocalDate end = LocalDate.parse(textOf(fb.etEndDate));
                fb.btnSave.setEnabled(false);
                apiClient.getApi().proposeAmendment(kind, c.id(), new AmendmentRequest(price, terms, start, end))
                        .enqueue(new Callback<>() {
                            @Override
                            public void onResponse(Call<ChangeRequestDto> call, Response<ChangeRequestDto> response) {
                                fb.btnSave.setEnabled(true);
                                if (response.isSuccessful()) {
                                    dialog.dismiss();
                                    Toast.makeText(requireContext(), "Запрос на изменение отправлен", Toast.LENGTH_SHORT).show();
                                    loadData();
                                } else {
                                    Toast.makeText(requireContext(), apiClient.extractError(response), Toast.LENGTH_SHORT).show();
                                }
                            }

                            @Override
                            public void onFailure(Call<ChangeRequestDto> call, Throwable t) {
                                fb.btnSave.setEnabled(true);
                                Toast.makeText(requireContext(), apiClient.extractThrowable(t), Toast.LENGTH_SHORT).show();
                            }
                        });
            } catch (Exception e) {
                Toast.makeText(requireContext(), "Проверьте цену и даты", Toast.LENGTH_SHORT).show();
            }
        });

        dialog.show();
    }

    private void showFilterDialog() {
        ContractStatus[] statuses = ContractStatus.values();
        String[] labels = new String[statuses.length + 1];
        labels[0] = "Все статусы";
        int checked = 0;
        for (int i = 0; i < statuses.length; i++) {
            labels[i + 1] = statuses[i].getLabel();
            if (statuses[i] == filterStatus) checked = i + 1;
        }
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Фильтр по статусу")
                .setSingleChoiceItems(labels, checked, (d, which) -> {
                    filterStatus = which == 0 ? null : statuses[which - 1];
                    d.dismiss();
                    loadData();
                })
                .setNegativeButton("Закрыть", null)
                .show();
    }

    private Callback<Void> simpleCallback(String msg) {
        return new Callback<>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (!isAdded()) return;
                if (response.isSuccessful()) {
                    Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show();
                    loadData();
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

    private interface OnContractClick {
        void onClick(ContractDto c);
    }

    private interface OnChangeClick {
        void onClick(ChangeRequestDto r);
    }

    private static class ContractAdapter extends RecyclerView.Adapter<ContractAdapter.VH> {
        private final List<ContractDto> data;
        private final OnContractClick listener;

        ContractAdapter(List<ContractDto> data, OnContractClick listener) {
            this.data = data;
            this.listener = listener;
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new VH(ItemContractBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int position) {
            ContractDto c = data.get(position);
            h.b.tvContractId.setText("#" + c.id());
            BadgeHelper.applyContractStatus(h.b.tvStatus, c.status());
            h.b.tvParties.setText(FormatUtils.nonBlankOrDash(c.counterpartyNickname())
                    + " — " + FormatUtils.nonBlankOrDash(c.forwarderNickname()));
            h.b.tvCol1Label.setText("Заявка #" + c.orderId() + " • Сумма");
            h.b.tvPrice.setText(FormatUtils.decimal(c.price()));
            h.b.tvCol2Label.setText("Период");
            h.b.tvDates.setText(FormatUtils.date(c.startDate()) + " — " + FormatUtils.date(c.endDate()));
            h.b.getRoot().setOnClickListener(v -> listener.onClick(c));
        }

        @Override
        public int getItemCount() {
            return data.size();
        }

        static class VH extends RecyclerView.ViewHolder {
            final ItemContractBinding b;
            VH(ItemContractBinding b) { super(b.getRoot()); this.b = b; }
        }
    }

    private static class ChangeRequestAdapter extends RecyclerView.Adapter<ChangeRequestAdapter.VH> {
        private final List<ChangeRequestDto> data;
        private final OnChangeClick listener;

        ChangeRequestAdapter(List<ChangeRequestDto> data, OnChangeClick listener) {
            this.data = data;
            this.listener = listener;
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new VH(ItemContractBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int position) {
            ChangeRequestDto r = data.get(position);
            h.b.tvContractId.setText("#" + r.id());
            BadgeHelper.applyChangeRequestStatus(h.b.tvStatus, r.status());
            h.b.tvParties.setText((r.type() != null ? r.type().getLabel() : "")
                    + " • Договор #" + r.contractId());
            h.b.tvCol1Label.setText("От " + FormatUtils.nonBlankOrDash(r.initiatorNickname()));
            h.b.tvPrice.setText(r.type() == ChangeRequestType.AMEND
                    ? FormatUtils.decimal(r.proposedPrice())
                    : "Расторжение");
            h.b.tvCol2Label.setText("Создан");
            h.b.tvDates.setText(FormatUtils.dateTime(r.createdAt()));
            h.b.getRoot().setOnClickListener(v -> listener.onClick(r));
        }

        @Override
        public int getItemCount() {
            return data.size();
        }

        static class VH extends RecyclerView.ViewHolder {
            final ItemContractBinding b;
            VH(ItemContractBinding b) { super(b.getRoot()); this.b = b; }
        }
    }
}
