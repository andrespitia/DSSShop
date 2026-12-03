package es.ugr.dss.dssshop.model;

import java.util.List;

public class OrderResponse {
        private Long id;
        private String username;
        private String createdAt;
        private String status;
        private double total;
        private List<Line> lines;

        public Long getId() { return id; }
        public String getUsername() { return username; }
        public String getCreatedAt() { return createdAt; }
        public String getStatus() { return status; }
        public double getTotal() { return total; }
        public List<Line> getLines() { return lines; }

        public static class Line {
            private String productName;
            private double unitPrice;
            private int quantity;

            public String getProductName() { return productName; }
            public double getUnitPrice() { return unitPrice; }
            public int getQuantity() { return quantity; }
        }
    }

