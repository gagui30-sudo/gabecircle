package edu.illinois.cs.cs124.ay2026.project;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import edu.illinois.cs.cs124.ay2026.project.data.AppDatabase;
import edu.illinois.cs.cs124.ay2026.project.data.CheckIn;
import java.util.List;

/**
 * Dashboard / home screen.
 *
 * <p>Shows a welcome message, a summary of today's check-in status, and shortcuts to the other
 * sections of the app.
 */
public class HomeFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextView checkInStatusText = view.findViewById(R.id.text_checkin_status);

        // Observe check-ins so the dashboard reflects the latest data.
        AppDatabase db = AppDatabase.getInstance(requireContext());
        db.checkInDao().getAll().observe(getViewLifecycleOwner(), (List<CheckIn> checkIns) -> {
            if (checkIns == null || checkIns.isEmpty()) {
                checkInStatusText.setText(R.string.home_no_checkin_yet);
            } else {
                CheckIn latest = checkIns.get(checkIns.size() - 1);
                String status = getString(R.string.home_last_mood_score, latest.getMoodScore());
                checkInStatusText.setText(status);
            }
        });
    }
}
