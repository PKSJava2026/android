package com.beta.expedition.android.util;

import android.content.Context;
import android.graphics.Typeface;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.beta.expedition.android.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

public final class DetailSheetHelper {

    private DetailSheetHelper() {
    }

    public static LinearLayout createContainer(Context ctx) {
        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(ctx.getColor(R.color.bg_white));
        int pad = dp(ctx, 20);
        root.setPadding(pad, pad, pad, pad);
        return root;
    }

    public static void addTitle(LinearLayout root, String titleText) {
        Context ctx = root.getContext();
        TextView title = new TextView(ctx);
        title.setText(titleText);
        title.setTextSize(17f);
        title.setTextColor(ctx.getColor(R.color.accent_text));
        title.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(ctx, 12);
        title.setLayoutParams(lp);
        root.addView(title);
    }

    public static LinearLayout createDetailsCard(LinearLayout root) {
        Context ctx = root.getContext();
        MaterialCardView card = new MaterialCardView(ctx);
        card.setCardBackgroundColor(ctx.getColor(R.color.surface));
        card.setRadius(dp(ctx, 8));
        card.setCardElevation(0f);
        card.setStrokeWidth(0);

        LinearLayout grid = new LinearLayout(ctx);
        grid.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(ctx, 14);
        grid.setPadding(pad, pad, pad, pad);
        card.addView(grid);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(ctx, 14);
        card.setLayoutParams(lp);
        root.addView(card);
        return grid;
    }

    public static void addRow(LinearLayout grid, String label, String value) {
        Context ctx = grid.getContext();
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rowLp.bottomMargin = dp(ctx, 8);
        row.setLayoutParams(rowLp);

        TextView tvLabel = new TextView(ctx);
        tvLabel.setLayoutParams(new LinearLayout.LayoutParams(dp(ctx, 108), ViewGroup.LayoutParams.WRAP_CONTENT));
        tvLabel.setText(label);
        tvLabel.setTextSize(13f);
        tvLabel.setTextColor(ctx.getColor(R.color.text_muted));
        tvLabel.setTypeface(null, Typeface.BOLD);

        TextView tvVal = new TextView(ctx);
        LinearLayout.LayoutParams valLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        valLp.setMarginStart(dp(ctx, 8));
        tvVal.setLayoutParams(valLp);
        tvVal.setText(FormatUtils.nonBlankOrDash(value));
        tvVal.setTextSize(13f);
        tvVal.setTextColor(ctx.getColor(R.color.text_primary));

        row.addView(tvLabel);
        row.addView(tvVal);
        grid.addView(row);
    }

    public static MaterialButton addButton(LinearLayout root, String text, int styleType, Runnable onClick) {
        Context ctx = root.getContext();
        MaterialButton btn = new MaterialButton(ctx);
        btn.setText(text);
        btn.setAllCaps(false);
        btn.setCornerRadius(dp(ctx, 6));
        if (styleType == 0) {
            btn.setBackgroundTintList(ctx.getColorStateList(R.color.accent));
            btn.setTextColor(ctx.getColor(R.color.accent_text));
            btn.setTypeface(null, Typeface.BOLD);
        } else if (styleType == 1) {
            btn.setBackgroundTintList(ctx.getColorStateList(R.color.field_bg));
            btn.setTextColor(ctx.getColor(R.color.text_primary));
        } else {
            btn.setBackgroundTintList(ctx.getColorStateList(R.color.danger_tint));
            btn.setTextColor(ctx.getColor(R.color.danger));
            btn.setTypeface(null, Typeface.BOLD);
        }
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(ctx, 8);
        btn.setLayoutParams(lp);
        btn.setOnClickListener(v -> onClick.run());
        root.addView(btn);
        return btn;
    }

    private static int dp(Context ctx, int value) {
        return (int) (value * ctx.getResources().getDisplayMetrics().density);
    }
}
