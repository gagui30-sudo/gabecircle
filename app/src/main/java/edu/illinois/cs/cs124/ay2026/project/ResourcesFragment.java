package edu.illinois.cs.cs124.ay2026.project;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import edu.illinois.cs.cs124.ay2026.project.data.ResourceCategory;
import edu.illinois.cs.cs124.ay2026.project.data.ResourcesData;

/** Resources tab — shows a 2-column bubble card grid of mental health categories. */
public class ResourcesFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_resources, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RecyclerView recycler = view.findViewById(R.id.recycler_categories);
        recycler.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        recycler.setAdapter(new ResourceCategoryAdapter(
                ResourcesData.getCategories(),
                this::openCategory
        ));
    }

    @Override
    public void onResume() {
        super.onResume();
        TimeGradient.apply(getView());
    }

    private void openCategory(ResourceCategory category) {
        Intent intent = new Intent(requireContext(), ResourceDetailActivity.class);
        intent.putExtra(ResourceDetailActivity.EXTRA_CATEGORY_ID, category.id);
        startActivity(intent);
    }
}
