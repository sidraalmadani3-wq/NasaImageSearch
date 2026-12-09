
package com.example.nasaimageday;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import com.example.nasaimageday.data.DatabaseHelper;
import com.example.nasaimageday.data.NasaImage;

import java.io.File;
import java.util.ArrayList;

/**
 * Shows images stored in the local database.
 * Allows users to view and delete their saved images.
 */
public class SavedImagesActivity extends BaseActivity {

    /** Provides access to the saved images database. */
    private DatabaseHelper database;

    /** Stores the list of saved NASA images. */
    private ArrayList<NasaImage> images;

    /** Stores the position of the currently selected image. */
    private int selectedPosition = -1;

    /**
     * Creates the saved images screen and configures its controls.
     *
     * @param savedInstanceState the previously saved activity state
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setupScreen(R.layout.activity_saved, getString(R.string.saved));

        database = new DatabaseHelper(this);

        ListView listView = findViewById(R.id.saved_list);
        Button deleteButton = findViewById(R.id.delete_button);

        loadList(listView);

        listView.setOnItemClickListener((parent, view, position, id) -> {
            if (position < 0 || position >= images.size()) {
                return;
            }

            selectedPosition = position;

            Intent intent = new Intent(this, DetailsActivity.class);
            intent.putExtra("image_id", images.get(position).id);
            startActivity(intent);
        });

        listView.setOnItemLongClickListener((parent, view, position, id) -> {
            if (position >= 0 && position < images.size()) {
                selectedPosition = position;
                Toast.makeText(
                        this,
                        images.get(position).date,
                        Toast.LENGTH_SHORT
                ).show();
            }

            return true;
        });

        deleteButton.setOnClickListener(v -> {
            if (selectedPosition < 0 || selectedPosition >= images.size()) {
                Toast.makeText(
                        this,
                        getString(R.string.nothing_selected),
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

            NasaImage image = images.get(selectedPosition);

            if (image.localPath != null) {
                new File(image.localPath).delete();
            }

            database.deleteImage(image.id);

            selectedPosition = -1;
            loadList(listView);

            Toast.makeText(
                    this,
                    getString(R.string.deleted),
                    Toast.LENGTH_SHORT
            ).show();
        });
    }

    /**
     * Loads saved images from the database into the ListView.
     *
     * @param listView the list that displays saved images
     */
    private void loadList(ListView listView) {
        images = database.getAllImages();

        ArrayList<String> names = new ArrayList<>();

        for (NasaImage image : images) {
            names.add(image.date + " - " + image.title);
        }

        if (names.isEmpty()) {
            names.add(getString(R.string.no_saved));
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                names
        );

        listView.setAdapter(adapter);
    }

    /**
     * Refreshes the saved images list when returning to this screen.
     */
    @Override
    protected void onResume() {
        super.onResume();

        if (database != null) {
            loadList(findViewById(R.id.saved_list));
        }
    }
}
