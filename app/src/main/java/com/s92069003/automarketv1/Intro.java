package com.s92069003.automarketv1;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.VideoView;
import android.widget.MediaController;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class Intro extends AppCompatActivity {

    private VideoView videoView;
    private Button skipButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_intro);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize views
        videoView = findViewById(R.id.videoView);
        skipButton = findViewById(R.id.skipButton);

        // Set up video
        setupVideo();

        // Set up skip button
        skipButton.setOnClickListener(v -> navigateToSignin());
    }

    private void setupVideo() {
        // Get the video URI from raw resources
        Uri videoUri = Uri.parse("android.resource://" + getPackageName() + "/raw/intro");
        videoView.setVideoURI(videoUri);

        // Optional: Add media controller (remove if you don't want user controls)
        // MediaController mediaController = new MediaController(this);
        // mediaController.setAnchorView(videoView);
        // videoView.setMediaController(mediaController);

        // Set video completion listener to navigate to signin automatically
        videoView.setOnCompletionListener(mp -> navigateToSignin());

        // Set video prepared listener to start playback automatically
        videoView.setOnPreparedListener(mp -> {
            mp.setLooping(false); // Don't loop the video
            videoView.start(); // Start playing automatically
        });

        // Handle video errors
        videoView.setOnErrorListener((mp, what, extra) -> {
            // Handle video error - you might want to navigate to signin or show error message
            navigateToSignin();
            return true;
        });
    }

    private void navigateToSignin() {
        Intent intent = new Intent(Intro.this, Signin.class);
        startActivity(intent);
        finish(); // Close the intro activity
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (videoView != null && videoView.isPlaying()) {
            videoView.pause();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (videoView != null) {
            videoView.resume();
        }
    }
}