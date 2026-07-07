package com.trading.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.trading.dto.QuoteDTO;
import com.trading.dto.QuoteQueryDTO;
import com.trading.dto.RejectRequest;
import com.trading.entity.RfqQuote;
import com.trading.service.QuoteService;
import com.trading.vo.ApiResponse;
import com.trading.vo.PageResult;
import com.trading.vo.QuoteDetailVO;
import com.trading.vo.QuoteListVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class QuoteController {

    private final QuoteService quoteService;

    @PostMapping("/api/v1/rfq/{rfqId}/quote")
    public ApiResponse<RfqQuote> createQuoteForRfq(@PathVariable Long rfqId, @Valid @RequestBody QuoteDTO dto) {
        RfqQuote quote = quoteService.createQuoteForRfq(rfqId, dto);
        return ApiResponse.success("报价成功", quote);
    }

    @PostMapping("/api/v1/quote/proactive")
    public ApiResponse<RfqQuote> createProactiveQuote(@Valid @RequestBody QuoteDTO dto) {
        RfqQuote quote = quoteService.createProactiveQuote(dto);
        return ApiResponse.success("主动报价创建成功", quote);
    }

    @GetMapping("/api/v1/quote/my")
    public ApiResponse<PageResult<QuoteListVO>> myQuoteList(QuoteQueryDTO query) {
        IPage<QuoteListVO> page = quoteService.getMyQuoteList(query);
        return ApiResponse.success(PageResult.of(page));
    }

    @GetMapping("/api/v1/quote/{id}")
    public ApiResponse<QuoteDetailVO> detail(@PathVariable Long id) {
        QuoteDetailVO vo = quoteService.getQuoteDetail(id);
        return ApiResponse.success(vo);
    }

    @PutMapping("/api/v1/quote/{id}")
    public ApiResponse<Void> update(@PathVariable Long id, @Valid @RequestBody QuoteDTO dto) {
        quoteService.updateQuote(id, dto);
        return ApiResponse.success("更新成功", null);
    }

    @PostMapping("/api/v1/quote/{id}/send")
    public ApiResponse<Void> send(@PathVariable Long id) {
        quoteService.sendQuote(id);
        return ApiResponse.success("发送成功", null);
    }

    @DeleteMapping("/api/v1/quote/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        quoteService.deleteQuote(id);
        return ApiResponse.success("删除成功", null);
    }

    @PostMapping("/api/v1/quote/{id}/accept")
    public ApiResponse<Void> accept(@PathVariable Long id) {
        quoteService.acceptQuote(id);
        return ApiResponse.success("报价已接受", null);
    }

    @PostMapping("/api/v1/quote/{id}/reject")
    public ApiResponse<Void> reject(@PathVariable Long id, @RequestBody RejectRequest request) {
        quoteService.rejectQuote(id, request);
        return ApiResponse.success("报价已拒绝", null);
    }
}
