package com.ps3timer.nemo.ui

import android.Manifest
import android.app.AlertDialog
import android.app.admin.DevicePolicyManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.ps3timer.nemo.R
import com.ps3timer.nemo.model.RentalPackage
import com.ps3timer.nemo.model.RentalPricingCalculator
import com.ps3timer.nemo.receiver.TvDeviceAdminReceiver
import com.ps3timer.nemo.service.TimerOverlayService
import com.ps3timer.nemo.util.TvShutdownManager

class MainActivity : AppCompatActivity() {

    private lateinit var btnOverlayPermission: Button
    private lateinit var btnAutoStandbySetup: Button
    private lateinit var layoutActiveSession: LinearLayout
    private lateinit var tvActiveRemaining: TextView
    private lateinit var btnBackToGame: Button
    private lateinit var btnStopSession: Button

    private lateinit var btnPkg1Hour: LinearLayout
    private lateinit var btnPkg2Hour: LinearLayout
    private lateinit var btnPkg3Hour: LinearLayout
    private lateinit var btnPkg4Hour: LinearLayout
    private lateinit var btnPkg5Hour: LinearLayout
    private lateinit var btnPkgCustomHours: LinearLayout
    private lateinit var btnPkgUpToYou: LinearLayout

    private var isAwaitingTimeoutExtendChoice: Boolean = false
    private var accumulatedRupiah: Long = 0L
    private var isPayAsYouGoActive: Boolean = false

