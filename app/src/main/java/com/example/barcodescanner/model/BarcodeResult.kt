package com.example.barcodescanner.model

import android.os.Parcelable
import com.google.mlkit.vision.barcode.common.Barcode
import kotlinx.android.parcel.Parcelize

/**
 * Wrapper class for barcode result data to pass between activities
 */
@Parcelize
data class BarcodeResult(
    val format: Int,
    val formatName: String,
    val rawValue: String,
    val rawBytes: ByteArray?,
    val cornerPoints: Array<android.graphics.Point>?,
    val displayValue: String?,
    val valueType: Int,
    // Parsed data fields
    val email: Barcode.Email? = null,
    val phone: Barcode.Phone? = null,
    val url: Barcode.UrlBookmark? = null,
    val wifi: Barcode.WiFi? = null,
    val contactInfo: Barcode.ContactInfo? = null,
    val calendarEvent: Barcode.CalendarEvent? = null,
    val sms: Barcode.Sms? = null,
    val geoPoint: Barcode.GeoPoint? = null,
    val driverLicense: Barcode.DriverLicense? = null
) : Parcelable {

    companion object {
        fun fromBarcode(barcode: Barcode): BarcodeResult {
            return BarcodeResult(
                format = barcode.format,
                formatName = getFormatName(barcode.format),
                rawValue = barcode.rawValue ?: "",
                rawBytes = barcode.rawBytes,
                cornerPoints = barcode.cornerPoints,
                displayValue = barcode.displayValue,
                valueType = barcode.valueType,
                email = barcode.email,
                phone = barcode.phone,
                url = barcode.url,
                wifi = barcode.wifi,
                contactInfo = barcode.contactInfo,
                calendarEvent = barcode.calendarEvent,
                sms = barcode.sms,
                geoPoint = barcode.geoPoint,
                driverLicense = barcode.driverLicense
            )
        }

        private fun getFormatName(format: Int): String {
            return when (format) {
                Barcode.FORMAT_QR_CODE -> "QR Code"
                Barcode.FORMAT_DATA_MATRIX -> "Data Matrix"
                Barcode.FORMAT_PDF417 -> "PDF417"
                Barcode.FORMAT_AZTEC -> "Aztec"
                Barcode.FORMAT_EAN_13 -> "EAN-13"
                Barcode.FORMAT_EAN_8 -> "EAN-8"
                Barcode.FORMAT_UPC_A -> "UPC-A"
                Barcode.FORMAT_UPC_E -> "UPC-E"
                Barcode.FORMAT_CODABAR -> "Codabar"
                Barcode.FORMAT_CODE_39 -> "Code 39"
                Barcode.FORMAT_CODE_93 -> "Code 93"
                Barcode.FORMAT_CODE_128 -> "Code 128"
                Barcode.FORMAT_ITF -> "ITF"
                Barcode.FORMAT_ISBN -> "ISBN"
                else -> "غير معروف"
            }
        }
    }

    /**
     * Get all parsed data as a list of key-value pairs for display
     */
    fun getParsedData(): List<Pair<String, String>> {
        val data = mutableListOf<Pair<String, String>>()

        email?.let {
            it.address?.let { data.add("البريد الإلكتروني" to it) }
            it.subject?.let { data.add("الموضوع" to it) }
            it.body?.let { data.add("النص" to it) }
            it.type?.let { data.add("النوع" to getEmailTypeName(it)) }
        }

        phone?.let {
            it.number?.let { data.add("رقم الهاتف" to it) }
            it.type?.let { data.add("النوع" to getPhoneTypeName(it)) }
        }

        url?.let {
            it.url?.let { data.add("الرابط" to it) }
            it.title?.let { data.add("العنوان" to it) }
        }

        wifi?.let {
            it.ssid?.let { data.add("اسم الشبكة (SSID)" to it) }
            it.password?.let { data.add("كلمة المرور" to it) }
            it.encryptionType?.let { data.add("نوع التشفير" to getWifiEncryptionName(it)) }
        }

        contactInfo?.let {
            it.name?.formattedName?.let { data.add("الاسم" to it) }
            it.phones?.forEachIndexed { index, phone ->
                phone.number?.let { data.add("هاتف ${index + 1}" to it) }
            }
            it.emails?.forEachIndexed { index, email ->
                email.address?.let { data.add("بريد ${index + 1}" to it) }
            }
            it.addresses?.forEachIndexed { index, address ->
                address.addressLines?.joinToString(", ")?.let { data.add("عنوان ${index + 1}" to it) }
            }
            it.urls?.forEachIndexed { index, url ->
                url?.let { data.add("رابط ${index + 1}" to it) }
            }
            it.organization?.let { data.add("المنظمة" to it) }
            it.title?.let { data.add("المنصب" to it) }
        }

        calendarEvent?.let {
            it.summary?.let { data.add("العنوان" to it) }
            it.description?.let { data.add("الوصف" to it) }
            it.location?.let { data.add("الموقع" to it) }
            it.organizer?.let { data.add("المنظم" to it) }
            it.start?.let { data.add("البدء" to it.toString()) }
            it.end?.let { data.add("النهاية" to it.toString()) }
        }

        sms?.let {
            it.phoneNumber?.let { data.add("الرقم" to it) }
            it.message?.let { data.add("الرسالة" to it) }
        }

        geoPoint?.let {
            data.add("خط العرض" to it.lat.toString())
            data.add("خط الطول" to it.lng.toString())
        }

        driverLicense?.let {
            it.firstName?.let { data.add("الاسم الأول" to it) }
            it.lastName?.let { data.add("الاسم الأخير" to it) }
            it.middleName?.let { data.add("الاسم الأوسط" to it) }
            it.gender?.let { data.add("الجنس" to it) }
            it.addressStreet?.let { data.add("الشارع" to it) }
            it.addressCity?.let { data.add("المدينة" to it) }
            it.addressState?.let { data.add("الولاية/المحافظة" to it) }
            it.addressZip?.let { data.add("الرمز البريدي" to it) }
            it.licenseNumber?.let { data.add("رقم الرخصة" to it) }
            it.issuingCountry?.let { data.add("بلد الإصدار" to it) }
            it.birthDate?.let { data.add("تاريخ الميلاد" to it) }
            it.expiryDate?.let { data.add("تاريخ الانتهاء" to it) }
            it.issueDate?.let { data.add("تاريخ الإصدار" to it) }
        }

        return data
    }

    private fun getEmailTypeName(type: Int): String {
        return when (type) {
            Barcode.Email.TYPE_HOME -> "منزلي"
            Barcode.Email.TYPE_WORK -> "عمل"
            else -> "غير معروف"
        }
    }

    private fun getPhoneTypeName(type: Int): String {
        return when (type) {
            Barcode.Phone.TYPE_HOME -> "منزلي"
            Barcode.Phone.TYPE_WORK -> "عمل"
            Barcode.Phone.TYPE_MOBILE -> "جوال"
            Barcode.Phone.TYPE_FAX -> "فاكس"
            else -> "غير معروف"
        }
    }

    private fun getWifiEncryptionName(type: Int): String {
        return when (type) {
            Barcode.WiFi.ENCRYPTION_TYPE_WPA -> "WPA"
            Barcode.WiFi.ENCRYPTION_TYPE_WEP -> "WEP"
            Barcode.WiFi.ENCRYPTION_TYPE_OPEN -> "مفتوح (بدون تشفير)"
            else -> "غير معروف"
        }
    }
}
