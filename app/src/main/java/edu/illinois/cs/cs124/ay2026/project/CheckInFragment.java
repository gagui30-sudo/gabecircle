package edu.illinois.cs.cs124.ay2026.project;

import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import edu.illinois.cs.cs124.ay2026.project.data.AppDatabase;
import edu.illinois.cs.cs124.ay2026.project.data.CheckIn;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.Executors;

/**
 * Mood check-in screen.
 *
 * <p>Lets the user rate their current mood on a 1-10 scale, write a short note, and optionally
 * share the check-in with their Circle group before submitting.
 */
public class CheckInFragment extends Fragment {

    /** Current mood value selected by the SeekBar (1–10). */
    private int currentMoodScore = 5;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_check_in, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Mood card gradient (sky blue).
        applyGradient(view.findViewById(R.id.mood_card_container), 0xFFBAE6FD, 0xFF38BDF8);

        // Ritual header — today's date and a rotating daily affirmation.
        TextView dateText = view.findViewById(R.id.text_checkin_date);
        dateText.setText(new SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(new Date()));

        String[] affirmations = getResources().getStringArray(R.array.checkin_affirmations);
        int dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR);
        ((TextView) view.findViewById(R.id.text_checkin_affirmation))
                .setText(affirmations[dayOfYear % affirmations.length]);

        SeekBar moodSeekBar = view.findViewById(R.id.seekbar_mood);
        TextView moodValueLabel = view.findViewById(R.id.text_mood_value);
        TextInputEditText noteInput = view.findViewById(R.id.input_note);
        Switch shareSwitch = view.findViewById(R.id.switch_share);
        MaterialButton submitButton = view.findViewById(R.id.button_submit_checkin);

        // SeekBar range is 0–9; display and store as 1–10.
        moodSeekBar.setMax(9);
        moodSeekBar.setProgress(4); // default to 5
        moodValueLabel.setText(getString(R.string.check_in_mood_value, currentMoodScore));

        moodSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                currentMoodScore = progress + 1;
                moodValueLabel.setText(getString(R.string.check_in_mood_value, currentMoodScore));
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        submitButton.setOnClickListener(v -> saveCheckIn(noteInput, shareSwitch));
    }

    @Override
    public void onResume() {
        super.onResume();
        TimeGradient.apply(getView());
    }

    private void applyGradient(View container, int colorStart, int colorEnd) {
        GradientDrawable gradient = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{colorStart, colorEnd}
        );
        float radius = requireContext().getResources().getDisplayMetrics().density * 24;
        gradient.setCornerRadius(radius);
        container.setBackground(gradient);
    }

    /** Validates input then persists the check-in to Room on a background thread. */
    private void saveCheckIn(TextInputEditText noteInput, Switch shareSwitch) {
        CharSequence rawNote = noteInput.getText();
        String note = rawNote != null ? rawNote.toString().trim() : "";

        if (note.isEmpty()) {
            noteInput.setError(getString(R.string.check_in_note_required));
            return;
        }

        boolean isShared = shareSwitch.isChecked();
        long timestamp = System.currentTimeMillis();

        CheckIn checkIn = new CheckIn();
        checkIn.setMoodScore(currentMoodScore);
        checkIn.setNote(note);
        checkIn.setTimestamp(timestamp);
        checkIn.setShared(isShared);

        AppDatabase db = AppDatabase.getInstance(requireContext());
        Executors.newSingleThreadExecutor().execute(() -> {
            db.checkInDao().insert(checkIn);
            if (isAdded()) {
                requireActivity().runOnUiThread(() ->
                        Toast.makeText(
                                requireContext(),
                                R.string.check_in_saved,
                                Toast.LENGTH_SHORT).show());
            }
        });

        // Reset the form.
        noteInput.setText("");
        shareSwitch.setChecked(false);
    }
}
