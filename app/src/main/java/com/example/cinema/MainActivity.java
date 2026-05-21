package com.example.cinema;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        findViewById(R.id.btnFilmes).setOnClickListener(v ->
                startActivity(new Intent(this, FilmesActivity.class)));

        findViewById(R.id.btnSessoes).setOnClickListener(v ->
                startActivity(new Intent(this, SessoesActivity.class)));

        findViewById(R.id.btnIngressos).setOnClickListener(v ->
                startActivity(new Intent(this, IngressoActivity.class)));

        findViewById(R.id.btnClientes).setOnClickListener(v ->
                startActivity(new Intent(this, ClienteActivity.class)));
    }
}