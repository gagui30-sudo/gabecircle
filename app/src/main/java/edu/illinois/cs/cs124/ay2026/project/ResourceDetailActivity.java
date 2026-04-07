package edu.illinois.cs.cs124.ay2026.project;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import androidx.core.graphics.drawable.DrawableCompat;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import edu.illinois.cs.cs124.ay2026.project.data.ResourceCategory;
import edu.illinois.cs.cs124.ay2026.project.data.ResourceItem;
import edu.illinois.cs.cs124.ay2026.project.data.ResourcesData;

/**
 * Full-screen detail view for one resource category.
 * Receives the category ID via {@link #EXTRA_CATEGORY_ID} and displays
 * its resources as tappable cards (phone → dialer, URL → browser).
 */
public class ResourceDetailActivity extends AppCompatActivity {

    public static final String EXTRA_CATEGORY_ID = "category_id";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_resource_detail);

        int categoryId = getIntent().getIntExtra(EXTRA_CATEGORY_ID, -1);
        ResourceCategory category = ResourcesData.getById(categoryId);
        if (category == null) {
            finish();
            return;
        }

        setupHeader(category);
        setupList(category);
    }

    private void setupHeader(ResourceCategory category) {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("");
        }

        // Paint the header with the category's gradient.
        View headerBg = findViewById(R.id.header_background);
        GradientDrawable gradient = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{category.colorStart, category.colorEnd}
        );
        headerBg.setBackground(gradient);

        // Tint the back arrow white for contrast on the colored header.
        Drawable navIcon = toolbar.getNavigationIcon();
        if (navIcon != null) {
            DrawableCompat.setTint(DrawableCompat.wrap(navIcon), Color.WHITE);
        }

        TextView textEmoji = findViewById(R.id.text_detail_emoji);
        TextView textTitle = findViewById(R.id.text_detail_title);
        TextView textSubtitle = findViewById(R.id.text_detail_subtitle);

        textEmoji.setText(category.emoji);
        textTitle.setText(category.title);
        textSubtitle.setText(category.subtitle);
    }

    private void setupList(ResourceCategory category) {
        RecyclerView recycler = findViewById(R.id.recycler_resources);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(new ResourceDetailAdapter(
                category.items,
                category.colorEnd,
                this::handleItemAction
        ));
    }

    private void handleItemAction(ResourceItem item) {
        Intent intent;
        if (item.type == ResourceItem.Type.PHONE) {
            intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + item.contact));
        } else {
            intent = new Intent(Intent.ACTION_VIEW, Uri.parse(item.contact));
        }
        startActivity(intent);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem menuItem) {
        if (menuItem.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(menuItem);
    }
}
