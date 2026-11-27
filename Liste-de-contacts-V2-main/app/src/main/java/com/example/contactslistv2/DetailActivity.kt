package com.example.contactslistv2

import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.IntentCompat
import androidx.core.net.toUri
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.io.File
import java.io.FileOutputStream

class DetailActivity : AppCompatActivity() {

    private lateinit var imgDetailPhoto: ImageView
    private lateinit var txtTitreHeader: TextView
    private lateinit var etNom: TextInputEditText
    private lateinit var etPrenom: TextInputEditText
    private lateinit var etTelephone: TextInputEditText
    private lateinit var etEmail: TextInputEditText
    private lateinit var tilNom: TextInputLayout
    private lateinit var tilPrenom: TextInputLayout
    private lateinit var tilTelephone: TextInputLayout
    private lateinit var tilEmail: TextInputLayout

    private lateinit var btnAppeler: View
    private lateinit var btnEmail: View
    private lateinit var btnChoisirPhoto: View
    private lateinit var btnPrendrePhoto: View
    private lateinit var btnEnregistrer: View
    private lateinit var btnAnnuler: View
    private lateinit var btnRetour: View

    private var currentPosition: Int = -1
    private var currentPhotoUri: String = ""

    // Launcher pour la sélection d'une photo depuis la galerie
    private val galleryLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent(),
    ) { uri: Uri? ->
        if (uri != null) {
            currentPhotoUri = uri.toString()
            imgDetailPhoto.setImageURI(uri)
            Toast.makeText(this, getString(R.string.msg_photo_selectionnee), Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Sélection de photo annulée", Toast.LENGTH_SHORT).show()
        }
    }

    // Launcher pour la capture d'une photo via l'appareil photo
    private val cameraLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            imgDetailPhoto.setImageBitmap(bitmap)
            try {
                val file = File(cacheDir, "contact_${System.currentTimeMillis()}.jpg")
                FileOutputStream(file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
                }
                currentPhotoUri = file.toUri().toString()
                Toast.makeText(this, "Photo prise avec succès", Toast.LENGTH_SHORT).show()
            } catch (_: Exception) {
                currentPhotoUri = ""
            }
        } else {
            Toast.makeText(this, "Capture photo annulée", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        imgDetailPhoto = findViewById(R.id.imgDetailPhoto)
        txtTitreHeader = findViewById(R.id.txtTitreHeader)
        etNom = findViewById(R.id.etNom)
        etPrenom = findViewById(R.id.etPrenom)
        etTelephone = findViewById(R.id.etTelephone)
        etEmail = findViewById(R.id.etEmail)

        tilNom = findViewById(R.id.tilNom)
        tilPrenom = findViewById(R.id.tilPrenom)
        tilTelephone = findViewById(R.id.tilTelephone)
        tilEmail = findViewById(R.id.tilEmail)

        btnAppeler = findViewById(R.id.btnAppeler)
        btnEmail = findViewById(R.id.btnEmail)
        btnChoisirPhoto = findViewById(R.id.btnChoisirPhoto)
        btnPrendrePhoto = findViewById(R.id.btnPrendrePhoto)
        btnEnregistrer = findViewById(R.id.btnEnregistrer)
        btnAnnuler = findViewById(R.id.btnAnnuler)
        btnRetour = findViewById(R.id.btnRetour)

        // Récupération des données passées par MainActivity
        val contact = IntentCompat.getSerializableExtra(intent, MainActivity.EXTRA_CONTACT, Contact::class.java)
        currentPosition = intent.getIntExtra(MainActivity.EXTRA_POSITION, -1)

        if (currentPosition == -1) {
            txtTitreHeader.text = getString(R.string.titre_nouveau_contact)
        } else {
            txtTitreHeader.text = getString(R.string.titre_detail_contact)
        }

        contact?.let {
            etNom.setText(it.nom)
            etPrenom.setText(it.prenom)
            etTelephone.setText(it.telephone)
            etEmail.setText(it.email)
            currentPhotoUri = it.photoUri

            if (it.photoUri.isNotEmpty()) {
                try {
                    imgDetailPhoto.setImageURI(it.photoUri.toUri())
                } catch (_: Exception) {
                    imgDetailPhoto.setImageResource(R.drawable.ic_avatar_default)
                }
            }
        }

        // Action Appeler (Intent implicite vers le composeur téléphonique)
        btnAppeler.setOnClickListener {
            val tel = etTelephone.text.toString().trim()
            if (tel.isNotEmpty()) {
                val callIntent = Intent(Intent.ACTION_DIAL).apply {
                    data = Uri.parse("tel:$tel")
                }
                try {
                    startActivity(callIntent)
                } catch (_: ActivityNotFoundException) {
                    Toast.makeText(this, getString(R.string.erreur_application_introuvable), Toast.LENGTH_SHORT).show()
                }
            } else {
                tilTelephone.error = getString(R.string.erreur_telephone_obligatoire)
            }
        }

        // Action Envoyer un e-mail (Intent implicite vers l'application de messagerie)
        btnEmail.setOnClickListener {
            val email = etEmail.text.toString().trim()
            if (email.isNotEmpty()) {
                val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                    data = Uri.parse("mailto:$email")
                }
                try {
                    startActivity(emailIntent)
                } catch (_: ActivityNotFoundException) {
                    Toast.makeText(this, getString(R.string.erreur_application_introuvable), Toast.LENGTH_SHORT).show()
                }
            } else {
                tilEmail.error = "Veuillez renseigner un e-mail"
            }
        }

        // Action Choisir photo (Galerie)
        btnChoisirPhoto.setOnClickListener {
            try {
                galleryLauncher.launch("image/*")
            } catch (_: Exception) {
                Toast.makeText(this, "Impossible d'accéder à la galerie", Toast.LENGTH_SHORT).show()
            }
        }

        // Action Prendre photo (Appareil photo)
        btnPrendrePhoto.setOnClickListener {
            try {
                cameraLauncher.launch(null)
            } catch (_: ActivityNotFoundException) {
                Toast.makeText(this, "Aucun appareil photo disponible", Toast.LENGTH_SHORT).show()
            }
        }

        // Action Enregistrer
        btnEnregistrer.setOnClickListener {
            val nom = etNom.text.toString().trim()
            val prenom = etPrenom.text.toString().trim()
            val telephone = etTelephone.text.toString().trim()
            val email = etEmail.text.toString().trim()

            // Réinitialiser les erreurs
            tilNom.error = null
            tilPrenom.error = null
            tilTelephone.error = null
            tilEmail.error = null

            // Validation des champs obligatoires
            var valide = true
            if (nom.isEmpty()) {
                tilNom.error = getString(R.string.erreur_nom_obligatoire)
                valide = false
            }
            if (prenom.isEmpty()) {
                tilPrenom.error = getString(R.string.erreur_prenom_obligatoire)
                valide = false
            }
            if (telephone.isEmpty()) {
                tilTelephone.error = getString(R.string.erreur_telephone_obligatoire)
                valide = false
            }

            if (!valide) return@setOnClickListener

            val contactModifie = Contact(
                nom = nom,
                prenom = prenom,
                telephone = telephone,
                email = email,
                photoUri = currentPhotoUri
            )

            val resultIntent = Intent().apply {
                putExtra(MainActivity.EXTRA_CONTACT, contactModifie)
                putExtra(MainActivity.EXTRA_POSITION, currentPosition)
            }
            setResult(RESULT_OK, resultIntent)
            finish()
        }

        // Action Annuler
        btnAnnuler.setOnClickListener {
            setResult(RESULT_CANCELED)
            finish()
        }

        // Bouton de retour en haut
        btnRetour.setOnClickListener {
            setResult(RESULT_CANCELED)
            finish()
        }
    }
}
