package com.beta.expedition.android.ui.forwarders;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.beta.expedition.android.ExpeditionApp;
import com.beta.expedition.android.api.ApiClient;
import com.beta.expedition.android.databinding.DialogForwarderFormBinding;
import com.beta.expedition.android.databinding.FragmentListWithFabBinding;
import com.beta.expedition.android.databinding.ItemContractBinding;
import com.beta.expedition.android.model.CreateForwarderRequest;
import com.beta.expedition.android.model.UserDto;
import com.beta.expedition.android.util.BadgeHelper;
import com.beta.expedition.android.util.FormatUtils;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ForwardersFragment extends Fragment {

    private FragmentListWithFabBinding binding;
    private ApiClient apiClient;
    private final List<UserDto> forwarders = new ArrayList<>();
    private ForwarderAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentListWithFabBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        apiClient = ExpeditionApp.getInstance().getApiClient();

        binding.tvEmpty.setText("Экспедиторов не найдено");
        binding.fabAdd.setVisibility(View.VISIBLE);
        binding.fabAdd.setOnClickListener(v -> showCreateDialog());

        adapter = new ForwarderAdapter(forwarders, this::confirmDelete);
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerView.setAdapter(adapter);
        binding.swipeRefresh.setOnRefreshListener(this::loadForwarders);

        loadForwarders();
    }

    private void loadForwarders() {
        binding.swipeRefresh.setRefreshing(true);
        apiClient.getApi().getForwarders().enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<UserDto>> call, Response<List<UserDto>> response) {
                if (!isAdded() || binding == null) return;
                binding.swipeRefresh.setRefreshing(false);
                if (response.isSuccessful() && response.body() != null) {
                    forwarders.clear();
                    forwarders.addAll(response.body());
                    adapter.notifyDataSetChanged();
                    binding.tvEmpty.setVisibility(forwarders.isEmpty() ? View.VISIBLE : View.GONE);
                } else {
                    Toast.makeText(requireContext(), apiClient.extractError(response), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<UserDto>> call, Throwable t) {
                if (!isAdded() || binding == null) return;
                binding.swipeRefresh.setRefreshing(false);
                Toast.makeText(requireContext(), apiClient.extractThrowable(t), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showCreateDialog() {
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        DialogForwarderFormBinding fb = DialogForwarderFormBinding.inflate(getLayoutInflater());
        dialog.setContentView(fb.getRoot());

        fb.btnCreate.setOnClickListener(v -> {
            String nick = textOf(fb.etNickname);
            String email = textOf(fb.etEmail);
            String pass = textOf(fb.etPassword);
            String confirm = textOf(fb.etConfirmPassword);

            if (nick.isEmpty() || email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(requireContext(), "Заполните все поля", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!pass.equals(confirm)) {
                Toast.makeText(requireContext(), "Пароли не совпадают", Toast.LENGTH_SHORT).show();
                return;
            }
            fb.btnCreate.setEnabled(false);
            apiClient.getApi().createForwarder(new CreateForwarderRequest(nick, email, pass))
                    .enqueue(new Callback<>() {
                        @Override
                        public void onResponse(Call<UserDto> call, Response<UserDto> response) {
                            fb.btnCreate.setEnabled(true);
                            if (response.isSuccessful()) {
                                dialog.dismiss();
                                Toast.makeText(requireContext(), "Экспедитор назначен", Toast.LENGTH_SHORT).show();
                                loadForwarders();
                            } else {
                                Toast.makeText(requireContext(), apiClient.extractError(response), Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<UserDto> call, Throwable t) {
                            fb.btnCreate.setEnabled(true);
                            Toast.makeText(requireContext(), apiClient.extractThrowable(t), Toast.LENGTH_SHORT).show();
                        }
                    });
        });

        dialog.show();
    }

    private void confirmDelete(UserDto user) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Удалить экспедитора?")
                .setMessage("Экспедитор " + user.nickname() + " (" + user.email() + ") будет деактивирован.")
                .setPositiveButton("Удалить", (d, w) -> apiClient.getApi().deleteForwarder(user.id())
                        .enqueue(new Callback<>() {
                            @Override
                            public void onResponse(Call<Void> call, Response<Void> response) {
                                if (!isAdded()) return;
                                if (response.isSuccessful()) {
                                    Toast.makeText(requireContext(), "Экспедитор удалён", Toast.LENGTH_SHORT).show();
                                    loadForwarders();
                                } else {
                                    Toast.makeText(requireContext(), apiClient.extractError(response), Toast.LENGTH_SHORT).show();
                                }
                            }

                            @Override
                            public void onFailure(Call<Void> call, Throwable t) {
                                if (!isAdded()) return;
                                Toast.makeText(requireContext(), apiClient.extractThrowable(t), Toast.LENGTH_SHORT).show();
                            }
                        }))
                .setNegativeButton("Отмена", null)
                .show();
    }

    private static String textOf(android.widget.EditText et) {
        return et.getText() == null ? "" : et.getText().toString().trim();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private interface OnUserClick {
        void onClick(UserDto user);
    }

    private static class ForwarderAdapter extends RecyclerView.Adapter<ForwarderAdapter.VH> {
        private final List<UserDto> data;
        private final OnUserClick listener;

        ForwarderAdapter(List<UserDto> data, OnUserClick listener) {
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
            UserDto u = data.get(position);
            h.b.tvContractId.setText("#" + u.id());
            BadgeHelper.applyActive(h.b.tvStatus, u.active());
            h.b.tvParties.setText(u.nickname());
            h.b.tvCol1Label.setText("Email");
            h.b.tvPrice.setText(FormatUtils.nonBlankOrDash(u.email()));
            h.b.tvCol2Label.setText("Создан");
            h.b.tvDates.setText(FormatUtils.dateTime(u.createdAt()));
            h.b.getRoot().setOnClickListener(v -> listener.onClick(u));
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
