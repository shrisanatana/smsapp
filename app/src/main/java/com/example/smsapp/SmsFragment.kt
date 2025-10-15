package com.example.smsapp

import android.os.Build
import android.os.Bundle
import android.telephony.SmsManager
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.core.view.setPadding
import androidx.fragment.app.Fragment
import java.text.SimpleDateFormat
import java.util.*

class SmsFragment : Fragment() {

    private lateinit var simName: String
    private var subscriptionId: Int = -1
    private lateinit var phoneNumberEditText: EditText
    private lateinit var messageEditText: EditText
    private lateinit var sendButton: Button

    companion object {
        private const val ARG_SIM_NAME = "sim_name"
        private const val ARG_SUBSCRIPTION_ID = "subscription_id"

        fun newInstance(simName: String, subscriptionId: Int): SmsFragment {
            val fragment = SmsFragment()
            val args = Bundle()
            args.putString(ARG_SIM_NAME, simName)
            args.putInt(ARG_SUBSCRIPTION_ID, subscriptionId)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            simName = it.getString(ARG_SIM_NAME) ?: ""
            subscriptionId = it.getInt(ARG_SUBSCRIPTION_ID, -1)
        }
    }

    override fun onCreateView(
        layoutInflater: android.view.LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return createUI()
    }

    private fun createUI(): View {
        val context = requireContext()

        // Main ScrollView
        val scrollView = ScrollView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            overScrollMode = View.OVER_SCROLL_IF_CONTENT_SCROLLS
            isFillViewport = true
        }

        // Main container
        val mainLayout = LinearLayout(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            orientation = LinearLayout.VERTICAL
            setPadding(48)
            background = android.graphics.drawable.ColorDrawable(android.graphics.Color.WHITE)
        }

        // SIM Name TextView
        val simNameTextView = TextView(context).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 32
            }
            text = "Sending via: $simName"
            textSize = 20f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setTextColor(android.graphics.Color.parseColor("#6200EE"))
            gravity = Gravity.CENTER
        }

        // Phone Number Label
        val phoneLabel = TextView(context).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 8
            }
            text = "Phone Number"
            textSize = 16f
            setTextColor(android.graphics.Color.BLACK)
        }

        // Phone Number EditText
        phoneNumberEditText = EditText(context).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 32
            }
            hint = "Enter phone number"
            inputType = InputType.TYPE_CLASS_PHONE
            background = createEditTextBackground()
            setPadding(16)
            textSize = 16f
        }

        // Message Label
        val messageLabel = TextView(context).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 8
            }
            text = "Message"
            textSize = 16f
            setTextColor(android.graphics.Color.BLACK)
        }

        // Message EditText
        messageEditText = EditText(context).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                400
            ).apply {
                bottomMargin = 32
            }
            hint = "Type your message here..."
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
            gravity = Gravity.TOP
            background = createEditTextBackground()
            setPadding(16)
            textSize = 16f
        }

        // Send Button
        sendButton = Button(context).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = 16
            }
            text = "Send via $simName"
            textSize = 18f
            setBackgroundColor(android.graphics.Color.parseColor("#6200EE"))
            setTextColor(android.graphics.Color.WHITE)
            elevation = 8f
            setOnClickListener { sendSMS() }
        }

        // Add views to main layout
        mainLayout.addView(simNameTextView)
        mainLayout.addView(phoneLabel)
        mainLayout.addView(phoneNumberEditText)
        mainLayout.addView(messageLabel)
        mainLayout.addView(messageEditText)
        mainLayout.addView(sendButton)

        scrollView.addView(mainLayout)
        return scrollView
    }

    private fun createEditTextBackground(): android.graphics.drawable.Drawable {
        val shape = android.graphics.drawable.GradientDrawable()
        shape.cornerRadius = 12f
        shape.setStroke(2, android.graphics.Color.parseColor("#6200EE"))
        shape.setColor(android.graphics.Color.parseColor("#F5F5F5"))
        return shape
    }

    private fun sendSMS() {
        val phoneNumber = phoneNumberEditText.text.toString().trim()
        val message = messageEditText.text.toString().trim()

        if (phoneNumber.isEmpty()) {
            showToast("Please enter phone number")
            return
        }

        if (message.isEmpty()) {
            showToast("Please enter message")
            return
        }

        try {
            val smsManager = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1 && subscriptionId != -1) {
                SmsManager.getSmsManagerForSubscriptionId(subscriptionId)
            } else {
                SmsManager.getDefault()
            }

            smsManager.sendTextMessage(phoneNumber, null, message, null, null)

            showToast("SMS sent via $simName")
            messageEditText.setText("")

        } catch (e: Exception) {
            showToast("Failed to send SMS: ${e.message}")
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }
}