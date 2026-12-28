package com.back.boundedContext.cash.app.useCase;

import com.back.boundedContext.cash.app.CashSupport;
import com.back.boundedContext.cash.domain.CashLog;
import com.back.boundedContext.cash.domain.Wallet;
import com.back.global.eventPublisher.EventPublisher;
import com.back.shared.cash.event.CashOrderPaymentFailedEvent;
import com.back.shared.cash.event.CashOrderPaymentSucceededEvent;
import com.back.shared.market.dto.OrderDto;
import com.back.shared.market.event.MarketOrderPaymentRequestedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CashCompleteOrderPaymentUseCase {
    private final CashSupport cashSupport;
    private final EventPublisher eventPublisher;

    public void completeOrderPayment(OrderDto order, long pgPaymentAmount) {
        Wallet customerWallet = cashSupport.findWalletByHolderId(order.getCustomerId()).get();
        Wallet holdingWallet = cashSupport.findHoldingWallet().get();

        //36강에서 더 다룸. 충전이 요청됐을 때.
        if (pgPaymentAmount > 0) {
            customerWallet.credit(
                    pgPaymentAmount, //충전되는 금액
                    CashLog.EventType.충전__PG결제_토스페이먼츠,
                    order.getModelTypeCode(),
                    order.getId()
            );
        }

        boolean canPay = customerWallet.getBalance() >= order.getSalePrice();

        if (canPay) {
            //구매자 지갑에서 출금
            customerWallet.debit(
                    order.getSalePrice(),
                    CashLog.EventType.사용__주문결제,
                    order.getModelTypeCode(),
                    order.getId()
            );
            //홀딩 지갑에 입금
            holdingWallet.credit(
                    order.getSalePrice(),
                    CashLog.EventType.임시보관__주문결제,
                    order.getModelTypeCode(),
                    order.getId()
            );

            eventPublisher.publish(
                    new CashOrderPaymentSucceededEvent(
                            order,
                            pgPaymentAmount
                    )
            );
        } else { //아까 결제 잔액이 0보다 클 때, 충전은 됐지만 예치금 부족으로 처리.
            eventPublisher.publish(
                    new CashOrderPaymentFailedEvent(
                            "400-1",
                            "충전은 완료했지만 %d번 주문을 결제완료처리를 하기에는 예치금이 부족합니다.".formatted(order.getId()),
                            order,
                            pgPaymentAmount,
                            //수정 전
                            // 충전된 금액 - 구매자 지갑 잔액
                            // event.getPgPaymentAmount() - customerWallet.getBalance()
                            //수정 후
                            // 결제되어야하는 판매 가격 - 구매자 지갑 잔액 = 부족한 금액 (shortFallAmount)
                            order.getSalePrice() - customerWallet.getBalance()
                    )
            );
        }
    }
}
