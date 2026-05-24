package com.example.cinema;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        DataSeeder.popular(this);

        setContentView(R.layout.activity_main);

        // abre HomeFragment por padrão
        carregarFragment(new HomeFragment());

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                carregarFragment(new HomeFragment());
            } else if (id == R.id.nav_ingressos) {
                carregarFragment(new IngressosFragment());
            } else if (id == R.id.nav_perfil) {
                carregarFragment(new PerfilFragment());
            }
            return true;
        });
    }

    private void carregarFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.frameContainer, fragment)
                .commit();
    }
}