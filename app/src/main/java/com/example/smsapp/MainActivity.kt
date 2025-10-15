package com.example.smsapp

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.telephony.SubscriptionManager
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.tabs.TabLayoutMediator

class MainActivity : AppCompatActivity() {

    private lateinit var tabLayout: com.google.android.material.tabs.TabLayout
    private lateinit var viewPager: androidx.viewpager2.widget.ViewPager2
    private lateinit var viewPagerAdapter: ViewPagerAdapter
    private val sharedViewModel: SharedViewModel by viewModels()

    private val permissions = arrayOf(
        Manifest.permission.SEND_SMS,
        Manifest.permission.READ_PHONE_STATE
    ).apply {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            plus(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.values.all { it }
        if (allGranted) {
            setupApp()
        } else {
            Toast.makeText(this, "Permissions denied! App cannot function properly.", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        createUI()
        checkPermissions()
    }

    private fun createUI() {
        // Create main layout
        val mainLayout = androidx.constraintlayout.widget.ConstraintLayout(this).apply {
            layoutParams = androidx.constraintlayout.widget.ConstraintLayout.LayoutParams(
                androidx.constraintlayout.widget.ConstraintLayout.LayoutParams.MATCH_PARENT,
                androidx.constraintlayout.widget.ConstraintLayout.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(android.graphics.Color.WHITE)
        }

        // Create TabLayout
        tabLayout = com.google.android.material.tabs.TabLayout(this).apply {
            id = android.R.id.tabhost
            layoutParams = androidx.constraintlayout.widget.ConstraintLayout.LayoutParams(
                androidx.constraintlayout.widget.ConstraintLayout.LayoutParams.MATCH_PARENT,
                androidx.constraintlayout.widget.ConstraintLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topToTop = androidx.constraintlayout.widget.ConstraintLayout.LayoutParams.PARENT_ID
                startToStart = androidx.constraintlayout.widget.ConstraintLayout.LayoutParams.PARENT_ID
                endToEnd = androidx.constraintlayout.widget.ConstraintLayout.LayoutParams.PARENT_ID
            }
            setBackgroundColor(android.graphics.Color.parseColor("#6200EE"))
            setSelectedTabIndicatorColor(android.graphics.Color.WHITE)
            setTabTextColors(android.graphics.Color.parseColor("#CCFFFFFF"), android.graphics.Color.WHITE)
        }

        // Create ViewPager2
        viewPager = androidx.viewpager2.widget.ViewPager2(this).apply {
            id = android.R.id.tabcontent
            layoutParams = androidx.constraintlayout.widget.ConstraintLayout.LayoutParams(
                androidx.constraintlayout.widget.ConstraintLayout.LayoutParams.MATCH_PARENT,
                0
            ).apply {
                topToBottom = tabLayout.id
                bottomToBottom = androidx.constraintlayout.widget.ConstraintLayout.LayoutParams.PARENT_ID
                startToStart = androidx.constraintlayout.widget.ConstraintLayout.LayoutParams.PARENT_ID
                endToEnd = androidx.constraintlayout.widget.ConstraintLayout.LayoutParams.PARENT_ID
            }
            offscreenPageLimit = 3
        }

        mainLayout.addView(tabLayout)
        mainLayout.addView(viewPager)
        setContentView(mainLayout)
    }

    private fun checkPermissions() {
        val missingPermissions = permissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (missingPermissions.isEmpty()) {
            setupApp()
        } else {
            permissionLauncher.launch(missingPermissions.toTypedArray())
        }
    }

    private fun setupApp() {
        val simInfoList = getSimInfoList()
        viewPagerAdapter = ViewPagerAdapter(this, simInfoList)
        viewPager.adapter = viewPagerAdapter

        TabLayoutMediator(tabLayout, viewPager) { tab, position ->
            tab.text = if (position < simInfoList.size) simInfoList[position].name else "History"
        }.attach()
    }

    private fun getSimInfoList(): List<SimInfo> {
        val simInfoList = mutableListOf<SimInfo>()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1) {
            val subscriptionManager = getSystemService(SubscriptionManager::class.java)
            subscriptionManager?.activeSubscriptionInfoList?.forEach { subscriptionInfo ->
                val simName = subscriptionInfo.displayName?.toString() ?: "SIM ${subscriptionInfo.simSlotIndex + 1}"
                simInfoList.add(SimInfo(simName, subscriptionInfo.subscriptionId))
            }
        }

        if (simInfoList.isEmpty()) {
            simInfoList.add(SimInfo("SIM 1", -1))
            simInfoList.add(SimInfo("SIM 2", -1))
        }

        return simInfoList
    }
}