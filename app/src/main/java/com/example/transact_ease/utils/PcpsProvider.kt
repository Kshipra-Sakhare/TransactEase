package com.example.transact_ease.utils

import android.nfc.tech.IsoDep
import com.github.devnied.emvnfccard.parser.IProvider
import java.io.IOException

class PcscProvider : IProvider {

    private lateinit var tagCom: IsoDep

    fun setTagCom(tagCom: IsoDep) {
        this.tagCom = tagCom
    }

    override fun transceive(command: ByteArray?): ByteArray? {
        return try {
            tagCom.transceive(command)
        } catch (e: IOException) {
            e.printStackTrace()
            null
        }
    }

    override fun getAt(): ByteArray {
        return tagCom.historicalBytes ?: tagCom.hiLayerResponse ?: byteArrayOf()
    }
}
