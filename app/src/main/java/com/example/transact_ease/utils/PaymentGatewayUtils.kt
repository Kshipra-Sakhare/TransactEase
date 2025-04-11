package com.example.transact_ease.utils

import java.util.Random
import java.util.UUID

class PaymentGatewayUtils {
    companion object {
        fun getTransactionId(): String {
//        int currenNo = 1;
//        int nextNo = (currenNo + 1) % 1000000;
//        return String.format("%06d", nextNo);


//            val rnd = Random()
//            val s = 100000 + rnd.nextInt(900000)
//            val Id = s.toString()
//            return Id

            return "TXN_${UUID.randomUUID().toString().substring(0, 8)}_${System.currentTimeMillis()}"
        }
    }
}