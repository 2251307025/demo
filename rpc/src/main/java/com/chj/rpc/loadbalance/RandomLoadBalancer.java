package com.chj.rpc.loadbalance;

import com.chj.rpc.registry.ServiceMetadata;

import java.util.List;
import java.util.Random;

public class RandomLoadBalancer implements LoadBalancer{
    private final Random random =new Random();
    @Override
    public ServiceMetadata select(List<ServiceMetadata> metadataList) {
        int metadataIndex=random.nextInt(0,metadataList.size());
        return metadataList.get(metadataIndex);
    }
}
