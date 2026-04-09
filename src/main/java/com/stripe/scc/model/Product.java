package com.stripe.scc.model;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Product {
    private static final Map<String, Product> productInstances = new HashMap<>();

    private String name;
    List<Tier> costTiers;

    public Product(String name, List<Tier> costTiers) {
        this.name = name;
        this.costTiers = costTiers;
    }

    public String getName() {
        return name;
    }

    public List<Tier> getCostTiers() {
        return costTiers;
    }

    public void setName(String name) {
        this.name = name;
    }

    public static Product createProductInstance(String name, List<Tier> costTiers){
        Product product = new Product(name, costTiers);
        productInstances.put(name, product);
        return product;
    }

    public static Product getProductInstance(String productName) {
        return productInstances.get(productName);
    }
}
