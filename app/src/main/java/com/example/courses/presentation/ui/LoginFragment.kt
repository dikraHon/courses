package com.example.courses.presentation.ui

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import com.example.courses.R
import com.google.android.material.button.MaterialButton
import androidx.core.net.toUri
import androidx.navigation.fragment.findNavController

class LoginFragment : Fragment() {
    private var buttonLogin: MaterialButton? = null
    private var imageButtonVk: ImageButton? = null
    private var imageButtonOk: ImageButton? = null


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        return inflater.inflate(R.layout.fragment_login, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        buttonLogin = view.findViewById(R.id.buttonLogin)
        imageButtonVk = view.findViewById(R.id.imageButtonVk)
        imageButtonOk = view.findViewById(R.id.imageButtonOk)

        buttonLogin?.setOnClickListener {
            findNavController().navigate(R.id.action_loginFragment_to_navigation_main)
        }

        imageButtonVk?.setOnClickListener {
            openUrlInBrowser("https://vk.com")
        }

        imageButtonOk?.setOnClickListener {
            openUrlInBrowser("https://ok.ru")
        }

    }

    @SuppressLint("QueryPermissionsNeeded")
    private fun openUrlInBrowser(url: String) {

        val intent = Intent(Intent.ACTION_VIEW, url.toUri())
        if (intent.resolveActivity(requireActivity().packageManager) != null) {
            startActivity(intent)
        }else {
            Log.w("LoginFragment", "No activity found to handle ACTION_VIEW for URL: $url")
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        buttonLogin = null
        imageButtonVk = null
        imageButtonOk = null
    }
}