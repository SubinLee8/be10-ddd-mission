package com.back.boundedContext.market.domain;

import com.back.global.jpa.entity.BaseIdAndTime;
import com.back.shared.market.dto.OrderItemDto;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

import static jakarta.persistence.FetchType.LAZY;

@Entity
@Table(name = "MARKET_ORDER_ITEM")
@NoArgsConstructor
@Getter
public class OrderItem extends BaseIdAndTime {
    @ManyToOne(fetch = LAZY)
    private Order order;

    @ManyToOne(fetch = LAZY)
    private Product product;

    private String productName;

    private long price;

    private long salePrice;

    private double payoutRate = MarketPolicy.PRODUCT_PAYOUT_RATE;

    public OrderItem(Order order, Product product, String productName, long price, long salePrice) {
        this.order = order;
        this.product = product;
        this.productName = productName;
        this.price = price;
        this.salePrice = salePrice;
    }

    public OrderItemDto toDto() {
        return new OrderItemDto(
                getId(),
                getCreateDate(),
                getModifyDate(),
                order.getId(),
                order.getBuyer().getId(),
                order.getBuyer().getNickname(),
                product.getSeller().getId(),
                product.getSeller().getNickname(),
                product.getId(),
                productName,
                price,
                salePrice,
                payoutRate,
                getPayoutFee(),
                getSalePriceWithoutFee()
        );
    }
    //실제 판매가격, 정산비율로 실제 시스템이 정산받을 가격을 구한다.
    public long getPayoutFee() {
        return MarketPolicy.calculatePayoutFee(getSalePrice(), getPayoutRate());
    }
    //실제 판매가격, 정산비율로 실제 판매자가 정산받을 가격을 구한다.
    public long getSalePriceWithoutFee() {
        return MarketPolicy.calculateSalePriceWithoutFee(getSalePrice(), getPayoutRate());
    }
}
