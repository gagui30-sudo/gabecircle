package edu.illinois.cs.cs124.ay2026.project;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/** Onboarding step 2 — collects name, email, and password, then creates a Firebase account. */
public class AccountFragment extends Fragment {

    /** Callback for async account creation. */
    public interface OnAccountCreated {
        void onSuccess();
        void onError(String message);
    }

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

        TextView signInLink = view.findViewById(R.id.text_sign_in_link);
        signInLink.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), LoginActivity.class)));

        return view;
    }

    /**
     * Validates fields locally. Returns true if all inputs look good.
     * Shows inline errors on failure.
     */
    private boolean validateFields() {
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

        return valid;
    }

    /**
     * Validates fields and, if valid, creates a Firebase Auth account.
     * The callback is always invoked on the main thread.
     */
    public void createAccount(OnAccountCreated callback) {
        if (!validateFields()) {
            callback.onError(null); // inline errors already shown
            return;
        }

        String name = editName.getText().toString().trim();
        String email = editEmail.getText().toString().trim();
        String password = editPassword.getText().toString();

        FirebaseAuth.getInstance()
                .createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    // Store the display name on the Firebase user profile.
                    UserProfileChangeRequest profileUpdate = new UserProfileChangeRequest.Builder()
                            .setDisplayName(name)
                            .build();
                    result.getUser().updateProfile(profileUpdate)
                            .addOnCompleteListener(task -> callback.onSuccess());
                })
                .addOnFailureListener(e -> {
                    String code = e.getClass().getSimpleName();
                    String message = code.contains("EmailAlreadyInUse")
                            ? getString(R.string.onboarding_account_exists)
                            : getString(R.string.onboarding_account_error);
                    callback.onError(message);
                });
    }
}
