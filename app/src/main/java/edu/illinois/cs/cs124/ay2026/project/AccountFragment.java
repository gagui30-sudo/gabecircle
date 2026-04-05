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
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/** Onboarding step 2 — collects name, email, and password. */
public class AccountFragment extends Fragment {

    private TextInputLayout layoutName;
    private TextInputLayout layoutEmail;
    private TextInputLayout layoutPassword;
    private TextInputEditText editName;
    private TextInputEditText editEmail;
    private TextInputEditText editPassword;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_onboarding_account, container, false);

        layoutName = view.findViewById(R.id.layout_name);
        layoutEmail = view.findViewById(R.id.layout_email);
        layoutPassword = view.findViewById(R.id.layout_password);
        editName = view.findViewById(R.id.edit_name);
        editEmail = view.findViewById(R.id.edit_email);
        editPassword = view.findViewById(R.id.edit_password);

        return view;
    }

    /**
     * Validates all fields and shows inline errors. Returns true only if all fields pass.
     * Saves valid data to SharedPreferences.
     */
    public boolean isValid() {
        boolean valid = true;

        String name = editName.getText() != null ? editName.getText().toString().trim() : "";
        String email = editEmail.getText() != null ? editEmail.getText().toString().trim() : "";
        String password = editPassword.getText() != null ? editPassword.getText().toString() : "";

        if (TextUtils.isEmpty(name)) {
            layoutName.setError(getString(R.string.onboarding_name_required));
            valid = false;
        } else {
            layoutName.setError(null);
        }

        if (TextUtils.isEmpty(email) || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            layoutEmail.setError(getString(R.string.onboarding_email_required));
            valid = false;
        } else {
            layoutEmail.setError(null);
        }

        if (password.length() < 8) {
            layoutPassword.setError(getString(R.string.onboarding_password_required));
            valid = false;
        } else {
            layoutPassword.setError(null);
        }

        if (valid) {
            SharedPreferences prefs = requireContext().getSharedPreferences("circle_prefs", Context.MODE_PRIVATE);
            prefs.edit()
                .putString("user_name", name)
                .putString("user_email", email)
                .apply();
        }

        return valid;
    }
}
