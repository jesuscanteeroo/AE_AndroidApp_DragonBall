package com.example.sosphone

import android.content.Intent
import android.graphics.SurfaceTexture
import android.media.MediaPlayer
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Surface
import android.view.TextureView
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.sosphone.databinding.ActivityDragonBallBinding
import kotlin.random.Random

class VideosActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDragonBallBinding

    private val handler = Handler(Looper.getMainLooper())
    private var runnableTirada: Runnable? = null

    private val opcionesTiempo = listOf("1 seg", "2 seg", "3 seg")
    private var delayMillis: Long = 1000L

    private var mediaPlayer: MediaPlayer? = null
    private var videoSurface: Surface? = null
    private var pendingRawResId: Int? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityDragonBallBinding.inflate(layoutInflater)
        setContentView(binding.root)

        configurarTextureView()
        configurarSpinnerTiempo()
        configurarBotones()
    }

    private fun configurarTextureView() {
        binding.vvPersonajeJuego.surfaceTextureListener =
            object : TextureView.SurfaceTextureListener {
                override fun onSurfaceTextureAvailable(
                    surface: SurfaceTexture,
                    width: Int,
                    height: Int
                ) {
                    videoSurface = Surface(surface)
                    pendingRawResId?.let { resId ->
                        pendingRawResId = null
                        reproducirVideoRaw(resId)
                    }
                }

                override fun onSurfaceTextureSizeChanged(
                    surface: SurfaceTexture,
                    width: Int,
                    height: Int
                ) = Unit

                override fun onSurfaceTextureDestroyed(surface: SurfaceTexture): Boolean {
                    liberarMediaPlayer()
                    videoSurface?.release()
                    videoSurface = null
                    return true
                }

                override fun onSurfaceTextureUpdated(surface: SurfaceTexture) = Unit
            }
    }

    private fun configurarSpinnerTiempo() {
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            opcionesTiempo
        ).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        binding.spinnerTiempoTirada.adapter = adapter

        binding.spinnerTiempoTirada.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    delayMillis = when (opcionesTiempo[position]) {
                        "2 seg" -> 2000L
                        "3 seg" -> 3000L
                        else -> 1000L
                    }
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {
                    delayMillis = 1000L
                }
            }
    }

    private fun configurarBotones() {
        binding.btnTirarDados.setOnClickListener {
            iniciarTiradaConEspera()
        }

        binding.btnVolverPrincipal.setOnClickListener {
            detenerTodo()
            val intent = Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            }
            startActivity(intent)
            finish()
        }
    }

    private fun iniciarTiradaConEspera() {
        cancelarTiradaPendiente()
        liberarMediaPlayer()

        binding.btnTirarDados.isEnabled = false
        binding.progressTiradaDados.visibility = View.VISIBLE
        binding.tvJuegoResultado.text = "Lanzando dados (${delayMillis / 1000} seg)..."

        val tarea = Runnable {
            val dado1 = Random.nextInt(1, 7)
            val dado2 = Random.nextInt(1, 7)
            val dado3 = Random.nextInt(1, 7)
            val suma = dado1 + dado2 + dado3

            binding.ivDado1.setImageResource(drawableParaDado(dado1))
            binding.ivDado2.setImageResource(drawableParaDado(dado2))
            binding.ivDado3.setImageResource(drawableParaDado(dado3))
            binding.tvSumaDados.text = suma.toString()

            val (nombreJuego, rawResId) = seleccionarJuegoYVideo(suma)
            binding.tvJuegoResultado.text = "Suma $suma · $nombreJuego"

            reproducirVideoRaw(rawResId)

            binding.progressTiradaDados.visibility = View.GONE
            binding.btnTirarDados.isEnabled = true

            Toast.makeText(
                this,
                "Resultado: $suma ($nombreJuego)",
                Toast.LENGTH_SHORT
            ).show()
        }

        runnableTirada = tarea
        handler.postDelayed(tarea, delayMillis)
    }

    private fun seleccionarJuegoYVideo(suma: Int): Pair<String, Int> {
        return when (suma) {
            in 3..7 -> "Dragon Ball Sparking Zero" to R.raw.dragon_ball_sparking
            in 8..12 -> "Dragon Ball Android Saga" to R.raw.dragon_ball_android_saga
            else -> "Dragon Ball Sparking Character" to R.raw.dragon_ball_character
        }
    }

    private fun reproducirVideoRaw(rawResId: Int) {
        val surface = videoSurface
        if (surface == null || !surface.isValid) {
            pendingRawResId = rawResId
            return
        }

        liberarMediaPlayer()

        val afd = resources.openRawResourceFd(rawResId)
        val player = MediaPlayer().apply {
            setSurface(surface)
            setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            afd.close()
            isLooping = false
            setOnPreparedListener { mp ->
                mp.start()
            }
            setOnErrorListener { _, what, extra ->
                Toast.makeText(
                    this@VideosActivity,
                    "Error al reproducir vídeo ($what, $extra)",
                    Toast.LENGTH_SHORT
                ).show()
                true
            }
            prepareAsync()
        }
        mediaPlayer = player
    }

    private fun liberarMediaPlayer() {
        mediaPlayer?.let { mp ->
            try {
                if (mp.isPlaying) {
                    mp.stop()
                }
            } catch (_: IllegalStateException) {
            }
            mp.release()
        }
        mediaPlayer = null
    }

    private fun drawableParaDado(valor: Int): Int {
        return when (valor) {
            1 -> R.drawable.bola_1_estrellas
            2 -> R.drawable.bola_2_estrellas
            3 -> R.drawable.bola_3_estrellas
            4 -> R.drawable.bola_4_estrellas
            5 -> R.drawable.bola_5_estrellas
            else -> R.drawable.bola_6_estrellas
        }
    }

    private fun cancelarTiradaPendiente() {
        runnableTirada?.let { handler.removeCallbacks(it) }
        runnableTirada = null
    }

    private fun detenerTodo() {
        cancelarTiradaPendiente()
        pendingRawResId = null
        liberarMediaPlayer()
    }

    override fun onPause() {
        super.onPause()
        mediaPlayer?.let { mp ->
            try {
                if (mp.isPlaying) {
                    mp.pause()
                }
            } catch (_: IllegalStateException) {
            }
        }
    }

    override fun onDestroy() {
        detenerTodo()
        videoSurface?.release()
        videoSurface = null
        super.onDestroy()
    }
}