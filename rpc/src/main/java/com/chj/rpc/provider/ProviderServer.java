package com.chj.rpc.provider;

import com.chj.rpc.message.Request;
import com.chj.rpc.codec.RequestEncoder;
import com.chj.rpc.codec.ResponseEncoder;
import com.chj.rpc.codec.SSDecoder;
import com.chj.rpc.message.Response;
import com.chj.rpc.registry.DefaultServiceRegistry;
import com.chj.rpc.registry.RegistryConfig;
import com.chj.rpc.registry.ServiceMetadata;
import com.chj.rpc.registry.ServiceRegistry;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ProviderServer {
    private final ProviderProperties providerProperties;
    private final ServiceRegistry serviceRegistry;
    private final ProviderRegistry registry;
    private EventLoopGroup bossEventLoopGroup;
    private EventLoopGroup workerEventLoopGroup;

    public ProviderServer(ProviderProperties providerProperties) {
        this.serviceRegistry = new DefaultServiceRegistry();
        this.providerProperties=providerProperties;
        this.registry = new ProviderRegistry();
    }

    public <I> void register(Class<I> interfaceClass, I serviceInstance) {
        registry.register(interfaceClass, serviceInstance);
    }

    public void start() {
        bossEventLoopGroup = new NioEventLoopGroup();
        workerEventLoopGroup = new NioEventLoopGroup(providerProperties.getWorkThreadNum());
        try {
            serviceRegistry.init(providerProperties.getRegistryConfig());
            ServerBootstrap serverBootstrap = new ServerBootstrap();
            serverBootstrap.group(bossEventLoopGroup, workerEventLoopGroup)
                    .channel(NioServerSocketChannel.class)
                    .childHandler(new ChannelInitializer<NioSocketChannel>() {
                        @Override
                        protected void initChannel(NioSocketChannel nioSocketChannel) throws Exception {
                            nioSocketChannel.pipeline()
                                    .addLast(new SSDecoder())
                                    .addLast(new ResponseEncoder())
                                    .addLast(new RequestEncoder())
                                    .addLast(new ProviderHandler());
                        }
                    });
            serverBootstrap.bind(providerProperties.getPort()).sync();
            registry.allServiceName().stream().map(this::buildMetadata).toList().forEach(this.serviceRegistry::registerService);
        } catch (Exception e) {
            throw new RuntimeException("服务器启动异常", e);
        }
    }

    public ServiceMetadata buildMetadata(String serviceName) {
        ServiceMetadata metadata = new ServiceMetadata();
        metadata.setServiceName(serviceName);
        metadata.setPort(providerProperties.getPort());
        metadata.setHost(providerProperties.getHost());
        return metadata;
    }

    public void stop() {
        if (bossEventLoopGroup != null) {
            bossEventLoopGroup.shutdownGracefully();
        }
        if (workerEventLoopGroup != null) {
            workerEventLoopGroup.shutdownGracefully();
        }
    }

    public class ProviderHandler extends SimpleChannelInboundHandler<Request> {
        @Override
        protected void channelRead0(ChannelHandlerContext channelHandlerContext, Request request) throws Exception {
            ProviderRegistry.Invocation invocation = registry.findService(request.getServiceName());
            if (invocation == null) {
                Response failResponse = Response.fail(String.format("%s 没有对应的处理服务", request.getServiceName()), request.getRequestId());
                channelHandlerContext.writeAndFlush(failResponse);
                return;
            }
            try {
                Object result = invocation.invoke(request.getMethodName(), request.getParamsClass(), request.getParams());
                log.info("{},函数被调用了{},结果是{}", request.getServiceName(), request.getMethodName(), result);
                channelHandlerContext.writeAndFlush(Response.success(result, request.getRequestId()));
            } catch (Exception e) {
                Response failResponse = Response.fail(e.getMessage(), request.getRequestId());
                channelHandlerContext.writeAndFlush(failResponse);
            }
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
}
