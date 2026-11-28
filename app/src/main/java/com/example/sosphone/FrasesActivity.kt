package com.example.sosphone

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.sosphone.databinding.ActivityFrasesBinding
import java.util.Locale
import kotlin.random.Random

class FrasesActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var binding: ActivityFrasesBinding
    private lateinit var tts: TextToSpeech
    private var ttsPreparado = false

    private val cargaHandler = Handler(Looper.getMainLooper())
    private var mostrarContenidoRunnable: Runnable? = null

    private val frasesDragonBall = listOf(
        "¡Kamehameha!",
        "¡Su nivel de pelea es de más de ocho mil!",
        "¡Yo soy el guerrero legendario... Super Saiyan Son Goku!",
        "¡Sal de ahí, Shenlong, y cumple mi deseo!",
        "¡No soy ni Goku ni Vegeta, soy el único que podrá vencerte!",
        "¡Aún no hemos terminado, este es solo el comienzo de la pelea!",
        "¡Resplandor Final!",
        "¡Semillas del ermitaño!",
        "¡El orgullo del príncipe de los Saiyans no se pisa tan fácil!",
        "¡A la carga, amigos, por la paz de la Tierra!",
        "¡Por el poder de la tortuga ermitaña, no me rendiré!",
        "¡Un verdadero guerrero nunca deja de entrenar!",
        "¡Por el universo entero, no dejaré que la oscuridad gane!",
        "¡La fusión definitiva está a punto de comenzar!",
        "¡Incluso más allá de los límites, mi corazón sigue luchando!",
        "¡El poder de un dios está despierto dentro de mí!",
        "¡Superaré mis propios límites, cueste lo que cueste!",
        "¡Los guerreros del Universo siete jamás nos rendiremos!",
        "¡Este es el verdadero poder del instinto!"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityFrasesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        tts = TextToSpeech(this, this)

        binding.btnEscucharFrase.setOnClickListener {
            reproducirFraseAleatoria()
        }

        binding.btnVolverPrincipalFrases.setOnClickListener {
            volverAPrincipal()
        }

        iniciarCargaConProgressBar()
    }

    private fun iniciarCargaConProgressBar() {
        mostrarContenidoRunnable?.let { cargaHandler.removeCallbacks(it) }

        // Durante 5 segundos: solo se muestra el ProgressBar
        binding.mainFrases.visibility = View.GONE
        binding.progressCargandoFrases.visibility = View.VISIBLE

        val runnable = Runnable {
            binding.progressCargandoFrases.visibility = View.GONE
            binding.mainFrases.visibility = View.VISIBLE
        }

        mostrarContenidoRunnable = runnable
        cargaHandler.postDelayed(runnable, 5000L)
    }

    private fun reproducirFraseAleatoria() {
        val frase = frasesDragonBall[Random.nextInt(frasesDragonBall.size)]
        binding.tvFraseActual.text = frase

        if (ttsPreparado) {
            tts.speak(frase, TextToSpeech.QUEUE_FLUSH, null, "utterance_dragonball")
        } else {
            Toast.makeText(
                this,
                "El motor de voz aún se está inicializando",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun volverAPrincipal() {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        startActivity(intent)
        finish()
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val idiomaResult = tts.setLanguage(Locale("es", "ES"))
            ttsPreparado = idiomaResult != TextToSpeech.LANG_MISSING_DATA &&
                    idiomaResult != TextToSpeech.LANG_NOT_SUPPORTED

            if (!ttsPreparado) {
                tts.setLanguage(Locale.getDefault())
                ttsPreparado = true
            }
        } else {
            Toast.makeText(
                this,
                "No se ha podido iniciar TextToSpeech",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun onDestroy() {
        mostrarContenidoRunnable?.let { cargaHandler.removeCallbacks(it) }
        if (::tts.isInitialized) {
            tts.stop()
            tts.shutdown()
        }
        super.onDestroy()
    }
}