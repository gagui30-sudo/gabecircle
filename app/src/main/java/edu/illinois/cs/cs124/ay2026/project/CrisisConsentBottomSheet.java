package edu.illinois.cs.cs124.ay2026.project;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;
import java.io.IOException;
import java.util.concurrent.Executors;

/**
 * A bubbly bottom sheet shown when a concerning check-in is detected.
 *
 * <p>Displays a personalized AI acknowledgment of what the user wrote,
 * asks whether to notify their Circle, and always shows crisis resources.
 * The sheet expands fully so all content is visible without scrolling.
 */
public class CrisisConsentBottomSheet extends BottomSheetDialogFragment {

    private static final String ARG_CONTENT = "content";
    private static final String ARG_API_KEY  = "api_key";

    /** Creates a new instance with the check-in content and API key bundled as arguments. */
    public static CrisisConsentBottomSheet newInstance(String content, String apiKey) {
        Bundle args = new Bundle();
        args.putString(ARG_CONTENT, content);
        args.putString(ARG_API_KEY,  apiKey);
        CrisisConsentBottomSheet sheet = new CrisisConsentBottomSheet();
        sheet.setArguments(args);
        return sheet;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.bottom_sheet_crisis_consent, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        String content = requireArguments().getString(ARG_CONTENT, "");
        String apiKey  = requireArguments().getString(ARG_API_KEY,  "");

        TextView messageView = view.findViewById(R.id.text_ai_acknowledgment);
        MaterialButton btnNotify  = view.findViewById(R.id.btn_notify_circle);
        MaterialButton btnPrivate = view.findViewById(R.id.btn_keep_private);

        btnNotify.setOnClickListener(v -> {
            NotificationHelper.showCircleSupportSent(requireContext());
            dismiss();
        });

        btnPrivate.setOnClickListener(v -> dismiss());

        // Load personalized AI message in the background.
        if (apiKey.isEmpty()) {
            messageView.setText(getString(R.string.crisis_consent_message));
            return;
        }

        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                String personalized = new ClaudeApiClient(apiKey).generateCrisisAcknowledgment(content);
                if (isAdded()) {
                    requireActivity().runOnUiThread(() -> messageView.setText(personalized));
                }
            } catch (IOException e) {
                if (isAdded()) {
                    requireActivity().runOnUiThread(() ->
                            messageView.setText(getString(R.string.crisis_consent_message)));
                }
            }
        });
    }

    @Override
    public void onStart() {
        super.onStart();
        // Make the container behind the rounded card transparent so the shape is visible.
        BottomSheetDialog dialog = (BottomSheetDialog) requireDialog();
        View bottomSheet = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
        if (bottomSheet != null) {
            bottomSheet.setBackgroundResource(android.R.color.transparent);
            BottomSheetBehavior<View> behavior = BottomSheetBehavior.from(bottomSheet);
            behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
            behavior.setSkipCollapsed(true);
        }
    }
}
