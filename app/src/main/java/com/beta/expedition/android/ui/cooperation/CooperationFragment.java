package com.beta.expedition.android.ui.cooperation;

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
import com.beta.expedition.android.databinding.DialogCooperationFormBinding;
import com.beta.expedition.android.databinding.FragmentCooperationBinding;
import com.beta.expedition.android.databinding.ItemContractBinding;
import com.beta.expedition.android.model.ContractDto;
import com.beta.expedition.android.model.ContractRequest;
import com.beta.expedition.android.model.CooperationRequestDto;
import com.beta.expedition.android.model.CooperationStatus;
import com.beta.expedition.android.model.CreateCooperationRequest;
import com.beta.expedition.android.model.OrderDto;
import com.beta.expedition.android.model.Role;
import com.beta.expedition.android.model.UserDto;
import com.beta.expedition.android.util.BadgeHelper;
import com.beta.expedition.android.util.DetailSheetHelper;
import com.beta.expedition.android.util.FormatUtils;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CooperationFragment extends Fragment {

    private FragmentCooperationBinding binding;
    private ApiClient apiClient;
    private boolean isStaff;
    private CooperationStatus staffFilter = CooperationStatus.NEW;
    private final List<CooperationRequestDto> items = new ArrayList<>();
    private CooperationAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentCooperationBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        SessionManager sessionManager = ExpeditionApp.getInstance().getSessionManager();
        apiClient = ExpeditionApp.getInstance().getApiClient();
        UserDto user = sessionManager.getUser();
        isStaff = user != null && user.role() != null && user.role().isStaff();

        binding.chipStatus.setVisibility(isStaff ? View.VISIBLE : View.GONE);
        binding.fabAdd.setVisibility(user != null && user.role() == Role.CARRIER ? View.VISIBLE : View.GONE);

        binding.chipStatus.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.contains(R.id.chipProcessed)) {
                staffFilter = CooperationStatus.PROCESSED;
            } else if (checkedIds.contains(R.id.chipCancelled)) {
                staffFilter = CooperationStatus.CANCELLED;
            } else {
                staffFilter = CooperationStatus.NEW;
            }
            loadItems();
        });

        binding.fabAdd.setOnClickListener(v -> showCreateDialog());
        adapter = new CooperationAdapter(items, this::showDetails);
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerView.setAdapter(adapter);
        binding.swipeRefresh.setOnRefreshListener(this::loadItems);

        loadItems();
    }

    private void loadItems() {
        binding.swipeRefresh.setRefreshing(true);
        Call<List<CooperationRequestDto>> call = isStaff
                ? apiClient.getApi().getCooperationRequests(staffFilter.name())
                : apiClient.getApi().getMyCooperationRequests();

        call.enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<CooperationRequestDto>> call, Response<List<CooperationRequestDto>> response) {
                if (!isAdded() || binding == null) return;
                binding.swipeRefresh.setRefreshing(false);
                if (response.isSuccessful() && response.body() != null) {
                    items.clear();
                    items.addAll(response.body());
                    adapter.notifyDataSetChanged();
                    binding.tvEmpty.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
                } else {
                    Toast.makeText(requireContext(), apiClient.extractError(response), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<CooperationRequestDto>> call, Throwable t) {
                if (!isAdded() || binding == null) return;
                binding.swipeRefresh.setRefreshing(false);
                Toast.makeText(requireContext(), apiClient.extractThrowable(t), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showDetails(CooperationRequestDto item) {
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        LinearLayout root = DetailSheetHelper.createContainer(requireContext());
        DetailSheetHelper.addTitle(root, "Заявка о сотрудничестве #" + item.id());

        LinearLayout grid = DetailSheetHelper.createDetailsCard(root);
        DetailSheetHelper.addRow(grid, "Статус", item.status() != null ? item.status().getLabel() : "—");
        DetailSheetHelper.addRow(grid, "Перевозчик", item.carrierNickname());
        DetailSheetHelper.addRow(grid, "Транспорт", item.vehicleInfo());
        DetailSheetHelper.addRow(grid, "Описание", item.description());
        DetailSheetHelper.addRow(grid, "Создана", FormatUtils.dateTime(item.createdAt()));

        if (item.status() == CooperationStatus.NEW) {
            if (isStaff) {
                DetailSheetHelper.addButton(root, "Оформить договор", 0, () -> {
                    dialog.dismiss();
                    showCreateContractDialog(item);
                });
            } else {
                DetailSheetHelper.addButton(root, "Отозвать заявку", 2, () -> {
                    dialog.dismiss();
                    new MaterialAlertDialogBuilder(requireContext())
                            .setTitle("Отозвать заявку #" + item.id() + "?")
                            .setPositiveButton("Да", (d, w) -> cancelRequest(item.id()))
                            .setNegativeButton("Нет", null)
                            .show();
                });
            }
        }

        dialog.setContentView(root);
        dialog.show();
    }

    private void showCreateDialog() {
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        DialogCooperationFormBinding fb = DialogCooperationFormBinding.inflate(getLayoutInflater());
        dialog.setContentView(fb.getRoot());

        fb.btnSubmit.setOnClickListener(v -> {
            String vehicle = textOf(fb.etVehicleInfo);
            String desc = textOf(fb.etDescription);
            if (vehicle.isEmpty() || desc.isEmpty()) {
                Toast.makeText(requireContext(), "Заполните транспорт и описание", Toast.LENGTH_SHORT).show();
                return;
            }
            fb.btnSubmit.setEnabled(false);
            apiClient.getApi().createCooperationRequest(new CreateCooperationRequest(desc, vehicle))
                    .enqueue(new Callback<>() {
                        @Override
                        public void onResponse(Call<CooperationRequestDto> call, Response<CooperationRequestDto> response) {
                            fb.btnSubmit.setEnabled(true);
                            if (response.isSuccessful()) {
                                dialog.dismiss();
                                Toast.makeText(requireContext(), "Заявка отправлена", Toast.LENGTH_SHORT).show();
                                loadItems();
                            } else {
                                Toast.makeText(requireContext(), apiClient.extractError(response), Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<CooperationRequestDto> call, Throwable t) {
                            fb.btnSubmit.setEnabled(true);
                            Toast.makeText(requireContext(), apiClient.extractThrowable(t), Toast.LENGTH_SHORT).show();
                        }
                    });
        });
        dialog.show();
    }

    private void showCreateContractDialog(CooperationRequestDto coop) {
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        DialogContractFormBinding fb = DialogContractFormBinding.inflate(getLayoutInflater());
        dialog.setContentView(fb.getRoot());
        fb.tvDialogTitle.setText("Договор с " + FormatUtils.nonBlankOrDash(coop.carrierNickname()));
        fb.tilCounterparty.setVisibility(View.GONE);

        final List<OrderDto> availableOrders = new ArrayList<>();
        final OrderDto[] selectedOrder = {null};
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

        fb.actvOrder.setOnItemClickListener((p, v, pos, id) -> selectedOrder[0] = availableOrders.get(pos));
        fb.etStartDate.setOnClickListener(v -> pickDate(d -> fb.etStartDate.setText(d.toString())));
        fb.etEndDate.setOnClickListener(v -> pickDate(d -> fb.etEndDate.setText(d.toString())));

        fb.btnSave.setOnClickListener(v -> {
            if (selectedOrder[0] == null) {
                Toast.makeText(requireContext(), "Выберите заявку", Toast.LENGTH_SHORT).show();
                return;
            }
            try {
                BigDecimal price = new BigDecimal(textOf(fb.etPrice).replace(',', '.'));
                String terms = textOf(fb.etTerms);
                LocalDate start = LocalDate.parse(textOf(fb.etStartDate));
                LocalDate end = LocalDate.parse(textOf(fb.etEndDate));
                ContractRequest req = new ContractRequest(selectedOrder[0].id(), coop.carrierId(), price, terms, start, end);
                fb.btnSave.setEnabled(false);
                apiClient.getApi().createContractFromCooperation(coop.id(), req).enqueue(new Callback<>() {
                    @Override
                    public void onResponse(Call<ContractDto> call, Response<ContractDto> response) {
                        fb.btnSave.setEnabled(true);
                        if (response.isSuccessful()) {
                            dialog.dismiss();
                            Toast.makeText(requireContext(), "Договор с перевозчиком создан", Toast.LENGTH_SHORT).show();
                            loadItems();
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
                Toast.makeText(requireContext(), "Проверьте цену и даты", Toast.LENGTH_SHORT).show();
            }
        });

        dialog.show();
    }

    private void cancelRequest(long id) {
        apiClient.getApi().cancelCooperationRequest(id).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (!isAdded()) return;
                if (response.isSuccessful()) {
                    Toast.makeText(requireContext(), "Заявка отозвана", Toast.LENGTH_SHORT).show();
                    loadItems();
                } else {
                    Toast.makeText(requireContext(), apiClient.extractError(response), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), apiClient.extractThrowable(t), Toast.LENGTH_SHORT).show();
            }
        });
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

    private interface OnItemClick {
        void onClick(CooperationRequestDto item);
    }

    private static class CooperationAdapter extends RecyclerView.Adapter<CooperationAdapter.VH> {
        private final List<CooperationRequestDto> data;
        private final OnItemClick listener;

        CooperationAdapter(List<CooperationRequestDto> data, OnItemClick listener) {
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
            CooperationRequestDto item = data.get(position);
            h.b.tvContractId.setText("#" + item.id());
            BadgeHelper.applyCooperationStatus(h.b.tvStatus, item.status());
            h.b.tvParties.setText(FormatUtils.nonBlankOrDash(item.vehicleInfo()));
            h.b.tvCol1Label.setText("Перевозчик: " + FormatUtils.nonBlankOrDash(item.carrierNickname()));
            h.b.tvPrice.setText(FormatUtils.nonBlankOrDash(item.description()));
            h.b.tvCol2Label.setText("Создана");
            h.b.tvDates.setText(FormatUtils.dateTime(item.createdAt()));
            h.b.getRoot().setOnClickListener(v -> listener.onClick(item));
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
