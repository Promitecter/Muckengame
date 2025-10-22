package com.example.mueckenfang;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.widget.EditText;
import android.widget.TextView;
import java.util.List;

public class MueckenfangActivity extends AppCompatActivity {

    private EditText nameInput;
    private TextView highscoreList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        nameInput = findViewById(R.id.nameInput);
        highscoreList = findViewById(R.id.highscoreList);

        Button startButton = findViewById(R.id.buttonStart);
        startButton.setOnClickListener(v -> {
            String name = nameInput.getText().toString().trim();
            if (name.isEmpty()) {
                nameInput.setError("Bitte Namen eingeben");
                nameInput.requestFocus();
                return;
            }
            Intent intent = new Intent(this, GameActivity.class);
            intent.putExtra("PLAYER_NAME", name);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshHighscores();
    }

    private void refreshHighscores() {
        List<ScoreEntry> top = new HighscoreStore(this).getTop(5);
        if (top.isEmpty()) {
            highscoreList.setText("Noch keine Scores.");
            return;
        }
        StringBuilder sb = new StringBuilder();
        int i = 1;
        for (ScoreEntry e : top) {
            sb.append(String.format("%d. %s - %d\n", i++, e.name, e.score));
        }
        highscoreList.setText(sb.toString());
    }
}