package com.stripe.scc;

import com.stripe.scc.model.Order;
import com.stripe.scc.model.Product;
import com.stripe.scc.model.Tier;
import com.stripe.scc.model.promotions.Promotion;
import com.stripe.scc.model.promotions.PromotionType;
import com.stripe.scc.service.OrderProcessor;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

@SpringBootApplication
public class SccApplication {

	public static void main(String[] args) {
		SpringApplication.run(SccApplication.class, args);
		Scanner sc = new Scanner(System.in);
		OrderProcessor orderProcessor = new OrderProcessor();

		int numberOfProducts = sc.nextInt();
		sc.nextLine();
		for(int i=0; i<numberOfProducts; i++){
			String product = sc.nextLine();
			String[] productComps = product.split(",");
			String productName = productComps[0];
			int numberOfTiers = Integer.parseInt(productComps[1]);
			List<Tier> costTiers = new ArrayList<>();
			for(int j=0; j<numberOfTiers; j++){
				String tierDetails = sc.nextLine();
				String[] tierDetailsComps = tierDetails.split(",");
				int start = Integer.parseInt(tierDetailsComps[0]);
				int end = tierDetailsComps[1].equals("*")? Integer.MAX_VALUE : Integer.parseInt(tierDetailsComps[1]);
				int cost = Integer.parseInt(tierDetailsComps[2]);
				costTiers.add(new Tier(start, end, cost));

			}
			Product.createProductInstance(productName, costTiers);
		}
		int numberOfPromotions = sc.nextInt();
		sc.nextLine();
		for(int i=0; i<numberOfPromotions; i++){
			String promotionDetails = sc.nextLine();
			String[] promotionDetailsComps = promotionDetails.split(",");
			String promoCode = promotionDetailsComps[0];
			PromotionType promotionType = PromotionType.valueOf(promotionDetailsComps[1]);
			switch (promotionType) {
				case FLAT, PERCENT -> Promotion.createPromotionInstance(promoCode, promotionType, promotionDetailsComps[2], Integer.parseInt(promotionDetailsComps[3]));
                case ORDER_PERCENT -> Promotion.createPromotionInstance(promoCode, promotionType, null, Integer.parseInt(promotionDetailsComps[2]));
			}
		}
		int numberOfOrders = sc.nextInt();
		sc.nextLine();
		for(int i=0; i<numberOfOrders; i++){
			String order = sc.nextLine();
			String[] orderComps = order.split(",");
			int numberOfOrderLine = Integer.parseInt(orderComps[1]);
			String promotionCode = orderComps.length > 2 ? orderComps[2] : null;
			Order.createOrderInstance(orderComps[0], Integer.parseInt(orderComps[1]), promotionCode);
			for(int j=0; j<numberOfOrderLine; j++){
				String orderLine = sc.nextLine();
				String[] orderLineComps = orderLine.split(",");
				String productName = orderLineComps[0];
				int quantity = Integer.parseInt(orderLineComps[1]);
				Map<String, Integer> ordersByProduct = Order.getOrderInstance(orderComps[0]).getOrderLine();
				ordersByProduct.put(productName, ordersByProduct.getOrDefault(productName,0)+quantity);
			}
		}

		//process
		for(Map.Entry<String, Order> entry : Order.getAllOrderInstances().entrySet()){
			System.out.println(orderProcessor.execute(entry.getValue()));
		}
	}

}
