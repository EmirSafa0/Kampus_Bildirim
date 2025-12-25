package com.safaemirr.kampusbildirimleri;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

/** Acil durum listesindeki verileri RecyclerView'a bağlayan adaptör sınıfı.*/
public class EmergencyAdapter
        extends RecyclerView.Adapter<EmergencyAdapter.ViewHolder> {

    Context context;
    ArrayList<Emergency> list;

    public EmergencyAdapter(Context context, ArrayList<Emergency> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        // Her bir satır için item_emergency tasarımını şişirelim (Inflate)
        View v = LayoutInflater.from(context)
                .inflate(R.layout.item_emergency, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder,
            int position
    ) {
        // Listeden ilgili pozisyondaki veriyi alalım
        Emergency ann = list.get(position);

        // UI elemanlarını model verileriyle dolduralım
        holder.txtTitle.setText(ann.getTitle());
        holder.txtDescription.setText(ann.getDescription());
        holder.txtDate.setText(ann.getDate());

        //  Kartın kendisine tıklandığında detay sayfasına yönlendir
        holder.itemView.setOnClickListener(v -> {
            Intent i = new Intent(
                    context,
                    EmergencyDetailActivity.class
            );
            i.putExtra("id", ann.getId()); // Detay sayfasında veriyi çekmek için ID gönderiyoruz
            context.startActivity(i);
        });
    }

    @Override
    public int getItemCount() {
        return list.size(); // Listenin toplam eleman sayısı
    }

    // Satır içerisindeki görsel bileşenleri tutan sınıf
    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView txtTitle, txtDescription, txtDate;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            // Item tasarımındaki bileşenleri bağlayalım
            txtTitle       = itemView.findViewById(R.id.txtTitle);
            txtDescription = itemView.findViewById(R.id.txtDescription);
            txtDate        = itemView.findViewById(R.id.txtDate);
        }
    }
}