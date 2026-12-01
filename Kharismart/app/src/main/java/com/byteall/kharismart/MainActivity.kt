package com.byteall.kharismart

import android.graphics.Color
import android.os.Bundle
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.byteall.kharismart.session.AppSession
import com.byteall.kharismart.ui.navigation.KharismartRoot
import com.byteall.kharismart.ui.theme.KharismartTheme
import com.byteall.kharismart.util.security.InactivityWatcher

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
                statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
                navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setContent { KharismartTheme { KharismartRoot() } }
    }

    override fun dispatchTouchEvent(ev: MotionEvent?): Boolean {
        InactivityWatcher.recordInteraction()
        AppSession.touch()
        return super.dispatchTouchEvent(ev)
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        InactivityWatcher.recordInteraction()
        AppSession.touch()
        return super.dispatchKeyEvent(event)
    }
}
