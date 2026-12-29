package net.live.ent.shopcraftpremiume_commerce

import android.animation.ObjectAnimator
import android.graphics.drawable.Animatable2
import android.graphics.drawable.AnimatedVectorDrawable
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.view.View
import android.view.animation.AccelerateInterpolator
import android.view.animation.AnticipateInterpolator
import android.widget.ImageView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.animation.doOnEnd
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import dagger.hilt.android.AndroidEntryPoint
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import site.pritom.designsystems.theme.ShopCraftPremiumECommerceTheme
import site.pritom.features.home.presentation.screen.HomeScreen

private enum class SystemSplashState { Waiting, Exiting, Removed }

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {

        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        var systemSplash by mutableStateOf(
            if (savedInstanceState == null) SystemSplashState.Waiting else SystemSplashState.Removed
        )
        splashScreen.setOnExitAnimationListener { splashScreenViewProvider ->
            if (systemSplash == SystemSplashState.Removed) {
                splashScreenViewProvider.remove()
                return@setOnExitAnimationListener
            }
            systemSplash = SystemSplashState.Exiting
            val splashScreenView = splashScreenViewProvider.view
            val slideUp = ObjectAnimator.ofFloat(
                splashScreenView,
                View.TRANSLATION_Y,
                0f,
                -splashScreenView.height.toFloat(),
            )
            slideUp.interpolator = AnticipateInterpolator()
            slideUp.duration = 300L

            slideUp.doOnEnd {
                splashScreenViewProvider.remove()
                systemSplash = SystemSplashState.Removed
            }
            slideUp.start()
        }
        setContent {
            ShopCraftPremiumECommerceTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        // Some launches have no system splash and never invoke the exit listener.
                        LaunchedEffect(systemSplash) {
                            if (systemSplash == SystemSplashState.Waiting) {
                                withFrameNanos { }
                                delay(500.milliseconds)
                                if (systemSplash == SystemSplashState.Waiting) {
                                    systemSplash = SystemSplashState.Removed
                                }
                            }
                        }
                        App(playLogo = systemSplash == SystemSplashState.Removed)
                    }
                }
            }
        }
    }
}

/**
 * Loads Home behind the splash so it is ready when the logo slides away.
 * [playLogo] becomes true after the system splash closes.
 */
@Composable
fun App(playLogo: Boolean = true) {
    var isSplashCompleted by rememberSaveable {
        mutableStateOf(false)
    }

    Box(Modifier.fillMaxSize()) {
        // Draw Home behind the logo so its first frame is ready before the slide.
        Box(if (isSplashCompleted) Modifier else Modifier.clearAndSetSemantics { }) {
            HomeScreen()
        }

        if (!isSplashCompleted) {
            // Keep the hit target stationary until the native slide finishes.
            Box(Modifier.fillMaxSize().pointerInput(Unit) { }) {
                AnimatedVectorExample(playLogo = playLogo) { isSplashCompleted = true }
            }
        }
    }
}

/**
 * Uses Android's native animation APIs to reduce work on the UI thread while Home loads.
 * The logo starts once [playLogo] is true. When playback ends, the splash slides up
 * for 300 ms and calls [onActionComplete] to reveal Home.
 */
@Composable
fun AnimatedVectorExample(
    playLogo: Boolean = true,
    onActionComplete: () -> Unit
) {
    val currentOnActionComplete by rememberUpdatedState(onActionComplete)

    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { context ->
            ImageView(context).apply {
                scaleType = ImageView.ScaleType.CENTER_INSIDE
                setBackgroundColor(android.graphics.Color.WHITE)
                setImageResource(R.drawable.shopcraft_animated)
            }
        },
        onRelease = { view ->
            val logo = view.drawable as AnimatedVectorDrawable
            logo.clearAnimationCallbacks()
            logo.stop()
            view.animate().cancel()
        },
        update = { view ->
            // Mark this view as started so recomposition cannot replay the logo.
            if (playLogo && !view.isActivated) {
                view.isActivated = true
                val logo = view.drawable as AnimatedVectorDrawable
                logo.registerAnimationCallback(object : Animatable2.AnimationCallback() {
                    override fun onAnimationEnd(drawable: Drawable) {
                        view.animate()
                            .translationY(-view.height.toFloat())
                            .setInterpolator(AccelerateInterpolator())
                            .setDuration(300L)
                            .withEndAction { currentOnActionComplete() }
                            .start()
                    }
                })
                logo.start()
            }
        }
    )
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier,
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    ShopCraftPremiumECommerceTheme {
        Greeting("Android")
    }
}