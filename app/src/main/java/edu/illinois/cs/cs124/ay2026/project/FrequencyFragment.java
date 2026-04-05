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

/** Onboarding step 5 — daily or weekly check-in frequency. */
public class FrequencyFragment extends Fragment {

    private RadioButton radioDaily;
    private RadioButton radioWeekly;
    private MaterialCardView cardDaily;
    private MaterialCardView cardWeekly;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_onboarding_frequency, container, false);

        radioDaily = view.findViewById(R.id.radio_daily);
        radioWeekly = view.findViewById(R.id.radio_weekly);
        cardDaily = view.findViewById(R.id.card_daily);
        cardWeekly = view.findViewById(R.id.card_weekly);

        cardDaily.setOnClickListener(v -> selectFrequency(true));
        cardWeekly.setOnClickListener(v -> selectFrequency(false));

        // Start with Daily selected.
        selectFrequency(true);

        return view;
    }

    private void selectFrequency(boolean daily) {
        radioDaily.setChecked(daily);
        radioWeekly.setChecked(!daily);
        cardDaily.setCardElevation(daily ? 4f : 0f);
        cardWeekly.setCardElevation(daily ? 0f : 4f);
    }

    /** Frequency always has a default — always valid. Saves the selection. */
    public boolean isValid() {
        String frequency = radioDaily.isChecked() ? "daily" : "weekly";
        SharedPreferences prefs = requireContext().getSharedPreferences("circle_prefs", Context.MODE_PRIVATE);
        prefs.edit().putString("check_in_frequency", frequency).apply();
        return true;
    }
}
