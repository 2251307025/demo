package com.chj.rpc.registry;

import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
public class DefaultServiceRegistry implements ServiceRegistry {
    private ServiceRegistry delegate;
    private final Map<String,List<ServiceMetadata>> cache=new ConcurrentHashMap<>();
    @Override
    public void init(RegistryConfig registryConfig) throws Exception {
        this.delegate=createServiceRegister(registryConfig);
        this.delegate.init(registryConfig);
    }

    @Override
    public void registerService(ServiceMetadata metadata) {
        log.info("向{}注册了一个service{}",delegate.getClass(),metadata.getServiceName());
        delegate.registerService(metadata);
    }

    @Override
    public List<ServiceMetadata> fetchServiceList(String serviceName){
        try {
            List<ServiceMetadata> serviceMetadata = delegate.fetchServiceList(serviceName);
            cache.put(serviceName,serviceMetadata);
            return serviceMetadata;
        }catch (Exception e){
            log.error("{}注册中心查询{}出现异常",delegate.getClass().getSimpleName(),serviceName,e);
            return cache.getOrDefault(serviceName, new ArrayList<>());
        }
    }
    private ServiceRegistry createServiceRegister(RegistryConfig config){
        if (Objects.equals(config.getRegisterType(), "zookeeper")){
            return new ZookeeperServiceRegistry();
        }
        if (Objects.equals(config.getRegisterType(), "redis")){
            return new RedisServiceRegistry();
        }
        throw new IllegalArgumentException(config.getRegisterType()+"没有实现");
    }
}
