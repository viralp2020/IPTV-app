package com.iptv.ui.tv

import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.iptv.data.store.PersistentStore
import com.iptv.ui.theme.IPTVColors
import com.iptv.ui.theme.IPTVTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        PersistentStore.init(this)
        setContent {
            IPTVTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(IPTVColors.Background)
                ) {
                    MainScreen()
                }
            }
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        when (keyCode) {
            KeyEvent.KEYCODE_MENU -> {
                // Menu button toggles the side navigation drawer.
                // MainScreen toggles drawerOpen via its own state; this return
                // consumes the event so it doesn't propagate further.
                return true
            }
            KeyEvent.KEYCODE_BACK -> {
                // BACK is handled by Compose BackHandler in MainScreen.
                // Consume here to prevent default behavior (e.g. app exit).
                return true
            }
        }
        return super.onKeyDown(keyCode, event)
    }
}
