package com.back.boundedContext.market.in;

import org.springframework.transaction.annotation.Transactional;
import com.back.boundedContext.market.app.MarketFacade;
import com.back.shared.market.dto.OrderItemDto;
import com.back.boundedContext.market.domain.OrderItem;
import com.back.boundedContext.market.domain.Order;
import com.back.global.exception.DomainException;
import com.back.global.dto.RsData;
import com.back.shared.cash.out.CashApiClient;
import com.back.shared.market.out.TossPaymentsService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/market/orders")
@RequiredArgsConstructor
public class ApiV1OrderController {
    private final MarketFacade marketFacade;
    private final TossPaymentsService tossPaymentsService;
    private final CashApiClient cashApiClient;

    public record ConfirmPaymentByTossPaymentsReqBody(
            @NotBlank String paymentKey,
            @NotBlank String orderId,
            @NotNull int amount
    ) {
    }

    @CrossOrigin(
            origins = {
                    "https://cdpn.io",
                    "https://codepen.io"
            },
            allowedHeaders = "*",
            methods = {RequestMethod.POST}
    )
    @PostMapping("/{id}/payment/confirm/by/tossPayments")
    public RsData<Void> confirmPaymentByTossPayments(
            @PathVariable int id,
            @Valid @RequestBody ConfirmPaymentByTossPaymentsReqBody reqBody
    ) {
        Order order = marketFacade.findOrderById(id).get();

        if (order.isCanceled())
            throw new DomainException("400-1", "이미 취소된 주문입니다.");

        if (order.isPaymentInProgress())
            throw new DomainException("400-2", "이미 결제 진행중인 주문입니다.");

        if (order.isPaid())
            throw new DomainException("400-3", "이미 결제된 주문입니다.");

        //결제 신청 전 캐쉬API로 지갑 잔액 확인
        // 마켓모듈과 캐쉬모듈의 약한 결합이 있음. 큰 문제가 되지 않아 냅둔다.
        long walletBalance = cashApiClient.getBalanceByHolderId(order.getBuyer().getId());
        //잔액+pg결제 금액으로 결제 가능한지 확인
        if (order.getSalePrice() > walletBalance + reqBody.amount())
            throw new DomainException("400-4", "결제를 완료하기에 결제 금액이 부족합니다.");

        if (order.getId() != Integer.parseInt(reqBody.orderId.split("-", 3)[1]))
            throw new DomainException("400-5", "주문번호가 일치하지 않습니다.");

        tossPaymentsService.confirmCardPayment(
                reqBody.paymentKey(),
                reqBody.orderId(),
                reqBody.amount()
        );
        //Order의 멤버 필드는 lazy이기 때문에 나중에 필요할 때 가져오므로 비어있음.
        //이를 해결하기 위해 requestPayment() 수정함.
        marketFacade.requestPayment(order, reqBody.amount());

        return new RsData<>("202-1", "결제 프로세스가 시작되었습니다.");
    }

    @GetMapping("/{id}/items")
    @Transactional(readOnly = true)
    public List<OrderItemDto> getItems(@PathVariable int id) {
        return marketFacade
                .findOrderById(id)
                .get()
                .getItems()
                .stream()
                .map(OrderItem::toDto)
                .toList();
    }
}
