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
import android.media.Ringtone
import android.media.RingtoneManager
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
import android.widget.ImageView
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
    private var alarmToneTimer: CountDownTimer? = null
    private var activeRingtone: Ringtone? = null
    private var wakeLock: PowerManager.WakeLock? = null

    private var currentPackageTitle: String = ""
    private var currentNominalRupiah: Long = 0L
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
                val nominalRupiah = intent.getLongExtra(EXTRA_NOMINAL_RUPIAH, 0L)
                if (durationSeconds > 0L) {
                    startForegroundCompat("Sesi aktif: $title")
                    stopTimeoutAlarm()
                    dismissTimeoutOverlay()
                    startCountdownSession(title, durationSeconds, nominalRupiah)
                }
            }
            ACTION_STOP_TIMER -> {
                stopAllTimers()
                stopTimeoutAlarm()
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
            .setSmallIcon(R.drawable.ic_notification_ps3)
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

    private fun startCountdownSession(
        packageTitle: String,
        durationSeconds: Long,
        nominalRupiah: Long
    ) {
        stopAllTimers()
        currentPackageTitle = packageTitle
        currentNominalRupiah = nominalRupiah
        endElapsedRealtime = SystemClock.elapsedRealtime() + (durationSeconds * 1000L)

        showTopRightHud(durationSeconds)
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
                startTimeoutAlarm()
                showTimeoutModalOverlay()
            }
        }.start()
    }

    private fun showTopRightHud(initialSeconds: Long) {
        if (!Settings.canDrawOverlays(this)) return

        if (hudView == null) {
            val inflater = LayoutInflater.from(this)
            val view = inflater.inflate(R.layout.layout_floating_timer, null)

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
                x = dpToPx(14)
                y = dpToPx(10)
            }

            windowManager.addView(view, params)
            hudView = view
        }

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
            statusLabel.text = "HABIS"
            statusLabel.setTextColor(getColor(R.color.text_primary))
        } else {
            root.setBackgroundResource(R.drawable.bg_hud_frame_normal)
            statusLabel.text = "PS3"
            statusLabel.setTextColor(getColor(R.color.accent_amber))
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

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.CENTER
        }

        val panelPrompt = view.findViewById<LinearLayout>(R.id.panelTimeExpiredPrompt)
        val panelShutdown = view.findViewById<LinearLayout>(R.id.panelShutdownCountdown)
        val btnYes = view.findViewById<Button>(R.id.btnTimeoutYes)
        val btnNo = view.findViewById<Button>(R.id.btnTimeoutNo)
        val tvPaymentTitle = view.findViewById<TextView>(R.id.tvPaymentTitle)
        val tvShutdownBig = view.findViewById<TextView>(R.id.tvShutdownTimerBig)
        val tvShutdownSub = view.findViewById<TextView>(R.id.tvShutdownSubtext)
        val btnOperatorReset = view.findViewById<Button>(R.id.btnOperatorResetLock)

        btnYes.setOnClickListener {
            stopTimeoutAlarm()
            dismissTimeoutOverlay()
            stopForeground(STOP_FOREGROUND_REMOVE)
            openMainMenuForExtend()
            stopSelf()
        }

        val layoutPaymentMethodSelector = view.findViewById<LinearLayout>(R.id.layoutPaymentMethodSelector)
        val btnPayCash = view.findViewById<Button>(R.id.btnPayCash)
        val btnPayQris = view.findViewById<Button>(R.id.btnPayQris)
        val layoutQrisPanel = view.findViewById<LinearLayout>(R.id.layoutQrisPanel)
        val ivQrisCode = view.findViewById<ImageView>(R.id.ivQrisCode)
        val tvQrisHint = view.findViewById<TextView>(R.id.tvQrisHint)
        val layoutCashInfo = view.findViewById<LinearLayout>(R.id.layoutCashInfo)
        val tvCashHint = view.findViewById<TextView>(R.id.tvCashHint)

        ivQrisCode.setImageResource(R.drawable.qr_payment_qris)

        btnPayCash.setOnClickListener {
            val formattedPrice = RentalPricingCalculator.formatRupiahClean(currentNominalRupiah)
            layoutQrisPanel.visibility = View.GONE
            layoutCashInfo.visibility = View.VISIBLE
            tvCashHint.text = "Metode dipilih: Bayar Cash ($formattedPrice) ke operator."
            btnPayCash.setBackgroundResource(R.drawable.bg_tv_package_button)
            btnPayQris.setBackgroundResource(R.drawable.bg_tv_action_secondary)
        }

        btnPayQris.setOnClickListener {
            val formattedPrice = RentalPricingCalculator.formatRupiahClean(currentNominalRupiah)
            layoutCashInfo.visibility = View.GONE
            layoutQrisPanel.visibility = View.VISIBLE
            tvQrisHint.text = "Scan QRIS untuk membayar $formattedPrice"
            btnPayQris.setBackgroundResource(R.drawable.bg_tv_package_button)
            btnPayCash.setBackgroundResource(R.drawable.bg_tv_action_secondary)
        }

        btnNo.setOnClickListener {
            stopTimeoutAlarm()
            val formattedPrice = RentalPricingCalculator.formatRupiahClean(currentNominalRupiah)
            tvPaymentTitle.text = "OK. Silahkan bayar $formattedPrice"
            panelPrompt.visibility = View.GONE
            panelShutdown.visibility = View.VISIBLE
            layoutPaymentMethodSelector.visibility = View.VISIBLE
            layoutQrisPanel.visibility = View.GONE
            layoutCashInfo.visibility = View.GONE
            btnPayCash.setBackgroundResource(R.drawable.bg_tv_action_secondary)
            btnPayQris.setBackgroundResource(R.drawable.bg_tv_package_button)
            btnPayQris.post { btnPayQris.requestFocus() }
            startFifteenSecondShutdown(tvShutdownBig, tvShutdownSub, btnOperatorReset)
        }

        btnOperatorReset.setOnClickListener {
            stopTimeoutAlarm()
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
                playSingleBeep()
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

    private fun startTimeoutAlarm() {
        stopTimeoutAlarm()
        try {
            val alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            if (alarmUri != null) {
                activeRingtone = RingtoneManager.getRingtone(applicationContext, alarmUri)?.apply {
                    play()
                }
            }
        } catch (_: Exception) {
        }

        playSingleBeep()
        alarmToneTimer = object : CountDownTimer(120_000L, 1_800L) {
            override fun onTick(millisUntilFinished: Long) {
                playSingleBeep()
                try {
                    if (activeRingtone?.isPlaying == false) {
                        activeRingtone?.play()
                    }
                } catch (_: Exception) {
                }
            }

            override fun onFinish() {
                stopTimeoutAlarm()
            }
        }.start()
    }

    private fun stopTimeoutAlarm() {
        alarmToneTimer?.cancel()
        alarmToneTimer = null
        try {
            activeRingtone?.stop()
        } catch (_: Exception) {
        }
        activeRingtone = null
    }

    private fun playSingleBeep() {
        try {
            val toneGen = ToneGenerator(AudioManager.STREAM_ALARM, 100)
            toneGen.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 700)
        } catch (_: Exception) {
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
        stopTimeoutAlarm()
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
        const val EXTRA_NOMINAL_RUPIAH = "extra_nominal_rupiah"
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
