package edu.illinois.cs.cs124.ay2026.project;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.firestore.ListenerRegistration;
import edu.illinois.cs.cs124.ay2026.project.data.CircleRepository;
import edu.illinois.cs.cs124.ay2026.project.data.FirestoreCircle;
import java.util.Collections;
import java.util.List;

/**
 * Circles tab — shows the user's named support groups as bubble cards.
 * Circles can be added via the FAB and removed by swiping.
 */
public class CirclesFragment extends Fragment {

    private CircleAdapter adapter;
    private ListenerRegistration circlesListener;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_circles, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RecyclerView recycler = view.findViewById(R.id.recycler_circles);
        recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new CircleAdapter();
        recycler.setAdapter(adapter);

        TextView emptyState = view.findViewById(R.id.text_circles_empty);

        // Observe circles from Firestore and keep the list up to date.
        circlesListener = CircleRepository.getInstance()
                .observeUserCircles(circles -> {
                    List<FirestoreCircle> list = circles != null ? circles : Collections.emptyList();
                    adapter.setCircles(list);
                    emptyState.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
                });

        // FAB — open the add-circle dialog.
        FloatingActionButton fab = view.findViewById(R.id.fab_add_circle);
        fab.setOnClickListener(v -> showAddDialog());

        attachSwipeToDelete(recycler);
    }

    // -------------------------------------------------------------------------
    // Add circle dialog — choose create or join
    // -------------------------------------------------------------------------

    private void showAddDialog() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Add a Circle")
                .setItems(new String[]{"Create a new circle", "Join with an invite code"},
                        (d, which) -> {
                            if (which == 0) showCreateDialog();
                            else showJoinDialog();
                        })
                .show();
    }

    private void showCreateDialog() {
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_add_circle, null);
        TextInputLayout inputLayout = dialogView.findViewById(R.id.layout_circle_name);
        TextInputEditText editName  = dialogView.findViewById(R.id.edit_circle_name);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.add_circle_title)
                .setView(dialogView)
                .setPositiveButton(R.string.action_save, (d, which) -> {
                    String name = editName.getText() != null
                            ? editName.getText().toString().trim() : "";
                    if (name.isEmpty()) {
                        inputLayout.setError(getString(R.string.onboarding_circle_name_required));
                    } else {
                        saveCircle(name);
                    }
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private void showJoinDialog() {
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_join_circle, null);
        TextInputLayout inputLayout = dialogView.findViewById(R.id.layout_invite_code);
        TextInputEditText editCode  = dialogView.findViewById(R.id.edit_invite_code);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Join a Circle")
                .setView(dialogView)
                .setPositiveButton("Join", (d, which) -> {
                    String code = editCode.getText() != null
                            ? editCode.getText().toString().trim() : "";
                    if (code.isEmpty()) {
                        inputLayout.setError("Enter an invite code");
                    } else {
                        joinCircle(code);
                    }
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private void saveCircle(String name) {
        CircleRepository.getInstance().createCircle(name, new CircleRepository.OnComplete() {
            @Override
            public void onSuccess() {}

            @Override
            public void onError(String message) {
                View root = getView();
                if (root != null) {
                    Snackbar.make(root, "Couldn't create circle. Try again.", Snackbar.LENGTH_SHORT)
                            .show();
                }
            }
        });
    }

    private void joinCircle(String code) {
        CircleRepository.getInstance().joinCircleByCode(code, new CircleRepository.OnComplete() {
            @Override
            public void onSuccess() {
                View root = getView();
                if (root != null) {
                    Snackbar.make(root, "Joined circle!", Snackbar.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onError(String message) {
                View root = getView();
                if (root != null) {
                    Snackbar.make(root, message, Snackbar.LENGTH_SHORT).show();
                }
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (circlesListener != null) {
            circlesListener.remove();
        }
    }

    // -------------------------------------------------------------------------
    // Swipe-to-delete
    // -------------------------------------------------------------------------

    private void attachSwipeToDelete(RecyclerView recycler) {
        ItemTouchHelper.SimpleCallback callback =
                new ItemTouchHelper.SimpleCallback(0,
                        ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {

            private final Paint bgPaint  = buildBgPaint();
            private final Paint lblPaint = buildLabelPaint();

            @Override
            public boolean onMove(@NonNull RecyclerView rv,
                                  @NonNull RecyclerView.ViewHolder vh,
                                  @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder vh, int direction) {
                int pos = vh.getAdapterPosition();
                if (pos == RecyclerView.NO_ID) return;
                FirestoreCircle circle = adapter.getCircleAt(pos);
                CircleRepository.getInstance().deleteCircle(circle.getId());
                View root = getView();
                if (root == null) return;
                Snackbar.make(root,
                        getString(R.string.circles_deleted, circle.getName()),
                        Snackbar.LENGTH_LONG).show();
            }

            @Override
            public void onChildDraw(@NonNull Canvas c, @NonNull RecyclerView rv,
                                    @NonNull RecyclerView.ViewHolder vh,
                                    float dX, float dY, int actionState,
                                    boolean isCurrentlyActive) {
                View item = vh.itemView;
                android.graphics.RectF bg;
                if (dX > 0) {
                    bg = new android.graphics.RectF(item.getLeft(), item.getTop(),
                            item.getLeft() + dX, item.getBottom());
                } else {
                    bg = new android.graphics.RectF(item.getRight() + dX, item.getTop(),
                            item.getRight(), item.getBottom());
                }
                c.drawRoundRect(bg, dp(20), dp(20), bgPaint);

                float lx = dX > 0
                        ? item.getLeft() + bg.width() / 2f
                        : item.getRight() - bg.width() / 2f;
                float ly = item.getTop() + item.getHeight() / 2f
                        - (lblPaint.descent() + lblPaint.ascent()) / 2f;
                c.drawText(getString(R.string.action_delete), lx, ly, lblPaint);

                super.onChildDraw(c, rv, vh, dX, dY, actionState, isCurrentlyActive);
            }

            private Paint buildBgPaint() {
                Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
                p.setColor(0xFFE53935);
                return p;
            }

            private Paint buildLabelPaint() {
                Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
                p.setColor(android.graphics.Color.WHITE);
                p.setTextSize(dp(14));
                p.setTypeface(Typeface.DEFAULT_BOLD);
                p.setTextAlign(Paint.Align.CENTER);
                return p;
            }
        };

        new ItemTouchHelper(callback).attachToRecyclerView(recycler);
    }

    @Override
    public void onResume() {
        super.onResume();
        TimeGradient.apply(getView());
    }

    private float dp(int dp) {
        return dp * requireContext().getResources().getDisplayMetrics().density;
    }
}
