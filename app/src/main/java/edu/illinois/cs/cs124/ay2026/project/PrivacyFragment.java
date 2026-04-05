package edu.illinois.cs.cs124.ay2026.project;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.content.Context;
import com.google.android.material.card.MaterialCardView;

/** Onboarding step 6 — default privacy setting for check-ins. */
public class PrivacyFragment extends Fragment {

    private RadioButton radioShareAll;
    private RadioButton radioShareMood;
    private RadioButton radioShareNone;
    private MaterialCardView cardShareAll;
    private MaterialCardView cardShareMood;
    private MaterialCardView cardShareNone;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_onboarding_privacy, container, false);

        radioShareAll = view.findViewById(R.id.radio_share_all);
        radioShareMood = view.findViewById(R.id.radio_share_mood);
        radioShareNone = view.findViewById(R.id.radio_share_none);
        cardShareAll = view.findViewById(R.id.card_share_all);
        cardShareMood = view.findViewById(R.id.card_share_mood);
        cardShareNone = view.findViewById(R.id.card_share_none);

        cardShareAll.setOnClickListener(v -> selectPrivacy("all"));
        cardShareMood.setOnClickListener(v -> selectPrivacy("mood_only"));
        cardShareNone.setOnClickListener(v -> selectPrivacy("private"));

        // Start with "Share all" selected.
        selectPrivacy("all");

        return view;
    }

    private void selectPrivacy(String choice) {
        radioShareAll.setChecked("all".equals(choice));
        radioShareMood.setChecked("mood_only".equals(choice));
        radioShareNone.setChecked("private".equals(choice));
        cardShareAll.setCardElevation("all".equals(choice) ? 4f : 0f);
        cardShareMood.setCardElevation("mood_only".equals(choice) ? 4f : 0f);
        cardShareNone.setCardElevation("private".equals(choice) ? 4f : 0f);
    }

    private String getSelectedPrivacy() {
        if (radioShareMood.isChecked()) return "mood_only";
        if (radioShareNone.isChecked()) return "private";
        return "all";
    }

    /** Privacy always has a default — always valid. Saves the selection. */
    public boolean isValid() {
        SharedPreferences prefs = requireContext().getSharedPreferences("circle_prefs", Context.MODE_PRIVATE);
        prefs.edit().putString("privacy_default", getSelectedPrivacy()).apply();
        return true;
    }
}
