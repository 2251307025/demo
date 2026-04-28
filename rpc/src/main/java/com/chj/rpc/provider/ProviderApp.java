package com.chj.rpc.provider;

import com.chj.rpc.api.Add;
import com.chj.rpc.registry.RegistryConfig;

public class ProviderApp {
    public static void main(String[] args) {
        RegistryConfig registryConfig =new RegistryConfig();
        registryConfig.setRegisterType("zookeeper");
        registryConfig.setConnectString("127.0.0.1:2181");
        ProviderServer providerServer=new ProviderServer("127.0.0.1",8887, registryConfig);
        providerServer.register(Add.class,new AddImpl());
        providerServer.start();
    }
}
