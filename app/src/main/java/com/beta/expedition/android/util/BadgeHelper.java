package com.beta.expedition.android.util;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.widget.TextView;

import androidx.annotation.ColorRes;
import androidx.core.content.ContextCompat;

import com.beta.expedition.android.R;
import com.beta.expedition.android.model.ChangeRequestStatus;
import com.beta.expedition.android.model.ContractStatus;
import com.beta.expedition.android.model.CooperationStatus;
import com.beta.expedition.android.model.OrderStatus;

public final class BadgeHelper {

    private BadgeHelper() {
    }

    public static void applyOrderStatus(TextView view, OrderStatus status) {
        if (status == null) {
            apply(view, "—", R.color.badge_terminated_bg, R.color.badge_terminated_text);
            return;
        }
        switch (status) {
            case NEW -> apply(view, status.getLabel(), R.color.badge_new_bg, R.color.badge_new_text);
            case CONTRACTED -> apply(view, status.getLabel(), R.color.badge_contracted_bg, R.color.badge_contracted_text);
            case IN_TRANSIT -> apply(view, status.getLabel(), R.color.badge_in_transit_bg, R.color.badge_in_transit_text);
            case DELIVERED -> apply(view, status.getLabel(), R.color.badge_delivered_bg, R.color.badge_delivered_text);
            case CANCELLED -> apply(view, status.getLabel(), R.color.badge_cancelled_bg, R.color.badge_cancelled_text);
        }
    }

    public static void applyContractStatus(TextView view, ContractStatus status) {
        if (status == null) {
            apply(view, "—", R.color.badge_terminated_bg, R.color.badge_terminated_text);
            return;
        }
        switch (status) {
            case PENDING -> apply(view, status.getLabel(), R.color.badge_in_transit_bg, R.color.badge_in_transit_text);
            case ACTIVE -> apply(view, status.getLabel(), R.color.badge_delivered_bg, R.color.badge_delivered_text);
            case COMPLETED -> apply(view, status.getLabel(), R.color.badge_completed_bg, R.color.badge_completed_text);
            case REJECTED -> apply(view, status.getLabel(), R.color.badge_cancelled_bg, R.color.badge_cancelled_text);
            case TERMINATED -> apply(view, status.getLabel(), R.color.badge_terminated_bg, R.color.badge_terminated_text);
        }
    }

    public static void applyChangeRequestStatus(TextView view, ChangeRequestStatus status) {
        if (status == null) {
            apply(view, "—", R.color.badge_terminated_bg, R.color.badge_terminated_text);
            return;
        }
        switch (status) {
            case PENDING -> apply(view, status.getLabel(), R.color.badge_in_transit_bg, R.color.badge_in_transit_text);
            case ACCEPTED -> apply(view, status.getLabel(), R.color.badge_delivered_bg, R.color.badge_delivered_text);
            case REJECTED -> apply(view, status.getLabel(), R.color.badge_cancelled_bg, R.color.badge_cancelled_text);
            case CANCELLED -> apply(view, status.getLabel(), R.color.badge_terminated_bg, R.color.badge_terminated_text);
        }
    }

    public static void applyCooperationStatus(TextView view, CooperationStatus status) {
        if (status == null) {
            apply(view, "—", R.color.badge_terminated_bg, R.color.badge_terminated_text);
            return;
        }
        switch (status) {
            case NEW -> apply(view, status.getLabel(), R.color.badge_new_bg, R.color.badge_new_text);
            case PROCESSED -> apply(view, status.getLabel(), R.color.badge_delivered_bg, R.color.badge_delivered_text);
            case CANCELLED -> apply(view, status.getLabel(), R.color.badge_cancelled_bg, R.color.badge_cancelled_text);
        }
    }

    public static void applyNotificationRead(TextView view, boolean read) {
        if (read) {
            apply(view, "Прочитано", R.color.badge_terminated_bg, R.color.badge_terminated_text);
        } else {
            apply(view, "Новое", R.color.badge_new_bg, R.color.badge_new_text);
        }
    }

    public static void applyActive(TextView view, boolean active) {
        if (active) {
            apply(view, "Активен", R.color.badge_delivered_bg, R.color.badge_delivered_text);
        } else {
            apply(view, "Отключён", R.color.badge_cancelled_bg, R.color.badge_cancelled_text);
        }
    }

    public static void apply(TextView view, String label, @ColorRes int bgRes, @ColorRes int textRes) {
        Context ctx = view.getContext();
        view.setText(label);
        view.setTextColor(ContextCompat.getColor(ctx, textRes));
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(12 * ctx.getResources().getDisplayMetrics().density);
        bg.setColor(ContextCompat.getColor(ctx, bgRes));
        view.setBackground(bg);
    }
}
