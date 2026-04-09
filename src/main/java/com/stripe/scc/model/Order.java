package com.stripe.scc.model;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class Order {
    private static final Map<String, Order> orderInstances = new LinkedHashMap<>();
    String orderId;
    int quantity;
    String promoCode;
    Map<String, Integer> orderLine;

    public Order(String orderId, int quantity, String promoCode) {
        this.orderId = orderId;
        this.quantity = quantity;
        this.promoCode = promoCode;
        orderLine = new HashMap<>();
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public Map<String, Integer> getOrderLine() {
        return orderLine;
    }

    public void setOrderLine(Map<String, Integer> orderLine) {
        this.orderLine = orderLine;
    }

    public String getPromoCode() {
        return promoCode;
    }

    public void setPromoCode(String promoCode) {
        this.promoCode = promoCode;
    }

    public static Order createOrderInstance(String orderId, int quantity, String promoCode){
        Order order = new Order(orderId, quantity, promoCode);
        orderInstances.put(orderId, order);
        return order;
    }

    public static Map<String, Order> getAllOrderInstances() {
        return orderInstances;
    }

    public static Order getOrderInstance(String orderName){
        return orderInstances.get(orderName);
    }

}
