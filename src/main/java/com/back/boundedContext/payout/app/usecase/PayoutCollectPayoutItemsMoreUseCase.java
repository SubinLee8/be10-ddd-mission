package com.back.boundedContext.payout.app.usecase;

import com.back.boundedContext.payout.domain.*;
import com.back.boundedContext.payout.out.PayoutCandidateItemRepository;
import com.back.boundedContext.payout.out.PayoutRepository;
import com.back.global.dto.RsData;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PayoutCollectPayoutItemsMoreUseCase {
    private final PayoutRepository payoutRepository;
    private final PayoutCandidateItemRepository payoutCandidateItemRepository;


    public RsData<Integer> collectPayoutItemsMore(int limit) {
        //개수만큼 가져온 정산후보 아이템 리스트
        List<PayoutCandidateItem> payoutReadyCandidateItems = findPayoutReadyCandidateItems(limit);

        if (payoutReadyCandidateItems.isEmpty())
            return new RsData<>("200-1", "더 이상 정산에 추가할 항목이 없습니다.", 0);

        payoutReadyCandidateItems.stream()
                //정산받을 payee별로 그룹핑.
                .collect(Collectors.groupingBy(PayoutCandidateItem::getPayee))
                .forEach((payee, candidateItems) -> {
                    //정산 받을 멤버의 정산서를 찾아옴.
                    Payout payout = findActiveByPayee(payee).get();

                    //정산처리.
                    //정산후보 아이템PayoutCandidateItem -> 정산아이템 PayoutItem
                    candidateItems.forEach(item -> {
                        //정산처리. (정산아이템에 @Transactional로 저장)
                        PayoutItem payoutItem = payout.addItem(
                                item.getEventType(),
                                item.getRelTypeCode(),
                                item.getRelId(),
                                item.getPaymentDate(),
                                item.getPayer(),
                                item.getPayee(),
                                item.getAmount()
                        );
                        //후보가 정산처리됐음을 알리기 위해 @Setter로 직접 넣는다.
                        item.setPayoutItem(payoutItem);
                    });
                });


        return new RsData<>(
                "201-1",
                "%d건의 정산데이터가 생성되었습니다.".formatted(payoutReadyCandidateItems.size()),
                payoutReadyCandidateItems.size()
        );
    }

    private List<PayoutCandidateItem> findPayoutReadyCandidateItems(int limit) {
        //현재 시간으로부터 14일 전을 계산해서 정산 기준 날짜을 저장.
        LocalDateTime daysAgo = LocalDateTime
                .now()
                .minusDays(PayoutPolicy.PAYOUT_READY_WAITING_DAYS)
                .toLocalDate()
                .atStartOfDay();
        //정산 기준 날짜 이전에 결제된 정산후보 아이템들을 limit 개수만큼 가져온다.
        return payoutCandidateItemRepository.findByPayoutItemIsNullAndPaymentDateBeforeOrderByPayeeAscIdAsc(
                daysAgo,
                PageRequest.of(0, limit)
        );
    }

    private Optional<Payout> findActiveByPayee(PayoutMember payee) {
        return payoutRepository.findByPayeeAndPayoutDateIsNull(payee);
    }
}
