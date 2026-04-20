package expo.modules.nfcmodule

import android.nfc.cardemulation.HostApduService
import android.os.Bundle
import android.os.Handler
import android.os.Looper

class NdefHostApduService : HostApduService() {

    companion object {
        var ndefPayload: ByteArray = byteArrayOf()
        var onReadListener: (() -> Unit)? = null
    }

    private val RESP_OK   = byteArrayOf(0x90.toByte(), 0x00.toByte())
    private val RESP_FAIL = byteArrayOf(0x6A.toByte(), 0x82.toByte())

    private val CC_FILE_ID   = byteArrayOf(0xE1.toByte(), 0x03.toByte())
    private val NDEF_FILE_ID = byteArrayOf(0xE1.toByte(), 0x04.toByte())

    private val NDEF_AID = byteArrayOf(
        0xD2.toByte(), 0x76.toByte(), 0x00.toByte(), 0x00.toByte(),
        0x85.toByte(), 0x01.toByte(), 0x01.toByte()
    )

    private var appSelected  = false
    private var ccSelected   = false
    private var ndefSelected = false

    override fun processCommandApdu(commandApdu: ByteArray, extras: Bundle?): ByteArray {
        if (commandApdu.size < 4) return RESP_FAIL

        val ins = commandApdu[1]
        val p1  = commandApdu[2]
        val p2  = commandApdu[3]

        // SELECT (INS = 0xA4)
        if (ins == 0xA4.toByte()) {
            if (p1 == 0x04.toByte() && p2 == 0x00.toByte()) {
                val lc = if (commandApdu.size >= 5) commandApdu[4].toInt() and 0xFF else 0
                if (commandApdu.size >= 5 + lc && lc == NDEF_AID.size) {
                    val aid = commandApdu.copyOfRange(5, 5 + lc)
                    if (aid.contentEquals(NDEF_AID)) {
                        appSelected  = true
                        ccSelected   = false
                        ndefSelected = false
                        return RESP_OK
                    }
                }
                return RESP_FAIL
            }

            if (p1 == 0x00.toByte() && p2 == 0x0C.toByte()) {
                if (!appSelected) return RESP_FAIL
                val lc = if (commandApdu.size >= 5) commandApdu[4].toInt() and 0xFF else 0
                if (commandApdu.size < 5 + lc || lc < 2) return RESP_FAIL

                val fileId = commandApdu.copyOfRange(5, 5 + lc)
                return when {
                    fileId.contentEquals(CC_FILE_ID) -> {
                        ccSelected   = true
                        ndefSelected = false
                        RESP_OK
                    }
                    fileId.contentEquals(NDEF_FILE_ID) -> {
                        ndefSelected = true
                        ccSelected   = false
                        RESP_OK
                    }
                    else -> RESP_FAIL
                }
            }
            return RESP_FAIL
        }

        // READ BINARY (INS = 0xB0)
        if (ins == 0xB0.toByte()) {
            val offset = ((p1.toInt() and 0xFF) shl 8) or (p2.toInt() and 0xFF)
            var length = if (commandApdu.size >= 5) commandApdu[4].toInt() and 0xFF else 0
            if (length == 0) length = 256

            if (ccSelected) {
                return readBinary(buildCapabilityContainer(), offset, length)
            }

            if (ndefSelected) {
                val nlen = byteArrayOf(
                    (ndefPayload.size shr 8).toByte(),
                    (ndefPayload.size and 0xFF).toByte()
                )
                val fullNdef = nlen + ndefPayload
                val result = readBinary(fullNdef, offset, length)

                if (offset + length >= fullNdef.size) {
                    Handler(Looper.getMainLooper()).post {
                        onReadListener?.invoke()
                    }
                }
                return result
            }
        }

        return RESP_FAIL
    }

    private fun readBinary(data: ByteArray, offset: Int, length: Int): ByteArray {
        if (offset >= data.size) return RESP_FAIL
        val readLen = minOf(length, data.size - offset)
        return data.copyOfRange(offset, offset + readLen) + RESP_OK
    }

    private fun buildCapabilityContainer(): ByteArray = byteArrayOf(
        0x00, 0x0F,
        0x20,
        0x00, 0xFF.toByte(),
        0x00, 0xFF.toByte(),
        0x04, 0x06,
        0xE1.toByte(), 0x04,
        0x03.toByte(), 0xE8.toByte(),
        0x00,
        0xFF.toByte()
    )

    override fun onDeactivated(reason: Int) {
        appSelected  = false
        ccSelected   = false
        ndefSelected = false
    }
}