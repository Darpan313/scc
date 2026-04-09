package com.stripe.scc.service;

import com.stripe.scc.model.Order;
import com.stripe.scc.model.Product;
import com.stripe.scc.model.Tier;
import com.stripe.scc.model.promotions.Promotion;
import com.stripe.scc.model.promotions.order.OrderPromotion;
import com.stripe.scc.model.promotions.product.FlatPromotion;
import com.stripe.scc.model.promotions.product.PercentPromotion;

import java.util.List;
import java.util.Map;

public class OrderProcessor {
    public String execute(Order order){
        long total = 0L;
        for(Map.Entry<String, Integer> entry:order.getOrderLine().entrySet()) {
            long productCost = calculateTieredCost(entry.getKey(), entry.getValue());
            productCost = applyProductPromos(order, entry.getKey(), productCost);
            total+=productCost;
        }
        total = applyOrderPromos(order, total);
        total = applyCombinedShippingDiscount(order, total);
        return order.getOrderId() + "," + total;
    }

    private long calculateTieredCost(String productName, int quantity){
        long cost = 0L;
        List<Tier> productsCostTier = Product.getProductInstance(productName).getCostTiers();
        for(int i=0; i<productsCostTier.size(); i++){
            Tier tier = productsCostTier.get(i);
            int allowedQuantities = tier.getEnd() - tier.getStart() + 1;
            int quantityApplied = Math.min(allowedQuantities,quantity);
            quantity -= quantityApplied;
            cost+=quantityApplied*tier.getCost();
        }
        return cost;
    }

    private long applyProductPromos(Order order, String productName, long total) {
        if(order.getPromoCode() != null) {
            Promotion promotion = Promotion.availablePromotions.get(order.getPromoCode());
            if(promotion instanceof FlatPromotion flat && flat.getProductName().equals(productName)) {
                total = Math.max(total-flat.getAmount(), 0);
            }
            else if(promotion instanceof PercentPromotion pct && pct.getProductName().equals(productName)) {
                total = total - (long) Math.floor(total * pct.getPercentage() / 100.0);
            }
        }
        return total;
    }

    private long applyOrderPromos(Order order, long total){
        if(order.getPromoCode() != null) {
            Promotion promotion = Promotion.availablePromotions.get(order.getPromoCode());
            if(promotion instanceof OrderPromotion odp) {
                total = total - (long) Math.floor(total * odp.getPercentage() / 100.0);
            }
        }
        return total;
    }

    private long applyCombinedShippingDiscount(Order order, long total) {
        if(order.getOrderLine().size()>=3){
            return total - (long) Math.floor(total * 0.1);
        }
        return total;
    }
}
