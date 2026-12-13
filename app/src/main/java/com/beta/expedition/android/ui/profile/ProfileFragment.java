package com.beta.expedition.android.ui.profile;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.beta.expedition.android.ExpeditionApp;
import com.beta.expedition.android.api.ApiClient;
import com.beta.expedition.android.data.SessionManager;
import com.beta.expedition.android.databinding.FragmentProfileBinding;
import com.beta.expedition.android.model.UserDto;
import com.beta.expedition.android.ui.main.MainActivity;
import com.beta.expedition.android.util.BadgeHelper;
import com.beta.expedition.android.util.FormatUtils;

import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;
    private SessionManager sessionManager;
    private ApiClient apiClient;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        sessionManager = ExpeditionApp.getInstance().getSessionManager();
        apiClient = ExpeditionApp.getInstance().getApiClient();

        renderUser(sessionManager.getUser());

        binding.swipeRefresh.setOnRefreshListener(this::loadProfile);
        binding.btnLogout.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity main) {
                main.logout();
            }
        });

        loadProfile();
    }

    private void loadProfile() {
        apiClient.getApi().me().enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<UserDto> call, Response<UserDto> response) {
                if (!isAdded() || binding == null) return;
                binding.swipeRefresh.setRefreshing(false);
                if (response.isSuccessful() && response.body() != null) {
                    sessionManager.updateUser(response.body());
                    renderUser(response.body());
                } else {
                    Toast.makeText(requireContext(), apiClient.extractError(response), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<UserDto> call, Throwable t) {
                if (!isAdded() || binding == null) return;
                binding.swipeRefresh.setRefreshing(false);
                Toast.makeText(requireContext(), apiClient.extractThrowable(t), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void renderUser(UserDto user) {
        if (user == null || binding == null) return;
        binding.tvNickname.setText(FormatUtils.nonBlankOrDash(user.nickname()));
        binding.tvRole.setText(user.role() != null ? user.role().getLabel() : "—");
        binding.tvUserId.setText("#" + user.id());
        binding.tvEmail.setText(FormatUtils.nonBlankOrDash(user.email()));
        binding.tvCreatedAt.setText(FormatUtils.dateTime(user.createdAt()));
        BadgeHelper.applyActive(binding.tvStatusBadge, user.active());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
