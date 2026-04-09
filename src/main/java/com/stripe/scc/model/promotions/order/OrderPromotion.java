package com.stripe.scc.model.promotions.order;

import com.stripe.scc.model.promotions.Promotion;
import com.stripe.scc.model.promotions.PromotionType;

public class OrderPromotion extends Promotion {
    PromotionType promotionType;
    int percentage;

    public OrderPromotion(String promoCode, int percentage) {
        super(promoCode);
        this.promotionType = PromotionType.ORDER_PERCENT;
        this.percentage = percentage;
    }

    public PromotionType getPromotionType() {
        return promotionType;
    }

    public int getPercentage() {
        return percentage;
    }
}
