package com.chj.rpc.provider;

import com.chj.rpc.api.Add;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.LockSupport;

public class AddImpl implements Add {
    @Override
    public Integer add(int a, int b) {
//        LockSupport.parkNanos(TimeUnit.SECONDS.toNanos(4));
        return a+b;
    }

    @Override
    public Integer minus(int a, int b) {
        return a-b;
    }

    private int privateAdd(int a, int b){
        return a-b;
    }
}
