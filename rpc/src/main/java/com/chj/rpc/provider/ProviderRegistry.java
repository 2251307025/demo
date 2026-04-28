package com.chj.rpc.provider;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ProviderRegistry {
    private  final Map<String, Invocation<?>> serviceInstanceMap=new ConcurrentHashMap<>();
    public List<String> allServiceName(){
        return new ArrayList<>(serviceInstanceMap.keySet());
    }
    public static class Invocation<I>{
        final Class<I> intefaceClass;
        final I serviceInstance;
        public Invocation(Class<I> intefaceClass, I serviceInstance){
            this.serviceInstance=serviceInstance;
            this.intefaceClass=intefaceClass;
        }
        public Object invoke(String methodName,Class<?>[] paramsClass,Object[] params) throws Exception{
            Method invokeMethod = intefaceClass.getDeclaredMethod(methodName, paramsClass);
            return invokeMethod.invoke(serviceInstance, params);
        }

    }
    public <I> void register(Class<I> interfaceClass,I serviceInstance){
        if (!interfaceClass.isInterface()) {
            throw new IllegalArgumentException("注册类型需要是接口");
        }
        if (serviceInstanceMap.putIfAbsent(interfaceClass.getName(),new Invocation<>(interfaceClass,serviceInstance))!=null){
            throw new IllegalArgumentException(interfaceClass.getName()+"重复注册");
        }
    }
    public Invocation findService(String serviceName){
        return serviceInstanceMap.get(serviceName);
    }
}
