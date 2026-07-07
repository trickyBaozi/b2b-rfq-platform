package com.trading.util;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.trading.entity.RfqQuote;
import com.trading.entity.RfqRequest;
import com.trading.mapper.RfqQuoteMapper;
import com.trading.mapper.RfqRequestMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * 编号生成器 - 查询数据库当前最大编号，防止重启后重复
 */
@Component
@RequiredArgsConstructor
public class NoGenerator {

    private static final DateTimeFormatter DF = DateTimeFormatter.ofPattern("yyyyMMdd");
    private final RfqRequestMapper rfqRequestMapper;
    private final RfqQuoteMapper quoteMapper;

    public synchronized String generateRfqNo() {
        String today = LocalDate.now().format(DF);
        String prefix = "RFQ" + today;

        // Find max existing number for today
        RfqRequest last = rfqRequestMapper.selectOne(
                new LambdaQueryWrapper<RfqRequest>()
                        .likeRight(RfqRequest::getRfqNo, prefix)
                        .orderByDesc(RfqRequest::getRfqNo)
                        .last("LIMIT 1"));
        int seq = 1;
        if (last != null && last.getRfqNo().startsWith(prefix)) {
            try {
                seq = Integer.parseInt(last.getRfqNo().substring(prefix.length())) + 1;
            } catch (NumberFormatException ignored) {}
        }
        return prefix + String.format("%04d", seq);
    }

    public synchronized String generateQuoteNo() {
        String today = LocalDate.now().format(DF);
        String prefix = "QT" + today;

        RfqQuote last = quoteMapper.selectOne(
                new LambdaQueryWrapper<RfqQuote>()
                        .likeRight(RfqQuote::getQuoteNo, prefix)
                        .orderByDesc(RfqQuote::getQuoteNo)
                        .last("LIMIT 1"));
        int seq = 1;
        if (last != null && last.getQuoteNo().startsWith(prefix)) {
            try {
                seq = Integer.parseInt(last.getQuoteNo().substring(prefix.length())) + 1;
            } catch (NumberFormatException ignored) {}
        }
        return prefix + String.format("%04d", seq);
    }
}
