package edu.illinois.cs.cs124.ay2026.project;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.content.Context;

/** Onboarding step 3 — asks the user why they are joining. */
public class GoalFragment extends Fragment {

    private RadioGroup radioGoal;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_onboarding_goal, container, false);
        radioGoal = view.findViewById(R.id.radio_goal);
        // Default: first option selected.
        radioGoal.check(R.id.radio_support);
        return view;
    }

    /** Goal always has a default selection, so this is always valid. Saves the selection. */
    public boolean isValid() {
        int checkedId = radioGoal.getCheckedRadioButtonId();
        String goal;
        if (checkedId == R.id.radio_connect) {
            goal = "connect";
        } else if (checkedId == R.id.radio_accountability) {
            goal = "accountability";
        } else {
            goal = "support";
        }

        SharedPreferences prefs = requireContext().getSharedPreferences("circle_prefs", Context.MODE_PRIVATE);
        prefs.edit().putString("user_goal", goal).apply();
        return true;
    }
}
