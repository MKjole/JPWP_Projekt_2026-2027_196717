package com.example.jpwp_projekt_2026_2027_196717;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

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

        Button btnNewGame = findViewById(R.id.buttonNewGame);
        Button btnLoadGame = findViewById(R.id.buttonLoadGame);
        Button btnRules = findViewById(R.id.buttonRules);
        Button btnExit = findViewById(R.id.buttonExit);

        btnNewGame.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, GameActivity.class);
            intent.putExtra("RESET_GAME", true);
            startActivity(intent);
        });

        btnLoadGame.setOnClickListener(v -> {
            if (FileManager.hasSaveGame(this)) {
                Intent intent = new Intent(MainActivity.this, GameActivity.class);
                startActivity(intent);
            } else {
                Toast.makeText(this, "Brak zapisanej gry!", Toast.LENGTH_SHORT).show();
            }
        });

        btnRules.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, RulesActivity.class);
            startActivity(intent);
        });

        btnExit.setOnClickListener(v -> finish());
    }
}
