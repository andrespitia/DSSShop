package es.ugr.dss.dssshop.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import es.ugr.dss.dssshop.R;
import es.ugr.dss.dssshop.model.Product;


public class AdminProductAdapter extends RecyclerView.Adapter<AdminProductAdapter.Holder> {

    public interface OnDeleteListener {
        void onDelete(Product product);
    }

    private final List<Product> products = new ArrayList<>();
    private final OnDeleteListener listener;

    public AdminProductAdapter(OnDeleteListener listener) {
        this.listener = listener;
    }

    public void setProducts(List<Product> newProducts) {
        products.clear();
        products.addAll(newProducts);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_product, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        Product p = products.get(position);
        h.txtName.setText(p.getName());
        h.txtDetail.setText(String.format(Locale.getDefault(),
                "%.2f € · stock %d · id %d", p.getPrice(), p.getStock(), p.getId()));
        h.btnDelete.setOnClickListener(v -> listener.onDelete(p));
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView txtName, txtDetail;
        final Button btnDelete;

        Holder(@NonNull View v) {
            super(v);
            txtName = v.findViewById(R.id.txtAdminName);
            txtDetail = v.findViewById(R.id.txtAdminDetail);
            btnDelete = v.findViewById(R.id.btnAdminDelete);
        }
    }
}