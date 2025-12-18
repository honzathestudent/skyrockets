package com.example.skyrockets

import android.annotation.SuppressLint
import android.opengl.GLSurfaceView
import android.os.Bundle
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.skyrockets.engine.GameLoop
import com.example.skyrockets.engine.GameRenderer
import com.example.skyrockets.game.GameState

class MainActivity : AppCompatActivity() {

    private lateinit var gameLoop: GameLoop
    private lateinit var glSurfaceView: GLSurfaceView
    private lateinit var renderer: GameRenderer

    // UI elements
    private lateinit var menuStart: LinearLayout
    private lateinit var menuGameOver: LinearLayout
    private lateinit var gameHud: RelativeLayout
    private lateinit var healthBar: ProgressBar
    private lateinit var healthText: TextView
    private lateinit var scoreText: TextView
    private lateinit var finalScoreText: TextView

    // Touch tracking
    private var lastTouchX = 0f
    private var lastTouchY = 0f
    private val touchSensitivity = 0.05f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize game
        gameLoop = GameLoop()

        // Setup GLSurfaceView
        glSurfaceView = GLSurfaceView(this).apply {
            setEGLContextClientVersion(2)
            renderer = GameRenderer(gameLoop) { state ->
                runOnUiThread { onGameStateChanged(state) }
            }
            this@MainActivity.renderer = renderer
            setRenderer(renderer)
            renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
        }

        // Add GLSurfaceView to layout
        val rootLayout = findViewById<FrameLayout>(R.id.rootLayout)
        rootLayout.addView(glSurfaceView, 0)

        // Get UI references
        menuStart = findViewById(R.id.menuStart)
        menuGameOver = findViewById(R.id.menuGameOver)
        gameHud = findViewById(R.id.gameHud)
        healthBar = findViewById(R.id.healthBar)
        healthText = findViewById(R.id.healthText)
        scoreText = findViewById(R.id.scoreText)
        finalScoreText = findViewById(R.id.finalScoreText)

        // Setup buttons
        findViewById<Button>(R.id.btnStartGame).setOnClickListener {
            startGame()
        }

        findViewById<Button>(R.id.btnExit).setOnClickListener {
            finish()
        }

        findViewById<Button>(R.id.btnRestart).setOnClickListener {
            startGame()
        }

        findViewById<Button>(R.id.btnMainMenu).setOnClickListener {
            gameLoop.returnToMenu()
            showMenu()
        }

        // Setup touch listener on GLSurfaceView
        setupTouchListener()
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setupTouchListener() {
        glSurfaceView.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    lastTouchX = event.x
                    lastTouchY = event.y
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.x - lastTouchX) * touchSensitivity
                    val dy = -(event.y - lastTouchY) * touchSensitivity // Invert Y
                    gameLoop.movePlayer(dx, dy)
                    lastTouchX = event.x
                    lastTouchY = event.y
                    true
                }
                else -> false
            }
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        // Keyboard support for emulator testing
        val moveSpeed = 0.5f
        when (keyCode) {
            KeyEvent.KEYCODE_W, KeyEvent.KEYCODE_DPAD_UP -> {
                gameLoop.movePlayer(0f, moveSpeed)
                return true
            }
            KeyEvent.KEYCODE_S, KeyEvent.KEYCODE_DPAD_DOWN -> {
                gameLoop.movePlayer(0f, -moveSpeed)
                return true
            }
            KeyEvent.KEYCODE_A, KeyEvent.KEYCODE_DPAD_LEFT -> {
                gameLoop.movePlayer(-moveSpeed, 0f)
                return true
            }
            KeyEvent.KEYCODE_D, KeyEvent.KEYCODE_DPAD_RIGHT -> {
                gameLoop.movePlayer(moveSpeed, 0f)
                return true
            }
        }
        return super.onKeyDown(keyCode, event)
    }

    private fun startGame() {
        gameLoop.startGame()
        showGameplay()
    }

    private fun onGameStateChanged(state: GameState) {
        when (state) {
            GameState.MENU -> showMenu()
            GameState.PLAYING -> showGameplay()
            GameState.GAME_OVER -> showGameOver()
        }
    }

    private fun showMenu() {
        menuStart.visibility = View.VISIBLE
        menuGameOver.visibility = View.GONE
        gameHud.visibility = View.GONE
    }

    private fun showGameplay() {
        menuStart.visibility = View.GONE
        menuGameOver.visibility = View.GONE
        gameHud.visibility = View.VISIBLE
        startHudUpdates()
    }

    private fun showGameOver() {
        menuStart.visibility = View.GONE
        menuGameOver.visibility = View.VISIBLE
        gameHud.visibility = View.GONE
        finalScoreText.text = "SCORE: ${gameLoop.score}"
    }

    private fun startHudUpdates() {
        glSurfaceView.queueEvent {
            // Update HUD on UI thread every frame
            glSurfaceView.post(object : Runnable {
                override fun run() {
                    if (gameLoop.state == GameState.PLAYING) {
                        healthBar.progress = gameLoop.player.health
                        healthText.text = gameLoop.player.health.toString()
                        scoreText.text = "SCORE: ${gameLoop.score}"
                        glSurfaceView.postDelayed(this, 100) // Update every 100ms
                    }
                }
            })
        }
    }

    override fun onResume() {
        super.onResume()
        glSurfaceView.onResume()
        hideSystemUI()
    }

    override fun onPause() {
        super.onPause()
        glSurfaceView.onPause()
    }

    private fun hideSystemUI() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            window.insetsController?.let {
                it.hide(WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars())
                it.systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_FULLSCREEN
            )
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            hideSystemUI()
        }
    }
}