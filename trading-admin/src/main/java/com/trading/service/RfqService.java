package com.trading.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.trading.dto.CancelRequest;
import com.trading.dto.RfqQueryDTO;
import com.trading.dto.RfqRequestDTO;
import com.trading.entity.*;
import com.trading.enums.RfqStatus;
import com.trading.exception.BusinessException;
import com.trading.mapper.*;
import com.trading.security.SecurityUtils;
import com.trading.util.NoGenerator;
import com.trading.vo.RfqDetailVO;
import com.trading.vo.RfqListVO;
import com.trading.vo.QuoteListVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RfqService {

    private final RfqRequestMapper rfqRequestMapper;
    private final RfqRequestRecipientMapper recipientMapper;
    private final RfqQuoteMapper quoteMapper;
    private final RfqAttachmentMapper attachmentMapper;
    private final ProductInfoMapper productInfoMapper;
    private final CompanyInfoMapper companyInfoMapper;
    private final SysUserMapper sysUserMapper;
    private final NoGenerator noGenerator;

    @Transactional
    public RfqRequest createRfq(RfqRequestDTO dto) {
        Long userId = SecurityUtils.getCurrentUserId();
        Long companyId = SecurityUtils.getCurrentCompanyId();

        if (!"BUYER".equals(SecurityUtils.getCurrentUserType())) {
            throw new BusinessException(403, "只有需求方可以创建询价单");
        }

        // Validate
        if (dto.getValidUntil() != null && dto.getValidUntil().isBefore(LocalDateTime.now())) {
            throw new BusinessException("有效期必须晚于当前时间");
        }
        if (dto.getDeliveryDeadline() != null && dto.getDeliveryDeadline().isBefore(LocalDateTime.now())) {
            throw new BusinessException("交货时间必须晚于当前时间");
        }
        if ("PREMIUM_DISCOUNT".equals(dto.getPricingMethod()) &&
                (dto.getReferenceMarket() == null || dto.getReferenceMarket().isBlank())) {
            throw new BusinessException("升贴水报价必须填写参考盘");
        }
        if (dto.getSupplierIds() == null || dto.getSupplierIds().isEmpty()) {
            throw new BusinessException("请至少选择一个供应商");
        }

        RfqRequest rfq = new RfqRequest();
        rfq.setRfqNo(noGenerator.generateRfqNo());
        rfq.setTitle(dto.getTitle());
        rfq.setBuyerId(userId);
        rfq.setBuyerCompanyId(companyId);
        rfq.setProductId(dto.getProductId());
        rfq.setQuantity(dto.getQuantity());
        rfq.setUnit(dto.getUnit());
        rfq.setPricingMethod(dto.getPricingMethod());
        rfq.setReferenceMarket(dto.getReferenceMarket());
        rfq.setSettlementMethod(dto.getSettlementMethod());
        rfq.setPaymentMethod(dto.getPaymentMethod());
        rfq.setDeliveryProvince(dto.getDeliveryProvince());
        rfq.setDeliveryCity(dto.getDeliveryCity());
        rfq.setDeliveryDistrict(dto.getDeliveryDistrict());
        rfq.setDeliveryAddress(dto.getDeliveryAddress());
        rfq.setDeliveryDeadline(dto.getDeliveryDeadline());
        rfq.setValidUntil(dto.getValidUntil());
        rfq.setDescription(dto.getDescription());
        rfq.setStatus(RfqStatus.DRAFT.name());
        rfqRequestMapper.insert(rfq);

        // Link attachments to this RFQ
        if (dto.getAttachmentIds() != null) {
            for (Long attId : dto.getAttachmentIds()) {
                RfqAttachment att = attachmentMapper.selectById(attId);
                if (att != null && "RFQ".equals(att.getBusinessType()) && att.getBusinessId() == 0L) {
                    att.setBusinessId(rfq.getId());
                    attachmentMapper.updateById(att);
                }
            }
        }

        // Save recipients
        for (Long supplierId : dto.getSupplierIds()) {
            SysUser supplier = sysUserMapper.selectById(supplierId);
            if (supplier == null || !"SELLER".equals(supplier.getUserType())) {
                throw new BusinessException("供应商ID " + supplierId + " 无效");
            }
            RfqRequestRecipient recipient = new RfqRequestRecipient();
            recipient.setRfqId(rfq.getId());
            recipient.setSupplierId(supplierId);
            recipient.setSupplierCompanyId(supplier.getCompanyId());
            recipient.setViewed(0);
            recipientMapper.insert(recipient);
        }

        return rfq;
    }

    @Transactional
    public void updateRfq(Long rfqId, RfqRequestDTO dto) {
        RfqRequest rfq = rfqRequestMapper.selectById(rfqId);
        if (rfq == null) throw new BusinessException("询价单不存在");
        if (!RfqStatus.DRAFT.name().equals(rfq.getStatus())) {
            throw new BusinessException("只有草稿状态的询价单可以编辑");
        }
        if (!rfq.getBuyerId().equals(SecurityUtils.getCurrentUserId())) {
            throw new BusinessException(403, "只能编辑自己的询价单");
        }

        rfq.setTitle(dto.getTitle());
        rfq.setProductId(dto.getProductId());
        rfq.setQuantity(dto.getQuantity());
        rfq.setUnit(dto.getUnit());
        rfq.setPricingMethod(dto.getPricingMethod());
        rfq.setReferenceMarket(dto.getReferenceMarket());
        rfq.setSettlementMethod(dto.getSettlementMethod());
        rfq.setPaymentMethod(dto.getPaymentMethod());
        rfq.setDeliveryProvince(dto.getDeliveryProvince());
        rfq.setDeliveryCity(dto.getDeliveryCity());
        rfq.setDeliveryDistrict(dto.getDeliveryDistrict());
        rfq.setDeliveryAddress(dto.getDeliveryAddress());
        rfq.setDeliveryDeadline(dto.getDeliveryDeadline());
        rfq.setValidUntil(dto.getValidUntil());
        rfq.setDescription(dto.getDescription());
        rfqRequestMapper.updateById(rfq);

        // Update recipients (delete old, insert new)
        recipientMapper.delete(new LambdaQueryWrapper<RfqRequestRecipient>()
                .eq(RfqRequestRecipient::getRfqId, rfqId));

        for (Long supplierId : dto.getSupplierIds()) {
            SysUser supplier = sysUserMapper.selectById(supplierId);
            if (supplier != null && "SELLER".equals(supplier.getUserType())) {
                RfqRequestRecipient recipient = new RfqRequestRecipient();
                recipient.setRfqId(rfq.getId());
                recipient.setSupplierId(supplierId);
                recipient.setSupplierCompanyId(supplier.getCompanyId());
                recipient.setViewed(0);
                recipientMapper.insert(recipient);
            }
        }
    }

    @Transactional
    public void sendRfq(Long rfqId) {
        RfqRequest rfq = rfqRequestMapper.selectById(rfqId);
        if (rfq == null) throw new BusinessException("询价单不存在");
        if (!RfqStatus.DRAFT.name().equals(rfq.getStatus())) {
            throw new BusinessException("只有草稿状态的询价单可以发送");
        }
        if (!rfq.getBuyerId().equals(SecurityUtils.getCurrentUserId())) {
            throw new BusinessException(403, "只能发送自己的询价单");
        }

        // Check has recipients
        Long count = recipientMapper.selectCount(
                new LambdaQueryWrapper<RfqRequestRecipient>()
                        .eq(RfqRequestRecipient::getRfqId, rfqId));
        if (count == 0) {
            throw new BusinessException("询价单没有指定供应商，无法发送");
        }

        rfq.setStatus(RfqStatus.SENT.name());
        rfqRequestMapper.updateById(rfq);
    }

    @Transactional
    public void cancelRfq(Long rfqId, CancelRequest request) {
        RfqRequest rfq = rfqRequestMapper.selectById(rfqId);
        if (rfq == null) throw new BusinessException("询价单不存在");
        if (!rfq.getBuyerId().equals(SecurityUtils.getCurrentUserId())) {
            throw new BusinessException(403, "只能取消自己的询价单");
        }
        if (!RfqStatus.DRAFT.name().equals(rfq.getStatus())
                && !RfqStatus.SENT.name().equals(rfq.getStatus())) {
            throw new BusinessException("当前状态不允许取消");
        }

        rfq.setStatus(RfqStatus.CANCELLED.name());
        rfq.setCancelReason(request.getReason());
        rfqRequestMapper.updateById(rfq);

        // Auto-reject all SENT quotes under this RFQ
        List<RfqQuote> quotes = quoteMapper.selectList(
                new LambdaQueryWrapper<RfqQuote>()
                        .eq(RfqQuote::getRfqId, rfqId)
                        .eq(RfqQuote::getStatus, "SENT"));
        for (RfqQuote q : quotes) {
            q.setStatus("REJECTED");
            q.setRejectReason("询价单已取消");
            q.setRejectTime(LocalDateTime.now());
            quoteMapper.updateById(q);
        }
    }

    @Transactional
    public void deleteRfq(Long rfqId) {
        RfqRequest rfq = rfqRequestMapper.selectById(rfqId);
        if (rfq == null) throw new BusinessException("询价单不存在");
        if (!RfqStatus.DRAFT.name().equals(rfq.getStatus())) {
            throw new BusinessException("只有草稿状态的询价单可以删除");
        }
        if (!rfq.getBuyerId().equals(SecurityUtils.getCurrentUserId())) {
            throw new BusinessException(403, "只能删除自己的询价单");
        }
        rfqRequestMapper.deleteById(rfqId);
    }

    public IPage<RfqListVO> getMyRfqList(RfqQueryDTO query) {
        Long userId = SecurityUtils.getCurrentUserId();
        LambdaQueryWrapper<RfqRequest> wrapper = new LambdaQueryWrapper<RfqRequest>()
                .eq(RfqRequest::getBuyerId, userId)
                .eq(query.getStatus() != null && !query.getStatus().isEmpty(),
                        RfqRequest::getStatus, query.getStatus())
                .like(query.getKeyword() != null && !query.getKeyword().isEmpty(),
                        RfqRequest::getTitle, query.getKeyword())
                .orderByDesc(RfqRequest::getCreatedTime);

        Page<RfqRequest> page = new Page<>(query.getPageNum(), query.getPageSize());
        IPage<RfqRequest> result = rfqRequestMapper.selectPage(page, wrapper);

        return result.convert(this::toRfqListVO);
    }

    public IPage<RfqListVO> getReceivedRfqList(RfqQueryDTO query) {
        Long userId = SecurityUtils.getCurrentUserId();

        // Get RFQ IDs from recipient table
        List<Long> rfqIds = recipientMapper.selectList(
                new LambdaQueryWrapper<RfqRequestRecipient>()
                        .eq(RfqRequestRecipient::getSupplierId, userId)
        ).stream().map(RfqRequestRecipient::getRfqId).toList();

        if (rfqIds.isEmpty()) {
            Page<RfqRequest> empty = new Page<>(query.getPageNum(), query.getPageSize());
            empty.setTotal(0);
            return empty.convert(this::toRfqListVO);
        }

        LambdaQueryWrapper<RfqRequest> wrapper = new LambdaQueryWrapper<RfqRequest>()
                .in(RfqRequest::getId, rfqIds)
                .eq(query.getStatus() != null && !query.getStatus().isEmpty(),
                        RfqRequest::getStatus, query.getStatus())
                .like(query.getKeyword() != null && !query.getKeyword().isEmpty(),
                        RfqRequest::getTitle, query.getKeyword())
                .orderByDesc(RfqRequest::getCreatedTime);

        Page<RfqRequest> page = new Page<>(query.getPageNum(), query.getPageSize());
        IPage<RfqRequest> result = rfqRequestMapper.selectPage(page, wrapper);

        return result.convert(rfq -> {
            RfqListVO vo = toRfqListVO(rfq);
            // Get viewed status for current user
            RfqRequestRecipient recipient = recipientMapper.selectOne(
                    new LambdaQueryWrapper<RfqRequestRecipient>()
                            .eq(RfqRequestRecipient::getRfqId, rfq.getId())
                            .eq(RfqRequestRecipient::getSupplierId, userId));
            if (recipient != null) {
                vo.setViewed(recipient.getViewed() == 1);
                vo.setViewedTime(recipient.getViewedTime());
            }
            return vo;
        });
    }

    public RfqDetailVO getRfqDetail(Long rfqId) {
        RfqRequest rfq = rfqRequestMapper.selectById(rfqId);
        if (rfq == null) throw new BusinessException("询价单不存在");

        // Mark as viewed for current supplier
        Long userId = SecurityUtils.getCurrentUserId();
        if ("SELLER".equals(SecurityUtils.getCurrentUserType())) {
            RfqRequestRecipient recipient = recipientMapper.selectOne(
                    new LambdaQueryWrapper<RfqRequestRecipient>()
                            .eq(RfqRequestRecipient::getRfqId, rfqId)
                            .eq(RfqRequestRecipient::getSupplierId, userId));
            if (recipient != null && recipient.getViewed() == 0) {
                recipient.setViewed(1);
                recipient.setViewedTime(LocalDateTime.now());
                recipientMapper.updateById(recipient);
            }
        }

        return buildDetail(rfq);
    }

    public List<QuoteListVO> getQuotesForRfq(Long rfqId) {
        RfqRequest rfq = rfqRequestMapper.selectById(rfqId);
        if (rfq == null) throw new BusinessException("询价单不存在");

        List<RfqQuote> quotes = quoteMapper.selectList(
                new LambdaQueryWrapper<RfqQuote>()
                        .eq(RfqQuote::getRfqId, rfqId)
                        .orderByAsc(RfqQuote::getUnitPrice));

        return quotes.stream().map(q -> {
            QuoteListVO vo = new QuoteListVO();
            vo.setId(q.getId());
            vo.setQuoteNo(q.getQuoteNo());
            vo.setQuoteType(q.getQuoteType());
            vo.setQuoteTypeName(
                    "RFQ_RESPONSE".equals(q.getQuoteType()) ? "询价响应报价" : "主动报价");
            vo.setRfqId(q.getRfqId());
            CompanyInfo supplier = companyInfoMapper.selectById(q.getSupplierCompanyId());
            vo.setSupplierCompanyName(supplier != null ? supplier.getCompanyName() : "");
            ProductInfo product = productInfoMapper.selectById(q.getProductId());
            vo.setProductName(product != null ? product.getProductName() : "");
            vo.setQuantity(q.getQuantity());
            vo.setUnit(q.getUnit());
            vo.setUnitPrice(q.getUnitPrice());
            vo.setTotalPrice(q.getTotalPrice());
            vo.setPricingMethod(q.getPricingMethod());
            vo.setSettlementMethod(q.getSettlementMethod());
            vo.setPaymentMethod(q.getPaymentMethod());
            vo.setDeliveryTime(q.getDeliveryTime());
            vo.setValidUntil(q.getValidUntil());
            vo.setStatus(q.getStatus());
            vo.setCreatedTime(q.getCreatedTime());
            return vo;
        }).collect(Collectors.toList());
    }

    private RfqListVO toRfqListVO(RfqRequest rfq) {
        RfqListVO vo = new RfqListVO();
        vo.setId(rfq.getId());
        vo.setRfqNo(rfq.getRfqNo());
        vo.setTitle(rfq.getTitle());
        ProductInfo product = productInfoMapper.selectById(rfq.getProductId());
        vo.setProductName(product != null ? product.getProductName() : "");
        vo.setQuantity(rfq.getQuantity());
        vo.setUnit(rfq.getUnit());
        vo.setPricingMethod(rfq.getPricingMethod());
        vo.setPricingMethodName(
                "FIXED_PRICE".equals(rfq.getPricingMethod()) ? "固定价" : "升贴水");
        vo.setStatus(rfq.getStatus());
        vo.setStatusName(getRfqStatusName(rfq.getStatus()));

        // Count quotes
        Long quoteCount = quoteMapper.selectCount(
                new LambdaQueryWrapper<RfqQuote>()
                        .eq(RfqQuote::getRfqId, rfq.getId()));
        vo.setQuoteCount(quoteCount.intValue());
        vo.setCreatedTime(rfq.getCreatedTime());
        return vo;
    }

    private RfqDetailVO buildDetail(RfqRequest rfq) {
        RfqDetailVO vo = new RfqDetailVO();
        vo.setId(rfq.getId());
        vo.setRfqNo(rfq.getRfqNo());
        vo.setTitle(rfq.getTitle());

        CompanyInfo buyerCompany = companyInfoMapper.selectById(rfq.getBuyerCompanyId());
        vo.setBuyerCompanyName(buyerCompany != null ? buyerCompany.getCompanyName() : "");
        SysUser buyer = sysUserMapper.selectById(rfq.getBuyerId());
        vo.setBuyerContactName(buyer != null ? buyer.getRealName() : "");
        vo.setBuyerContactPhone(buyer != null ? buyer.getPhone() : "");

        ProductInfo product = productInfoMapper.selectById(rfq.getProductId());
        vo.setProductId(rfq.getProductId());
        vo.setProductName(product != null ? product.getProductName() : "");
        vo.setProductCode(product != null ? product.getProductCode() : "");
        vo.setSpecification(product != null ? product.getSpecification() : "");

        vo.setQuantity(rfq.getQuantity());
        vo.setUnit(rfq.getUnit());
        vo.setPricingMethod(rfq.getPricingMethod());
        vo.setPricingMethodName(
                "FIXED_PRICE".equals(rfq.getPricingMethod()) ? "固定价" : "升贴水");
        vo.setReferenceMarket(rfq.getReferenceMarket());
        vo.setSettlementMethod(rfq.getSettlementMethod());
        vo.setSettlementMethodName(getSettlementName(rfq.getSettlementMethod()));
        vo.setPaymentMethod(rfq.getPaymentMethod());
        vo.setPaymentMethodName(getPaymentName(rfq.getPaymentMethod()));
        vo.setDeliveryProvince(rfq.getDeliveryProvince());
        vo.setDeliveryCity(rfq.getDeliveryCity());
        vo.setDeliveryDistrict(rfq.getDeliveryDistrict());
        vo.setDeliveryAddress(rfq.getDeliveryAddress());
        vo.setDeliveryDeadline(rfq.getDeliveryDeadline());
        vo.setValidUntil(rfq.getValidUntil());
        vo.setDescription(rfq.getDescription());
        vo.setStatus(rfq.getStatus());
        vo.setStatusName(getRfqStatusName(rfq.getStatus()));
        vo.setCreatedTime(rfq.getCreatedTime());
        vo.setUpdatedTime(rfq.getUpdatedTime());

        // Recipients
        List<RfqRequestRecipient> recipients = recipientMapper.selectList(
                new LambdaQueryWrapper<RfqRequestRecipient>()
                        .eq(RfqRequestRecipient::getRfqId, rfq.getId()));
        vo.setRecipients(recipients.stream().map(r -> {
            RfqDetailVO.RecipientVO rv = new RfqDetailVO.RecipientVO();
            rv.setSupplierId(r.getSupplierId());
            CompanyInfo c = companyInfoMapper.selectById(r.getSupplierCompanyId());
            rv.setSupplierCompanyName(c != null ? c.getCompanyName() : "");
            rv.setViewed(r.getViewed() == 1);
            rv.setViewedTime(r.getViewedTime());
            return rv;
        }).collect(Collectors.toList()));

        // Attachments
        List<RfqAttachment> attachments = attachmentMapper.selectList(
                new LambdaQueryWrapper<RfqAttachment>()
                        .eq(RfqAttachment::getBusinessType, "RFQ")
                        .eq(RfqAttachment::getBusinessId, rfq.getId()));
        vo.setAttachments(attachments.stream().map(a -> {
            RfqDetailVO.AttachmentVO av = new RfqDetailVO.AttachmentVO();
            av.setId(a.getId());
            av.setFileName(a.getFileName());
            av.setFileSize(a.getFileSize());
            return av;
        }).collect(Collectors.toList()));

        // Quotes (embedded in detail)
        List<RfqQuote> quotes = quoteMapper.selectList(
                new LambdaQueryWrapper<RfqQuote>()
                        .eq(RfqQuote::getRfqId, rfq.getId())
                        .orderByAsc(RfqQuote::getUnitPrice));
        vo.setQuotes(quotes.stream().map(q -> {
            QuoteListVO qv = new QuoteListVO();
            qv.setId(q.getId());
            qv.setQuoteNo(q.getQuoteNo());
            qv.setQuoteType(q.getQuoteType());
            CompanyInfo sc = companyInfoMapper.selectById(q.getSupplierCompanyId());
            qv.setSupplierCompanyName(sc != null ? sc.getCompanyName() : "");
            qv.setUnitPrice(q.getUnitPrice());
            qv.setTotalPrice(q.getTotalPrice());
            qv.setStatus(q.getStatus());
            qv.setCreatedTime(q.getCreatedTime());
            return qv;
        }).collect(Collectors.toList()));

        return vo;
    }

    private String getRfqStatusName(String status) {
        return switch (status) {
            case "DRAFT" -> "草稿";
            case "SENT" -> "已发送";
            case "ACCEPTED" -> "已接受";
            case "CANCELLED" -> "已取消";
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
