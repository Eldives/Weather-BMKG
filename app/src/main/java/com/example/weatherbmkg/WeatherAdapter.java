package com.example.weatherbmkg;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.weatherbmkg.WeatherResponse;

import java.util.List;

public class WeatherAdapter extends RecyclerView.Adapter<WeatherAdapter.ViewHolder> {
    private final List<WeatherResponse.Cuaca> listCuaca;

    public WeatherAdapter(List<WeatherResponse.Cuaca> listCuaca) {
        this.listCuaca = listCuaca;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cuaca, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        WeatherResponse.Cuaca cuaca = listCuaca.get(position);
        holder.tvWaktu.setText(cuaca.getLocalDatetime());
        holder.tvDeskripsi.setText(cuaca.getWeatherDesc());
        holder.tvSuhu.setText(cuaca.getSuhu() + "°C");
        holder.tvKelembapan.setText("Lembap: " + cuaca.getKelembapan() + "%");
    }

    @Override
    public int getItemCount() {
        return listCuaca != null ? listCuaca.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvWaktu, tvDeskripsi, tvSuhu, tvKelembapan;

        ViewHolder(View itemView) {
            super(itemView);
            tvWaktu = itemView.findViewById(R.id.tvWaktu);
            tvDeskripsi = itemView.findViewById(R.id.tvDeskripsi);
            tvSuhu = itemView.findViewById(R.id.tvSuhu);
            tvKelembapan = itemView.findViewById(R.id.tvKelembapan);
        }
    }
}