package com.beta.expedition.android.ui.notifications;

import android.graphics.Typeface;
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
import com.beta.expedition.android.databinding.FragmentNotificationsBinding;
import com.beta.expedition.android.databinding.ItemNotificationBinding;
import com.beta.expedition.android.model.NotificationDto;
import com.beta.expedition.android.model.UpdatedCountResponse;
import com.beta.expedition.android.ui.main.MainActivity;
import com.beta.expedition.android.util.BadgeHelper;
import com.beta.expedition.android.util.FormatUtils;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NotificationsFragment extends Fragment {

    private FragmentNotificationsBinding binding;
    private ApiClient apiClient;
    private NotificationAdapter adapter;
    private final List<NotificationDto> items = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentNotificationsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        apiClient = ExpeditionApp.getInstance().getApiClient();

        adapter = new NotificationAdapter(items, this::onNotificationClick);
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerView.setAdapter(adapter);

        binding.swipeRefresh.setOnRefreshListener(this::loadNotifications);
        binding.btnMarkAllRead.setOnClickListener(v -> markAllRead());

        loadNotifications();
    }

    private void loadNotifications() {
        binding.swipeRefresh.setRefreshing(true);
        apiClient.getApi().getNotifications().enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<NotificationDto>> call, Response<List<NotificationDto>> response) {
                if (!isAdded() || binding == null) return;
                binding.swipeRefresh.setRefreshing(false);
                if (response.isSuccessful() && response.body() != null) {
                    items.clear();
                    items.addAll(response.body());
                    adapter.notifyDataSetChanged();
                    updateSummary();
                } else {
                    Toast.makeText(requireContext(), apiClient.extractError(response), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<NotificationDto>> call, Throwable t) {
                if (!isAdded() || binding == null) return;
                binding.swipeRefresh.setRefreshing(false);
                Toast.makeText(requireContext(), apiClient.extractThrowable(t), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateSummary() {
        long unread = items.stream().filter(n -> !n.read()).count();
        binding.tvUnreadSummary.setText("Непрочитанных: " + unread);
        binding.btnMarkAllRead.setEnabled(unread > 0);
        binding.tvEmpty.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void onNotificationClick(NotificationDto item) {
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Уведомление #" + item.id())
                .setMessage(item.message() + "\n\nДата: " + FormatUtils.dateTime(item.createdAt()))
                .setNegativeButton("Закрыть", null);
        if (!item.read()) {
            builder.setPositiveButton("Прочитано", (d, w) -> markRead(item.id()));
        }
        builder.show();
    }

    private void markRead(long id) {
        apiClient.getApi().markNotificationRead(id).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (!isAdded()) return;
                if (response.isSuccessful()) {
                    loadNotifications();
                    if (getActivity() instanceof MainActivity main) {
                        main.refreshUnreadCount();
                    }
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

    private void markAllRead() {
        binding.btnMarkAllRead.setEnabled(false);
        apiClient.getApi().markAllNotificationsRead().enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<UpdatedCountResponse> call, Response<UpdatedCountResponse> response) {
                if (!isAdded()) return;
                if (response.isSuccessful()) {
                    loadNotifications();
                    if (getActivity() instanceof MainActivity main) {
                        main.refreshUnreadCount();
                    }
                } else {
                    binding.btnMarkAllRead.setEnabled(true);
                    Toast.makeText(requireContext(), apiClient.extractError(response), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<UpdatedCountResponse> call, Throwable t) {
                if (!isAdded()) return;
                binding.btnMarkAllRead.setEnabled(true);
                Toast.makeText(requireContext(), apiClient.extractThrowable(t), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private interface OnItemClick {
        void onClick(NotificationDto item);
    }

    private static class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.VH> {
        private final List<NotificationDto> data;
        private final OnItemClick listener;

        NotificationAdapter(List<NotificationDto> data, OnItemClick listener) {
            this.data = data;
            this.listener = listener;
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            ItemNotificationBinding b = ItemNotificationBinding.inflate(
                    LayoutInflater.from(parent.getContext()), parent, false);
            return new VH(b);
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            NotificationDto item = data.get(position);
            holder.b.tvDate.setText(FormatUtils.dateTime(item.createdAt()));
            holder.b.tvMessage.setText(item.message());
            holder.b.tvMessage.setTypeface(null, item.read() ? Typeface.NORMAL : Typeface.BOLD);
            BadgeHelper.applyNotificationRead(holder.b.tvBadge, item.read());
            holder.b.getRoot().setOnClickListener(v -> listener.onClick(item));
        }

        @Override
        public int getItemCount() {
            return data.size();
        }

        static class VH extends RecyclerView.ViewHolder {
            final ItemNotificationBinding b;

            VH(ItemNotificationBinding b) {
                super(b.getRoot());
                this.b = b;
            }
        }
    }
}
