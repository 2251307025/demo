package com.chj.rpc.consumer;

import com.chj.rpc.api.Add;
import com.chj.rpc.codec.RequestEncoder;
import com.chj.rpc.codec.ResponseEncoder;
import com.chj.rpc.codec.SSDecoder;
import com.chj.rpc.exception.RpcException;
import com.chj.rpc.message.Request;
import com.chj.rpc.message.Response;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioSocketChannel;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
@Slf4j
public class Consumer implements Add {
    // 在途请求
    private Map<Integer,CompletableFuture<Response>> inFlightRequestTable=new ConcurrentHashMap<>();

    private ConnectionManager manager =new ConnectionManager(createBootstrap());

    private Bootstrap createBootstrap(){
        Bootstrap bootstrap=new Bootstrap();
        bootstrap.group(new NioEventLoopGroup())
                .channel(NioSocketChannel.class)
                .handler(new ChannelInitializer<NioSocketChannel>() {
                    @Override
                    protected void initChannel(NioSocketChannel nioSocketChannel) throws Exception {
                        nioSocketChannel.pipeline()
                                .addLast(new SSDecoder())
                                .addLast(new RequestEncoder())
                                .addLast(new SimpleChannelInboundHandler<Response>() {
                                    @Override
                                    protected void channelRead0(ChannelHandlerContext channelHandlerContext, Response response) throws Exception {
                                        CompletableFuture<Response> requestFuture = inFlightRequestTable.remove(response.getRequestId());
                                        if (requestFuture==null){
                                            log.warn("request Id {}找不到",response.getRequestId());
                                            return;
                                        }
                                        requestFuture.complete(response);
                                    }
                                });
                    }
                });
        return bootstrap;
    }
    public Integer add(int a, int b) {
        try {
            CompletableFuture<Response> responseFutue =new CompletableFuture<>();
            Channel channel = manager.getChannel("localhost", 8888);
            if (channel==null){
                throw new RpcException("provider 连接失败");
            }
            Request request=new Request();
            request.setMethodName("add");
            request.setParams(new Object[]{a,b});
            request.setParamsClass(new Class[]{int.class,int.class});
            request.setServiceName(Add.class.getName());
            channel.writeAndFlush(request).addListener(f->{
                if (f.isSuccess()){
                    inFlightRequestTable.put(request.getRequestId(),responseFutue);
                }
            });
            Response response = responseFutue.get(3, TimeUnit.SECONDS);
            if (response.getCode()==200){
                Integer result = Integer.valueOf(response.getResult().toString());
                return result;
            }else {
                throw new RuntimeException(response.getErrorMessage());
            }
        } catch (RpcException e){
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Integer minus(int a, int b) {
        return a-b;
    }
}
