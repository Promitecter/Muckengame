package com.example.mueckenfang;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MueckenfangActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // 1) Activity-Lebenszyklus: Basis-Setup
        super.onCreate(savedInstanceState);

        // 2) Systemleisten überlagern (status/nav); "edge-to-edge"-Layout
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // 4) Insets korrekt in die Root-View einrechnen (damit nichts unter Status-/Navigationbar "verschwindet")
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // 5) Button aus dem Layout holen…
        Button startButton = findViewById(R.id.buttonStart);

        // Klick-Listener setzen: startet die GameActivity
        // hier wird die nächste Activity gebindet an den Button
        startButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, GameActivity.class);
            startActivity(intent);
        });
    }
}