package com.example.transact_ease.utils

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.os.Parcel
import android.os.Parcelable


/**
 * A container for an activity result as obtained from [Activity.onActivityResult]
 *
 * @see Activity.onActivityResult
 */
@SuppressLint("BanParcelableUsage")
class ActivityResult : Parcelable {
    /**
     * @return the resultCode
     */
    val resultCode: Int

    /**
     * @return the intent
     */
    val data: Intent?

    /**
     * Create a new instance
     *
     * @param resultCode status to indicate the success of the operation
     * @param data an intent that carries the result data
     */
    constructor(resultCode: Int, data: Intent?) {
        this.resultCode = resultCode
        this.data = data
    }

    internal constructor(`in`: Parcel) {
        resultCode = `in`.readInt()
        data = if (`in`.readInt() == 0) null else Intent.CREATOR.createFromParcel(`in`)
    }

    override fun toString(): String {
        return ("ActivityResult{"
                + "resultCode=" + resultCodeToString(resultCode)
                + ", data=" + data
                + '}')
    }

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeInt(resultCode)
        dest.writeInt(if (data == null) 0 else 1)
        if (data != null) {
            data.writeToParcel(dest, flags)
        }
    }

    override fun describeContents(): Int {
        return 0
    }

    companion object {
        /**
         * A readable representation of standard activity result codes
         *
         * @param resultCode the result code
         *
         * @return RESULT_OK, RESULT_CANCELED, or the number otherwise
         */
        fun resultCodeToString(resultCode: Int): String {
            return when (resultCode) {
                Activity.RESULT_OK -> "RESULT_OK"
                Activity.RESULT_CANCELED -> "RESULT_CANCELED"
                else -> resultCode.toString()
            }
        }

        @JvmField
        val CREATOR: Parcelable.Creator<ActivityResult?> =
            object : Parcelable.Creator<ActivityResult?> {
                override fun createFromParcel(`in`: Parcel): ActivityResult? {
                    return ActivityResult(`in`)
                }

                override fun newArray(size: Int): Array<ActivityResult?> {
                    return arrayOfNulls(size)
                }
            }
    }
}