package com.wm.wm.service;

import com.wm.wm.dto.PaymentDelaySlabRequest;
import com.wm.wm.entity.Community;
import com.wm.wm.entity.PaymentDelaySlab;
import com.wm.wm.repository.CommunityRepository;
import com.wm.wm.repository.PaymentDelaySlabRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class PaymentDelaySlabService {

    private final PaymentDelaySlabRepository slabRepository;
    private final CommunityRepository communityRepository;

    public PaymentDelaySlabService(
            PaymentDelaySlabRepository slabRepository,
            CommunityRepository communityRepository
    ) {
        this.slabRepository = slabRepository;
        this.communityRepository = communityRepository;
    }

    public List<PaymentDelaySlab> getSlabs(Long communityId) {

        validateCommunity(communityId);

        return slabRepository
                .findByCommunityIdOrderByDelayDaysAsc(communityId);
    }

    @Transactional
    public List<PaymentDelaySlab> replaceSlabs(
            Long communityId,
            List<PaymentDelaySlabRequest> requests
    ) {

        Community community = validateCommunity(communityId);

        if (requests == null || requests.isEmpty()) {
            throw new RuntimeException(
                    "At least one payment delay slab is required"
            );
        }

        Set<Integer> delayDaysSet = new HashSet<>();

        for (PaymentDelaySlabRequest request : requests) {

            if (request.getCommunityId() == null ||
                    !communityId.equals(request.getCommunityId())) {

                throw new RuntimeException(
                        "Community mismatch"
                );
            }

            if (request.getDelayDays() == null ||
                    request.getDelayDays() < 0) {

                throw new RuntimeException(
                        "Delay days cannot be negative"
                );
            }

            if (request.getSurcharge() == null ||
                    request.getSurcharge()
                            .compareTo(BigDecimal.ZERO) < 0) {

                throw new RuntimeException(
                        "Surcharge cannot be negative"
                );
            }

            if (!delayDaysSet.add(request.getDelayDays())) {
                throw new RuntimeException(
                        "Duplicate delay days are not allowed"
                );
            }
        }

        slabRepository.deleteAllByCommunityId(communityId);

        for (PaymentDelaySlabRequest request : requests) {

            PaymentDelaySlab slab =
                    new PaymentDelaySlab();

            slab.setCommunity(community);
            slab.setDelayDays(request.getDelayDays());
            slab.setSurcharge(
                    request.getSurcharge()
            );

            slabRepository.save(slab);
        }

        return slabRepository
                .findByCommunityIdOrderByDelayDaysAsc(
                        communityId
                );
    }

    private Community validateCommunity(Long communityId) {

        if (communityId == null) {
            throw new RuntimeException(
                    "Community ID is required"
            );
        }

        return communityRepository
                .findById(communityId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Community not found"
                        )
                );
    }
}