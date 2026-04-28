package com.chj.rpc.consumer;

import com.chj.rpc.api.Add;
import com.chj.rpc.registry.RegistryConfig;

public class ConsumerApp {
    public static void main(String[] args) throws Exception {
        RegistryConfig registryConfig =new RegistryConfig();
        registryConfig.setRegisterType("zookeeper");
        registryConfig.setConnectString("127.0.0.1:2181");
        ConsumerProperties consumerProperties=new ConsumerProperties();
        consumerProperties.setRegistryConfig(registryConfig);
        ConsumerProxyFactory consumerProxyFactory=new ConsumerProxyFactory(consumerProperties);
        Add addConsumer = consumerProxyFactory.createConsumerProxy(Add.class);
        while (true){
            try {
                System.out.println(addConsumer.add(1, 2));
            }catch (Exception e){
                e.printStackTrace();
            }
            Thread.sleep(1000);
        }
    }
}
