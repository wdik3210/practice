package com.example.sto.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import com.example.sto.R;
import com.example.sto.models.Service;
import java.util.ArrayList;

public class ServiceAdapter extends ArrayAdapter<Service> {

    private final Context context;
    private final ArrayList<Service> services;
    private boolean isEditMode = false;

    public ServiceAdapter(Context context, ArrayList<Service> services) {
        super(context, 0, services);
        this.context = context;
        this.services = services;
    }

    // Добавлен недостающий метод
    public void setEditMode(boolean editMode) {
        this.isEditMode = editMode;
        notifyDataSetChanged();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_service, parent, false);
        }

        Service service = services.get(position);
        TextView tvName = convertView.findViewById(R.id.tvServiceName);
        TextView tvPrice = convertView.findViewById(R.id.tvServicePrice);

        if (service != null) {
            tvName.setText(service.getName());
            tvPrice.setText(service.getPrice() + " ₽");
        }

        // Визуальная индикация режима
        convertView.setAlpha(isEditMode ? 1.0f : 0.8f);

        return convertView;
    }

    @Override
    public boolean isEnabled(int position) {
        return true; // Разрешаем клики, логика обработки в Activity
    }
}