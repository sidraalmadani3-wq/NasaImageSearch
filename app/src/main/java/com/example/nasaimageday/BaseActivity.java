
package com.example.nasaimageday;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.navigation.NavigationView;

import java.util.Locale;

/**
 * Base activity shared by all screens in the application.
 * Handles language settings, toolbar, navigation drawer, and help dialog.
 */
public abstract class BaseActivity extends AppCompatActivity {

    /**
     * Applies the saved application language before creating the activity.
     *
     * @param newBase the original context
     */
    @Override
    protected void attachBaseContext(Context newBase) {

        /** Stores and retrieves the saved language preference. */
        SharedPreferences prefs = newBase.getSharedPreferences(
                "nasa_settings",
                Context.MODE_PRIVATE
        );

        /** The language code saved in the application settings. */
        String language = prefs.getString("language", "en");

        /** The locale created from the saved language code. */
        Locale locale = new Locale(language);
        Locale.setDefault(locale);

        /** The configuration used to apply the selected locale. */
        Configuration config = new Configuration(
                newBase.getResources().getConfiguration()
        );

        config.setLocale(locale);

        super.attachBaseContext(
                newBase.createConfigurationContext(config)
        );
    }

    /**
     * Sets up the activity layout, toolbar, navigation drawer,
     * drawer button, and help button.
     *
     * @param layout the layout resource used by the activity
     * @param title the title displayed in the toolbar
     */
    protected void setupScreen(int layout, String title) {

        setContentView(layout);

        /** The toolbar displayed at the top of the screen. */
        MaterialToolbar toolbar = findViewById(R.id.toolbar);

        /** The drawer layout containing the screen and navigation menu. */
        DrawerLayout drawer = findViewById(R.id.drawer_layout);

        /** The navigation menu used to move between activities. */
        NavigationView navigation = findViewById(R.id.navigation_view);

        if (toolbar == null || drawer == null || navigation == null) {
            throw new IllegalStateException(
                    "Toolbar, DrawerLayout or NavigationView is missing."
            );
        }

        setSupportActionBar(toolbar);

        toolbar.setTitle(title);
        toolbar.setSubtitle("Version 1.0");
        toolbar.setNavigationIcon(null);

        drawer.setDrawerLockMode(
                DrawerLayout.LOCK_MODE_UNLOCKED
        );

        /** The button used to open and close the navigation drawer. */
        View drawerButton = findViewById(R.id.drawer_button);

        if (drawerButton != null) {
            drawerButton.setOnClickListener(view -> {

                if (drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START);
                } else {
                    drawer.openDrawer(GravityCompat.START);
                }

            });
        }

        /** The button used to display the help instructions. */
        View helpButton = findViewById(R.id.help_button);

        if (helpButton != null) {
            helpButton.setOnClickListener(view -> showHelpDialog());
        }

        navigation.setNavigationItemSelectedListener(item -> {

            /** The ID of the selected navigation menu item. */
            int id = item.getItemId();

            if (id == R.id.nav_search) {

                if (!(this instanceof MainActivity)) {
                    Intent intent = new Intent(this, MainActivity.class);
                    startActivity(intent);
                }

            } else if (id == R.id.nav_saved) {

                if (!(this instanceof SavedImagesActivity)) {
                    Intent intent = new Intent(
                            this,
                            SavedImagesActivity.class
                    );
                    startActivity(intent);
                }

            } else if (id == R.id.nav_settings) {

                if (!(this instanceof SettingsActivity)) {
                    Intent intent = new Intent(
                            this,
                            SettingsActivity.class
                    );
                    startActivity(intent);
                }
            }

            drawer.closeDrawer(GravityCompat.START);
            return true;
        });
    }

    /**
     * Displays help instructions for the current screen.
     * The message depends on which activity is currently open.
     */
    private void showHelpDialog() {

        /** The help message displayed to the user. */
        String message;

        if (this instanceof MainActivity) {
            message = "Choose a date and press Search to find NASA's Image of the Day. "
                    + "You can enter a note and save the image.";
        } else if (this instanceof SavedImagesActivity) {
            message = "View the images you have saved. Select an image to open its details.";
        } else if (this instanceof SettingsActivity) {
            message = "Use this screen to change the available application settings.";
        } else if (this instanceof DetailsActivity) {
            message = "View the selected image's date, title, explanation and saved note. "
                    + "You can also open the high-resolution image.";
        } else {
            message = getString(R.string.help_text);
        }

        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.help))
                .setMessage(message)
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    /**
     * Creates the options menu for the activity.
     *
     * @param menu the options menu to populate
     * @return true if the menu is displayed
     */
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.help_menu, menu);
        return true;
    }

    /**
     * Handles selections from the options menu.
     *
     * @param item the selected menu item
     * @return true if the selection was handled
     */
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        if (item.getItemId() == R.id.action_help) {
            showHelpDialog();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}
