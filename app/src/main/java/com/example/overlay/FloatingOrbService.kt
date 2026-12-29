package com.example.overlay

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.os.Build
import android.os.IBinder
import android.util.Log
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.view.animation.LinearInterpolator
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import kotlin.math.abs

/**
 * Foreground overlay service hosting a draggable, animated ULTRON Orb drawn via Canvas.
 * Requires SYSTEM_ALERT_WINDOW permission granted by the user.
 */
class FloatingOrbService : Service() {

    private var windowManager: WindowManager? = null
    private var orbView: UltronOrbView? = null
    private var layoutParams: WindowManager.LayoutParams? = null
    private var isReceiverRegistered = false

    private val stateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == UltronStateNotifier.ACTION_STATE_CHANGED) {
                val stateName = intent.getStringExtra(UltronStateNotifier.EXTRA_STATE)
                val newState = UltronOrbState.fromName(stateName)
                orbView?.ultronState = newState
                updateForegroundNotification(newState)
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()

        val initialState = UltronStateNotifier.readPersistedState(this)
        startForegroundSafe(buildNotification(initialState))

        if (!OverlayPermissionHelper.canDrawOverlays(this)) {
            Log.w(TAG, "Overlay permission missing; stopping FloatingOrbService")
            UltronStateNotifier.setOverlayRunning(false)
            stopSelf()
            return
        }

        registerStateReceiver()
        attachOrbWindow(initialState)
        UltronStateNotifier.setOverlayRunning(true)
        UltronStateNotifier.refreshWidgets(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }
        if (intent?.action == UltronOverlayController.ACTION_UPDATE_ORB_STATE) {
            val newState = UltronOrbState.fromName(
                intent.getStringExtra(UltronOverlayController.EXTRA_ORB_STATE)
            )
            orbView?.ultronState = newState
            updateForegroundNotification(newState)
        }
        if (!OverlayPermissionHelper.canDrawOverlays(this)) {
            stopSelf()
            return START_NOT_STICKY
        }
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        UltronStateNotifier.setOverlayRunning(false)
        UltronStateNotifier.refreshWidgets(this)
        if (isReceiverRegistered) {
            runCatching { unregisterReceiver(stateReceiver) }
            isReceiverRegistered = false
        }
        orbView?.let { v ->
            runCatching { windowManager?.removeView(v) }
        }
        orbView = null
        windowManager = null
        super.onDestroy()
    }

    private fun registerStateReceiver() {
        val filter = IntentFilter(UltronStateNotifier.ACTION_STATE_CHANGED)
        ContextCompat.registerReceiver(
            this,
            stateReceiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        isReceiverRegistered = true
    }

    private fun startForegroundSafe(notification: Notification) {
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

    private fun updateForegroundNotification(state: UltronOrbState) {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NOTIFICATION_ID, buildNotification(state))
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "ULTRON Floating Orb",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Controls the floating ULTRON AI assistant orb overlay."
                setShowBadge(false)
            }
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(state: UltronOrbState): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(UltronStateNotifier.EXTRA_OPEN_VOICE, true)
        }
        val openPending = PendingIntent.getActivity(
            this,
            100,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val stopIntent = Intent(this, FloatingOrbService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPending = PendingIntent.getService(
            this,
            101,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("ULTRON AI Orb • ${state.label}")
            .setContentText(state.shortHint)
            .setOngoing(true)
            .setContentIntent(openPending)
            .addAction(0, "Stop Orb", stopPending)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun attachOrbWindow(initialState: UltronOrbState) {
        val wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        windowManager = wm

        val density = resources.displayMetrics.density
        val sizePx = (88 * density).toInt()
        val windowType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = WindowManager.LayoutParams(
            sizePx,
            sizePx,
            windowType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = (resources.displayMetrics.widthPixels - sizePx - (12 * density).toInt()).coerceAtLeast(0)
            y = (resources.displayMetrics.heightPixels * 0.42f).toInt()
        }
        layoutParams = params

        val view = UltronOrbView(this).apply {
            ultronState = initialState
        }
        orbView = view

        var initialX = 0
        var initialY = 0
        var touchX = 0f
        var touchY = 0f
        var downTime = 0L

        view.setOnTouchListener { _, event ->
            val lp = layoutParams ?: return@setOnTouchListener false
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = lp.x
                    initialY = lp.y
                    touchX = event.rawX
                    touchY = event.rawY
                    downTime = System.currentTimeMillis()
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - touchX).toInt()
                    val dy = (event.rawY - touchY).toInt()
                    lp.x = initialX + dx
                    lp.y = initialY + dy
                    runCatching { wm.updateViewLayout(view, lp) }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    val totalMove = abs(event.rawX - touchX) + abs(event.rawY - touchY)
                    val elapsed = System.currentTimeMillis() - downTime
                    if (totalMove < 16f * density && elapsed < 300L) {
                        // Single tap -> open ULTRON voice command
                        val launch = Intent(this@FloatingOrbService, MainActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
                            putExtra(UltronStateNotifier.EXTRA_OPEN_VOICE, true)
                            putExtra("trigger_voice", true)
                        }
                        runCatching { startActivity(launch) }
                    } else {
                        // Snap neatly to closest horizontal edge
                        val screenW = resources.displayMetrics.widthPixels
                        val margin = (8 * density).toInt()
                        lp.x = if (lp.x + sizePx / 2 < screenW / 2) margin else (screenW - sizePx - margin)
                        runCatching { wm.updateViewLayout(view, lp) }
                    }
                    true
                }
                else -> false
            }
        }

        runCatching {
            wm.addView(view, params)
        }.onFailure { err ->
            Log.e(TAG, "Failed to attach overlay window", err)
            UltronStateNotifier.setOverlayRunning(false)
            stopSelf()
        }
    }

    companion object {
        private const val TAG = "FloatingOrbService"
        private const val CHANNEL_ID = "ultron_overlay_channel"
        private const val NOTIFICATION_ID = 4109
        const val ACTION_STOP = "com.example.ultron.STOP_ORB"

        fun start(context: Context): Boolean {
            if (!OverlayPermissionHelper.canDrawOverlays(context)) return false
            val intent = Intent(context, FloatingOrbService::class.java)
            return runCatching {
                ContextCompat.startForegroundService(context, intent)
                true
            }.getOrDefault(false)
        }

        fun stop(context: Context) {
            runCatching {
                context.stopService(Intent(context, FloatingOrbService::class.java))
            }
            UltronStateNotifier.setOverlayRunning(false)
        }
    }
}
