package es.ugr.dss.dssshop.model;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


public class ShoppingCart {

    private static final String PREFS_NAME = "dssshop_cart";
    private static final String KEY_ITEMS = "items";

    private static ShoppingCart instance;

    private final SharedPreferences prefs;
    private final Gson gson = new Gson();
    private final List<OrderItem> items;

    private ShoppingCart(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        items = load();
    }


    public static synchronized ShoppingCart getInstance(Context context) {
        if (instance == null) {
            instance = new ShoppingCart(context);
        }
        return instance;
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }


    public boolean add(Product product) {
        OrderItem item = find(product.getId());
        int current = item == null ? 0 : item.getQuantity();
        if (current + 1 > product.getStock()) {
            return false;
        }
        if (item == null) {
            items.add(new OrderItem(product, 1));
        } else {
            item.setQuantity(current + 1);
        }
        save();
        return true;
    }


    public boolean increase(Long productId) {
        OrderItem item = find(productId);
        return item != null && add(item.getProduct());
    }


    public void decrease(Long productId) {
        OrderItem item = find(productId);
        if (item == null) {
            return;
        }
        if (item.getQuantity() <= 1) {
            items.remove(item);
        } else {
            item.setQuantity(item.getQuantity() - 1);
        }
        save();
    }


    public void remove(Long productId) {
        items.removeIf(i -> i.getProduct().getId().equals(productId));
        save();
    }


    public void clear() {
        items.clear();
        save();
    }


    public int getCount() {
        int count = 0;
        for (OrderItem i : items) {
            count += i.getQuantity();
        }
        return count;
    }


    public double getTotal() {
        double total = 0;
        for (OrderItem i : items) {
            total += i.getSubtotal();
        }
        return total;
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    private OrderItem find(Long productId) {
        for (OrderItem i : items) {
            if (i.getProduct().getId().equals(productId)) {
                return i;
            }
        }
        return null;
    }


    private void save() {
        prefs.edit().putString(KEY_ITEMS, gson.toJson(items)).apply();
    }


    private List<OrderItem> load() {
        String json = prefs.getString(KEY_ITEMS, null);
        if (json == null) {
            return new ArrayList<>();
        }
        Type type = new TypeToken<ArrayList<OrderItem>>() { }.getType();
        List<OrderItem> saved = gson.fromJson(json, type);
        return saved == null ? new ArrayList<>() : new ArrayList<>(saved);
    }
}