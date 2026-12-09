
package com.example.nasaimageday;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.example.nasaimageday.data.DatabaseHelper;
import com.google.android.material.snackbar.Snackbar;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Main screen of the NASA Image of the Day application.
 * Allows users to search for an image by date, view it, and save it.
 */
public class MainActivity extends BaseActivity {

    /** The date selected by the user for the NASA image search. */
    private String selectedDate;

    /** The URL of the selected NASA image. */
    private String imageUrl;

    /** The high-resolution URL of the selected image. */
    private String hdUrl;

    /** The title of the selected NASA image. */
    private String imageTitle;

    /** The explanation provided for the selected image. */
    private String explanation;

    /** The downloaded bitmap of the current NASA image. */
    private Bitmap currentBitmap;

    /** Displays the selected search date. */
    private TextView dateText;

    /** Allows the user to enter a personal note for the image. */
    private EditText noteInput;

    /** Displays the downloaded NASA image. */
    private ImageView imageView;

    /** Shows the progress while the image is being downloaded. */
    private ProgressBar progressBar;

    /** Button used to save the current image. */
    private Button saveButton;

    /** Button used to open the high-resolution image. */
    private Button openButton;

    /**
     * Initializes the main screen and its user interface.
     *
     * @param savedInstanceState the previously saved activity state
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setupScreen(R.layout.activity_main, getString(R.string.main_title));

        dateText = findViewById(R.id.date_text);
        noteInput = findViewById(R.id.note_input);
        imageView = findViewById(R.id.nasa_image);
        progressBar = findViewById(R.id.progress_bar);

        Button dateButton = findViewById(R.id.date_button);
        Button searchButton = findViewById(R.id.search_button);

        openButton = findViewById(R.id.open_hd_button);
        saveButton = findViewById(R.id.save_button);

        selectedDate = new SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.US
        ).format(new Date());

        dateText.setText(selectedDate);

        openButton.setEnabled(false);
        saveButton.setEnabled(false);

        dateButton.setOnClickListener(v -> showDatePicker());

        searchButton.setOnClickListener(v ->
                new NasaTask().execute(selectedDate)
        );

        openButton.setOnClickListener(v -> openLink(hdUrl));

        saveButton.setOnClickListener(v -> saveCurrentImage());
    }

    /**
     * Displays a date picker and updates the selected date.
     * Dates after the current day cannot be selected.
     */
    private void showDatePicker() {

        Calendar calendar = Calendar.getInstance();

        DatePickerDialog picker = new DatePickerDialog(
                this,
                (view, year, month, day) -> {

                    selectedDate = String.format(
                            Locale.US,
                            "%04d-%02d-%02d",
                            year,
                            month + 1,
                            day
                    );

                    dateText.setText(selectedDate);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        picker.getDatePicker().setMaxDate(System.currentTimeMillis());
        picker.show();
    }

    /**
     * Opens the provided link using an external application.
     *
     * @param link the URL to open
     */
    private void openLink(String link) {

        if (link != null && !link.isEmpty()) {

            Intent intent = new Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(link)
            );

            startActivity(intent);

        } else {

            Toast.makeText(
                    this,
                    getString(R.string.error_api),
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    /**
     * Saves the current image to the device and stores its information
     * and personal note in the database.
     */
    private void saveCurrentImage() {

        if (currentBitmap == null) {

            Toast.makeText(
                    this,
                    getString(R.string.error_api),
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        try {

            String fileName = "nasa_" + selectedDate + ".jpg";

            File file = new File(getFilesDir(), fileName);

            FileOutputStream output = new FileOutputStream(file);

            currentBitmap.compress(
                    Bitmap.CompressFormat.JPEG,
                    90,
                    output
            );

            output.close();

            DatabaseHelper database = new DatabaseHelper(this);

            database.saveImage(
                    selectedDate,
                    imageTitle,
                    imageUrl,
                    hdUrl,
                    explanation,
                    noteInput.getText().toString(),
                    file.getAbsolutePath()
            );

            Toast.makeText(
                    this,
                    getString(R.string.saved_success),
                    Toast.LENGTH_SHORT
            ).show();

            Snackbar.make(
                    findViewById(R.id.content_container),
                    getString(R.string.saved_success),
                    Snackbar.LENGTH_LONG
            ).setAction(
                    getString(R.string.saved),
                    v -> startActivity(
                            new Intent(this, SavedImagesActivity.class)
                    )
            ).show();

        } catch (Exception e) {

            Log.e("NASA_ERROR", "Could not save image", e);

            Toast.makeText(
                    this,
                    getString(R.string.error_save),
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    /**
     * Performs the NASA image request in the background.
     * Downloads the image and updates the main screen when finished.
     */
    private class NasaTask extends AsyncTask<String, Void, NasaResult> {

        /**
         * Shows the progress bar and disables the image buttons
         * before starting the background request.
         */
        @Override
        protected void onPreExecute() {

            progressBar.setVisibility(View.VISIBLE);

            saveButton.setEnabled(false);
            openButton.setEnabled(false);
        }

        /**
         * Requests image information from NASA and downloads the image.
         *
         * @param dates the date selected for the image search
         * @return the downloaded image information, or null if the request fails
         */
        @Override
        protected NasaResult doInBackground(String... dates) {

            HttpURLConnection connection = null;

            try {

                String dateCode = dates[0]
                        .replace("-", "")
                        .substring(2);

                String apiUrl =
                        "https://science.nasa.gov/wp-json/wp/v2/apod-basic/"
                                + dateCode;

                Log.d("NASA_ERROR", "Request URL: " + apiUrl);

                URL api = new URL(apiUrl);

                connection = (HttpURLConnection) api.openConnection();

                connection.setRequestMethod("GET");
                connection.setConnectTimeout(20000);
                connection.setReadTimeout(20000);

                int responseCode = connection.getResponseCode();

                Log.d("NASA_ERROR", "Response code: " + responseCode);

                if (responseCode != HttpURLConnection.HTTP_OK) {

                    InputStream errorStream = connection.getErrorStream();

                    if (errorStream != null) {
                        errorStream.close();
                    }

                    return null;
                }

                InputStream inputStream = connection.getInputStream();

                ByteArrayOutputStream responseBytes =
                        new ByteArrayOutputStream();

                byte[] buffer = new byte[4096];
                int count;

                while ((count = inputStream.read(buffer)) != -1) {
                    responseBytes.write(buffer, 0, count);
                }

                inputStream.close();

                String response = responseBytes.toString("UTF-8");

                JSONObject json = new JSONObject(response);

                String date = json.optString("date", dates[0]);
                String title = json.optString("title", "NASA Image");
                String mediaType = json.optString("media_type", "image");
                String pageUrl = json.optString("permalink", "");
                String highUrl = json.optString("hdurl", "");

                if (highUrl.isEmpty()) {
                    highUrl = json.optString("url", "");
                }

                if (highUrl.isEmpty()) {
                    Log.e("NASA_ERROR", "No image URL was returned");
                    return null;
                }

                Log.d("NASA_ERROR", "Media type: " + mediaType);
                Log.d("NASA_ERROR", "Image URL: " + highUrl);

                Bitmap bitmap = downloadBitmap(highUrl);

                if (bitmap == null) {
                    Log.e("NASA_ERROR", "Could not decode NASA image");
                    return null;
                }

                String description =
                        json.optString("explanation", "");

                if (pageUrl.isEmpty()) {
                    pageUrl = json.optString("url", highUrl);
                }

                return new NasaResult(
                        date,
                        title,
                        pageUrl,
                        highUrl,
                        description,
                        bitmap
                );

            } catch (Exception e) {

                Log.e("NASA_ERROR", "NASA request failed", e);

                return null;

            } finally {

                if (connection != null) {
                    connection.disconnect();
                }
            }
        }

        /**
         * Downloads an image from the provided URL.
         *
         * @param address the URL of the image to download
         * @return the downloaded bitmap, or null if the response is unsuccessful
         * @throws Exception if a network or image download error occurs
         */
        private Bitmap downloadBitmap(String address) throws Exception {

            HttpURLConnection connection =
                    (HttpURLConnection) new URL(address).openConnection();

            connection.setRequestMethod("GET");
            connection.setConnectTimeout(20000);
            connection.setReadTimeout(20000);

            try {

                int responseCode = connection.getResponseCode();

                Log.d(
                        "NASA_ERROR",
                        "Image response code: " + responseCode
                );

                if (responseCode != HttpURLConnection.HTTP_OK) {
                    return null;
                }

                InputStream inputStream = connection.getInputStream();

                Bitmap bitmap = BitmapFactory.decodeStream(inputStream);

                inputStream.close();

                return bitmap;

            } finally {

                connection.disconnect();
            }
        }

        /**
         * Updates the screen after the background image request finishes.
         *
         * @param result the result returned by the background task
         */
        @Override
        protected void onPostExecute(NasaResult result) {

            progressBar.setVisibility(View.GONE);

            if (result == null || result.bitmap == null) {

                currentBitmap = null;

                saveButton.setEnabled(false);
                openButton.setEnabled(false);

                Toast.makeText(
                        MainActivity.this,
                        getString(R.string.error_api),
                        Toast.LENGTH_LONG
                ).show();

                return;
            }

            selectedDate = result.date;
            imageTitle = result.title;
            imageUrl = result.url;
            hdUrl = result.hdUrl;
            explanation = result.explanation;
            currentBitmap = result.bitmap;

            dateText.setText(result.date);

            imageView.setImageBitmap(result.bitmap);

            ((TextView) findViewById(R.id.image_title))
                    .setText(result.title);

            ((TextView) findViewById(R.id.image_url))
                    .setText(result.hdUrl);

            openButton.setEnabled(true);
            saveButton.setEnabled(true);
        }
    }

    /**
     * Holds the information returned by the NASA image request.
     */
    private static class NasaResult {

        /** The publication date of the image. */
        String date;

        /** The title of the image. */
        String title;

        /** The image page or source URL. */
        String url;

        /** The high-resolution image URL. */
        String hdUrl;

        /** The explanation of the image. */
        String explanation;

        /** The downloaded image bitmap. */
        Bitmap bitmap;

        /**
         * Creates a result containing the NASA image information.
         *
         * @param date the publication date
         * @param title the image title
         * @param url the image URL
         * @param hdUrl the high-resolution image URL
         * @param explanation the image description
         * @param bitmap the downloaded image
         */
        NasaResult(
                String date,
                String title,
                String url,
                String hdUrl,
                String explanation,
                Bitmap bitmap
        ) {

            this.date = date;
            this.title = title;
            this.url = url;
            this.hdUrl = hdUrl;
            this.explanation = explanation;
            this.bitmap = bitmap;
        }
    }
}
