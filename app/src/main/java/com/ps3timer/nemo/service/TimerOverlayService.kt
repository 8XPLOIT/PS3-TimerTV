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
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import android.os.SystemClock
import android.provider.Settings
import android.view.Gravity
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.app.NotificationCompat
import com.ps3timer.nemo.R
import com.ps3timer.nemo.model.RentalPricingCalculator
import com.ps3timer.nemo.ui.MainActivity
import com.ps3timer.nemo.util.TvShutdownManager
import java.util.Locale

class TimerOverlayService : Service() {

    private lateinit var windowManager: WindowManager
    private var hudView: View? = null
    private var timeoutView: View? = null

    private var sessionTimer: CountDownTimer? = null
    private var shutdownTimer: CountDownTimer? = null
    private var alarmToneTimer: CountDownTimer? = null
    private var activeRingtone: Ringtone? = null
    private var wakeLock: PowerManager.WakeLock? = null

    private val paygHandler = Handler(Looper.getMainLooper())
    private var paygRunnable: Runnable? = null

    private var currentPackageTitle: String = ""
    private var currentNominalRupiah: Long = 0L
    private var accumulatedTotalRupiah: Long = 0L
    private var endElapsedRealtime: Long = 0L
    private var paygStartElapsedRealtime: Long = 0L
    private var isCurrentSessionPayg: Boolean = false
    private var currentPaygCostRupiah: Long = 0L
    private var isPromptVisible: Boolean = false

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
                val isExtensionSession = intent.getBooleanExtra(EXTRA_IS_EXTENSION_SESSION, false)
                val isPayAsYouGo = intent.getBooleanExtra(EXTRA_IS_PAY_AS_YOU_GO, false)

