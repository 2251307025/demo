package com.chj.rpc.message;

import lombok.Data;

import java.nio.charset.StandardCharsets;
@Data
public class Message {
    public static final byte[] MAGIC="杰杰".getBytes(StandardCharsets.UTF_8);
    private byte[] magic;
    private byte messageType;
    private byte[] body;
    public enum MessageType{
        REQUEST((byte) 1), RESPONSE((byte) 2);
        private final byte code;
        MessageType(byte code){
            this.code=code;
        }
        public byte getCode(){
            return code;
        }
    }
}
