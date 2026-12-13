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
import com.beta.expedition.android.databinding.FragmentMyRatingBinding;
import com.beta.expedition.android.databinding.ItemContractBinding;
import com.beta.expedition.android.model.RatingDto;
import com.beta.expedition.android.model.RatingSummaryDto;
import com.beta.expedition.android.model.RatingsOverview;
import com.beta.expedition.android.util.FormatUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MyRatingFragment extends Fragment {

    private FragmentMyRatingBinding binding;
    private ApiClient apiClient;
    private final List<RatingDto> ratings = new ArrayList<>();
    private RatingAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentMyRatingBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        apiClient = ExpeditionApp.getInstance().getApiClient();

        adapter = new RatingAdapter(ratings);
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerView.setAdapter(adapter);
        binding.swipeRefresh.setOnRefreshListener(this::loadRatings);

        loadRatings();
    }

    private void loadRatings() {
        binding.swipeRefresh.setRefreshing(true);
        apiClient.getApi().getMyRatings().enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<RatingsOverview> call, Response<RatingsOverview> response) {
                if (!isAdded() || binding == null) return;
                binding.swipeRefresh.setRefreshing(false);
                if (response.isSuccessful() && response.body() != null) {
                    RatingsOverview data = response.body();
                    RatingSummaryDto summary = data.summary();
                    if (summary != null) {
                        binding.tvAverage.setText(String.format(Locale.US, "%.1f", summary.average()));
                        binding.tvStars.setText(FormatUtils.stars((int) Math.round(summary.average())));
                        binding.tvCount.setText("Оценок: " + summary.count());
                    }
                    ratings.clear();
                    if (data.ratings() != null) {
                        ratings.addAll(data.ratings());
                    }
                    adapter.notifyDataSetChanged();
                    binding.tvEmpty.setVisibility(ratings.isEmpty() ? View.VISIBLE : View.GONE);
                } else {
                    Toast.makeText(requireContext(), apiClient.extractError(response), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<RatingsOverview> call, Throwable t) {
                if (!isAdded() || binding == null) return;
                binding.swipeRefresh.setRefreshing(false);
                Toast.makeText(requireContext(), apiClient.extractThrowable(t), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private static class RatingAdapter extends RecyclerView.Adapter<RatingAdapter.VH> {
        private final List<RatingDto> data;

        RatingAdapter(List<RatingDto> data) {
            this.data = data;
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new VH(ItemContractBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int position) {
            RatingDto r = data.get(position);
            h.b.tvContractId.setText("Заявка #" + r.orderId());
            h.b.tvStatus.setVisibility(View.GONE);
            h.b.tvParties.setText(FormatUtils.stars(r.score()) + " (" + r.score() + "/5)");
            h.b.tvCol1Label.setText("От " + FormatUtils.nonBlankOrDash(r.fromNickname()));
            h.b.tvPrice.setText(FormatUtils.nonBlankOrDash(r.comment()));
            h.b.tvCol2Label.setText("Дата");
            h.b.tvDates.setText(FormatUtils.dateTime(r.createdAt()));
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
