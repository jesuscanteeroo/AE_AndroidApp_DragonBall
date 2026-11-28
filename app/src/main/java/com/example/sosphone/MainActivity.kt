package com.example.sosphone

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.sosphone.databinding.ActivityPpalBinding

class MainActivity : AppCompatActivity() {

    private lateinit var mainBinding: ActivityPpalBinding
    private var phoneSOS: String? = null
    private var fechaConfig: String = ""
    private var modoContacto: String = "Llamada"
    private var confirmarAccion: Boolean = true

    private lateinit var requestPermissionLauncher: ActivityResultLauncher<String>
    private var permisionPhone = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        mainBinding = ActivityPpalBinding.inflate(layoutInflater)
        setContentView(mainBinding.root)

        enableEdgeToEdge()

        ViewCompat.setOnApplyWindowInsetsListener(mainBinding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )
            insets
        }

        init()
        initEventCall()
        initEventWeb()
        initEventEmail()
        initEventLocation()
        initEventFrases()
        initEventVideos()
    }

    override fun onResume() {
        super.onResume()

        permisionPhone = isPermissionCall()

        val nameSharedFich = getString(R.string.name_preferen_shared_fich)
        val nameSharedPhone = getString(R.string.name_shared_phone)
        val sharedFich = getSharedPreferences(nameSharedFich, Context.MODE_PRIVATE)

        val stringPhone = getString(R.string.string_phone)
        phoneSOS = intent.getStringExtra(stringPhone)
            ?: sharedFich.getString(nameSharedPhone, null)

        fechaConfig = intent.getStringExtra("extra_fecha_conf")
            ?: sharedFich.getString("fecha_conf", "")
                    ?: ""

        modoContacto = intent.getStringExtra("extra_modo_contacto")
            ?: sharedFich.getString("modo_contacto", "Llamada")
                    ?: "Llamada"

        confirmarAccion = intent.getBooleanExtra(
            "extra_confirmar_accion",
            sharedFich.getBoolean("confirmar_accion", true)
        )

        mainBinding.txtPhone.text =
            getString(R.string.numero_introducido, phoneSOS)
    }

    private fun init() {
        registerLauncher()

        mainBinding.ivChangePhone.setOnClickListener {
            val nameSharedFich = getString(R.string.name_preferen_shared_fich)
            val nameSharedPhone = getString(R.string.name_shared_phone)

            val sharedFich = getSharedPreferences(nameSharedFich, Context.MODE_PRIVATE)
            sharedFich.edit().remove(nameSharedPhone).apply()

            val intent = Intent(this, ConfActivity::class.java).apply {
                addFlags(
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                            Intent.FLAG_ACTIVITY_SINGLE_TOP
                )
                putExtra("back", true)
            }

            startActivity(intent)
        }
    }

    private fun initEventWeb() {
        mainBinding.btnWeb.setOnClickListener {
            val webIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://es.dragon-ball-official.com/")
            )
            startActivity(webIntent)
        }
    }

    private fun initEventEmail() {
        mainBinding.btnEmail.setOnClickListener {
            val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:")
            }
            startActivity(emailIntent)
        }
    }

    private fun initEventLocation() {
        mainBinding.btnLocation.setOnClickListener {
            val locationIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("geo:0,0?q=Patrocinio+De+Biedma")
            )
            startActivity(locationIntent)
        }
    }

    private fun registerLauncher() {
        requestPermissionLauncher = registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted ->
            if (isGranted) {
                permisionPhone = true
            } else {
                Toast.makeText(
                    this,
                    "Necesitas habilitar los permisos",
                    Toast.LENGTH_LONG
                ).show()
                goToConfiguracionApp()
            }
        }
    }

    private fun initEventCall() {
        mainBinding.button.setOnClickListener {
            val number = phoneSOS
            if (number.isNullOrBlank()) {
                Toast.makeText(
                    this,
                    "No hay un número configurado",
                    Toast.LENGTH_LONG
                ).show()
                return@setOnClickListener
            }

            if (confirmarAccion) {
                val detalleFecha = if (fechaConfig.isNotBlank()) " ($fechaConfig)" else ""
                AlertDialog.Builder(this)
                    .setTitle("Confirmar $modoContacto")
                    .setMessage("¿Deseas realizar la acción por $modoContacto al $number$detalleFecha?")
                    .setPositiveButton("Aceptar") { _, _ ->
                        ejecutarAccionContacto(number)
                    }
                    .setNegativeButton("Cancelar", null)
                    .show()
            } else {
                ejecutarAccionContacto(number)
            }
        }
    }

    private fun ejecutarAccionContacto(number: String) {
        if (modoContacto == "SMS") {
            val smsIntent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("smsto:$number")
                putExtra(
                    "sms_body",
                    if (fechaConfig.isNotBlank()) "Aviso SOS ($fechaConfig)" else "Aviso SOS"
                )
            }
            startActivity(smsIntent)
        } else {
            val intent = Intent(this, CallActivity::class.java).apply {
                putExtra(getString(R.string.string_phone), number)
            }
            startActivity(intent)
        }
    }

    private fun initEventFrases() {
        mainBinding.btnFrases.setOnClickListener {
            val intent = Intent(this, FrasesActivity::class.java)
            startActivity(intent)
        }
    }

    private fun initEventVideos() {
        mainBinding.btnVideos.setOnClickListener {
            val intent = Intent(this, VideosActivity::class.java)
            startActivity(intent)
        }
    }

    private fun isPermissionCall(): Boolean {
        return if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
            true
        } else {
            isPermissionToUser()
        }
    }

    private fun isPermissionToUser(): Boolean {
        return ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.CALL_PHONE
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun call() {
        val number = phoneSOS

        if (number.isNullOrBlank()) {
            Toast.makeText(
                this,
                "No hay un número configurado",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        val intent = Intent(Intent.ACTION_CALL).apply {
            data = Uri.parse("tel:$number")
        }
        startActivity(intent)
    }

    private fun goToConfiguracionApp() {
        val intent =
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", packageName, null)
            }
        startActivity(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    }
}