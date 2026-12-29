package com.back.boundedContext.cash.app.useCase;

import com.back.boundedContext.cash.app.CashSupport;
import com.back.boundedContext.cash.domain.CashLog;
import com.back.boundedContext.cash.domain.Wallet;
import com.back.shared.payout.dto.PayoutDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CashCompletePayoutUseCase {
    private final CashSupport cashSupport;

    //정산 입금 처리.
    public void completePayout(PayoutDto payout) {
        Wallet holdingWallet = cashSupport.findHoldingWallet().get();
        Wallet payeeWallet = cashSupport.findWalletByHolderId(payout.getPayeeId()).get();
        //홀딩지갑에서 정산만큼 차감.
        holdingWallet.debit(
                payout.getAmount(),
                //홀딩지갑에서 빠져나가는 돈이 플랫폼에게 가는 수수료일때 / 판매자에게 갈 때 로그를 다르게 준다.
                payout.isPayeeSystem() ? CashLog.EventType.정산지급__상품판매_수수료 : CashLog.EventType.정산지급__상품판매_대금,
                payout.getModelTypeCode(),
                payout.getId()
        );
        //판매자or플랫폼 정산 수령
        payeeWallet.credit(
                payout.getAmount(),
                payout.isPayeeSystem() ? CashLog.EventType.정산수령__상품판매_수수료 : CashLog.EventType.정산수령__상품판매_대금,
                payout.getModelTypeCode(),
                payout.getId()
        );
    }
}
