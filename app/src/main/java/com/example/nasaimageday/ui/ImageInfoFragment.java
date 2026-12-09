
package com.example.nasaimageday.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

/**
 * Shows a short message under the saved image details.
 */
public class ImageInfoFragment extends Fragment {

    /**
     * Creates the view displayed by this fragment.
     *
     * @param inflater used to create the view
     * @param container the parent view that the fragment will be placed in
     * @param savedInstanceState the previously saved fragment state
     * @return the TextView containing the information message
     */
    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        TextView text = new TextView(requireContext());
        text.setText("This image is saved on your device and can be viewed without searching again.");
        text.setTextSize(14);
        text.setPadding(8, 16, 8, 16);

        return text;
    }
}
