package com.trading.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.trading.entity.CompanyInfo;
import com.trading.entity.ProductInfo;
import com.trading.entity.SysUser;
import com.trading.mapper.CompanyInfoMapper;
import com.trading.mapper.ProductInfoMapper;
import com.trading.mapper.SysUserMapper;
import com.trading.vo.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class CommonController {

    private final ProductInfoMapper productInfoMapper;
    private final CompanyInfoMapper companyInfoMapper;
    private final SysUserMapper sysUserMapper;

    @GetMapping("/product/list")
    public ApiResponse<List<ProductInfo>> productList(@RequestParam(required = false) String keyword,
                                                       @RequestParam(required = false) String category) {
        LambdaQueryWrapper<ProductInfo> wrapper = new LambdaQueryWrapper<ProductInfo>()
                .eq(ProductInfo::getStatus, 1)
                .and(keyword != null && !keyword.isEmpty(), w -> w
                        .like(ProductInfo::getProductName, keyword)
                        .or()
                        .like(ProductInfo::getProductCode, keyword))
                .eq(category != null && !category.isEmpty(), ProductInfo::getCategory, category)
                .orderByAsc(ProductInfo::getProductCode);
        return ApiResponse.success(productInfoMapper.selectList(wrapper));
    }

    @GetMapping("/company/list")
    public ApiResponse<List<CompanyInfo>> companyList(@RequestParam(required = false) String keyword,
                                                       @RequestParam(required = false) String userType) {
        LambdaQueryWrapper<CompanyInfo> wrapper = new LambdaQueryWrapper<CompanyInfo>()
                .eq(CompanyInfo::getStatus, 1)
                .like(keyword != null && !keyword.isEmpty(), CompanyInfo::getCompanyName, keyword)
                .orderByAsc(CompanyInfo::getCompanyName);

        // If userType specified, filter by companies that have users of that type
        if (userType != null && !userType.isEmpty()) {
            // Safer: query eligible company IDs first, then use in()
            List<SysUser> users = sysUserMapper.selectList(
                    new LambdaQueryWrapper<SysUser>()
                            .eq(SysUser::getUserType, userType)
                            .eq(SysUser::getStatus, 1));
            List<Long> companyIds = users.stream()
                    .map(SysUser::getCompanyId)
                    .distinct()
                    .toList();
            if (!companyIds.isEmpty()) {
                wrapper.in(CompanyInfo::getId, companyIds);
            } else {
                wrapper.eq(CompanyInfo::getId, -1L); // Return empty
            }
        }

        return ApiResponse.success(companyInfoMapper.selectList(wrapper));
    }

    @GetMapping("/user/suppliers")
    public ApiResponse<List<Map<String, Object>>> supplierUsers(@RequestParam(required = false) String keyword) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUserType, "SELLER")
                .eq(SysUser::getStatus, 1)
                .like(keyword != null && !keyword.isEmpty(), SysUser::getRealName, keyword);

        List<SysUser> users = sysUserMapper.selectList(wrapper);
        List<Map<String, Object>> result = new ArrayList<>();
        for (SysUser user : users) {
            CompanyInfo company = companyInfoMapper.selectById(user.getCompanyId());
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", user.getId());
            map.put("realName", user.getRealName());
            map.put("companyId", user.getCompanyId());
            map.put("companyName", company != null ? company.getCompanyName() : "");
            result.add(map);
        }
        return ApiResponse.success(result);
    }

    @GetMapping("/user/buyers")
    public ApiResponse<List<Map<String, Object>>> buyerUsers(@RequestParam(required = false) String keyword) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUserType, "BUYER")
                .eq(SysUser::getStatus, 1)
                .like(keyword != null && !keyword.isEmpty(), SysUser::getRealName, keyword);

        List<SysUser> users = sysUserMapper.selectList(wrapper);
        List<Map<String, Object>> result = new ArrayList<>();
        for (SysUser user : users) {
            CompanyInfo company = companyInfoMapper.selectById(user.getCompanyId());
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", user.getId());
            map.put("realName", user.getRealName());
            map.put("companyId", user.getCompanyId());
            map.put("companyName", company != null ? company.getCompanyName() : "");
            result.add(map);
        }
        return ApiResponse.success(result);
    }

    @GetMapping("/company/current")
    public ApiResponse<CompanyInfo> currentCompany() {
        return ApiResponse.success(null);
    }

    @GetMapping("/common/enums")
    public ApiResponse<Map<String, Object>> enums() {
        var map = new LinkedHashMap<String, Object>();

        map.put("pricingMethods", List.of(
                Map.of("code", "FIXED_PRICE", "name", "固定价"),
                Map.of("code", "PREMIUM_DISCOUNT", "name", "升贴水")
        ));

        map.put("settlementMethods", List.of(
                Map.of("code", "CASH", "name", "现款"),
                Map.of("code", "CREDIT_30", "name", "赊销30天"),
                Map.of("code", "CREDIT_60", "name", "赊销60天"),
                Map.of("code", "ACCEPTANCE", "name", "承兑汇票")
        ));

        map.put("paymentMethods", List.of(
                Map.of("code", "TT_ADVANCE", "name", "电汇预付"),
                Map.of("code", "TT_AGAINST_DOCS", "name", "款到交单"),
                Map.of("code", "LC_SIGHT", "name", "即期信用证"),
                Map.of("code", "LC_90", "name", "90天信用证")
        ));

        map.put("rfqStatuses", List.of(
                Map.of("code", "DRAFT", "name", "草稿"),
                Map.of("code", "SENT", "name", "已发送"),
                Map.of("code", "ACCEPTED", "name", "已接受"),
                Map.of("code", "CANCELLED", "name", "已取消"),
                Map.of("code", "EXPIRED", "name", "已过期")
        ));

        map.put("quoteStatuses", List.of(
                Map.of("code", "DRAFT", "name", "草稿"),
                Map.of("code", "SENT", "name", "已发送"),
                Map.of("code", "ACCEPTED", "name", "被接受"),
                Map.of("code", "REJECTED", "name", "被拒绝"),
                Map.of("code", "EXPIRED", "name", "已过期")
        ));

        return ApiResponse.success(map);
    }
}
