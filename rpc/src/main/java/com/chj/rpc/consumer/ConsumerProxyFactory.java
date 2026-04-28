package com.chj.rpc.consumer;

import com.chj.rpc.codec.RequestEncoder;
import com.chj.rpc.codec.SSDecoder;
import com.chj.rpc.exception.RpcException;
import com.chj.rpc.loadbalance.LoadBalancer;
import com.chj.rpc.loadbalance.RandomLoadBalancer;
import com.chj.rpc.loadbalance.RoundRobinLoadBalancer;
import com.chj.rpc.message.Request;
import com.chj.rpc.message.Response;
import com.chj.rpc.registry.DefaultServiceRegistry;
import com.chj.rpc.registry.RegistryConfig;
import com.chj.rpc.registry.ServiceMetadata;
import com.chj.rpc.registry.ServiceRegistry;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioSocketChannel;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
@Slf4j
public class ConsumerProxyFactory {
    // 在途请求
    private final Map<Integer,CompletableFuture<Response>> inFlightRequestTable;

    private final ConnectionManager manager;

    private final ServiceRegistry serviceRegistry;
    private final ConsumerProperties consumerProperties;

    public ConsumerProxyFactory(ConsumerProperties consumerProperties) throws Exception {
        this.serviceRegistry = new DefaultServiceRegistry();
        serviceRegistry.init(consumerProperties.getRegistryConfig());
        this.manager = new ConnectionManager(createBootstrap(consumerProperties));
        this.inFlightRequestTable=new ConcurrentHashMap<>();
        this.consumerProperties=consumerProperties;
    }

    private Bootstrap createBootstrap(ConsumerProperties consumerProperties ){
        Bootstrap bootstrap=new Bootstrap();
        bootstrap.group(new NioEventLoopGroup(consumerProperties.getWorkThreadNum()))
                .channel(NioSocketChannel.class)
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, consumerProperties.getConnectTimeoutMs())
                .handler(new ChannelInitializer<NioSocketChannel>() {
                    @Override
                    protected void initChannel(NioSocketChannel nioSocketChannel) throws Exception {
                        nioSocketChannel.pipeline()
                                .addLast(new SSDecoder())
                                .addLast(new RequestEncoder())
                                .addLast(new ConsumerHandler());
                    }
                });
        return bootstrap;
    }
    private class ConsumerHandler extends SimpleChannelInboundHandler<Response>{
        @Override
        protected void channelRead0(ChannelHandlerContext channelHandlerContext, Response response) throws Exception {
            CompletableFuture<Response> requestFuture = inFlightRequestTable.remove(response.getRequestId());
            if (requestFuture==null){
                log.warn("request Id {}找不到",response.getRequestId());
                return;
            }
            requestFuture.complete(response);
        }
        @Override
        public void channelActive(ChannelHandlerContext ctx) throws Exception {
            log.info("地址{}连接了", ctx.channel().remoteAddress());
        }

        @Override
        public void channelInactive(ChannelHandlerContext ctx) throws Exception {
            log.info("地址{}断开了连接", ctx.channel().remoteAddress());
        }

        @Override
        public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
            log.info("发生了异常", cause);
            ctx.channel().close();
        }
    }
    public <I> I createConsumerProxy(Class<I> interfaceClass){
        return (I) Proxy.newProxyInstance(
                Thread.currentThread().getContextClassLoader(),
                new Class[]{interfaceClass},
                new ConsumerInvocationHandler(interfaceClass,creataLoadBalancer()));
    }
    private LoadBalancer creataLoadBalancer(){
        switch (this.consumerProperties.getLoadBalance()){
            case "robin":
                return new RoundRobinLoadBalancer();
            case "random":
                return new RandomLoadBalancer();
            default:
                throw new IllegalArgumentException(this.consumerProperties.getLoadBalance()+"负载均衡不支持");
        }
    }

    private class ConsumerInvocationHandler implements InvocationHandler{
        final Class<?> interfaceClass;
        final LoadBalancer loadBalancer;
        public ConsumerInvocationHandler(Class<?> interfaceClass,LoadBalancer loadBalancer){
            this.interfaceClass=interfaceClass;
            this.loadBalancer=loadBalancer;
        }
        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            if (method.getDeclaringClass()==Object.class) {
                return invokeObjectMethod(proxy,method, args);
            }
            CompletableFuture<Response> responseFutue =new CompletableFuture<>();
            try {
                List<ServiceMetadata> serviceMetadata = serviceRegistry.fetchServiceList(interfaceClass.getName());
                if (serviceMetadata.isEmpty()){
                    throw new RpcException(interfaceClass.getName()+"没有可用的提供者");
                }
                ServiceMetadata providerMetadata=loadBalancer.select(serviceMetadata);
                Channel channel = manager.getChannel(providerMetadata.getHost(), providerMetadata.getPort());
                if (channel==null){
                    throw new RpcException("provider 连接失败");
                }
                Request request = buildRequest(method, args);
                inFlightRequestTable.put(request.getRequestId(),responseFutue);
                channel.writeAndFlush(request).addListener(f->{
                    if (!f.isSuccess()){
                        inFlightRequestTable.remove(request.getRequestId());
                        responseFutue.completeExceptionally(f.cause());
                    }
                });
                Response response = responseFutue.get(consumerProperties.getRequestTimeoutMs(), TimeUnit.MILLISECONDS);
                return processResponse(response);
            } catch (RpcException e){
                throw e;
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        private static @NonNull Integer processResponse(Response response) {
            if (response.getCode()==200){
                Integer result = Integer.valueOf(response.getResult().toString());
                return result;
            }else {
                throw new RuntimeException(response.getErrorMessage());
            }
        }

        private @NonNull Request buildRequest(Method method, Object[] args) {
            Request request=new Request();
            request.setMethodName(method.getName());
            request.setParams(args);
            request.setParamsClass(method.getParameterTypes());
            request.setServiceName(interfaceClass.getName());
            return request;
        }

        private Object invokeObjectMethod(Object proxy, Method method, Object[] args) {
            if (method.getName().equals("toString")) {
                return "JJ Proxy Consumer "+interfaceClass.getName();
            }
            if (method.getName().equals("equals")){
                return proxy==args[0];
            }
            if (method.getName().equals("hashCode")){
                return System.identityHashCode(proxy);
            }
            throw new UnsupportedOperationException("代理对象不支持这个函数"+method.getName());
        }
    }
}
