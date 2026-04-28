package com.chj.rpc.registry;

import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class RedisServiceRegistry implements ServiceRegistry {
    @Override
    public void init(RegistryConfig registryConfig) throws Exception {
        log.info("初始化Redis服务注册(未实现)");
    }

    @Override
    public void registerService(ServiceMetadata metadata) {
        throw new UnsupportedOperationException();
    }

    @Override
    public List<ServiceMetadata> fetchServiceList(String serviceName) {
        throw new UnsupportedOperationException();
    }
}
