package com.example.myworld;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;


public class MainActivity extends AppCompatActivity {

    private MyDrawingView planetsView;
    private Button btnAnimate;
    private Button btnReset;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        planetsView = findViewById(R.id.planetsView);
        btnAnimate = findViewById(R.id.btnAnimate);
        btnReset = findViewById(R.id.btnReset);

        btnAnimate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                planetsView.toggleAnimation();
            }
        });

        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                planetsView.resetAnimation();
            }
        });
    }
}