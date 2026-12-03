package es.ugr.dss.dssshop.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import es.ugr.dss.dssshop.R;
import es.ugr.dss.dssshop.model.Product;


public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    /**aciion de añadir al carrito*/
    public interface OnAddToCartListener {
        void onAddToCart(Product product);
    }

    private final List<Product> products = new ArrayList<>();
    private final OnAddToCartListener listener;

    public ProductAdapter(OnAddToCartListener listener) {
        this.listener = listener;
    }


    public void setProducts(List<Product> newProducts) {
        products.clear();
        products.addAll(newProducts);
        notifyDataSetChanged();
    }


    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }


    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product p = products.get(position);

        holder.txtName.setText(p.getName());
        holder.txtPrice.setText(String.format(Locale.getDefault(), "%.2f €", p.getPrice()));
        holder.txtDescription.setText(p.getDescription() == null ? "" : p.getDescription());

        if (p.getStock() > 0) {
            holder.txtStock.setText(p.getStock() + " unidades disponibles");
            holder.btnAddToCart.setEnabled(true);
        } else {
            holder.txtStock.setText("Sin stock");
            holder.btnAddToCart.setEnabled(false);
        }

        holder.btnAddToCart.setOnClickListener(v -> listener.onAddToCart(p));
    }

    @Override
    public int getItemCount() {
        return products.size();
    }


    static class ProductViewHolder extends RecyclerView.ViewHolder {

        final TextView txtName, txtPrice, txtDescription, txtStock;
        final Button btnAddToCart;

        ProductViewHolder(@NonNull View itemView) {
            super(itemView);

            txtName = itemView.findViewById(R.id.txtName);
            txtPrice = itemView.findViewById(R.id.txtPrice);
            txtDescription = itemView.findViewById(R.id.txtDescription);
            txtStock = itemView.findViewById(R.id.txtStock);
            btnAddToCart = itemView.findViewById(R.id.btnAddToCart);
        }
    }
}