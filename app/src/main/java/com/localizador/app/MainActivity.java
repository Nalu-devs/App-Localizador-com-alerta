package com.localizador.app;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Build;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

public class MainActivity extends AppCompatActivity {

    private TextView tvLocalizacao;
    private Button btnObterLocalizacao;
    private Button btnVibrar;

    private LocationManager locationManager;
    private LocationListener locationListener;

    private static final int REQUEST_LOCATION_PERMISSION = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvLocalizacao = findViewById(R.id.tv_localizacao);
        btnObterLocalizacao = findViewById(R.id.btn_obter_localizacao);
        btnVibrar = findViewById(R.id.btn_vibrar);

        // LocationManager = serviço do sistema p/ acessar localização
        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);

        // LocationListener = callback q recebe os dados de localização
        locationListener = new LocationListener() {
            @Override
            public void onLocationChanged(@NonNull Location location) {
                // Location contém lat/long em graus decimais obtidos via GPS
                double latitude = location.getLatitude();
                double longitude = location.getLongitude();

                String texto = "Latitude: " + latitude + "\nLongitude: " + longitude;
                tvLocalizacao.setText(texto);
            }

            @Override
            public void onStatusChanged(String provider, int status, Bundle extras) {
                // status do provedor mudou (ex: GPS desativado)
            }

            @Override
            public void onProviderEnabled(@NonNull String provider) {
                // provedor foi ativado (ex: GPS ligado)
            }

            @Override
            public void onProviderDisabled(@NonNull String provider) {
                // provedor foi desativado (ex: GPS desligado)
                Toast.makeText(MainActivity.this, "Ative o GPS", Toast.LENGTH_SHORT).show();
            }
        };

        btnObterLocalizacao.setOnClickListener(v -> obterLocalizacao());
        btnVibrar.setOnClickListener(v -> vibrar());
    }

    // Pega a localização atual via GPS
    // Fluxo: verifica permissão -> solicita se necessario -> registra listener
    private void obterLocalizacao() {
        // Android 6+ exige permissão em tempo de execução
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    REQUEST_LOCATION_PERMISSION);
            return;
        }

        // requestLocationUpdates(provedor, tempoMin, distMin, listener)
        // GPS_PROVIDER = usa satélites GPS p/ localizar o dispositivo
        // 1000ms = atualiza a cada 1s, 0m = qq mudança de posição dispara
        locationManager.requestLocationUpdates(
                LocationManager.GPS_PROVIDER,
                1000,   // minTime (ms)
                0,      // minDistance (m)
                locationListener
        );

        Toast.makeText(this, "Obtendo localização...", Toast.LENGTH_SHORT).show();
    }

    // Faz o celular vibrar por 1 segundo
    // Vibrator = serviço q controla o motor de vibração do dispositivo
    private void vibrar() {
        Vibrator vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);

        if (vibrator != null && vibrator.hasVibrator()) {
            // hasVibrator() verifica se o disp. tem motor de vibração

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                // Android 8+: VibrationEffect p/ controle mais preciso
                // createOneShot(duracao, amplitude) = vibração unica
                vibrator.vibrate(VibrationEffect.createOneShot(
                        1000,   // duração em ms (1s)
                        VibrationEffect.DEFAULT_AMPLITUDE
                ));
            } else {
                // Versões antigas: vibrate(ms) direto
                vibrator.vibrate(1000);
            }

            Toast.makeText(this, "Vibrando...", Toast.LENGTH_SHORT).show();
        }
    }

    // Callback após o usuario responder o dialogo de permissão
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_LOCATION_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                obterLocalizacao();
            } else {
                Toast.makeText(this, "Permissão negada", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Para updates qdo o app vai p/ segundo plano (economiza bateria)
        if (locationManager != null && locationListener != null) {
            locationManager.removeUpdates(locationListener);
        }
    }
}
