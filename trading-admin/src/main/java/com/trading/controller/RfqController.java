package com.trading.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.trading.dto.CancelRequest;
import com.trading.dto.RfqQueryDTO;
import com.trading.dto.RfqRequestDTO;
import com.trading.entity.RfqRequest;
import com.trading.service.RfqService;
import com.trading.vo.ApiResponse;
import com.trading.vo.PageResult;
import com.trading.vo.QuoteListVO;
import com.trading.vo.RfqDetailVO;
import com.trading.vo.RfqListVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/rfq")
@RequiredArgsConstructor
public class RfqController {

    private final RfqService rfqService;

    @PostMapping
    public ApiResponse<RfqRequest> create(@Valid @RequestBody RfqRequestDTO dto) {
        RfqRequest rfq = rfqService.createRfq(dto);
        return ApiResponse.success("创建成功", rfq);
    }

    @PutMapping("/{id}")
    public ApiResponse<Void> update(@PathVariable Long id, @Valid @RequestBody RfqRequestDTO dto) {
        rfqService.updateRfq(id, dto);
        return ApiResponse.success("更新成功", null);
    }

    @GetMapping("/my")
    public ApiResponse<PageResult<RfqListVO>> myList(RfqQueryDTO query) {
        IPage<RfqListVO> page = rfqService.getMyRfqList(query);
        return ApiResponse.success(PageResult.of(page));
    }

    @GetMapping("/received")
    public ApiResponse<PageResult<RfqListVO>> receivedList(RfqQueryDTO query) {
        IPage<RfqListVO> page = rfqService.getReceivedRfqList(query);
        return ApiResponse.success(PageResult.of(page));
    }

    @GetMapping("/{id}")
    public ApiResponse<RfqDetailVO> detail(@PathVariable Long id) {
        RfqDetailVO vo = rfqService.getRfqDetail(id);
        return ApiResponse.success(vo);
    }

    @PostMapping("/{id}/send")
    public ApiResponse<Void> send(@PathVariable Long id) {
        rfqService.sendRfq(id);
        return ApiResponse.success("发送成功", null);
    }

    @PostMapping("/{id}/cancel")
    public ApiResponse<Void> cancel(@PathVariable Long id, @RequestBody CancelRequest request) {
        rfqService.cancelRfq(id, request);
        return ApiResponse.success("取消成功", null);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        rfqService.deleteRfq(id);
        return ApiResponse.success("删除成功", null);
    }

    @GetMapping("/{rfqId}/quotes")
    public ApiResponse<List<QuoteListVO>> quotes(@PathVariable Long rfqId) {
        List<QuoteListVO> list = rfqService.getQuotesForRfq(rfqId);
        return ApiResponse.success(list);
    }
}
