package com.jdp.structural.adapter;

public interface PaymentGateway {
    PaymentReceipt pay(PaymentRequest request);
}
