package com.example.weatherbmkg;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {
    private TextView tvLokasi;
    private ProgressBar progressBar;
    private RecyclerView rvCuaca;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvLokasi = findViewById(R.id.tvLokasi);
        progressBar = findViewById(R.id.progressBar);
        rvCuaca = findViewById(R.id.rvCuaca);
        rvCuaca.setLayoutManager(new LinearLayoutManager(this));

        // Ganti dengan kode wilayah adm4 sesuai daerah Anda
        ambilDataCuaca("00.00.00.0000");
    }

    private void ambilDataCuaca(String kodeAdm4) {
        progressBar.setVisibility(View.VISIBLE);

        RetrofitClient.getService(this).getPrakiraanCuaca(kodeAdm4).enqueue(new Callback<WeatherResponse>() {
            @Override
            public void onResponse(Call<WeatherResponse> call, Response<WeatherResponse> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    WeatherResponse data = response.body();

                    // Tampilkan nama lokasi
                    WeatherResponse.Lokasi lok = data.getLokasi();
                    tvLokasi.setText(lok.getDesa() + ", " + lok.getKecamatan() + "\n" + lok.getKotkab());

                    // Ratakan (flatten) list cuaca harian menjadi satu list
                    List<WeatherResponse.Cuaca> semuaJadwal = new ArrayList<>();
                    if (data.getData() != null && !data.getData().isEmpty()) {
                        for (List<WeatherResponse.Cuaca> hari : data.getData().get(0).getCuaca()) {
                            semuaJadwal.addAll(hari);
                        }
                    }

                    rvCuaca.setAdapter(new WeatherAdapter(semuaJadwal));
                } else {
                    Toast.makeText(MainActivity.this, "Gagal memuat data: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<WeatherResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(MainActivity.this, "Error koneksi: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}