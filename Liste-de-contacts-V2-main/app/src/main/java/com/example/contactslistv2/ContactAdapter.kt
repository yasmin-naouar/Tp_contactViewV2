package com.example.contactslistv2

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.TextView
import androidx.core.net.toUri

/**
 * Adaptateur personnalisé pour afficher les contacts dans la ListView.
 */
class ContactAdapter(
    context: Context,
    private val contactsList: MutableList<Contact>,
) : ArrayAdapter<Contact>(context, 0, contactsList) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context).inflate(
            R.layout.item_contact, parent, false
        )

        val contact = getItem(position) ?: contactsList[position]

        val imgContact = view.findViewById<ImageView>(R.id.imgContact)
        val txtNomPrenom = view.findViewById<TextView>(R.id.txtNomPrenom)
        val txtTelephone = view.findViewById<TextView>(R.id.txtTelephone)

        val nomComplet = "${contact.prenom} ${contact.nom}".trim().ifEmpty {
            "${contact.nom} ${contact.prenom}".trim()
        }
        txtNomPrenom.text = nomComplet.ifEmpty { context.getString(R.string.app_name) }
        txtTelephone.text = contact.telephone.ifEmpty { "-" }

        if (contact.photoUri.isNotEmpty()) {
            try {
                imgContact.setImageURI(contact.photoUri.toUri())
            } catch (_: Exception) {
                imgContact.setImageResource(R.drawable.ic_avatar_default)
            }
        } else {
            imgContact.setImageResource(R.drawable.ic_avatar_default)
        }

        return view
    }
}
