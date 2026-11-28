kotlin
package com.example.barcodescanner.model

import com.google.mlkit.vision.barcode.common.Barcode
import java.io.Serializable

data class BarcodeResult(
    val format: Int,
    val formatName: String,
    val rawValue: String,
    val rawBytes: ByteArray?,
    val displayValue: String?,
    val valueType: Int,
    val parsedItems: List<Pair<String, String>>
) : Serializable {

    companion object {
        fun fromBarcode(barcode: Barcode): BarcodeResult {
            return BarcodeResult(
                format = barcode.format,
                formatName = getFormatName(barcode.format),
                rawValue = barcode.rawValue ?: "",
                rawBytes = barcode.rawBytes,
                displayValue = barcode.displayValue,
                valueType = barcode.valueType,
                parsedItems = extractParsedData(barcode)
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
                else -> "غير معروف"
            }
        }

        private fun extractParsedData(barcode: Barcode): List<Pair<String, String>> {
            val data = mutableListOf<Pair<String, String>>()
            barcode.email?.let {
                it.address?.let { v -> data.add("البريد الإلكتروني" to v) }
                it.subject?.let { v -> data.add("الموضوع" to v) }
                it.body?.let { v -> data.add("النص" to v) }
                data.add("النوع" to getEmailTypeName(it.type))
            }
            barcode.phone?.let {
                it.number?.let { v -> data.add("رقم الهاتف" to v) }
                data.add("النوع" to getPhoneTypeName(it.type))
            }
            barcode.url?.let {
                it.url?.let { v -> data.add("الرابط" to v) }
                it.title?.let { v -> data.add("العنوان" to v) }
            }
            barcode.wifi?.let {
                it.ssid?.let { v -> data.add("اسم الشبكة (SSID)" to v) }
                it.password?.let { v -> data.add("كلمة المرور" to v) }
                data.add("نوع التشفير" to getWifiEncryptionName(it.encryptionType))
            }
            barcode.contactInfo?.let {
                it.name?.formattedName?.let { v -> data.add("الاسم" to v) }
                it.phones.forEachIndexed { index, phone ->
                    phone.number?.let { v -> data.add("هاتف ${index + 1}" to v) }
                }
                it.emails.forEachIndexed { index, email ->
                    email.address?.let { v -> data.add("بريد ${index + 1}" to v) }
                }
                it.addresses.forEachIndexed { index, address ->
                    address.addressLines.joinToString(", ").takeIf { it.isNotEmpty() }?.let { v -> data.add("عنوان ${index + 1}" to v) }
                }
                it.urls.forEachIndexed { index, url ->
                    data.add("رابط ${index + 1}" to url)
                }
                it.organization?.let { v -> data.add("المنظمة" to v) }
                it.title?.let { v -> data.add("المنصب" to v) }
            }
            barcode.calendarEvent?.let {
                it.summary?.let { v -> data.add("العنوان" to v) }
                it.description?.let { v -> data.add("الوصف" to v) }
                it.location?.let { v -> data.add("الموقع" to v) }
                it.organizer?.let { v -> data.add("المنظم" to v) }
                it.start?.rawValue?.let { v -> data.add("البدء" to v) }
                it.end?.rawValue?.let { v -> data.add("النهاية" to v) }
            }
            barcode.sms?.let {
                it.phoneNumber?.let { v -> data.add("الرقم" to v) }
                it.message?.let { v -> data.add("الرسالة" to v) }
            }
            barcode.geoPoint?.let {
                data.add("خط العرض" to it.lat.toString())
                data.add("خط الطول" to it.lng.toString())
            }
            barcode.driverLicense?.let {
                it.firstName?.let { v -> data.add("الاسم الأول" to v) }
                it.lastName?.let { v -> data.add("الاسم الأخير" to v) }
                it.middleName?.let { v -> data.add("الاسم الأوسط" to v) }
                it.gender?.let { v -> data.add("الجنس" to v) }
                it.addressStreet?.let { v -> data.add("الشارع" to v) }
                it.addressCity?.let { v -> data.add("المدينة" to v) }
                it.addressState?.let { v -> data.add("الولاية/المحافظة" to v) }
                it.addressZip?.let { v -> data.add("الرمز البريدي" to v) }
                it.licenseNumber?.let { v -> data.add("رقم الرخصة" to v) }
                it.issuingCountry?.let { v -> data.add("بلد الإصدار" to v) }
                it.birthDate?.let { v -> data.add("تاريخ الميلاد" to v) }
                it.expiryDate?.let { v -> data.add("تاريخ الانتهاء" to v) }
                it.issueDate?.let { v -> data.add("تاريخ الإصدار" to v) }
            }
            return data
        }

        private fun getEmailTypeName(type: Int): String = when (type) {
            Barcode.Email.TYPE_HOME -> "منزلي"
            Barcode.Email.TYPE_WORK -> "عمل"
            else -> "غير معروف"
        }

        private fun getPhoneTypeName(type: Int): String = when (type) {
            Barcode.Phone.TYPE_HOME -> "منزلي"
            Barcode.Phone.TYPE_WORK -> "عمل"
            Barcode.Phone.TYPE_MOBILE -> "جوال"
            Barcode.Phone.TYPE_FAX -> "فاكس"
            else -> "غير معروف"
        }

        private fun getWifiEncryptionName(type: Int): String = when (type) {
            Barcode.WiFi.TYPE_WPA -> "WPA"
            Barcode.WiFi.TYPE_WEP -> "WEP"
            Barcode.WiFi.TYPE_OPEN -> "مفتوح (بدون تشفير)"
            else -> "غير معروف"
        }
    }

    fun getParsedData(): List<Pair<String, String>> = parsedItems
}
