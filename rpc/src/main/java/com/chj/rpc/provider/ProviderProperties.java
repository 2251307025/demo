package com.chj.rpc.provider;

import com.chj.rpc.registry.RegistryConfig;
import lombok.Data;

@Data
public class ProviderProperties {
    private RegistryConfig registryConfig;
    private String host;
    private int port;
    private int workThreadNum = 4;
}
