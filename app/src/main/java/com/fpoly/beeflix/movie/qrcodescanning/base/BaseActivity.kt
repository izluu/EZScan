package com.fpoly.beeflix.movie.qrcodescanning.base

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.viewbinding.ViewBinding
import com.fpoly.beeflix.movie.qrcodescanning.utils.MyPrefHelper
import java.lang.reflect.ParameterizedType

abstract class BaseActivity<VB : ViewBinding> : AppCompatActivity() {

    protected lateinit var binding: VB
        private set

    protected open lateinit var prefs: MyPrefHelper
    protected val TAG: String get() = "ZZZZZZZZZZZZz ${javaClass.simpleName}"

    @Suppress("UNCHECKED_CAST")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val clazz = (javaClass.genericSuperclass as ParameterizedType)
            .actualTypeArguments[0] as Class<VB>
        val inflate = clazz.getMethod("inflate", LayoutInflater::class.java)
        binding = inflate.invoke(null, layoutInflater) as VB
        setContentView(binding.root)
//        FirebaseApp.initializeApp(this)
        prefs = MyPrefHelper(this)
        setImmersiveMode()
    }

    override fun onDestroy() {
        super.onDestroy()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        setImmersiveMode()
    }

    fun tryCatch(block: () -> Unit) {
        try {
            block()
        } catch (error: Exception) {
            Log.d(TAG, "runTryCatch: $error")
        }
    }

    private fun setImmersiveMode() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }

    protected inline fun withUi(crossinline block: VB.() -> Unit) {
        if (!isFinishing && !isDestroyed) block(binding)
    }
}