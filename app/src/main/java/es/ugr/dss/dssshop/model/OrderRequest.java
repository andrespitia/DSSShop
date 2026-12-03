package es.ugr.dss.dssshop.model;
import java.util.ArrayList;
import java.util.List;

/** /api/orders*/
public class OrderRequest {

    private final List<Item> items = new ArrayList<>();

    /**hace el pedido con lo que tiene el carrito*/
    public static OrderRequest fromCart(ShoppingCart cart) {
        OrderRequest request = new OrderRequest();
        for (OrderItem ci : cart.getItems()) {
            request.items.add(new Item(ci.getProduct().getId(), ci.getQuantity()));
        }
        return request;
    }

    public static class Item {
        private final Long productId;
        private final int quantity;

        Item(Long productId, int quantity) {
            this.productId = productId;
            this.quantity = quantity;
        }
    }
}