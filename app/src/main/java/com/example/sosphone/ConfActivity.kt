package com.example.sosphone

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.sosphone.databinding.ActivityConfBinding
import com.google.i18n.phonenumbers.NumberParseException
import com.google.i18n.phonenumbers.PhoneNumberUtil
import java.util.Locale

class ConfActivity : AppCompatActivity() {

    private lateinit var confBinding: ActivityConfBinding
    private lateinit var sharedFich: SharedPreferences
    private lateinit var nameSharedPhone: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        confBinding = ActivityConfBinding.inflate(layoutInflater)
        setContentView(confBinding.root)

        initPreferentShared()
        cargarValoresGuardados()
        start()
    }

    private fun initPreferentShared() {
        val nameSharedFich = getString(R.string.name_preferen_shared_fich)
        this.nameSharedPhone = getString(R.string.name_shared_phone)
        this.sharedFich = getSharedPreferences(nameSharedFich, Context.MODE_PRIVATE)
    }

    private fun cargarValoresGuardados() {
        val modoGuardado = sharedFich.getString("modo_contacto", "Llamada")
        if (modoGuardado == "SMS") {
            confBinding.rbSms.isChecked = true
        } else {
            confBinding.rbLlamada.isChecked = true
        }
        confBinding.cbConfirmacion.isChecked = sharedFich.getBoolean("confirmar_accion", true)
    }

    override fun onResume() {
        super.onResume()
        val ret = intent.getBooleanExtra("back", false)
        if (ret) {
            confBinding.editPhone.setText("")
            Toast.makeText(this, R.string.msg_new_phone, Toast.LENGTH_LONG).show()
            intent.removeExtra("back")
        }
    }

    private fun start() {
        val sharedPhone: String? = sharedFich.getString(nameSharedPhone, null)
        if (!sharedPhone.isNullOrBlank()) {
            val fechaGuardada = sharedFich.getString("fecha_conf", obtenerFechaActualDatePicker()) ?: ""
            val modoGuardado = sharedFich.getString("modo_contacto", "Llamada") ?: "Llamada"
            val confirmarGuardado = sharedFich.getBoolean("confirmar_accion", true)
            startMainActivity(sharedPhone, fechaGuardada, modoGuardado, confirmarGuardado)
            return
        }

        confBinding.btnConf.setOnClickListener {
            val numberPhone = confBinding.editPhone.text.toString().trim()
            if (numberPhone.isEmpty()) {
                Toast.makeText(this, R.string.msg_empty_phone, Toast.LENGTH_LONG).show()
            } else if (!isValidPhoneNumber2(numberPhone, "ES")) {
                Toast.makeText(this, R.string.msg_not_valid_phone, Toast.LENGTH_LONG).show()
            } else {
                val fechaSeleccionada = obtenerFechaActualDatePicker()
                val modoSeleccionado = if (confBinding.rbSms.isChecked) "SMS" else "Llamada"
                val confirmarSeleccionado = confBinding.cbConfirmacion.isChecked

                sharedFich.edit().apply {
                    putString(nameSharedPhone, numberPhone)
                    putString("fecha_conf", fechaSeleccionada)
                    putString("modo_contacto", modoSeleccionado)
                    putBoolean("confirmar_accion", confirmarSeleccionado)
                    apply()
                }

                startMainActivity(
                    phone = numberPhone,
                    fecha = fechaSeleccionada,
                    modo = modoSeleccionado,
                    confirmar = confirmarSeleccionado
                )
            }
        }
    }

    private fun obtenerFechaActualDatePicker(): String {
        val dp = confBinding.dpFechaConf
        val dia = dp.dayOfMonth
        val mes = dp.month + 1
        val anio = dp.year
        return String.format(Locale.getDefault(), "%02d/%02d/%04d", dia, mes, anio)
    }

    private fun startMainActivity(
        phone: String,
        fecha: String,
        modo: String,
        confirmar: Boolean
    ) {
        val intent = Intent(this@ConfActivity, MainActivity::class.java).apply {
            val extras = Bundle().apply {
                putString(getString(R.string.string_phone), phone)
                putString("extra_fecha_conf", fecha)
                putString("extra_modo_contacto", modo)
                putBoolean("extra_confirmar_accion", confirmar)
            }
            putExtras(extras)
            addFlags(
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP
            )
        }
        startActivity(intent)
    }

    fun isValidPhoneNumber2(phoneNumber: String, countryCode: String): Boolean {
        val phoneUtil = PhoneNumberUtil.getInstance()
        return try {
            val number = phoneUtil.parse(phoneNumber, countryCode)
            phoneUtil.isValidNumber(number)
        } catch (e: NumberParseException) {
            e.printStackTrace()
            false
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    }
}