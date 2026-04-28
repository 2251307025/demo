package com.chj.rpc.loadbalance;

import com.chj.rpc.registry.ServiceMetadata;

import java.util.List;

public interface LoadBalancer {
    ServiceMetadata select(List<ServiceMetadata> metadataList);
}
