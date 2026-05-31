package cn.iocoder.yudao.module.nexiot.energy.service.tsdb;

import cn.iocoder.yudao.module.nexiot.energy.enums.EnergyStoragePolicyEnum;
import cn.iocoder.yudao.module.nexiot.energy.framework.config.NexiotEnergyProperties;
import cn.iocoder.yudao.module.nexiot.energy.service.tsdb.model.EnergyPointDataQueryReq;
import cn.iocoder.yudao.module.nexiot.energy.service.tsdb.model.EnergyPointDataRespDTO;
import cn.iocoder.yudao.module.nexiot.energy.service.tsdb.model.EnergyPointDataSaveReq;
import jakarta.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

/**
 * 能源时序存储默认路由器。
 *
 * <p>路由优先级：
 * req.storagePolicy -> yudao.nexiot.energy.default-storage-policy -> none
 */
@Service
@Primary
@Slf4j
@RequiredArgsConstructor
public class DefaultEnergyTsdbService implements EnergyTsdbService {

    private static final String ROUTER_POLICY = "default";

    private final List<EnergyTsdbService> services;
    private final NexiotEnergyProperties properties;

    private final Map<String, EnergyTsdbService> serviceMap = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        services.stream()
                .filter(service -> !ROUTER_POLICY.equals(service.getPolicy()))
                .forEach(service -> serviceMap.put(EnergyStoragePolicyEnum.normalize(service.getPolicy()), service));
        log.info("[init] Nexiot Energy TSDB 路由初始化完成，defaultPolicy={}, availablePolicies={}",
                EnergyStoragePolicyEnum.normalize(properties.getDefaultStoragePolicy()), serviceMap.keySet());
    }

    @Override
    public String getPolicy() {
        return ROUTER_POLICY;
    }

    @Override
    public void savePointData(EnergyPointDataSaveReq req) {
        resolve(req == null ? null : req.getStoragePolicy()).savePointData(req);
    }

    @Override
    public List<EnergyPointDataRespDTO> queryPointData(EnergyPointDataQueryReq req) {
        return resolve(req == null ? null : req.getStoragePolicy()).queryPointData(req);
    }

    @Override
    public Long countPointData(EnergyPointDataQueryReq req) {
        return resolve(req == null ? null : req.getStoragePolicy()).countPointData(req);
    }

    public Map<String, Object> getRoutingMetadata() {
        Map<String, Object> metadata = new LinkedHashMap<>();
        metadata.put("defaultPolicy", EnergyStoragePolicyEnum.normalize(properties.getDefaultStoragePolicy()));
        metadata.put("availablePolicies", new ArrayList<>(new TreeSet<>(serviceMap.keySet())));
        Map<String, Object> configMetadata = new LinkedHashMap<>();
        serviceMap.forEach((policy, service) -> configMetadata.put(policy, service.configMetadata()));
        metadata.put("configMetadata", configMetadata);
        return metadata;
    }

    private EnergyTsdbService resolve(String requestedPolicy) {
        String normalizedRequested = EnergyStoragePolicyEnum.normalize(requestedPolicy);
        if (normalizedRequested != null) {
            EnergyTsdbService direct = serviceMap.get(normalizedRequested);
            if (direct != null) {
                return direct;
            }
            log.warn("[resolve] 请求的能源时序存储策略不存在，requestedPolicy={}", normalizedRequested);
        }

        String defaultPolicy = EnergyStoragePolicyEnum.normalize(properties.getDefaultStoragePolicy());
        EnergyTsdbService defaultService = serviceMap.get(defaultPolicy);
        if (defaultService != null) {
            return defaultService;
        }

        EnergyTsdbService noneService = serviceMap.get(EnergyStoragePolicyEnum.NONE.getCode());
        if (noneService != null) {
            log.warn("[resolve] 默认能源时序存储策略不可用，fallback=none, defaultPolicy={}", defaultPolicy);
            return noneService;
        }

        throw new IllegalStateException("未找到可用的能源时序存储实现，请至少保留 none 或 mysql 实现");
    }
}
