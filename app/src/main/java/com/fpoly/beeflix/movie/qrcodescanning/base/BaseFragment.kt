package com.fpoly.beeflix.movie.qrcodescanning.base

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.viewbinding.ViewBinding
import com.fpoly.beeflix.movie.qrcodescanning.utils.MyPrefHelper
import java.lang.reflect.ParameterizedType

abstract class BaseFragment<VB : ViewBinding> : Fragment() {

    private var _binding: VB? = null
    protected lateinit var prefs: MyPrefHelper
    protected lateinit var binding: VB
     lateinit var TAG: String

    @Suppress("UNCHECKED_CAST")
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        val vbClass =
            (javaClass.genericSuperclass as ParameterizedType).actualTypeArguments[0] as Class<VB>
        val method = vbClass.getMethod("inflate", LayoutInflater::class.java)
        _binding = method.invoke(null, inflater) as VB
        binding = _binding!!
        return binding.root
    }

    fun tryCatch(block: () -> Unit) {
        try {
            block()
        } catch (error: Exception) {
            Log.d(TAG, "runTryCatch: $error")
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        prefs = MyPrefHelper(requireContext())
        TAG = "ZZZZZZZZZZZZz ${javaClass.simpleName}"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
