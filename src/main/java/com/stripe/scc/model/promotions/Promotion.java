package com.stripe.scc.model.promotions;

import com.stripe.scc.model.promotions.order.OrderPromotion;
import com.stripe.scc.model.promotions.product.FlatPromotion;
import com.stripe.scc.model.promotions.product.PercentPromotion;

import java.util.HashMap;
import java.util.Map;

public class Promotion {
    public static Map<String, Promotion> availablePromotions = new HashMap<>();

    private String promoCode;

    public Promotion(String promoCode) {
        this.promoCode = promoCode;
    }

    public static Promotion createPromotionInstance(String promoCode, PromotionType promotionType, String productName, int value){
        Promotion promotion = switch (promotionType) {
            case FLAT -> new FlatPromotion(promoCode, productName, value);
            case PERCENT -> new PercentPromotion(promoCode, productName, value);
            case ORDER_PERCENT -> new OrderPromotion(promoCode, value);
        };
        availablePromotions.put(promoCode, promotion);
        return promotion;
    }
}
