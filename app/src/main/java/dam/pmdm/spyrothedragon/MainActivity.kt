package dam.pmdm.spyrothedragon

import android.content.Context
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.NavigationUI
import dam.pmdm.spyrothedragon.databinding.ActivityMainBinding
import android.view.animation.Animation
import android.media.MediaPlayer


class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var navController: NavController? = null

    private var guideMode = false
    private var guideStep = 0

    companion object {
        private const val GUIDE_PREFS = "guide_prefs"
        private const val GUIDE_SEEN_KEY = "guide_seen"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navHostFragment: Fragment? =
            supportFragmentManager.findFragmentById(R.id.navHostFragment)

        navHostFragment?.let {
            navController = NavHostFragment.findNavController(it)
            NavigationUI.setupWithNavController(binding.navView, navController!!)
            NavigationUI.setupActionBarWithNavController(this, navController!!)
        }

        binding.navView.setOnItemSelectedListener { menuItem ->
            selectedBottomMenu(menuItem)
        }

        navController?.addOnDestinationChangedListener { _, destination, _ ->
            when (destination.id) {
                R.id.introFragment -> {
                    supportActionBar?.setDisplayHomeAsUpEnabled(false)
                    binding.navView.visibility = View.GONE
                }

                R.id.guideEndFragment -> {
                    supportActionBar?.setDisplayHomeAsUpEnabled(false)
                    binding.navView.visibility = View.GONE
                }

                R.id.navigation_characters,
                R.id.navigation_worlds,
                R.id.navigation_collectibles -> {
                    supportActionBar?.setDisplayHomeAsUpEnabled(false)
                    binding.navView.visibility = View.VISIBLE
                }

                else -> {
                    supportActionBar?.setDisplayHomeAsUpEnabled(true)
                    binding.navView.visibility = View.VISIBLE
                }
            }
        }

        if (savedInstanceState == null && isGuideSeen()) {
            binding.root.post {
                navigateToDestination(R.id.navigation_characters)
            }
        }
    }

    private fun selectedBottomMenu(menuItem: MenuItem): Boolean {
        if (guideMode) return true

        when (menuItem.itemId) {
            R.id.nav_characters -> navigateToDestination(R.id.navigation_characters)
            R.id.nav_worlds -> navigateToDestination(R.id.navigation_worlds)
            else -> navigateToDestination(R.id.navigation_collectibles)
        }
        return true
    }

    private fun navigateToDestination(destinationId: Int) {
        val currentDestinationId = navController?.currentDestination?.id
        if (currentDestinationId != destinationId) {
            navController?.navigate(destinationId)
        }
    }

    private fun playGuideSound() {
        val mediaPlayer = MediaPlayer.create(this, R.raw.next_slide)
        mediaPlayer?.setOnCompletionListener { player ->
            player.release()
        }
        mediaPlayer?.start()
    }


    fun startGuide() {
        playGuideSound()
        guideMode = true
        guideStep = 2
        showGuideStep()
    }

    fun skipGuide() {
        saveGuideSeen()
        guideMode = false
        guideStep = 0
        binding.guideOverlayContainer.removeAllViews()
        binding.guideOverlayContainer.visibility = View.GONE
        navigateToDestination(R.id.navigation_characters)
    }

    fun finishGuideAndOpenApp() {
        saveGuideSeen()
        guideMode = false
        guideStep = 0
        binding.guideOverlayContainer.removeAllViews()
        binding.guideOverlayContainer.visibility = View.GONE
        navigateToDestination(R.id.navigation_characters)
    }

    private fun showGuideStep() {
        when (guideStep) {
            2 -> navigateToDestination(R.id.navigation_characters)
            3 -> navigateToDestination(R.id.navigation_worlds)
            4 -> navigateToDestination(R.id.navigation_collectibles)
            5 -> navigateToDestination(R.id.navigation_collectibles)
            6 -> {
                binding.guideOverlayContainer.removeAllViews()
                binding.guideOverlayContainer.visibility = View.GONE
                navigateToDestination(R.id.guideEndFragment)
                return
            }
        }

        val layoutId = when (guideStep) {
            2 -> R.layout.overlay_guide_characters
            3 -> R.layout.overlay_guide_worlds
            4 -> R.layout.overlay_guide_collectibles
            else -> R.layout.overlay_guide_info
        }

        binding.guideOverlayContainer.removeAllViews()

        val overlay = layoutInflater.inflate(layoutId, binding.guideOverlayContainer, false)
        val bubble = overlay.findViewById<View>(R.id.guideBubble)
        val buttonNext = overlay.findViewById<View>(R.id.buttonNextGuide)
        val buttonSkip = overlay.findViewById<View>(R.id.buttonSkipGuide)
        val enterAnimation = AnimationUtils.loadAnimation(this, R.anim.guide_bubble_enter)
        val floatAnimation = AnimationUtils.loadAnimation(this, R.anim.bubble_float)

        enterAnimation.setAnimationListener(object : android.view.animation.Animation.AnimationListener {
            override fun onAnimationStart(animation: android.view.animation.Animation?) {
            }

            override fun onAnimationEnd(animation: android.view.animation.Animation?) {
                bubble.startAnimation(floatAnimation)
            }

            override fun onAnimationRepeat(animation: android.view.animation.Animation?) {
            }
        })

        bubble.startAnimation(enterAnimation)


        overlay.setOnClickListener {
            // Consume el toque para bloquear la app mientras la guía está activa.
        }

        buttonNext.setOnClickListener {
            playGuideSound()
            bubble.clearAnimation()
            guideStep++
            showGuideStep()
        }

        buttonSkip.setOnClickListener {
            bubble.clearAnimation()
            skipGuide()
        }

        binding.guideOverlayContainer.addView(overlay)
        binding.guideOverlayContainer.visibility = View.VISIBLE
        binding.guideOverlayContainer.bringToFront()
    }

    private fun isGuideSeen(): Boolean {
        val prefs = getSharedPreferences(GUIDE_PREFS, Context.MODE_PRIVATE)
        return prefs.getBoolean(GUIDE_SEEN_KEY, false)
    }

    private fun saveGuideSeen() {
        val prefs = getSharedPreferences(GUIDE_PREFS, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(GUIDE_SEEN_KEY, true).apply()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.about_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (guideMode) return true

        return if (item.itemId == R.id.action_info) {
            showInfoDialog()
            true
        } else {
            super.onOptionsItemSelected(item)
        }
    }

    private fun showInfoDialog() {
        AlertDialog.Builder(this)
            .setTitle(R.string.title_about)
            .setMessage(R.string.text_about)
            .setPositiveButton(R.string.accept, null)
            .show()
    }
}
