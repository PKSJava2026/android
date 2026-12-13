package com.beta.expedition.android.ui.ratings;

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
import com.beta.expedition.android.databinding.DialogRatingBinding;
import com.beta.expedition.android.databinding.FragmentListWithFabBinding;
import com.beta.expedition.android.databinding.ItemOrderBinding;
import com.beta.expedition.android.model.OrderDto;
import com.beta.expedition.android.model.RatingDto;
import com.beta.expedition.android.model.RatingRequest;
import com.beta.expedition.android.util.BadgeHelper;
import com.beta.expedition.android.util.FormatUtils;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RateOrdersFragment extends Fragment {

    private FragmentListWithFabBinding binding;
    private ApiClient apiClient;
    private final List<OrderDto> orders = new ArrayList<>();
    private UnratedAdapter adapter;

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
        binding.tvEmpty.setText("Нет доставленных заявок для оценки");

        adapter = new UnratedAdapter(orders, this::showRateDialog);
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerView.setAdapter(adapter);
        binding.swipeRefresh.setOnRefreshListener(this::loadOrders);

        loadOrders();
    }

    private void loadOrders() {
        binding.swipeRefresh.setRefreshing(true);
        apiClient.getApi().getUnratedOrders().enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<OrderDto>> call, Response<List<OrderDto>> response) {
                if (!isAdded() || binding == null) return;
                binding.swipeRefresh.setRefreshing(false);
                if (response.isSuccessful() && response.body() != null) {
                    orders.clear();
                    orders.addAll(response.body());
                    adapter.notifyDataSetChanged();
                    binding.tvEmpty.setVisibility(orders.isEmpty() ? View.VISIBLE : View.GONE);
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

    private void showRateDialog(OrderDto order) {
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        DialogRatingBinding rb = DialogRatingBinding.inflate(getLayoutInflater());
        dialog.setContentView(rb.getRoot());
        rb.tvTitle.setText("Оценить заявку #" + order.id());

        rb.btnSubmit.setOnClickListener(v -> {
            int score = Math.max(1, Math.min(5, Math.round(rb.ratingBar.getRating())));
            String comment = rb.etComment.getText() == null ? "" : rb.etComment.getText().toString().trim();
            rb.btnSubmit.setEnabled(false);
            apiClient.getApi().rateOrder(order.id(), new RatingRequest(score, comment)).enqueue(new Callback<>() {
                @Override
                public void onResponse(Call<RatingDto> call, Response<RatingDto> response) {
                    rb.btnSubmit.setEnabled(true);
                    if (response.isSuccessful()) {
                        dialog.dismiss();
                        Toast.makeText(requireContext(), "Спасибо за оценку!", Toast.LENGTH_SHORT).show();
                        loadOrders();
                    } else {
                        Toast.makeText(requireContext(), apiClient.extractError(response), Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<RatingDto> call, Throwable t) {
                    rb.btnSubmit.setEnabled(true);
                    Toast.makeText(requireContext(), apiClient.extractThrowable(t), Toast.LENGTH_SHORT).show();
                }
            });
        });

        dialog.show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private interface OnItemClick {
        void onClick(OrderDto order);
    }

    private static class UnratedAdapter extends RecyclerView.Adapter<UnratedAdapter.VH> {
        private final List<OrderDto> data;
        private final OnItemClick listener;

        UnratedAdapter(List<OrderDto> data, OnItemClick listener) {
            this.data = data;
            this.listener = listener;
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new VH(ItemOrderBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int position) {
            OrderDto o = data.get(position);
            h.b.tvOrderId.setText("#" + o.id());
            BadgeHelper.applyOrderStatus(h.b.tvStatus, o.status());
            h.b.tvCargo.setText(o.cargoDescription());
            h.b.tvRoute.setText(o.origin() + " — " + o.destination());
            h.b.colCustomer.setVisibility(View.GONE);
            h.b.tvDimensions.setText(FormatUtils.decimal(o.weightKg()) + " кг / "
                    + FormatUtils.decimal(o.volumeM3()) + " м³");
            h.b.tvDate.setText(FormatUtils.date(o.desiredDate()));
            h.b.getRoot().setOnClickListener(v -> listener.onClick(o));
        }

        @Override
        public int getItemCount() {
            return data.size();
        }

        static class VH extends RecyclerView.ViewHolder {
            final ItemOrderBinding b;
            VH(ItemOrderBinding b) { super(b.getRoot()); this.b = b; }
        }
    }
}