                if (isPayAsYouGo) {
                    startForegroundCompat("Sesi aktif: Up To You (Rp100,- / menit)")
                    stopTimeoutAlarm()
                    dismissTimeoutOverlay()
                    startPayAsYouGoSession(title, isExtensionSession)
                } else if (durationSeconds > 0L) {
                    startForegroundCompat("Sesi aktif: $title")
                    stopTimeoutAlarm()
                    dismissTimeoutOverlay()
                    accumulatedTotalRupiah = if (isExtensionSession) {
                        accumulatedTotalRupiah + nominalRupiah
                    } else {
                        nominalRupiah
                    }
                    startCountdownSession(title, durationSeconds, accumulatedTotalRupiah)
                }
            }
            ACTION_SHOW_SWITCH_BILLING -> {
                val switchCost = if (isCurrentSessionPayg) {
                    val elapsedSec = ((SystemClock.elapsedRealtime() - paygStartElapsedRealtime) / 1000L)
                        .coerceAtLeast(1L)
                    val stepCost = RentalPricingCalculator.calculatePayAsYouGoRunningCost(elapsedSec)
                    val baseCarry = if (accumulatedTotalRupiah > 0L && accumulatedTotalRupiah != currentPaygCostRupiah) {
                        accumulatedTotalRupiah
                    } else {
                        0L
                    }
                    (baseCarry + stepCost).coerceAtLeast(RentalPricingCalculator.MIN_PAYG_TOTAL_RUPIAH)
                } else {
                    when {
                        currentNominalRupiah > 0L -> currentNominalRupiah
                        accumulatedTotalRupiah > 0L -> accumulatedTotalRupiah
                        lastKnownBillingRupiah > 0L -> lastKnownBillingRupiah
                        lastTotalRupiah > 0L -> lastTotalRupiah
                        else -> RentalPricingCalculator.PRESET_1_HOUR.nominalRupiah
                    }
                }
                lastKnownBillingRupiah = switchCost
                stopAllTimers()
                stopTimeoutAlarm()
                removeHudOverlay()
                isCurrentSessionPayg = false
                currentPaygCostRupiah = 0L
                currentNominalRupiah = switchCost
                accumulatedTotalRupiah = switchCost
                broadcastState(false, 0L, "", switchCost, false)
                showBillingPopupOverlay(switchCost)
            }
            ACTION_FINISH_PAYG_BILLING -> {
                val computedCost = if (isCurrentSessionPayg) {
                    val elapsedSec = ((SystemClock.elapsedRealtime() - paygStartElapsedRealtime) / 1000L)
                        .coerceAtLeast(0L)
                    val stepCost = RentalPricingCalculator.calculatePayAsYouGoRunningCost(elapsedSec)
                    val baseCarry = if (accumulatedTotalRupiah > 0L && accumulatedTotalRupiah != currentPaygCostRupiah) {
                        accumulatedTotalRupiah
                    } else {
                        0L
                    }
                    baseCarry + stepCost
                } else if (currentPaygCostRupiah > 0L) {
                    currentPaygCostRupiah
                } else {
                    currentNominalRupiah
                }
                val finalCost = computedCost.coerceAtLeast(RentalPricingCalculator.MIN_PAYG_TOTAL_RUPIAH)
                stopAllTimers()
                stopTimeoutAlarm()
                removeHudOverlay()
                isCurrentSessionPayg = false
                currentPaygCostRupiah = 0L
                currentNominalRupiah = finalCost
                accumulatedTotalRupiah = finalCost
                broadcastState(false, 0L, "", finalCost, false)
                showBillingPopupOverlay(finalCost)
            }
            ACTION_FINISH_SESSION_BILLING -> {
                val billableCost = if (isCurrentSessionPayg) {
                    val elapsedSec = ((SystemClock.elapsedRealtime() - paygStartElapsedRealtime) / 1000L)
                        .coerceAtLeast(1L)
                    val stepCost = RentalPricingCalculator.calculatePayAsYouGoRunningCost(elapsedSec)
                    val baseCarry = if (accumulatedTotalRupiah > 0L && accumulatedTotalRupiah != currentPaygCostRupiah) {
                        accumulatedTotalRupiah
                    } else {
                        0L
                    }
                    (baseCarry + stepCost).coerceAtLeast(RentalPricingCalculator.MIN_PAYG_TOTAL_RUPIAH)
                } else {
                    when {
                        currentNominalRupiah > 0L -> currentNominalRupiah
                        accumulatedTotalRupiah > 0L -> accumulatedTotalRupiah
                        lastKnownBillingRupiah > 0L -> lastKnownBillingRupiah
                        lastTotalRupiah > 0L -> lastTotalRupiah
                        else -> RentalPricingCalculator.PRESET_1_HOUR.nominalRupiah
                    }
                }
                lastKnownBillingRupiah = billableCost
                stopAllTimers()
                stopTimeoutAlarm()
                removeHudOverlay()
                isCurrentSessionPayg = false
                currentPaygCostRupiah = 0L
                currentNominalRupiah = billableCost
                accumulatedTotalRupiah = billableCost
                broadcastState(false, 0L, "", billableCost, false)
                showBillingPopupOverlay(billableCost)
            }
            ACTION_STOP_TIMER -> {
                stopAllTimers()
                stopTimeoutAlarm()
                removeAllOverlays()
                isCurrentSessionPayg = false
                currentPaygCostRupiah = 0L
                accumulatedTotalRupiah = 0L
                broadcastState(false, 0L, "", 0L, false)
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
            ACTION_EXIT_TO_HOMESCREEN -> {
                exitEntireAppToHomescreen()
            }
        }
        return START_STICKY
    }

    private fun exitEntireAppToHomescreen() {
        isPromptVisible = false
        stopAllTimers()
        stopTimeoutAlarm()
        removeAllOverlays()
        isCurrentSessionPayg = false
        currentPaygCostRupiah = 0L
        accumulatedTotalRupiah = 0L
        broadcastState(false, 0L, "", 0L, false)
        sendBroadcast(Intent(ACTION_FINISH_APP).apply { setPackage(packageName) })
        stopForeground(STOP_FOREGROUND_REMOVE)
        goToHomescreen()
        stopSelf()
    }

    private fun goToHomescreen() {
        try {
            val homeIntent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_HOME)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            startActivity(homeIntent)
        } catch (_: Exception) {
        }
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

    private fun startPayAsYouGoSession(packageTitle: String, isExtensionSession: Boolean) {
        stopAllTimers()
        isCurrentSessionPayg = true
        currentPackageTitle = packageTitle
        paygStartElapsedRealtime = SystemClock.elapsedRealtime()
        val baseCarry = if (isExtensionSession) accumulatedTotalRupiah else 0L
        currentPaygCostRupiah = baseCarry
        currentNominalRupiah = baseCarry

        showTopRightPaygHud(baseCarry)
        broadcastState(true, 0L, packageTitle, baseCarry, true)

        val runnable = object : Runnable {
            override fun run() {
                if (!isCurrentSessionPayg) return
                val elapsedSec = ((SystemClock.elapsedRealtime() - paygStartElapsedRealtime) / 1000L)
                    .coerceAtLeast(0L)
                val stepCost = RentalPricingCalculator.calculatePayAsYouGoRunningCost(elapsedSec)
                val runningCost = baseCarry + stepCost
                currentPaygCostRupiah = runningCost
                currentNominalRupiah = runningCost.coerceAtLeast(RentalPricingCalculator.MIN_PAYG_TOTAL_RUPIAH)
                updateTopRightPaygHud(runningCost)
                broadcastState(true, elapsedSec, packageTitle, runningCost, true)
                paygHandler.postDelayed(this, 500L)
            }
        }
        paygRunnable = runnable
        paygHandler.post(runnable)
    }

    private fun startCountdownSession(
        packageTitle: String,
        durationSeconds: Long,
        totalNominalRupiah: Long
    ) {
        stopAllTimers()
        isCurrentSessionPayg = false
        currentPaygCostRupiah = 0L
        currentPackageTitle = packageTitle
        currentNominalRupiah = totalNominalRupiah
        endElapsedRealtime = SystemClock.elapsedRealtime() + (durationSeconds * 1000L)

        showTopRightHud(durationSeconds)
        broadcastState(true, durationSeconds, packageTitle, currentNominalRupiah, false)

        sessionTimer = object : CountDownTimer(durationSeconds * 1000L, 500L) {
            override fun onTick(millisUntilFinished: Long) {
                val remainingSec = ((endElapsedRealtime - SystemClock.elapsedRealtime()) / 1000L)
                    .coerceAtLeast(0L)
                updateTopRightHud(remainingSec)
                broadcastState(true, remainingSec, currentPackageTitle, currentNominalRupiah, false)
            }

            override fun onFinish() {
                updateTopRightHud(0L)
                broadcastState(false, 0L, currentPackageTitle, currentNominalRupiah, false)
                startTimeoutAlarm()
                showTimeoutModalOverlay()
            }
        }.start()
    }

    private fun ensureHudAttached(): View? {
        if (!Settings.canDrawOverlays(this)) return null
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
        return hudView
    }

    private fun showTopRightPaygHud(costRupiah: Long) {
        if (ensureHudAttached() == null) return
        updateTopRightPaygHud(costRupiah)
    }

    private fun updateTopRightPaygHud(costRupiah: Long) {
        val view = hudView ?: return
        val root = view.findViewById<LinearLayout>(R.id.hudRootContainer)
        val statusLabel = view.findViewById<TextView>(R.id.tvHudStatusLabel)
        val clockText = view.findViewById<TextView>(R.id.tvHudCountdown)

        root.setBackgroundResource(R.drawable.bg_hud_frame_normal)
        statusLabel.text = "Total"
        statusLabel.setTextColor(getColor(R.color.accent_amber))
        clockText.text = RentalPricingCalculator.formatTotalCostRupiah(costRupiah)
    }

    private fun showTopRightHud(initialSeconds: Long) {
        if (ensureHudAttached() == null) return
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
            statusLabel.text = "SISA"
            statusLabel.setTextColor(getColor(R.color.text_primary))
        } else {
            root.setBackgroundResource(R.drawable.bg_hud_frame_normal)
            statusLabel.text = "PS3"
            statusLabel.setTextColor(getColor(R.color.accent_amber))
        }
    }

    private fun createOverlayContainer(): FrameLayout {
        val inflater = LayoutInflater.from(this)
        val view = object : FrameLayout(this) {
            override fun dispatchKeyEvent(event: KeyEvent): Boolean {
                if (event.action == KeyEvent.ACTION_UP &&
                    (event.keyCode == KeyEvent.KEYCODE_BACK || event.keyCode == KeyEvent.KEYCODE_ESCAPE)
                ) {
                    exitEntireAppToHomescreen()
                    return true
                }
                return super.dispatchKeyEvent(event)
            }
        }
        inflater.inflate(R.layout.layout_timeout_overlay, view, true)
        return view
    }

    private fun showBillingPopupOverlay(finalCostRupiah: Long) {
        dismissTimeoutOverlay()
        if (!Settings.canDrawOverlays(this)) {
            openMainMenuForExtend()
            return
        }

        isPromptVisible = false
        val view = createOverlayContainer()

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
        val tvPaymentTitle = view.findViewById<TextView>(R.id.tvPaymentTitle)
        val tvPayQrisLabel = view.findViewById<TextView>(R.id.tvPayQrisLabel)
        val layoutQrisPanel = view.findViewById<FrameLayout>(R.id.layoutQrisPanel)
        val ivQrisCode = view.findViewById<ImageView>(R.id.ivQrisCode)
        val tvShutdownBig = view.findViewById<TextView>(R.id.tvShutdownTimerBig)
        val tvShutdownSub = view.findViewById<TextView>(R.id.tvShutdownSubtext)
        val btnOperatorReset = view.findViewById<Button>(R.id.btnOperatorResetLock)

        ivQrisCode.setImageResource(R.drawable.qr_payment_qris)

        val totalFormatted = RentalPricingCalculator.formatTotalCostRupiah(finalCostRupiah)
        tvPaymentTitle.visibility = View.VISIBLE
        tvPaymentTitle.alpha = 1.0f
        tvPaymentTitle.text = "Total Pembayaran Rental PS3 Anda $totalFormatted"
        tvPayQrisLabel.visibility = View.VISIBLE
        tvPayQrisLabel.text = "Bayar Pakai CASH atau QRIS"
        layoutQrisPanel.visibility = View.VISIBLE
        btnOperatorReset.visibility = View.VISIBLE
        btnOperatorReset.text = "Kembali Ke Menu Timer"
        panelPrompt.visibility = View.GONE
        panelShutdown.visibility = View.VISIBLE
        panelShutdown.bringToFront()

        btnOperatorReset.setOnClickListener {
            stopTimeoutAlarm()
            dismissTimeoutOverlay()
            accumulatedTotalRupiah = 0L
            currentNominalRupiah = 0L
            currentPaygCostRupiah = 0L
            stopForeground(STOP_FOREGROUND_REMOVE)
            openMainMenuAfterFinish(resetAccumulation = true)
            stopSelf()
        }

        windowManager.addView(view, params)
        timeoutView = view
        btnOperatorReset.post {
            btnOperatorReset.requestFocus()
            btnOperatorReset.requestFocusFromTouch()
        }
        startFiveMinuteShutdown(tvShutdownBig, tvShutdownSub, btnOperatorReset)
    }

    private fun showTimeoutModalOverlay() {
        removeHudOverlay()
        if (!Settings.canDrawOverlays(this)) {
            openMainMenuForExtend()
            return
        }

        dismissTimeoutOverlay()
        isPromptVisible = true

        val view = createOverlayContainer()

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
        val tvPayQrisLabel = view.findViewById<TextView>(R.id.tvPayQrisLabel)
        val layoutQrisPanel = view.findViewById<FrameLayout>(R.id.layoutQrisPanel)
        val ivQrisCode = view.findViewById<ImageView>(R.id.ivQrisCode)
        val tvShutdownBig = view.findViewById<TextView>(R.id.tvShutdownTimerBig)
        val tvShutdownSub = view.findViewById<TextView>(R.id.tvShutdownSubtext)
        val btnOperatorReset = view.findViewById<Button>(R.id.btnOperatorResetLock)

        ivQrisCode.setImageResource(R.drawable.qr_payment_qris)

        btnYes.setOnClickListener {
            isPromptVisible = false
            stopTimeoutAlarm()
            dismissTimeoutOverlay()
            stopForeground(STOP_FOREGROUND_REMOVE)
            openMainMenuForExtend()
            stopSelf()
        }

        btnNo.setOnClickListener {
            isPromptVisible = false
            stopTimeoutAlarm()
            val amountToPay = if (currentNominalRupiah > 0L) {
                currentNominalRupiah
            } else if (accumulatedTotalRupiah > 0L) {
                accumulatedTotalRupiah
            } else {
                RentalPricingCalculator.PRESET_1_HOUR.nominalRupiah
            }
            val totalFormatted = RentalPricingCalculator.formatTotalCostRupiah(amountToPay)
            tvPaymentTitle.visibility = View.VISIBLE
            tvPaymentTitle.alpha = 1.0f
            tvPaymentTitle.text = "Total Pembayaran Rental PS3 Anda $totalFormatted"
            tvPayQrisLabel.visibility = View.VISIBLE
            tvPayQrisLabel.text = "Bayar Pakai CASH atau QRIS"
            layoutQrisPanel.visibility = View.VISIBLE
            btnOperatorReset.visibility = View.VISIBLE
            btnOperatorReset.text = "Kembali Ke Menu Timer"
            panelPrompt.visibility = View.GONE
            panelShutdown.visibility = View.VISIBLE
            panelShutdown.bringToFront()
            accumulatedTotalRupiah = 0L
            currentNominalRupiah = 0L
            btnOperatorReset.post {
                btnOperatorReset.requestFocus()
                btnOperatorReset.requestFocusFromTouch()
            }
            startFiveMinuteShutdown(tvShutdownBig, tvShutdownSub, btnOperatorReset)
        }

        btnOperatorReset.setOnClickListener {
            stopTimeoutAlarm()
            dismissTimeoutOverlay()
            accumulatedTotalRupiah = 0L
            currentNominalRupiah = 0L
            stopForeground(STOP_FOREGROUND_REMOVE)
            openMainMenuAfterFinish(resetAccumulation = true)
            stopSelf()
        }

        windowManager.addView(view, params)
        timeoutView = view
        btnYes.post { btnYes.requestFocus() }
    }

    private fun startFiveMinuteShutdown(
        tvBigCounter: TextView,
        tvSubtext: TextView,
        btnOperatorReset: Button
    ) {
        shutdownTimer?.cancel()
        val totalMillis = 300_000L
        tvBigCounter.text = "05:00"
        tvSubtext.text = "TV akan shutdown otomatis dalam 5 menit (05:00)..."

        shutdownTimer = object : CountDownTimer(totalMillis, 1_000L) {
            override fun onTick(millisUntilFinished: Long) {
                val secLeft = ((millisUntilFinished + 999L) / 1000L).coerceIn(1L, 300L)
                val mins = secLeft / 60L
                val secs = secLeft % 60L
                tvBigCounter.text = String.format(Locale.US, "%02d:%02d", mins, secs)
                tvSubtext.text = "TV akan shutdown otomatis dalam $mins menit $secs detik..."
            }

            override fun onFinish() {
                tvBigCounter.text = "00:00"
                tvSubtext.text = "Mematikan layar TV... Silahkan selesaikan pembayaran."
                btnOperatorReset.visibility = View.VISIBLE
                btnOperatorReset.post {
                    btnOperatorReset.requestFocus()
                    btnOperatorReset.requestFocusFromTouch()
                }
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
            putExtra(MainActivity.EXTRA_ACCUMULATED_RUPIAH, accumulatedTotalRupiah)
        }
        startActivity(intent)
    }

    private fun openMainMenuAfterFinish(resetAccumulation: Boolean) {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(MainActivity.EXTRA_RESET_CYCLE, resetAccumulation)
            putExtra(MainActivity.EXTRA_ACCUMULATED_RUPIAH, 0L)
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
        alarmToneTimer = object : CountDownTimer(60_000L, 1_800L) {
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

    private fun broadcastState(
        isRunning: Boolean,
        remainingOrElapsedSeconds: Long,
        packageTitle: String,
        totalRupiah: Long,
        isPayAsYouGo: Boolean
    ) {
        isTimerRunning = isRunning
        lastRemainingSeconds = remainingOrElapsedSeconds
        lastPackageTitle = packageTitle
        lastTotalRupiah = totalRupiah
        lastIsPayAsYouGo = isPayAsYouGo

        val intent = Intent(ACTION_TIMER_TICK).apply {
            setPackage(packageName)
            putExtra(EXTRA_IS_RUNNING, isRunning)
            putExtra(EXTRA_REMAINING_SECONDS, remainingOrElapsedSeconds)
            putExtra(EXTRA_PACKAGE_TITLE, packageTitle)
            putExtra(EXTRA_NOMINAL_RUPIAH, totalRupiah)
            putExtra(EXTRA_IS_PAY_AS_YOU_GO, isPayAsYouGo)
        }
        sendBroadcast(intent)
    }

    private fun stopAllTimers() {
        sessionTimer?.cancel()
        sessionTimer = null
        shutdownTimer?.cancel()
        shutdownTimer = null
        paygRunnable?.let { paygHandler.removeCallbacks(it) }
        paygRunnable = null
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
        isPromptVisible = false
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
        @Volatile var lastKnownBillingRupiah: Long = 0L
        const val ACTION_START_TIMER = "com.ps3timer.nemo.ACTION_START_TIMER"
        const val ACTION_STOP_TIMER = "com.ps3timer.nemo.ACTION_STOP_TIMER"
        const val ACTION_FINISH_PAYG_BILLING = "com.ps3timer.nemo.ACTION_FINISH_PAYG_BILLING"
        const val ACTION_FINISH_SESSION_BILLING = "com.ps3timer.nemo.ACTION_FINISH_SESSION_BILLING"
        const val ACTION_SHOW_SWITCH_BILLING = "com.ps3timer.nemo.ACTION_SHOW_SWITCH_BILLING"
        const val ACTION_EXIT_TO_HOMESCREEN = "com.ps3timer.nemo.ACTION_EXIT_TO_HOMESCREEN"
        const val ACTION_FINISH_APP = "com.ps3timer.nemo.ACTION_FINISH_APP"
        const val ACTION_TIMER_TICK = "com.ps3timer.nemo.ACTION_TIMER_TICK"

        const val EXTRA_PACKAGE_TITLE = "extra_package_title"
        const val EXTRA_DURATION_SECONDS = "extra_duration_seconds"
        const val EXTRA_NOMINAL_RUPIAH = "extra_nominal_rupiah"
        const val EXTRA_IS_EXTENSION_SESSION = "extra_is_extension_session"
        const val EXTRA_IS_PAY_AS_YOU_GO = "extra_is_pay_as_you_go"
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

        @Volatile
        var lastTotalRupiah: Long = 0L
            private set

        @Volatile
        var lastIsPayAsYouGo: Boolean = false
            private set
    }
}
