package com.stripe.scc.model.promotions.product;

import com.stripe.scc.model.promotions.PromotionType;

public class PercentPromotion extends ProductPromotion {
    PromotionType promotionType;
    int percentage;

    public PercentPromotion(String promoCode, String productName, int percentage) {
        super(promoCode, productName);
        this.promotionType = PromotionType.PERCENT;
        this.percentage = percentage;
    }

    public PromotionType getPromotionType() {
        return promotionType;
    }

    public int getPercentage() {
        return percentage;
    }
}
