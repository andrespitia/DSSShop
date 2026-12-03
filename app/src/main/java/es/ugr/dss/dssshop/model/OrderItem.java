package es.ugr.dss.dssshop.model;


/**un producto y cuantas unidades quiere*/
public class OrderItem {

    private Product product;
    private int quantity;


    private OrderItem() {
    }

    public OrderItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct() { return product; }

    public int getQuantity() { return quantity; }

    public void setQuantity(int quantity) { this.quantity = quantity; }

    /**precio unitario × cantidad */
    public double getSubtotal() {
        return product.getPrice() * quantity;
    }
}