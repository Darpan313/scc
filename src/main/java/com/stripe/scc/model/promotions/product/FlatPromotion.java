package com.stripe.scc.model.promotions.product;

import com.stripe.scc.model.promotions.PromotionType;

public class FlatPromotion extends ProductPromotion {
    PromotionType promotionType;
    int amount;

    public FlatPromotion(String promoCode, String productName, int amount) {
        super(promoCode, productName);
        this.promotionType = PromotionType.FLAT;
        this.amount = amount;
    }

    public PromotionType getPromotionType() {
        return promotionType;
    }

    public int getAmount() {
        return amount;
    }
}