    private val tickReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == TimerOverlayService.ACTION_FINISH_APP) {
                isAwaitingTimeoutExtendChoice = false
                accumulatedRupiah = 0L
                isPayAsYouGoActive = false
                finishAffinity()
                return
            }
            if (intent?.action != TimerOverlayService.ACTION_TIMER_TICK) return
            val running = intent.getBooleanExtra(TimerOverlayService.EXTRA_IS_RUNNING, false)
            val remainingOrElapsed = intent.getLongExtra(TimerOverlayService.EXTRA_REMAINING_SECONDS, 0L)
            val title = intent.getStringExtra(TimerOverlayService.EXTRA_PACKAGE_TITLE) ?: ""
            val totalRp = intent.getLongExtra(TimerOverlayService.EXTRA_NOMINAL_RUPIAH, accumulatedRupiah)
            val payg = intent.getBooleanExtra(TimerOverlayService.EXTRA_IS_PAY_AS_YOU_GO, false)
            isPayAsYouGoActive = payg
            if (totalRp > 0L) {
                accumulatedRupiah = totalRp
            }
            updateActiveSessionBanner(running, remainingOrElapsed, title, payg, totalRp)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        bindViews()
        setupPackageClickListeners()
        setupFocusScaleFeedback()
        setupBackNavigation()
        handleIncomingIntentExtras(intent)
        requestNotificationPermissionIfNeeded()

        btnPkg1Hour.post { btnPkg1Hour.requestFocus() }
    }

    private fun setupBackNavigation() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (!TimerOverlayService.isTimerRunning) {
                    exitToHomescreenAndFinish()
                } else {
                    moveTaskToBack(true)
                }
            }
        })
    }

    private fun exitToHomescreenAndFinish() {
        isAwaitingTimeoutExtendChoice = false
        accumulatedRupiah = 0L
        isPayAsYouGoActive = false
        val stopIntent = Intent(this, TimerOverlayService::class.java).apply {
            action = TimerOverlayService.ACTION_STOP_TIMER
        }
        startService(stopIntent)

        try {
            val homeIntent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_HOME)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            startActivity(homeIntent)
        } catch (_: Exception) {
        }
        finishAffinity()
    }

    private fun handleIncomingIntentExtras(intent: Intent?) {
        if (intent?.getBooleanExtra(EXTRA_RESET_CYCLE, false) == true) {
            isAwaitingTimeoutExtendChoice = false
            accumulatedRupiah = 0L
            isPayAsYouGoActive = false
            return
        }
        if (intent?.getBooleanExtra(EXTRA_FROM_TIMEOUT_EXTEND, false) == true) {
            isAwaitingTimeoutExtendChoice = true
            val carryNominal = intent.getLongExtra(EXTRA_ACCUMULATED_RUPIAH, accumulatedRupiah)
            if (carryNominal > 0L) {
                accumulatedRupiah = carryNominal
            }
            Toast.makeText(
                this,
                "Silahkan pilih paket atau tambah waktu bermain.",
                Toast.LENGTH_SHORT
            ).show()
            btnPkg1Hour.requestFocus()
        }
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntentExtras(intent)
    }

    override fun onResume() {
        super.onResume()
        refreshPermissionIndicators()
        if (TimerOverlayService.lastTotalRupiah > 0L) {
            accumulatedRupiah = TimerOverlayService.lastTotalRupiah
        }
        isPayAsYouGoActive = TimerOverlayService.lastIsPayAsYouGo
        updateActiveSessionBanner(
            TimerOverlayService.isTimerRunning,
            TimerOverlayService.lastRemainingSeconds,
            TimerOverlayService.lastPackageTitle,
            TimerOverlayService.lastIsPayAsYouGo,
            TimerOverlayService.lastTotalRupiah
        )
        val filter = IntentFilter().apply {
            addAction(TimerOverlayService.ACTION_TIMER_TICK)
            addAction(TimerOverlayService.ACTION_FINISH_APP)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(tickReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(tickReceiver, filter)
        }
    }

    override fun onPause() {
        try {
            unregisterReceiver(tickReceiver)
        } catch (_: Exception) {
        }
        super.onPause()
    }

    private fun bindViews() {
        btnOverlayPermission = findViewById(R.id.btnOverlayPermission)
        btnAutoStandbySetup = findViewById(R.id.btnAutoStandbySetup)
        layoutActiveSession = findViewById(R.id.layoutActiveSession)
        tvActiveRemaining = findViewById(R.id.tvActiveRemaining)
        btnBackToGame = findViewById(R.id.btnBackToGame)
        btnStopSession = findViewById(R.id.btnStopSession)

        btnPkg1Hour = findViewById(R.id.btnPkg1Hour)
        btnPkg2Hour = findViewById(R.id.btnPkg2Hour)
        btnPkg3Hour = findViewById(R.id.btnPkg3Hour)
        btnPkg4Hour = findViewById(R.id.btnPkg4Hour)
        btnPkg5Hour = findViewById(R.id.btnPkg5Hour)
        btnPkgCustomHours = findViewById(R.id.btnPkgCustomHours)
        btnPkgUpToYou = findViewById(R.id.btnPkgUpToYou)
    }

    private fun setupPackageClickListeners() {
        btnPkg1Hour.setOnClickListener { startRentalSession(RentalPricingCalculator.PRESET_1_HOUR) }
        btnPkg2Hour.setOnClickListener { startRentalSession(RentalPricingCalculator.PRESET_2_HOUR) }
        btnPkg3Hour.setOnClickListener { startRentalSession(RentalPricingCalculator.PRESET_3_HOUR) }
        btnPkg4Hour.setOnClickListener { startRentalSession(RentalPricingCalculator.PRESET_4_HOUR) }
        btnPkg5Hour.setOnClickListener { startRentalSession(RentalPricingCalculator.PRESET_5_HOUR) }
        btnPkgCustomHours.setOnClickListener { showCustomHoursDialog() }
        btnPkgUpToYou.setOnClickListener { startPayAsYouGoSession() }

        btnOverlayPermission.setOnClickListener { openOverlayPermissionSettings() }
        btnAutoStandbySetup.setOnClickListener { activateTvAutoShutdown() }

        btnBackToGame.setOnClickListener {
            moveTaskToBack(true)
        }

        btnStopSession.setOnClickListener {
            val hasActiveSession = TimerOverlayService.isTimerRunning ||
                isPayAsYouGoActive ||
                TimerOverlayService.lastIsPayAsYouGo ||
                accumulatedRupiah > 0L ||
                TimerOverlayService.lastTotalRupiah > 0L
            isAwaitingTimeoutExtendChoice = false
            isPayAsYouGoActive = false
            if (hasActiveSession) {
                val finishAction = if (TimerOverlayService.lastIsPayAsYouGo) {
                    TimerOverlayService.ACTION_FINISH_PAYG_BILLING
                } else {
                    TimerOverlayService.ACTION_FINISH_SESSION_BILLING
                }
                val finishIntent = Intent(this, TimerOverlayService::class.java).apply {
                    action = finishAction
                }
                startService(finishIntent)
                updateActiveSessionBanner(false, 0L, "", false, 0L)
            } else {
                accumulatedRupiah = 0L
                val stopIntent = Intent(this, TimerOverlayService::class.java).apply {
                    action = TimerOverlayService.ACTION_STOP_TIMER
                }
                startService(stopIntent)
                updateActiveSessionBanner(false, 0L, "", false, 0L)
                Toast.makeText(this, "Timer PS3 dihentikan.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupFocusScaleFeedback() {
        // Efek zoom dinonaktifkan; indikator fokus cukup memakai perubahan warna latar drawable
    }

    private fun shouldTriggerBillingOnMenuClickWhileRunning(): Boolean {
        if (isAwaitingTimeoutExtendChoice) return false
        return TimerOverlayService.isTimerRunning ||
            isPayAsYouGoActive ||
            TimerOverlayService.lastIsPayAsYouGo ||
            accumulatedRupiah > 0L ||
            TimerOverlayService.lastTotalRupiah > 0L ||
            TimerOverlayService.lastKnownBillingRupiah > 0L
    }

    private fun triggerBillingPopupForRunningSession() {
        val intent = Intent(this, TimerOverlayService::class.java).apply {
            action = TimerOverlayService.ACTION_SHOW_SWITCH_BILLING
        }
        startService(intent)
        isPayAsYouGoActive = false
        updateActiveSessionBanner(false, 0L, "", false, 0L)
    }

    private fun startPayAsYouGoSession() {
        if (shouldTriggerBillingOnMenuClickWhileRunning()) {
            triggerBillingPopupForRunningSession()
            return
        }
        if (!Settings.canDrawOverlays(this)) {
            showOverlayPermissionGuideDialog()
            return
        }

        val isExtension = isAwaitingTimeoutExtendChoice
        isAwaitingTimeoutExtendChoice = false
        isPayAsYouGoActive = true

        val serviceIntent = Intent(this, TimerOverlayService::class.java).apply {
            action = TimerOverlayService.ACTION_START_TIMER
            putExtra(TimerOverlayService.EXTRA_PACKAGE_TITLE, RentalPricingCalculator.UP_TO_YOU_PACKAGE.title)
            putExtra(TimerOverlayService.EXTRA_DURATION_SECONDS, 0L)
            putExtra(TimerOverlayService.EXTRA_NOMINAL_RUPIAH, 0L)
            putExtra(TimerOverlayService.EXTRA_IS_EXTENSION_SESSION, isExtension)
            putExtra(TimerOverlayService.EXTRA_IS_PAY_AS_YOU_GO, true)
        }
        ContextCompat.startForegroundService(this, serviceIntent)

        Toast.makeText(
            this,
            "Mode Up To You aktif (Rp100,- / menit). Silahkan pindah ke Input HDMI PS3.",
            Toast.LENGTH_LONG
        ).show()

        moveTaskToBack(true)
    }

    private fun startRentalSession(rentalPackage: RentalPackage) {
        if (shouldTriggerBillingOnMenuClickWhileRunning()) {
            triggerBillingPopupForRunningSession()
            return
        }
        if (!Settings.canDrawOverlays(this)) {
            showOverlayPermissionGuideDialog()
            return
        }

        val isExtension = isAwaitingTimeoutExtendChoice
        accumulatedRupiah = if (isExtension) {
            accumulatedRupiah + rentalPackage.nominalRupiah
        } else {
            rentalPackage.nominalRupiah
        }
        isAwaitingTimeoutExtendChoice = false
        isPayAsYouGoActive = false

        val serviceIntent = Intent(this, TimerOverlayService::class.java).apply {
            action = TimerOverlayService.ACTION_START_TIMER
            putExtra(TimerOverlayService.EXTRA_PACKAGE_TITLE, rentalPackage.title)
            putExtra(TimerOverlayService.EXTRA_DURATION_SECONDS, rentalPackage.durationSeconds)
            putExtra(TimerOverlayService.EXTRA_NOMINAL_RUPIAH, rentalPackage.nominalRupiah)
            putExtra(TimerOverlayService.EXTRA_IS_EXTENSION_SESSION, isExtension)
            putExtra(TimerOverlayService.EXTRA_IS_PAY_AS_YOU_GO, false)
        }
        ContextCompat.startForegroundService(this, serviceIntent)

        val readable = RentalPricingCalculator.formatDurationReadable(rentalPackage.durationSeconds)
        Toast.makeText(
            this,
            "Timer aktif ($readable). Silahkan pindah ke Input HDMI PS3.",
            Toast.LENGTH_LONG
        ).show()

        moveTaskToBack(true)
    }

    private fun hideKeyboard(view: View) {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        imm?.hideSoftInputFromWindow(view.windowToken, 0)
    }

    private fun showCustomHoursDialog() {
        if (shouldTriggerBillingOnMenuClickWhileRunning()) {
            triggerBillingPopupForRunningSession()
            return
        }

        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_custom_time, null)
        val dialog = AlertDialog.Builder(this, R.style.Theme_PS3Timer_Dialog)
            .setView(dialogView)
            .create()

        val etHours = dialogView.findViewById<EditText>(R.id.etCustomMinutes)
        val tvPreviewDuration = dialogView.findViewById<TextView>(R.id.tvPreviewDuration)
        val tvPreviewCost = dialogView.findViewById<TextView>(R.id.tvPreviewCost)
        val btnMinus1 = dialogView.findViewById<Button>(R.id.btnMinus10)
        val btnPlus1 = dialogView.findViewById<Button>(R.id.btnPlus10)
        val btnPlus3 = dialogView.findViewById<Button>(R.id.btnPlus30)
        val btnMinHours = dialogView.findViewById<Button>(R.id.btnMin10)
        val btnOk = dialogView.findViewById<Button>(R.id.btnOk)
        val btnCancel = dialogView.findViewById<Button>(R.id.btnCancel)
        val btnStart = dialogView.findViewById<Button>(R.id.btnStartCustomTime)

        etHours.hint = "Jam (min 1)"
        btnMinus1.text = "- 1 Jam"
        btnPlus1.text = "+ 1 Jam"
        btnPlus3.text = "+ 3 Jam"
        btnMinHours.text = "1 Jam"

        var selectedHours = 1L
        var isConfirmed = false
        etHours.setText("1")

        fun refreshPreview(rawHours: Long?): Boolean {
            val valid = rawHours != null && RentalPricingCalculator.isValidCustomHours(rawHours)
            if (!valid) {
                tvPreviewDuration.text = "Durasi: 0 Jam"
                tvPreviewCost.text = "Total Biaya: Rp0,- (Minimal 1 Jam = Rp6.000,-)"
                btnStart.isEnabled = false
                btnStart.alpha = 0.5f
                return false
            }
            val h = rawHours!!
            val cost = RentalPricingCalculator.calculateCustomHoursCostRupiah(h)
            val secs = RentalPricingCalculator.calculateCustomHoursDurationSeconds(h)
            tvPreviewDuration.text = "Durasi: ${RentalPricingCalculator.formatDurationReadable(secs)}"
            tvPreviewCost.text = "Total Biaya: ${RentalPricingCalculator.formatTotalCostRupiah(cost)}"
            btnStart.isEnabled = true
            btnStart.alpha = 1.0f
            return true
        }

        fun syncEditTextToHours(h: Long) {
            selectedHours = h.coerceAtLeast(RentalPricingCalculator.MIN_CUSTOM_HOURS)
            isConfirmed = false
            etHours.setText(selectedHours.toString())
            etHours.setSelection(etHours.text?.length ?: 0)
            refreshPreview(selectedHours)
        }

        refreshPreview(selectedHours)

        etHours.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                isConfirmed = false
                val parsed = s?.toString()?.trim()?.toLongOrNull()
                if (parsed != null && parsed >= RentalPricingCalculator.MIN_CUSTOM_HOURS) {
                    selectedHours = parsed
                }
                refreshPreview(parsed)
            }
        })

        btnMinus1.setOnClickListener {
            val current = etHours.text?.toString()?.trim()?.toLongOrNull() ?: selectedHours
            syncEditTextToHours((current - 1L).coerceAtLeast(RentalPricingCalculator.MIN_CUSTOM_HOURS))
        }
        btnPlus1.setOnClickListener {
            val current = etHours.text?.toString()?.trim()?.toLongOrNull() ?: selectedHours
            syncEditTextToHours(current + 1L)
        }
        btnPlus3.setOnClickListener {
            val current = etHours.text?.toString()?.trim()?.toLongOrNull() ?: selectedHours
            syncEditTextToHours(current + 3L)
        }
        btnMinHours.setOnClickListener {
            syncEditTextToHours(RentalPricingCalculator.MIN_CUSTOM_HOURS)
        }

        btnOk.setOnClickListener {
            val parsed = etHours.text?.toString()?.trim()?.toLongOrNull()
            if (!refreshPreview(parsed)) {
                Toast.makeText(this, "Minimal 1 Jam (Rp6.000,-)", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            selectedHours = parsed!!
            isConfirmed = true
            btnStart.requestFocus()
        }

        btnCancel.setOnClickListener { dialog.dismiss() }

        btnStart.setOnClickListener {
            val parsed = etHours.text?.toString()?.trim()?.toLongOrNull()
            val targetHours = if (isConfirmed) selectedHours else (parsed ?: selectedHours)
            val pkg = RentalPricingCalculator.buildCustomHoursPackage(targetHours)
            if (pkg == null) {
                Toast.makeText(this, "Minimal 1 Jam (Rp6.000,-)", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            dialog.dismiss()
            startRentalSession(pkg)
        }

        dialog.show()
        btnStart.requestFocus()
    }

    private fun startPayAsYouGoSession() {
        if (shouldTriggerBillingOnMenuClickWhileRunning()) {
            triggerBillingPopupForRunningSession()
            return
        }
        if (!Settings.canDrawOverlays(this)) {
            showOverlayPermissionGuideDialog()
            return
        }

        val isExtension = isAwaitingTimeoutExtendChoice
        isAwaitingTimeoutExtendChoice = false
        isPayAsYouGoActive = true

        val serviceIntent = Intent(this, TimerOverlayService::class.java).apply {
            action = TimerOverlayService.ACTION_START_TIMER
            putExtra(TimerOverlayService.EXTRA_PACKAGE_TITLE, RentalPricingCalculator.UP_TO_YOU_PACKAGE.title)
            putExtra(TimerOverlayService.EXTRA_DURATION_SECONDS, 0L)
            putExtra(TimerOverlayService.EXTRA_NOMINAL_RUPIAH, 0L)
            putExtra(TimerOverlayService.EXTRA_IS_EXTENSION_SESSION, isExtension)
            putExtra(TimerOverlayService.EXTRA_IS_PAY_AS_YOU_GO, true)
        }
        ContextCompat.startForegroundService(this, serviceIntent)

        Toast.makeText(
            this,
            "Mode Up To You aktif (Rp100,- / menit). Silahkan pindah ke Input HDMI PS3.",
            Toast.LENGTH_LONG
        ).show()

        moveTaskToBack(true)
    }

    private fun startRentalSession(rentalPackage: RentalPackage) {
        if (shouldTriggerBillingOnMenuClickWhileRunning()) {
            triggerBillingPopupForRunningSession()
            return
        }
        if (!Settings.canDrawOverlays(this)) {
            showOverlayPermissionGuideDialog()
            return
        }

        val isExtension = isAwaitingTimeoutExtendChoice
        accumulatedRupiah = if (isExtension) {
            accumulatedRupiah + rentalPackage.nominalRupiah
        } else {
            rentalPackage.nominalRupiah
        }
        isAwaitingTimeoutExtendChoice = false
        isPayAsYouGoActive = false

        val serviceIntent = Intent(this, TimerOverlayService::class.java).apply {
            action = TimerOverlayService.ACTION_START_TIMER
            putExtra(TimerOverlayService.EXTRA_PACKAGE_TITLE, rentalPackage.title)
            putExtra(TimerOverlayService.EXTRA_DURATION_SECONDS, rentalPackage.durationSeconds)
            putExtra(TimerOverlayService.EXTRA_NOMINAL_RUPIAH, rentalPackage.nominalRupiah)
            putExtra(TimerOverlayService.EXTRA_IS_EXTENSION_SESSION, isExtension)
            putExtra(TimerOverlayService.EXTRA_IS_PAY_AS_YOU_GO, false)
        }
        ContextCompat.startForegroundService(this, serviceIntent)

        val readable = RentalPricingCalculator.formatDurationReadable(rentalPackage.durationSeconds)
        Toast.makeText(
            this,
            "Timer aktif ($readable). Silahkan pindah ke Input HDMI PS3.",
            Toast.LENGTH_LONG
        ).show()

        moveTaskToBack(true)
    }

    private fun hideKeyboard(view: View) {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        imm?.hideSoftInputFromWindow(view.windowToken, 0)
    }

    private fun showCustomNominalDialog() {
        if (shouldTriggerBillingOnMenuClickWhileRunning()) {
            triggerBillingPopupForRunningSession()
            return
        }
        val dialogView = layoutInflater.inflate(R.layout.dialog_custom_price, null)
        val etNominal = dialogView.findViewById<EditText>(R.id.etCustomNominal)
        val btnOkNominal = dialogView.findViewById<Button>(R.id.btnOkNominal)
        val btnMinus1000 = dialogView.findViewById<Button>(R.id.btnMinus1000)
        val btnPlus1000 = dialogView.findViewById<Button>(R.id.btnPlus1000)
        val btnPlus5000 = dialogView.findViewById<Button>(R.id.btnPlus5000)
        val btnReset12000 = dialogView.findViewById<Button>(R.id.btnReset12000)
        val tvDuration = dialogView.findViewById<TextView>(R.id.tvCalculatedDuration)
        val tvValidation = dialogView.findViewById<TextView>(R.id.tvValidationMessage)
        val btnCancel = dialogView.findViewById<Button>(R.id.btnCancelCustom)
        val btnConfirm = dialogView.findViewById<Button>(R.id.btnConfirmCustom)

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(true)
            .create()

        fun evaluateNominalInput(): Long {
            val rawDigits = etNominal.text.toString().filter { it.isDigit() }
            val nominal = rawDigits.toLongOrNull() ?: 0L

            if (RentalPricingCalculator.isValidCustomNominal(nominal)) {
                val seconds = RentalPricingCalculator.calculateCustomDurationSeconds(nominal)
                val formattedTime = RentalPricingCalculator.formatDurationReadable(seconds)
                val formattedPrice = RentalPricingCalculator.formatRupiah(nominal)
                tvDuration.text = "Waktu Didapat: $formattedTime"
                tvValidation.text = "Valid: Nominal $formattedPrice siap digunakan."
                tvValidation.setTextColor(getColor(R.color.text_secondary))
                btnConfirm.isEnabled = true
                btnConfirm.alpha = 1.0f
            } else {
                tvDuration.text = "Waktu Didapat: Tidak Tersedia"
                tvValidation.text = "Minimal nominal harga adalah Rp 6.000 (1 menit = Rp100,-)."
                tvValidation.setTextColor(getColor(R.color.accent_amber))
                btnConfirm.isEnabled = false
                btnConfirm.alpha = 0.45f
            }
            return nominal
        }

        fun applyOkAction() {
            hideKeyboard(etNominal)
            val nominal = evaluateNominalInput()
            if (RentalPricingCalculator.isValidCustomNominal(nominal)) {
                Toast.makeText(
                    this,
                    "Nominal ${RentalPricingCalculator.formatRupiah(nominal)} dikonfirmasi.",
                    Toast.LENGTH_SHORT
                ).show()
                btnConfirm.requestFocus()
            } else {
                Toast.makeText(
                    this,
                    "Minimal nominal Rp 6.000.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        fun adjustNominalBy(delta: Long) {
            val current = etNominal.text.toString().filter { it.isDigit() }.toLongOrNull()
                ?: RentalPricingCalculator.MIN_CUSTOM_NOMINAL
            val next = (current + delta).coerceAtLeast(RentalPricingCalculator.MIN_CUSTOM_NOMINAL)
            etNominal.setText(next.toString())
            etNominal.setSelection(etNominal.text.length)
        }

        etNominal.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                evaluateNominalInput()
            }
        })

        etNominal.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                applyOkAction()
                true
            } else {
                false
            }
        }

        btnOkNominal.setOnClickListener { applyOkAction() }
        btnMinus1000.setOnClickListener { adjustNominalBy(-1_000L) }
        btnPlus1000.setOnClickListener { adjustNominalBy(1_000L) }
        btnPlus5000.setOnClickListener { adjustNominalBy(5_000L) }
        btnReset12000.setOnClickListener {
            etNominal.setText(RentalPricingCalculator.MIN_CUSTOM_NOMINAL.toString())
            etNominal.setSelection(etNominal.text.length)
        }

        btnCancel.setOnClickListener { dialog.dismiss() }

        btnConfirm.setOnClickListener {
            val nominal = etNominal.text.toString().filter { it.isDigit() }.toLongOrNull() ?: 0L
            val customPackage = RentalPricingCalculator.buildCustomPackage(nominal)
            if (customPackage != null) {
                dialog.dismiss()
                startRentalSession(customPackage)
            }
        }

        evaluateNominalInput()
        dialog.show()
        btnOkNominal.post { btnOkNominal.requestFocus() }
    }

    private fun showCustomTimeDialog() {
        if (shouldTriggerBillingOnMenuClickWhileRunning()) {
            triggerBillingPopupForRunningSession()
            return
        }
        val dialogView = layoutInflater.inflate(R.layout.dialog_custom_time, null)
        val etMinutes = dialogView.findViewById<EditText>(R.id.etCustomMinutes)
        val btnOkTime = dialogView.findViewById<Button>(R.id.btnOkTime)
        val btnMinus10Min = dialogView.findViewById<Button>(R.id.btnMinus10Min)
        val btnPlus10Min = dialogView.findViewById<Button>(R.id.btnPlus10Min)
        val btnPlus30Min = dialogView.findViewById<Button>(R.id.btnPlus30Min)
        val btnReset10Min = dialogView.findViewById<Button>(R.id.btnReset10Min)
        val tvCostAndTime = dialogView.findViewById<TextView>(R.id.tvCalculatedTimeCost)
        val tvValidation = dialogView.findViewById<TextView>(R.id.tvTimeValidationMsg)
        val btnCancel = dialogView.findViewById<Button>(R.id.btnCancelTime)
        val btnConfirm = dialogView.findViewById<Button>(R.id.btnConfirmTime)

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(true)
            .create()

        fun evaluateTimeInput(): Long {
            val rawDigits = etMinutes.text.toString().filter { it.isDigit() }
            val minutes = rawDigits.toLongOrNull() ?: 0L

            if (RentalPricingCalculator.isValidCustomMinutes(minutes)) {
                val cost = RentalPricingCalculator.calculateCustomTimeCostRupiah(minutes)
                val readable = RentalPricingCalculator.formatDurationReadable(minutes * 60L)
                tvCostAndTime.text = "Biaya: ${RentalPricingCalculator.formatRupiah(cost)} • $readable"
                tvValidation.text = "Valid: Minimal 10 menit tambahan waktu seharga Rp1000,-."
                tvValidation.setTextColor(getColor(R.color.text_secondary))
                btnConfirm.isEnabled = true
                btnConfirm.alpha = 1.0f
            } else {
                tvCostAndTime.text = "Biaya: Tidak Tersedia"
                tvValidation.text = "Minimal 10 menit tambahan waktu seharga Rp1000,-."
                tvValidation.setTextColor(getColor(R.color.accent_amber))
                btnConfirm.isEnabled = false
                btnConfirm.alpha = 0.45f
            }
            return minutes
        }

        fun applyOkTimeAction() {
            hideKeyboard(etMinutes)
            val minutes = evaluateTimeInput()
            if (RentalPricingCalculator.isValidCustomMinutes(minutes)) {
                val cost = RentalPricingCalculator.calculateCustomTimeCostRupiah(minutes)
                Toast.makeText(
                    this,
                    "Waktu $minutes Menit (${RentalPricingCalculator.formatRupiah(cost)}) dikonfirmasi.",
                    Toast.LENGTH_SHORT
                ).show()
                btnConfirm.requestFocus()
            } else {
                Toast.makeText(
                    this,
                    "Minimal 10 menit tambahan waktu seharga Rp1000,-.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        fun adjustMinutesBy(deltaMinutes: Long) {
            val current = etMinutes.text.toString().filter { it.isDigit() }.toLongOrNull()
                ?: RentalPricingCalculator.MIN_CUSTOM_TIME_MINUTES
            val next = (current + deltaMinutes).coerceAtLeast(RentalPricingCalculator.MIN_CUSTOM_TIME_MINUTES)
            etMinutes.setText(next.toString())
            etMinutes.setSelection(etMinutes.text.length)
        }

        etMinutes.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                evaluateTimeInput()
            }
        })

        etMinutes.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                applyOkTimeAction()
                true
            } else {
                false
            }
        }

        btnOkTime.setOnClickListener { applyOkTimeAction() }
        btnMinus10Min.setOnClickListener { adjustMinutesBy(-10L) }
        btnPlus10Min.setOnClickListener { adjustMinutesBy(10L) }
        btnPlus30Min.setOnClickListener { adjustMinutesBy(30L) }
        btnReset10Min.setOnClickListener {
            etMinutes.setText("10")
            etMinutes.setSelection(etMinutes.text.length)
        }

        btnCancel.setOnClickListener { dialog.dismiss() }

        btnConfirm.setOnClickListener {
            val minutes = etMinutes.text.toString().filter { it.isDigit() }.toLongOrNull() ?: 0L
            val timePackage = RentalPricingCalculator.buildCustomTimePackage(minutes)
            if (timePackage != null) {
                dialog.dismiss()
                startRentalSession(timePackage)
            }
        }

        evaluateTimeInput()
        dialog.show()
        btnOkTime.post { btnOkTime.requestFocus() }
    }

    private fun updateActiveSessionBanner(
        isRunning: Boolean,
        remainingOrElapsedSeconds: Long,
        packageTitle: String,
        isPayAsYouGo: Boolean = false,
        totalRupiah: Long = 0L
    ) {
        if (isRunning) {
            layoutActiveSession.visibility = View.VISIBLE
            if (isPayAsYouGo) {
                val elapsedClock = RentalPricingCalculator.formatClockHMS(remainingOrElapsedSeconds)
                val costStr = RentalPricingCalculator.formatTotalCostRupiah(totalRupiah)
                tvActiveRemaining.text = "Up To You: $costStr • Durasi $elapsedClock"
                btnStopSession.text = "Berhenti Bermain"
            } else if (remainingOrElapsedSeconds > 0L) {
                val clock = RentalPricingCalculator.formatClockHMS(remainingOrElapsedSeconds)
                tvActiveRemaining.text = "Sisa Waktu: $clock ($packageTitle)"
                btnStopSession.text = "Hentikan Timer"
            } else {
                layoutActiveSession.visibility = View.GONE
            }
        } else {
            layoutActiveSession.visibility = View.GONE
        }
    }

    private fun refreshPermissionIndicators() {
        val overlayGranted = Settings.canDrawOverlays(this)
        btnOverlayPermission.text = if (overlayGranted) {
            "Izin Overlay: AKTIF"
        } else {
            "Izin Overlay: WAJIB AKTIFKAN"
        }

        val shutdownReady = TvShutdownManager.isAnyShutdownMethodReady(this)
        btnAutoStandbySetup.text = if (shutdownReady) {
            "Auto-Shutdown TV: AKTIF"
        } else {
            "Auto-Shutdown TV: AKTIFKAN"
        }
    }

    private fun activateTvAutoShutdown() {
        if (TvShutdownManager.isDeviceAdminActive(this)) {
            Toast.makeText(
                this,
                "Auto-Shutdown TV sudah AKTIF. Layar TV akan otomatis mati/standby saat waktu habis.",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        try {
            val adminComponent = ComponentName(this, TvDeviceAdminReceiver::class.java)
            val intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
                putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminComponent)
                putExtra(
                    DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                    getString(R.string.device_admin_desc)
                )
            }
            startActivityForResult(intent, REQ_CODE_DEVICE_ADMIN)
        } catch (_: Exception) {
            showShutdownSetupFallbackDialog()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQ_CODE_DEVICE_ADMIN) {
            refreshPermissionIndicators()
            if (TvShutdownManager.isDeviceAdminActive(this)) {
                Toast.makeText(
                    this,
                    "Berhasil! Auto-Shutdown TV sekarang AKTIF.",
                    Toast.LENGTH_LONG
                ).show()
            } else {
                showShutdownSetupFallbackDialog()
            }
        }
    }

    private fun showShutdownSetupFallbackDialog() {
        val message = buildString {
            append("Pada beberapa firmware Google TV, menu Aksesibilitas untuk APK luar dibatasi oleh sistem.")
            append("\n\n")
            append("Gunakan salah satu cara berikut agar TV otomatis mati/standby saat waktu habis:")
            append("\n")
            append("1. Setelan TV > Aplikasi > Keamanan & Pembatasan > Admin Perangkat > Aktifkan 'PS3 Timer Auto-Standby TV'.")
            append("\n")
            append("2. Atau aktifkan HDMI-CEC di Setelan TV agar TV ikut standby otomatis.")
        }

        AlertDialog.Builder(this)
            .setTitle("Pengaturan Auto-Shutdown TV")
            .setMessage(message)
            .setPositiveButton("Buka Aksesibilitas") { _, _ ->
                try {
                    startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                } catch (_: Exception) {
                }
            }
            .setNegativeButton("Tutup", null)
            .show()
    }

    private fun showOverlayPermissionGuideDialog() {
        val message = buildString {
            append("Agar timer PS3 dapat mengambang di pojok kanan atas saat bermain PS3 di HDMI, ")
            append("izinkan 'Tampil di atas aplikasi lain' untuk PS3 Timer.")
            append("\n\n")
            append("Alternatif ADB untuk Google TV:")
            append("\n")
            append("adb shell appops set com.ps3timer.nemo SYSTEM_ALERT_WINDOW allow")
        }

        AlertDialog.Builder(this)
            .setTitle("Aktifkan Izin Tampil di Atas Aplikasi Lain")
            .setMessage(message)
            .setPositiveButton("Buka Pengaturan Overlay") { _, _ ->
                openOverlayPermissionSettings()
            }
            .setNegativeButton("Tutup", null)
            .show()
    }

    private fun openOverlayPermissionSettings() {
        try {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
        } catch (_: Exception) {
            try {
                startActivity(Intent(Settings.ACTION_APPLICATION_SETTINGS))
            } catch (_: Exception) {
                Toast.makeText(
                    this,
                    "Buka Setelan > Aplikasi > Akses aplikasi khusus > Tampil di atas aplikasi lain",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    101
                )
            }
        }
    }

    companion object {
        const val EXTRA_FROM_TIMEOUT_EXTEND = "extra_from_timeout_extend"
        const val EXTRA_RESET_CYCLE = "extra_reset_cycle"
        const val EXTRA_ACCUMULATED_RUPIAH = "extra_accumulated_rupiah"
        private const val REQ_CODE_DEVICE_ADMIN = 202
    }
}
