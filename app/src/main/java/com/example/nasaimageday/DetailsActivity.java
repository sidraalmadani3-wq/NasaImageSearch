
package com.example.nasaimageday;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.graphics.BitmapFactory;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.text.HtmlCompat;

import com.example.nasaimageday.data.DatabaseHelper;
import com.example.nasaimageday.data.NasaImage;
import com.example.nasaimageday.ui.ImageInfoFragment;

import java.io.File;

/**
 * Displays information about one saved NASA image.
 */
public class DetailsActivity extends BaseActivity {

    /**
     * Initializes the details screen and displays the selected saved image.
     *
     * @param savedInstanceState the previously saved activity state
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setupScreen(R.layout.activity_details,
                getString(R.string.details));

        /** Gets the database ID of the selected image. */
        int id = getIntent().getIntExtra("image_id", -1);

        /** Retrieves the selected image from the database. */
        NasaImage image = new DatabaseHelper(this).getImage(id);

        if (image == null) {
            finish();
            return;
        }

        /** Displays the saved image. */
        ImageView picture = findViewById(R.id.detail_image);

        /** Represents the local image file on the device. */
        File file = new File(image.localPath);

        if (file.exists()) {
            picture.setImageBitmap(
                    BitmapFactory.decodeFile(image.localPath)
            );
        }

        ((TextView) findViewById(R.id.detail_date))
                .setText(getString(R.string.date_label) + " " + image.date);

        ((TextView) findViewById(R.id.detail_title))
                .setText(getString(R.string.title_label) + " " + image.title);

        ((TextView) findViewById(R.id.detail_explanation))
                .setText(
                        HtmlCompat.fromHtml(
                                image.explanation,
                                HtmlCompat.FROM_HTML_MODE_COMPACT
                        )
                );

        ((TextView) findViewById(R.id.detail_note))
                .setText(getString(R.string.note_label) + " " + image.note);

        ((TextView) findViewById(R.id.detail_url))
                .setText(image.url);

        /** Button used to open the high-resolution image. */
        Button open = findViewById(R.id.detail_open_button);

        open.setOnClickListener(v ->
                startActivity(new Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse(image.hdUrl)
                ))
        );

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, new ImageInfoFragment())
                .commit();
    }
}
