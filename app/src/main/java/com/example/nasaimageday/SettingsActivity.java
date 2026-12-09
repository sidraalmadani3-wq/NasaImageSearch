package com.example.nasaimageday;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

public class SettingsActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setupScreen(R.layout.activity_settings, getString(R.string.settings));

        SharedPreferences preferences = getSharedPreferences(
                "nasa_settings", MODE_PRIVATE);

        RadioGroup group = findViewById(R.id.language_group);
        RadioButton english = findViewById(R.id.english_radio);
        RadioButton french = findViewById(R.id.french_radio);
        Button save = findViewById(R.id.save_settings_button);

        String current = preferences.getString("language", "en");

        if (current.equals("fr")) {
            french.setChecked(true);
        } else {
            english.setChecked(true);
        }

        save.setOnClickListener(v -> {

            String language;

            if (group.getCheckedRadioButtonId() == R.id.french_radio) {
                language = "fr";
            } else {
                language = "en";
            }

            preferences.edit()
                    .putString("language", language)
                    .apply();

            Toast.makeText(
                    this,
                    getString(R.string.settings_saved),
                    Toast.LENGTH_SHORT
            ).show();

            Intent intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                    | Intent.FLAG_ACTIVITY_NEW_TASK);

            startActivity(intent);
            finishAffinity();
        });
    }
}