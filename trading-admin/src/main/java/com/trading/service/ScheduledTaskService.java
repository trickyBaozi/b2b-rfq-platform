package com.trading.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.trading.entity.RfqQuote;
import com.trading.entity.RfqRequest;
import com.trading.enums.QuoteStatus;
import com.trading.enums.RfqStatus;
import com.trading.mapper.RfqQuoteMapper;
import com.trading.mapper.RfqRequestMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 定时任务 - 处理过期询价单和报价单
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ScheduledTaskService {

    private final RfqRequestMapper rfqRequestMapper;
    private final RfqQuoteMapper quoteMapper;

    /**
     * 每小时检查一次过期记录
     */
    @Scheduled(fixedRate = 3600000)
    public void expireStaleRecords() {
        LocalDateTime now = LocalDateTime.now();
        int expiredRfqs = 0;
        int expiredQuotes = 0;

        // Expire stale RFQs
        List<RfqRequest> staleRfqs = rfqRequestMapper.selectList(
                new LambdaQueryWrapper<RfqRequest>()
                        .eq(RfqRequest::getStatus, RfqStatus.SENT.name())
                        .lt(RfqRequest::getValidUntil, now));
        for (RfqRequest rfq : staleRfqs) {
            rfq.setStatus(RfqStatus.EXPIRED.name());
            rfqRequestMapper.updateById(rfq);
            expiredRfqs++;
        }

        // Expire stale quotes
        List<RfqQuote> staleQuotes = quoteMapper.selectList(
                new LambdaQueryWrapper<RfqQuote>()
                        .eq(RfqQuote::getStatus, QuoteStatus.SENT.name())
                        .lt(RfqQuote::getValidUntil, now));
        for (RfqQuote quote : staleQuotes) {
            quote.setStatus(QuoteStatus.EXPIRED.name());
            quoteMapper.updateById(quote);
            expiredQuotes++;
        }

        if (expiredRfqs > 0 || expiredQuotes > 0) {
            log.info("过期处理完成: 询价单{}个, 报价单{}个", expiredRfqs, expiredQuotes);
        }
    }
}
