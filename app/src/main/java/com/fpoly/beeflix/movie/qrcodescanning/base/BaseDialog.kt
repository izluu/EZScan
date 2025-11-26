package com.fpoly.beeflix.movie.streaming.base

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.view.*
import android.widget.AbsListView
import androidx.annotation.StyleRes
import androidx.core.graphics.drawable.toDrawable
import androidx.viewbinding.ViewBinding

typealias Inflater<VB> = (LayoutInflater) -> VB
typealias Binder<VB> = VB.(dlg: Dialog) -> Unit

open class BaseDialog<VB : ViewBinding>(
    context: Context,
    private val inflaterFn: Inflater<VB>? = null,
    private val binderFn: Binder<VB>? = null,
    @StyleRes themeResId: Int = 0
) : Dialog(context, themeResId) {

    protected lateinit var binding: VB
        private set

    protected open fun createBinding(inflater: LayoutInflater): VB = inflaterFn?.invoke(inflater)
        ?: throw IllegalStateException("Provide inflaterFn or override createBinding()")

    protected open fun onBind(dlg: Dialog, binding: VB) {
        binderFn?.invoke(binding, dlg)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = createBinding(layoutInflater)
        setContentView(binding.root)

        window?.apply {
            setLayout(
                AbsListView.LayoutParams.WRAP_CONTENT, AbsListView.LayoutParams.WRAP_CONTENT
            )
            setGravity(Gravity.CENTER)
            setBackgroundDrawable(Color.TRANSPARENT.toDrawable())
        }
        setCancelable(true)

        onBind(this, binding)
    }

    override fun show() {
        // Chuẩn bị view trước khi hiển thị
        if (!this::binding.isInitialized) {
            // Đảm bảo onCreate chạy
            super.show()
            // Ẩn nav bar sau khi show lần đầu
            window?.apply {
                setFlags(
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                )
                decorView.systemUiVisibility =
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                clearFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE)
            }
            return
        }

        window?.apply {
            setFlags(
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
            )
            decorView.systemUiVisibility =
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
        }
        super.show()
        window?.clearFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE)
    }
}