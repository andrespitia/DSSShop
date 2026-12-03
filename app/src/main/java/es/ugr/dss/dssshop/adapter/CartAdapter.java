package es.ugr.dss.dssshop.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import es.ugr.dss.dssshop.R;
import es.ugr.dss.dssshop.model.OrderItem;
import es.ugr.dss.dssshop.model.ShoppingCart;

/**lista del carrito con botones −, + y quitar. */
public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {


    public interface OnCartChangedListener {
        void onCartChanged();
    }

    private final ShoppingCart cart;
    private final OnCartChangedListener listener;
    private final List<OrderItem> items = new ArrayList<>();

    public CartAdapter(ShoppingCart cart, OnCartChangedListener listener) {
        this.cart = cart;
        this.listener = listener;
        refresh();
    }


    public void refresh() {
        items.clear();
        items.addAll(cart.getItems());
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cart, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        OrderItem item = items.get(position);
        Long id = item.getProduct().getId();

        holder.txtName.setText(item.getProduct().getName());
        holder.txtDetail.setText(String.format(Locale.getDefault(),
                "%.2f € × %d = %.2f €",
                item.getProduct().getPrice(), item.getQuantity(), item.getSubtotal()));
        holder.txtQuantity.setText(String.valueOf(item.getQuantity()));

        holder.btnPlus.setOnClickListener(v -> {
            if (!cart.increase(id)) {
                Toast.makeText(v.getContext(), "No hay más stock de este producto",
                        Toast.LENGTH_SHORT).show();
            }
            changed();
        });
        holder.btnMinus.setOnClickListener(v -> {
            cart.decrease(id);
            changed();
        });
        holder.btnRemove.setOnClickListener(v -> {
            cart.remove(id);
            changed();
        });
    }

    private void changed() {
        refresh();
        listener.onCartChanged();
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class CartViewHolder extends RecyclerView.ViewHolder {
        final TextView txtName, txtDetail, txtQuantity;
        final Button btnMinus, btnPlus, btnRemove;

        CartViewHolder(@NonNull View itemView) {
            super(itemView);
            txtName = itemView.findViewById(R.id.txtCartName);
            txtDetail = itemView.findViewById(R.id.txtCartDetail);
            txtQuantity = itemView.findViewById(R.id.txtQuantity);
            btnMinus = itemView.findViewById(R.id.btnMinus);
            btnPlus = itemView.findViewById(R.id.btnPlus);
            btnRemove = itemView.findViewById(R.id.btnRemove);
        }
    }
}