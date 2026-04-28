package com.chj.rpc.codec;

import com.alibaba.fastjson2.JSONObject;
import com.chj.rpc.message.Message;
import com.chj.rpc.message.Response;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;

import java.nio.charset.StandardCharsets;

public class ResponseEncoder extends MessageToByteEncoder<Response> {

    @Override
    protected void encode(ChannelHandlerContext channelHandlerContext, Response response, ByteBuf out) throws Exception {

        byte[] logic = Message.MAGIC;
        byte messageType = Message.MessageType.RESPONSE.getCode();
        byte[] body = serializeRequest(response);
        int length =logic.length+Byte.BYTES+body.length;
        out.writeInt(length);
        out.writeBytes(logic);
        out.writeByte(messageType);
        out.writeBytes(body);
    }
    protected byte[] serializeRequest(Response request){
        return JSONObject.toJSONString(request).getBytes(StandardCharsets.UTF_8);
    }
}
