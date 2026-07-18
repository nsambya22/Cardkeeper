package de.mts.cardkeeper

import android.content.ContentProviderOperation
import android.content.Context
import android.provider.ContactsContract
import de.mts.cardkeeper.data.BusinessCard

object ContactsWriter {
    fun insert(context: Context, card: BusinessCard) {
        val ops = arrayListOf<ContentProviderOperation>()
        ops += ContentProviderOperation.newInsert(ContactsContract.RawContacts.CONTENT_URI)
            .withValue(ContactsContract.RawContacts.ACCOUNT_TYPE, null)
            .withValue(ContactsContract.RawContacts.ACCOUNT_NAME, null)
            .build()

        fun add(mime: String, vararg values: Pair<String, Any>) {
            val builder = ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                .withValueBackReference(ContactsContract.Data.RAW_CONTACT_ID, 0)
                .withValue(ContactsContract.Data.MIMETYPE, mime)
            values.forEach { (key, value) -> builder.withValue(key, value) }
            ops += builder.build()
        }

        if (card.fullName.isNotBlank()) add(
            ContactsContract.CommonDataKinds.StructuredName.CONTENT_ITEM_TYPE,
            ContactsContract.CommonDataKinds.StructuredName.DISPLAY_NAME to card.fullName
        )
        if (card.phone.isNotBlank()) add(
            ContactsContract.CommonDataKinds.Phone.CONTENT_ITEM_TYPE,
            ContactsContract.CommonDataKinds.Phone.NUMBER to card.phone,
            ContactsContract.CommonDataKinds.Phone.TYPE to ContactsContract.CommonDataKinds.Phone.TYPE_WORK
        )
        if (card.mobile.isNotBlank()) add(
            ContactsContract.CommonDataKinds.Phone.CONTENT_ITEM_TYPE,
            ContactsContract.CommonDataKinds.Phone.NUMBER to card.mobile,
            ContactsContract.CommonDataKinds.Phone.TYPE to ContactsContract.CommonDataKinds.Phone.TYPE_MOBILE
        )
        if (card.email.isNotBlank()) add(
            ContactsContract.CommonDataKinds.Email.CONTENT_ITEM_TYPE,
            ContactsContract.CommonDataKinds.Email.ADDRESS to card.email,
            ContactsContract.CommonDataKinds.Email.TYPE to ContactsContract.CommonDataKinds.Email.TYPE_WORK
        )
        if (card.company.isNotBlank() || card.jobTitle.isNotBlank()) add(
            ContactsContract.CommonDataKinds.Organization.CONTENT_ITEM_TYPE,
            ContactsContract.CommonDataKinds.Organization.COMPANY to card.company,
            ContactsContract.CommonDataKinds.Organization.TITLE to card.jobTitle,
            ContactsContract.CommonDataKinds.Organization.TYPE to ContactsContract.CommonDataKinds.Organization.TYPE_WORK
        )
        if (card.address.isNotBlank()) add(
            ContactsContract.CommonDataKinds.StructuredPostal.CONTENT_ITEM_TYPE,
            ContactsContract.CommonDataKinds.StructuredPostal.FORMATTED_ADDRESS to card.address,
            ContactsContract.CommonDataKinds.StructuredPostal.TYPE to ContactsContract.CommonDataKinds.StructuredPostal.TYPE_WORK
        )
        if (card.website.isNotBlank()) add(
            ContactsContract.CommonDataKinds.Website.CONTENT_ITEM_TYPE,
            ContactsContract.CommonDataKinds.Website.URL to card.website,
            ContactsContract.CommonDataKinds.Website.TYPE to ContactsContract.CommonDataKinds.Website.TYPE_WORK
        )
        if (card.notes.isNotBlank()) add(
            ContactsContract.CommonDataKinds.Note.CONTENT_ITEM_TYPE,
            ContactsContract.CommonDataKinds.Note.NOTE to card.notes
        )

        context.contentResolver.applyBatch(ContactsContract.AUTHORITY, ops)
    }
}
