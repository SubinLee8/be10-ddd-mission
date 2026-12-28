package com.back.boundedContext.cash.app.useCase;

import com.back.boundedContext.cash.app.CashSupport;
import com.back.boundedContext.cash.domain.CashLog;
import com.back.boundedContext.cash.domain.Wallet;
import com.back.global.eventPublisher.EventPublisher;
import com.back.shared.cash.event.CashOrderPaymentFailedEvent;
import com.back.shared.cash.event.CashOrderPaymentSucceededEvent;
import com.back.shared.market.event.MarketOrderPaymentRequestedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CashCompleteOrderPaymentUseCase {
    private final CashSupport cashSupport;
    private final EventPublisher eventPublisher;

    public void handle(MarketOrderPaymentRequestedEvent event) {
        Wallet customerWallet = cashSupport.findWalletByHolderId(event.getOrder().getCustomerId()).get();
        Wallet holdingWallet = cashSupport.findHoldingWallet().get();

        //36강에서 더 다룸. 충전이 요청됐을 때.
        if (event.getPgPaymentAmount() > 0) {
            customerWallet.credit(
                    event.getPgPaymentAmount(), //충전되는 금액
                    CashLog.EventType.충전__PG결제_토스페이먼츠,
                    "Order",
                    event.getOrder().getId()
            );
        }

        boolean canPay = customerWallet.getBalance() >= event.getOrder().getSalePrice();

        if (canPay) {
            //구매자 지갑에서 출금
            customerWallet.debit(
                    event.getOrder().getSalePrice(),
                    CashLog.EventType.사용__주문결제,
                    "Order",
                    event.getOrder().getId()
            );
            //홀딩 지갑에 입금
            holdingWallet.credit(
                    event.getOrder().getSalePrice(),
                    CashLog.EventType.임시보관__주문결제,
                    "Order",
                    event.getOrder().getId()
            );

            eventPublisher.publish(
                    new CashOrderPaymentSucceededEvent(
                            event.getOrder(),
                            event.getPgPaymentAmount()
                    )
            );
        } else { //아까 결제 잔액이 0보다 클 때, 충전은 됐지만 예치금 부족으로 처리.
            eventPublisher.publish(
                    new CashOrderPaymentFailedEvent(
                            "400-1",
                            "충전은 완료했지만 %d번 주문을 결제완료처리를 하기에는 예치금이 부족합니다.".formatted(event.getOrder().getId()),
                            event.getOrder(),
                            event.getPgPaymentAmount(),
                            //수정 전
                            // 충전된 금액 - 구매자 지갑 잔액
                            // event.getPgPaymentAmount() - customerWallet.getBalance()
                            //수정 후
                            // 결제되어야하는 판매 가격 - 구매자 지갑 잔액 = 부족한 금액 (shortFallAmount)
                            event.getOrder().getSalePrice() - customerWallet.getBalance()
                    )
            );
        }
    }
}
