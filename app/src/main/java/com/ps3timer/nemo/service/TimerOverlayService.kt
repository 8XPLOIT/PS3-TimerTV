package com.ps3timer.nemo.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.PixelFormat
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.CountDownTimer
import android.os.IBinder
import android.os.PowerManager
import android.os.SystemClock
import android.provider.Settings
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.app.NotificationCompat
import com.ps3timer.nemo.R
import com.ps3timer.nemo.model.RentalPricingCalculator
import com.ps3timer.nemo.ui.MainActivity
import com.ps3timer.nemo.util.TvShutdownManager

class TimerOverlayService : Service() {

    private lateinit var windowManager: WindowManager
    private var hudView: View? = null
    private var timeoutView: View? = null

    private var sessionTimer: CountDownTimer? = null
    private var shutdownTimer: CountDownTimer? = null
    private var wakeLock: PowerManager.WakeLock? = null

    private var currentPackageTitle: String = ""
    private var endElapsedRealtime: Long = 0L

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        createNotificationChannel()
        acquireWakeLock()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START_TIMER -> {
                val title = intent.getStringExtra(EXTRA_PACKAGE_TITLE) ?: "Paket PS3"
                val durationSeconds = intent.getLongExtra(EXTRA_DURATION_SECONDS, 0L)
                if (durationSeconds > 0L) {
                    startForegroundCompat("Sesi aktif: $title")
                    dismissTimeoutOverlay()
                    startCountdownSession(title, durationSeconds)
                }
            }
            ACTION_STOP_TIMER -> {
                stopAllTimers()
                removeAllOverlays()
                broadcastState(false, 0L, "")
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }
        return START_STICKY
    }

    private fun startForegroundCompat(contentText: String) {
        val notification = buildNotification(contentText)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun buildNotification(contentText: String): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_ps3)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(contentText)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "PS3 Timer Overlay Service",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun startCountdownSession(packageTitle: String, durationSeconds: Long) {
        stopAllTimers()
        currentPackageTitle = packageTitle
        endElapsedRealtime = SystemClock.elapsedRealtime() + (durationSeconds * 1000L)

        showTopRightHud(packageTitle, durationSeconds)
        broadcastState(true, durationSeconds, packageTitle)

        sessionTimer = object : CountDownTimer(durationSeconds * 1000L, 500L) {
            override fun onTick(millisUntilFinished: Long) {
                val remainingSec = ((endElapsedRealtime - SystemClock.elapsedRealtime()) / 1000L)
                    .coerceAtLeast(0L)
                updateTopRightHud(remainingSec)
                broadcastState(true, remainingSec, currentPackageTitle)
            }

            override fun onFinish() {
                updateTopRightHud(0L)
                broadcastState(false, 0L, currentPackageTitle)
                playAlertBeep()
                showTimeoutModalOverlay()
            }
        }.start()
    }

    private fun showTopRightHud(packageTitle: String, initialSeconds: Long) {
        if (!Settings.canDrawOverlays(this)) return

        if (hudView == null) {
            val inflater = LayoutInflater.from(this)
            val view = inflater.inflate(R.layout.layout_floating_timer, null)

            // Non-focusable flags keep D-pad control in the underlying PS3 HDMI input or game
            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT
            ).apply {
                gravity = Gravity.TOP or Gravity.END
                x = dpToPx(32)
                y = dpToPx(24)
            }

            windowManager.addView(view, params)
            hudView = view
        }

        hudView?.findViewById<TextView>(R.id.tvHudPackageInfo)?.text = "Paket: $packageTitle"
        updateTopRightHud(initialSeconds)
    }

    private fun updateTopRightHud(remainingSeconds: Long) {
        val view = hudView ?: return
        val root = view.findViewById<LinearLayout>(R.id.hudRootContainer)
        val statusLabel = view.findViewById<TextView>(R.id.tvHudStatusLabel)
        val clockText = view.findViewById<TextView>(R.id.tvHudCountdown)

        clockText.text = RentalPricingCalculator.formatClockHMS(remainingSeconds)

        if (remainingSeconds in 1L..300L) {
            root.setBackgroundResource(R.drawable.bg_hud_frame_warning)
            statusLabel.text = getString(R.string.hud_warning_header)
            statusLabel.setTextColor(getColor(R.color.accent_amber))
        } else {
            root.setBackgroundResource(R.drawable.bg_hud_frame_normal)
            statusLabel.text = getString(R.string.hud_header)
            statusLabel.setTextColor(getColor(R.color.text_secondary))
        }
    }

    private fun showTimeoutModalOverlay() {
        removeHudOverlay()
        if (!Settings.canDrawOverlays(this)) {
            openMainMenuForExtend()
            return
        }

        dismissTimeoutOverlay()

        val inflater = LayoutInflater.from(this)
        val view = inflater.inflate(R.layout.layout_timeout_overlay, null)

        // Focusable full-screen window captures D-pad remote even when user is watching HDMI
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.CENTER
        }

        val panelPrompt = view.findViewById<LinearLayout>(R.id.panelTimeExpiredPrompt)
        val panelShutdown = view.findViewById<LinearLayout>(R.id.panelShutdownCountdown)
        val btnYes = view.findViewById<Button>(R.id.btnTimeoutYes)
        val btnNo = view.findViewById<Button>(R.id.btnTimeoutNo)
        val tvShutdownBig = view.findViewById<TextView>(R.id.tvShutdownTimerBig)
        val tvShutdownSub = view.findViewById<TextView>(R.id.tvShutdownSubtext)
        val btnOperatorReset = view.findViewById<Button>(R.id.btnOperatorResetLock)

        btnYes.setOnClickListener {
            dismissTimeoutOverlay()
            stopForeground(STOP_FOREGROUND_REMOVE)
            openMainMenuForExtend()
            stopSelf()
        }

        btnNo.setOnClickListener {
            panelPrompt.visibility = View.GONE
            panelShutdown.visibility = View.VISIBLE
            startFifteenSecondShutdown(tvShutdownBig, tvShutdownSub, btnOperatorReset)
        }

        btnOperatorReset.setOnClickListener {
            dismissTimeoutOverlay()
            stopForeground(STOP_FOREGROUND_REMOVE)
            openMainMenuForExtend()
            stopSelf()
        }

        windowManager.addView(view, params)
        timeoutView = view
        btnYes.post { btnYes.requestFocus() }
    }

    private fun startFifteenSecondShutdown(
        tvBigCounter: TextView,
        tvSubtext: TextView,
        btnOperatorReset: Button
    ) {
        shutdownTimer?.cancel()
        tvBigCounter.text = "15"
        tvSubtext.text = "TV akan shutdown otomatis dalam 15 detik..."

        shutdownTimer = object : CountDownTimer(15_000L, 1_000L) {
            override fun onTick(millisUntilFinished: Long) {
                val secLeft = ((millisUntilFinished + 999L) / 1000L).coerceIn(1L, 15L)
                tvBigCounter.text = secLeft.toString()
                tvSubtext.text = "TV akan shutdown otomatis dalam $secLeft detik..."
            }

            override fun onFinish() {
                tvBigCounter.text = "0"
                tvSubtext.text = "Mematikan layar TV... Silahkan selesaikan pembayaran."
                btnOperatorReset.visibility = View.VISIBLE
                btnOperatorReset.post { btnOperatorReset.requestFocus() }
                playAlertBeep()
                TvShutdownManager.triggerTvShutdown(applicationContext)
            }
        }.start()
    }

    private fun openMainMenuForExtend() {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(MainActivity.EXTRA_FROM_TIMEOUT_EXTEND, true)
        }
        startActivity(intent)
    }

    private fun playAlertBeep() {
        try {
            val toneGen = ToneGenerator(AudioManager.STREAM_ALARM, 95)
            toneGen.startTone(ToneGenerator.TONE_PROP_BEEP2, 600)
        } catch (_: Exception) {
            // Audio device may be muted or routed via ARC
        }
    }

    private fun broadcastState(isRunning: Boolean, remainingSeconds: Long, packageTitle: String) {
        isTimerRunning = isRunning
        lastRemainingSeconds = remainingSeconds
        lastPackageTitle = packageTitle

        val intent = Intent(ACTION_TIMER_TICK).apply {
            setPackage(packageName)
            putExtra(EXTRA_IS_RUNNING, isRunning)
            putExtra(EXTRA_REMAINING_SECONDS, remainingSeconds)
            putExtra(EXTRA_PACKAGE_TITLE, packageTitle)
        }
        sendBroadcast(intent)
    }

    private fun stopAllTimers() {
        sessionTimer?.cancel()
        sessionTimer = null
        shutdownTimer?.cancel()
        shutdownTimer = null
    }

    private fun removeHudOverlay() {
        hudView?.let {
            try {
                windowManager.removeView(it)
            } catch (_: Exception) {
            }
            hudView = null
        }
    }

    private fun dismissTimeoutOverlay() {
        timeoutView?.let {
            try {
                windowManager.removeView(it)
            } catch (_: Exception) {
            }
            timeoutView = null
        }
    }

    private fun removeAllOverlays() {
        removeHudOverlay()
        dismissTimeoutOverlay()
    }

    private fun acquireWakeLock() {
        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = pm.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "PS3Timer::RentalCountdownWakeLock"
        ).apply {
            setReferenceCounted(false)
            acquire(12 * 60 * 60 * 1000L)
        }
    }

    private fun dpToPx(dp: Int): Int {
        return (dp * resources.displayMetrics.density).toInt()
    }

    override fun onDestroy() {
        stopAllTimers()
        removeAllOverlays()
        wakeLock?.let {
            if (it.isHeld) it.release()
        }
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val ACTION_START_TIMER = "com.ps3timer.nemo.ACTION_START_TIMER"
        const val ACTION_STOP_TIMER = "com.ps3timer.nemo.ACTION_STOP_TIMER"
        const val ACTION_TIMER_TICK = "com.ps3timer.nemo.ACTION_TIMER_TICK"

        const val EXTRA_PACKAGE_TITLE = "extra_package_title"
        const val EXTRA_DURATION_SECONDS = "extra_duration_seconds"
        const val EXTRA_IS_RUNNING = "extra_is_running"
        const val EXTRA_REMAINING_SECONDS = "extra_remaining_seconds"

        private const val CHANNEL_ID = "ps3_timer_overlay_channel"
        private const val NOTIFICATION_ID = 3205

        @Volatile
        var isTimerRunning: Boolean = false
            private set

        @Volatile
        var lastRemainingSeconds: Long = 0L
            private set

        @Volatile
        var lastPackageTitle: String = ""
            private set
    }
}
