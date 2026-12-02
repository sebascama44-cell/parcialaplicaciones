package com.example.quizfinal;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.quizfinal.fragments.ConfiguracionFragment;
import com.example.quizfinal.fragments.HomeFragment;
import com.example.quizfinal.fragments.SolicitarFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        BottomNavigationView nav = findViewById(R.id.bottomNav);

        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                mostrarFragment(new HomeFragment());
            } else if (id == R.id.nav_solicitar) {
                mostrarFragment(new SolicitarFragment());
            } else if (id == R.id.nav_config) {
                mostrarFragment(new ConfiguracionFragment());
            }
            return true;
        });

        // Al abrir por primera vez, mostramos Home
        if (savedInstanceState == null) {
            nav.setSelectedItemId(R.id.nav_home);
        }
    }

    private void mostrarFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }
}