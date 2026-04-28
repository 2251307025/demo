package com.chj.rpc.consumer;

import com.chj.rpc.registry.RegistryConfig;
import lombok.Data;

@Data
public class ConsumerProperties {
    private Integer workThreadNum=4;
    private Integer connectTimeoutMs=3000;
    private Integer requestTimeoutMs=3000;
    private RegistryConfig registryConfig=new RegistryConfig();
    private String loadBalance="robin";
}
