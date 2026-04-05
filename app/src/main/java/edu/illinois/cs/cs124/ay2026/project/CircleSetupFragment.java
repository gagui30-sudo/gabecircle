package edu.illinois.cs.cs124.ay2026.project;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.content.Context;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/** Onboarding step 4 — create or join a Circle. */
public class CircleSetupFragment extends Fragment {

    private MaterialButtonToggleGroup toggleAction;
    private TextInputLayout layoutCircleName;
    private TextInputLayout layoutCircleCode;
    private TextInputEditText editCircleName;
    private TextInputEditText editCircleCode;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_onboarding_circle, container, false);

        toggleAction = view.findViewById(R.id.toggle_circle_action);
        layoutCircleName = view.findViewById(R.id.layout_circle_name);
        layoutCircleCode = view.findViewById(R.id.layout_circle_code);
        editCircleName = view.findViewById(R.id.edit_circle_name);
        editCircleCode = view.findViewById(R.id.edit_circle_code);

        // Switch visible field when the toggle changes.
        toggleAction.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) return;
            if (checkedId == R.id.btn_create) {
                layoutCircleName.setVisibility(View.VISIBLE);
                layoutCircleCode.setVisibility(View.GONE);
            } else {
                layoutCircleName.setVisibility(View.GONE);
                layoutCircleCode.setVisibility(View.VISIBLE);
            }
        });

        return view;
    }

    /** Validates the active field and saves the selection. */
    public boolean isValid() {
        boolean isCreating = toggleAction.getCheckedButtonId() == R.id.btn_create;

        if (isCreating) {
            String name = editCircleName.getText() != null
                    ? editCircleName.getText().toString().trim() : "";
            if (TextUtils.isEmpty(name)) {
                layoutCircleName.setError(getString(R.string.onboarding_circle_name_required));
                return false;
            }
            layoutCircleName.setError(null);
            SharedPreferences prefs = requireContext().getSharedPreferences("circle_prefs", Context.MODE_PRIVATE);
            prefs.edit()
                .putString("circle_action", "create")
                .putString("circle_name", name)
                .apply();
        } else {
            String code = editCircleCode.getText() != null
                    ? editCircleCode.getText().toString().trim() : "";
            if (TextUtils.isEmpty(code)) {
                layoutCircleCode.setError(getString(R.string.onboarding_circle_code_required));
                return false;
            }
            layoutCircleCode.setError(null);
            SharedPreferences prefs = requireContext().getSharedPreferences("circle_prefs", Context.MODE_PRIVATE);
            prefs.edit()
                .putString("circle_action", "join")
                .putString("circle_code", code)
                .apply();
        }

        return true;
    }
}
