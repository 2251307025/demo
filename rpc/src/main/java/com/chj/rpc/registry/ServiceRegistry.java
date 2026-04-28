package com.chj.rpc.registry;

import java.util.List;

public interface ServiceRegistry {
    void init(RegistryConfig registryConfig) throws Exception;

    void registerService(ServiceMetadata metadata);

    List<ServiceMetadata> fetchServiceList(String serviceName) throws Exception;
}
