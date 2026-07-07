package com.trading.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.trading.dto.QuoteDTO;
import com.trading.dto.QuoteQueryDTO;
import com.trading.dto.RejectRequest;
import com.trading.entity.*;
import com.trading.enums.QuoteStatus;
import com.trading.enums.QuoteType;
import com.trading.enums.RfqStatus;
import com.trading.exception.BusinessException;
import com.trading.mapper.*;
import com.trading.security.SecurityUtils;
import com.trading.util.NoGenerator;
import com.trading.vo.QuoteDetailVO;
import com.trading.vo.QuoteListVO;
import com.trading.vo.RfqDetailVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class QuoteService {

    private final RfqQuoteMapper quoteMapper;
    private final RfqRequestMapper rfqRequestMapper;
    private final RfqRequestRecipientMapper recipientMapper;
    private final RfqAttachmentMapper attachmentMapper;
    private final ProductInfoMapper productInfoMapper;
    private final CompanyInfoMapper companyInfoMapper;
    private final SysUserMapper sysUserMapper;
    private final NoGenerator noGenerator;

    @Transactional
    public RfqQuote createQuoteForRfq(Long rfqId, QuoteDTO dto) {
        Long userId = SecurityUtils.getCurrentUserId();
        Long companyId = SecurityUtils.getCurrentCompanyId();

        if (!"SELLER".equals(SecurityUtils.getCurrentUserType())) {
            throw new BusinessException(403, "只有供应方可以创建报价");
        }

        RfqRequest rfq = rfqRequestMapper.selectById(rfqId);
        if (rfq == null) throw new BusinessException("询价单不存在");
        if (!RfqStatus.SENT.name().equals(rfq.getStatus())) {
            throw new BusinessException("该询价单当前不可报价");
        }

        // Check not already quoted
        Long existingCount = quoteMapper.selectCount(
                new LambdaQueryWrapper<RfqQuote>()
                        .eq(RfqQuote::getRfqId, rfqId)
                        .eq(RfqQuote::getSupplierId, userId)
                        .in(RfqQuote::getStatus, "DRAFT", "SENT"));
        if (existingCount > 0) {
            throw new BusinessException("您已对该询价单进行过报价");
        }

        validateQuoteDTO(dto);

        RfqQuote quote = new RfqQuote();
        quote.setQuoteNo(noGenerator.generateQuoteNo());
        quote.setQuoteType(QuoteType.RFQ_RESPONSE.name());
        quote.setRfqId(rfqId);
        quote.setSupplierId(userId);
        quote.setSupplierCompanyId(companyId);
        quote.setBuyerId(rfq.getBuyerId());
        quote.setBuyerCompanyId(rfq.getBuyerCompanyId());
        fillQuoteFields(quote, dto);
        quote.setStatus(QuoteStatus.DRAFT.name());
        quoteMapper.insert(quote);

        // Link attachments to this quote
        linkAttachments(dto.getAttachmentIds(), quote.getId());

        return quote;
    }

    @Transactional
    public RfqQuote createProactiveQuote(QuoteDTO dto) {
        Long userId = SecurityUtils.getCurrentUserId();
        Long companyId = SecurityUtils.getCurrentCompanyId();

        if (!"SELLER".equals(SecurityUtils.getCurrentUserType())) {
            throw new BusinessException(403, "只有供应方可以创建报价");
        }

        validateQuoteDTO(dto);

        // Validate buyer exists and is BUYER
        SysUser buyer = sysUserMapper.selectById(dto.getBuyerId());
        if (buyer == null || !"BUYER".equals(buyer.getUserType())) {
            throw new BusinessException("需求方无效");
        }

        RfqQuote quote = new RfqQuote();
        quote.setQuoteNo(noGenerator.generateQuoteNo());
        quote.setQuoteType(QuoteType.PROACTIVE.name());
        quote.setSupplierId(userId);
        quote.setSupplierCompanyId(companyId);
        quote.setBuyerId(dto.getBuyerId());
        quote.setBuyerCompanyId(buyer.getCompanyId());
        fillQuoteFields(quote, dto);
        quote.setStatus(QuoteStatus.DRAFT.name());
        quoteMapper.insert(quote);

        // Link attachments to this quote
        linkAttachments(dto.getAttachmentIds(), quote.getId());

        return quote;
    }

    @Transactional
    public void updateQuote(Long quoteId, QuoteDTO dto) {
        RfqQuote quote = quoteMapper.selectById(quoteId);
        if (quote == null) throw new BusinessException("报价单不存在");
        if (!quote.getSupplierId().equals(SecurityUtils.getCurrentUserId())) {
            throw new BusinessException(403, "只能编辑自己的报价单");
        }
        if (!QuoteStatus.DRAFT.name().equals(quote.getStatus())) {
            throw new BusinessException("只有草稿状态的报价单可以编辑");
        }

        validateQuoteDTO(dto);
        fillQuoteFields(quote, dto);
        quoteMapper.updateById(quote);
    }

    @Transactional
    public void sendQuote(Long quoteId) {
        RfqQuote quote = quoteMapper.selectById(quoteId);
        if (quote == null) throw new BusinessException("报价单不存在");
        if (!quote.getSupplierId().equals(SecurityUtils.getCurrentUserId())) {
            throw new BusinessException(403, "只能发送自己的报价单");
        }
        if (!QuoteStatus.DRAFT.name().equals(quote.getStatus())) {
            throw new BusinessException("只有草稿状态的报价单可以发送");
        }
        quote.setStatus(QuoteStatus.SENT.name());
        quoteMapper.updateById(quote);
    }

    @Transactional
    public void deleteQuote(Long quoteId) {
        RfqQuote quote = quoteMapper.selectById(quoteId);
        if (quote == null) throw new BusinessException("报价单不存在");
        if (!quote.getSupplierId().equals(SecurityUtils.getCurrentUserId())) {
            throw new BusinessException(403, "只能删除自己的报价单");
        }
        if (!QuoteStatus.DRAFT.name().equals(quote.getStatus())) {
            throw new BusinessException("只有草稿状态的报价单可以删除");
        }
        quoteMapper.deleteById(quoteId);
    }

    @Transactional
    public void acceptQuote(Long quoteId) {
        RfqQuote quote = quoteMapper.selectById(quoteId);
        if (quote == null) throw new BusinessException("报价单不存在");
        if (!QuoteStatus.SENT.name().equals(quote.getStatus())) {
            throw new BusinessException("只有已发送的报价单可以接受");
        }

        // Verify current user is the buyer of this quote
        if (!quote.getBuyerId().equals(SecurityUtils.getCurrentUserId())) {
            throw new BusinessException(403, "只有对应的需求方可以接受报价");
        }

        quote.setStatus(QuoteStatus.ACCEPTED.name());
        quote.setAcceptTime(LocalDateTime.now());
        quoteMapper.updateById(quote);

        // Update RFQ status to ACCEPTED
        if (quote.getRfqId() != null) {
            RfqRequest rfq = rfqRequestMapper.selectById(quote.getRfqId());
            if (rfq != null && RfqStatus.SENT.name().equals(rfq.getStatus())) {
                rfq.setStatus(RfqStatus.ACCEPTED.name());
                rfqRequestMapper.updateById(rfq);

                // Auto-reject other SENT quotes under same RFQ
                List<RfqQuote> otherQuotes = quoteMapper.selectList(
                        new LambdaQueryWrapper<RfqQuote>()
                                .eq(RfqQuote::getRfqId, quote.getRfqId())
                                .eq(RfqQuote::getStatus, "SENT")
                                .ne(RfqQuote::getId, quoteId));
                for (RfqQuote q : otherQuotes) {
                    q.setStatus("REJECTED");
                    q.setRejectReason("其他报价已被接受");
                    q.setRejectTime(LocalDateTime.now());
                    quoteMapper.updateById(q);
                }
            }
        }
    }

    @Transactional
    public void rejectQuote(Long quoteId, RejectRequest request) {
        RfqQuote quote = quoteMapper.selectById(quoteId);
        if (quote == null) throw new BusinessException("报价单不存在");
        if (!QuoteStatus.SENT.name().equals(quote.getStatus())) {
            throw new BusinessException("只有已发送的报价单可以拒绝");
        }
        if (!quote.getBuyerId().equals(SecurityUtils.getCurrentUserId())) {
            throw new BusinessException(403, "只有对应的需求方可以拒绝报价");
        }

        quote.setStatus(QuoteStatus.REJECTED.name());
        quote.setRejectReason(request.getReason());
        quote.setRejectTime(LocalDateTime.now());
        quoteMapper.updateById(quote);
    }

    public IPage<QuoteListVO> getMyQuoteList(QuoteQueryDTO query) {
        Long userId = SecurityUtils.getCurrentUserId();

        LambdaQueryWrapper<RfqQuote> wrapper = new LambdaQueryWrapper<RfqQuote>()
                .eq(RfqQuote::getSupplierId, userId)
                .eq(query.getStatus() != null && !query.getStatus().isEmpty(),
                        RfqQuote::getStatus, query.getStatus())
                .eq(query.getQuoteType() != null && !query.getQuoteType().isEmpty(),
                        RfqQuote::getQuoteType, query.getQuoteType())
                .orderByDesc(RfqQuote::getCreatedTime);

        Page<RfqQuote> page = new Page<>(query.getPageNum(), query.getPageSize());
        IPage<RfqQuote> result = quoteMapper.selectPage(page, wrapper);

        return result.convert(this::toQuoteListVO);
    }

    public QuoteDetailVO getQuoteDetail(Long quoteId) {
        RfqQuote quote = quoteMapper.selectById(quoteId);
        if (quote == null) throw new BusinessException("报价单不存在");

        return buildQuoteDetail(quote);
    }

    private QuoteListVO toQuoteListVO(RfqQuote q) {
        QuoteListVO vo = new QuoteListVO();
        vo.setId(q.getId());
        vo.setQuoteNo(q.getQuoteNo());
        vo.setQuoteType(q.getQuoteType());
        vo.setQuoteTypeName(
                "RFQ_RESPONSE".equals(q.getQuoteType()) ? "询价响应报价" : "主动报价");
        vo.setRfqId(q.getRfqId());

        if (q.getRfqId() != null) {
            RfqRequest rfq = rfqRequestMapper.selectById(q.getRfqId());
            vo.setRfqTitle(rfq != null ? rfq.getTitle() : "");
        }

        CompanyInfo supplier = companyInfoMapper.selectById(q.getSupplierCompanyId());
        vo.setSupplierCompanyName(supplier != null ? supplier.getCompanyName() : "");

        CompanyInfo buyer = companyInfoMapper.selectById(q.getBuyerCompanyId());
        vo.setBuyerCompanyName(buyer != null ? buyer.getCompanyName() : "");

        ProductInfo product = productInfoMapper.selectById(q.getProductId());
        vo.setProductName(product != null ? product.getProductName() : "");

        vo.setQuantity(q.getQuantity());
        vo.setUnit(q.getUnit());
        vo.setUnitPrice(q.getUnitPrice());
        vo.setTotalPrice(q.getTotalPrice());
        vo.setPricingMethod(q.getPricingMethod());
        vo.setPricingMethodName(
                "FIXED_PRICE".equals(q.getPricingMethod()) ? "固定价" : "升贴水");
        vo.setSettlementMethod(q.getSettlementMethod());
        vo.setSettlementMethodName(getSettlementName(q.getSettlementMethod()));
        vo.setPaymentMethod(q.getPaymentMethod());
        vo.setPaymentMethodName(getPaymentName(q.getPaymentMethod()));
        vo.setDeliveryTime(q.getDeliveryTime());
        vo.setValidUntil(q.getValidUntil());
        vo.setStatus(q.getStatus());
        vo.setStatusName(getQuoteStatusName(q.getStatus()));
        vo.setCreatedTime(q.getCreatedTime());
        return vo;
    }

    private QuoteDetailVO buildQuoteDetail(RfqQuote q) {
        QuoteDetailVO vo = new QuoteDetailVO();
        vo.setId(q.getId());
        vo.setQuoteNo(q.getQuoteNo());
        vo.setQuoteType(q.getQuoteType());
        vo.setQuoteTypeName(
                "RFQ_RESPONSE".equals(q.getQuoteType()) ? "询价响应报价" : "主动报价");
        vo.setRfqId(q.getRfqId());

        if (q.getRfqId() != null) {
            RfqRequest rfq = rfqRequestMapper.selectById(q.getRfqId());
            vo.setRfqTitle(rfq != null ? rfq.getTitle() : "");
        }

        CompanyInfo supplier = companyInfoMapper.selectById(q.getSupplierCompanyId());
        vo.setSupplierCompanyName(supplier != null ? supplier.getCompanyName() : "");
        SysUser supplierUser = sysUserMapper.selectById(q.getSupplierId());
        vo.setSupplierContactName(supplierUser != null ? supplierUser.getRealName() : "");
        vo.setSupplierContactPhone(supplierUser != null ? supplierUser.getPhone() : "");

        CompanyInfo buyer = companyInfoMapper.selectById(q.getBuyerCompanyId());
        vo.setBuyerCompanyName(buyer != null ? buyer.getCompanyName() : "");

        ProductInfo product = productInfoMapper.selectById(q.getProductId());
        vo.setProductId(q.getProductId());
        vo.setProductName(product != null ? product.getProductName() : "");
        vo.setProductCode(product != null ? product.getProductCode() : "");
        vo.setSpecification(product != null ? product.getSpecification() : "");

        vo.setQuantity(q.getQuantity());
        vo.setUnit(q.getUnit());
        vo.setUnitPrice(q.getUnitPrice());
        vo.setTotalPrice(q.getTotalPrice());
        vo.setPricingMethod(q.getPricingMethod());
        vo.setPricingMethodName(
                "FIXED_PRICE".equals(q.getPricingMethod()) ? "固定价" : "升贴水");
        vo.setPremiumDiscount(q.getPremiumDiscount());
        vo.setReferenceMarket(q.getReferenceMarket());
        vo.setReferencePrice(q.getReferencePrice());
        vo.setSettlementMethod(q.getSettlementMethod());
        vo.setSettlementMethodName(getSettlementName(q.getSettlementMethod()));
        vo.setPaymentMethod(q.getPaymentMethod());
        vo.setPaymentMethodName(getPaymentName(q.getPaymentMethod()));
        vo.setDeliveryTime(q.getDeliveryTime());
        vo.setValidUntil(q.getValidUntil());
        vo.setDescription(q.getDescription());
        vo.setStatus(q.getStatus());
        vo.setStatusName(getQuoteStatusName(q.getStatus()));
        vo.setAcceptTime(q.getAcceptTime());
        vo.setRejectTime(q.getRejectTime());
        vo.setRejectReason(q.getRejectReason());
        vo.setCreatedTime(q.getCreatedTime());
        vo.setUpdatedTime(q.getUpdatedTime());

        // Attachments
        List<RfqAttachment> attachments = attachmentMapper.selectList(
                new LambdaQueryWrapper<RfqAttachment>()
                        .eq(RfqAttachment::getBusinessType, "QUOTE")
                        .eq(RfqAttachment::getBusinessId, q.getId()));
        vo.setAttachments(attachments.stream().map(a -> {
            RfqDetailVO.AttachmentVO av = new RfqDetailVO.AttachmentVO();
            av.setId(a.getId());
            av.setFileName(a.getFileName());
            av.setFileSize(a.getFileSize());
            return av;
        }).collect(Collectors.toList()));

        return vo;
    }

    private void linkAttachments(List<Long> attachmentIds, Long quoteId) {
        if (attachmentIds != null) {
            for (Long attId : attachmentIds) {
                RfqAttachment att = attachmentMapper.selectById(attId);
                if (att != null && "QUOTE".equals(att.getBusinessType()) && att.getBusinessId() == 0L) {
                    att.setBusinessId(quoteId);
                    attachmentMapper.updateById(att);
                }
            }
        }
    }

    private void fillQuoteFields(RfqQuote quote, QuoteDTO dto) {
        quote.setProductId(dto.getProductId());
        quote.setQuantity(dto.getQuantity());
        quote.setUnit(dto.getUnit());
        quote.setUnitPrice(dto.getUnitPrice());
        quote.setTotalPrice(dto.getUnitPrice().multiply(dto.getQuantity()).setScale(4, RoundingMode.HALF_UP));
        quote.setPricingMethod(dto.getPricingMethod());
        quote.setPremiumDiscount(dto.getPremiumDiscount());
        quote.setReferenceMarket(dto.getReferenceMarket());
        quote.setReferencePrice(dto.getReferencePrice());
        quote.setSettlementMethod(dto.getSettlementMethod());
        quote.setPaymentMethod(dto.getPaymentMethod());
        quote.setDeliveryTime(dto.getDeliveryTime());
        quote.setValidUntil(dto.getValidUntil());
        quote.setDescription(dto.getDescription());
    }

    private void validateQuoteDTO(QuoteDTO dto) {
        if (dto.getUnitPrice() != null && dto.getUnitPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("单价必须大于0");
        }
        if (dto.getQuantity() != null && dto.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("数量必须大于0");
        }
        if (dto.getValidUntil() != null && dto.getValidUntil().isBefore(LocalDateTime.now())) {
            throw new BusinessException("有效期必须晚于当前时间");
        }
        if (dto.getDeliveryTime() != null && dto.getDeliveryTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException("交货时间必须晚于当前时间");
        }
        if ("PREMIUM_DISCOUNT".equals(dto.getPricingMethod())
                && (dto.getReferenceMarket() == null || dto.getReferenceMarket().isBlank())) {
            throw new BusinessException("升贴水报价必须填写参考盘");
        }
    }

    private String getQuoteStatusName(String status) {
        return switch (status) {
            case "DRAFT" -> "草稿";
            case "SENT" -> "已发送";
            case "ACCEPTED" -> "被接受";
            case "REJECTED" -> "被拒绝";
            case "EXPIRED" -> "已过期";
            default -> status;
        };
    }

    private String getSettlementName(String s) {
        return switch (s != null ? s : "") {
            case "CASH" -> "现款";
            case "CREDIT_30" -> "赊销30天";
            case "CREDIT_60" -> "赊销60天";
            case "ACCEPTANCE" -> "承兑汇票";
            default -> s;
        };
    }

    private String getPaymentName(String p) {
        return switch (p != null ? p : "") {
            case "TT_ADVANCE" -> "电汇预付";
            case "TT_AGAINST_DOCS" -> "款到交单";
            case "LC_SIGHT" -> "即期信用证";
            case "LC_90" -> "90天信用证";
            default -> p;
        };
    }
}
