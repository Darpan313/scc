package com.stripe.scc.model.promotions.product;

import com.stripe.scc.model.promotions.Promotion;

public class ProductPromotion extends Promotion {
    String productName;

    public ProductPromotion(String promoCode, String productName) {
        super(promoCode);
        this.productName = productName;
    }

    public String getProductName() {
        return productName;
    }
}
