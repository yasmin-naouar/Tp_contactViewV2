package com.example.contactslistv2

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.IntentCompat

class MainActivity : AppCompatActivity() {

    // Liste des contacts affichés
    private val allContacts = mutableListOf(
        Contact("naouar", "yassmmine", "94519984", "naouaryasmine03@gmail.com"),
        Contact("Bahri", "islem", "53779890", "bahriIslem@gmail.com"),
        Contact("kraiem", "ones", "06 98 76 54 32", "ones.kraiem@gmailS.com"),
        Contact("maiza", "ayoub", "07 11 22 33 44", "maiza.ayoub@gmail.com"),
        Contact("souhaob", "thebti", "06 55 44 33 22", "souhaib.thebti@gmail.com"),
    )

    private val displayedContacts = mutableListOf<Contact>()

    private lateinit var lvContacts: ListView
    private lateinit var adapter: ContactAdapter
    private lateinit var btnAjouterContact: View
    private lateinit var btnAjouterHeader: View
    private lateinit var txtNombreContacts: TextView
    private lateinit var etRecherche: EditText
    private lateinit var layoutEmptyState: View

    // Launcher pour récupérer les modifications renvoyées par DetailActivity
    private val detailLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val data = result.data ?: return@registerForActivityResult
            val position = data.getIntExtra(EXTRA_POSITION, -1)
            val contactModifie = IntentCompat.getSerializableExtra(data, EXTRA_CONTACT, Contact::class.java)

            if (contactModifie != null) {
                if (position >= 0 && position < allContacts.size) {
                    // Mise à jour d'un contact existant
                    allContacts[position] = contactModifie
                    Toast.makeText(this, getString(R.string.msg_contact_mis_a_jour), Toast.LENGTH_SHORT).show()
                } else {
                    // Ajout d'un nouveau contact
                    allContacts.add(contactModifie)
                    Toast.makeText(this, getString(R.string.msg_contact_ajoute), Toast.LENGTH_SHORT).show()
                }
                filterContacts(etRecherche.text.toString())
            }
        } else if (result.resultCode == RESULT_CANCELED) {
            Toast.makeText(this, getString(R.string.msg_operation_annulee), Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        lvContacts = findViewById(R.id.lvContacts)
        btnAjouterContact = findViewById(R.id.btnAjouterContact)
        btnAjouterHeader = findViewById(R.id.btnAjouterHeader)
        txtNombreContacts = findViewById(R.id.txtNombreContacts)
        etRecherche = findViewById(R.id.etRecherche)
        layoutEmptyState = findViewById(R.id.layoutEmptyState)

        displayedContacts.addAll(allContacts)
        adapter = ContactAdapter(this, displayedContacts)
        lvContacts.adapter = adapter

        updateContactCounter()

        // Filtrage en direct via la barre de recherche
        etRecherche.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterContacts(s?.toString() ?: "")
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // Clic sur un contact de la liste pour ouvrir le détail
        lvContacts.setOnItemClickListener { _, _, position, _ ->
            if (position in 0 until displayedContacts.size) {
                val contactSelectionne = displayedContacts[position]
                val realPosition = allContacts.indexOf(contactSelectionne)
                val intent = Intent(this, DetailActivity::class.java).apply {
                    putExtra(EXTRA_CONTACT, contactSelectionne)
                    putExtra(EXTRA_POSITION, realPosition)
                }
                detailLauncher.launch(intent)
            }
        }

        val ouvrirAjout = View.OnClickListener {
            val nouveauContact = Contact("", "", "", "")
            val intent = Intent(this, DetailActivity::class.java).apply {
                putExtra(EXTRA_CONTACT, nouveauContact)
                putExtra(EXTRA_POSITION, -1)
            }
            detailLauncher.launch(intent)
        }

        btnAjouterContact.setOnClickListener(ouvrirAjout)
        btnAjouterHeader.setOnClickListener(ouvrirAjout)
    }

    private fun filterContacts(query: String) {
        val q = query.trim().lowercase()
        displayedContacts.clear()
        if (q.isEmpty()) {
            displayedContacts.addAll(allContacts)
        } else {
            displayedContacts.addAll(allContacts.filter {
                it.nom.lowercase().contains(q) ||
                it.prenom.lowercase().contains(q) ||
                it.telephone.contains(q) ||
                it.email.lowercase().contains(q)
            })
        }
        adapter.notifyDataSetChanged()
        updateContactCounter()
    }

    private fun updateContactCounter() {
        val total = allContacts.size
        txtNombreContacts.text = if (total == 1) {
            getString(R.string.nb_contact_singular)
        } else {
            getString(R.string.nb_contacts_format, total)
        }

        if (displayedContacts.isEmpty()) {
            layoutEmptyState.visibility = View.VISIBLE
            lvContacts.visibility = View.GONE
        } else {
            layoutEmptyState.visibility = View.GONE
            lvContacts.visibility = View.VISIBLE
        }
    }

    companion object {
        const val EXTRA_CONTACT = "extra_contact"
        const val EXTRA_POSITION = "extra_position"
    }
}
