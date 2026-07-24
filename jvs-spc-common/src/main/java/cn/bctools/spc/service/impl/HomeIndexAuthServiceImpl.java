package cn.bctools.spc.service.impl;

import cn.bctools.common.utils.TenantContextHolder;
import cn.bctools.dynamic.home.dto.HomePermission;
import cn.bctools.dynamic.home.entity.HomeComponent;
import cn.bctools.dynamic.home.service.HomeAuthService;
import cn.bctools.web.utils.UserCurrentUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class HomeIndexAuthServiceImpl implements HomeAuthService {

    @Override
    public boolean authCheck(HomeComponent homeComponent) {
        return true;
    }

    @Override
    public List<HomePermission> getHomePermission() {
        return List.of();
    }

    @Override
    public String getCurrentUserId() {
        return UserCurrentUtils.getUserId();
    }

    @Override
    public String getCurrentTenantId() {
        return TenantContextHolder.getTenantId();
    }
}
