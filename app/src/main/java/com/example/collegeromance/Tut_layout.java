package com.example.collegeromance;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import java.util.Arrays;
import java.util.List;

public class Tut_layout extends AppCompatActivity {
    private ViewPager2 viewPager;
    private CarouselAdapter carouselAdapter;
    Button btn;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tut_layout);
        viewPager = findViewById(R.id.viewPager);

        btn = findViewById(R.id.skip);
        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(Tut_layout.this,SettingsActivity.class);
                startActivity(intent);
                finish();
            }
        });

        List<Integer> imageList = Arrays.asList(
                R.drawable.left,
                R.drawable.right,
                R.drawable.match
                // Add more images as needed
        );

        carouselAdapter = new CarouselAdapter(imageList);
        viewPager.setAdapter(carouselAdapter);
    }
}