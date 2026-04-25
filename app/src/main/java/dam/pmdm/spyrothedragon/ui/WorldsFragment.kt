package dam.pmdm.spyrothedragon.ui

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import dam.pmdm.spyrothedragon.R
import dam.pmdm.spyrothedragon.adapters.WorldsAdapter
import dam.pmdm.spyrothedragon.databinding.FragmentWorldsBinding
import dam.pmdm.spyrothedragon.models.World
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.InputStream

class WorldsFragment : Fragment() {

    private var _binding: FragmentWorldsBinding? = null
    private val binding get() = _binding!!

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: WorldsAdapter
    private val worldsList = mutableListOf<World>()

    private var lastWorldName: String? = null
    private var sameWorldTapCount = 0

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentWorldsBinding.inflate(inflater, container, false)

        recyclerView = binding.recyclerViewWorlds
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        adapter = WorldsAdapter(worldsList) { world ->
            handleWorldTap(world)
        }
        recyclerView.adapter = adapter

        binding.worldVideoOverlay.setOnClickListener {
            hideSecretVideo()
        }

        binding.videoViewWorldSecret.setOnCompletionListener {
            hideSecretVideo()
        }

        loadWorlds()
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.videoViewWorldSecret.stopPlayback()
        _binding = null
    }

    private fun handleWorldTap(world: World) {
        val worldName = world.name ?: return

        if (worldName == lastWorldName) {
            sameWorldTapCount++
        } else {
            lastWorldName = worldName
            sameWorldTapCount = 1
        }

        if (sameWorldTapCount == 3) {
            sameWorldTapCount = 0
            lastWorldName = null
            showSecretVideo()
        }
    }

    private fun showSecretVideo() {
        val videoUri = Uri.parse("android.resource://${requireContext().packageName}/${R.raw.spyro}")

        binding.worldVideoOverlay.visibility = View.VISIBLE
        binding.videoViewWorldSecret.setVideoURI(videoUri)
        binding.videoViewWorldSecret.start()
    }

    private fun hideSecretVideo() {
        binding.videoViewWorldSecret.stopPlayback()
        binding.worldVideoOverlay.visibility = View.GONE
    }

    private fun loadWorlds() {
        try {
            val inputStream: InputStream =
                resources.openRawResource(R.raw.worlds)

            val factory = XmlPullParserFactory.newInstance()
            factory.isNamespaceAware = true
            val parser = factory.newPullParser()
            parser.setInput(inputStream, null)

            var eventType = parser.eventType
            var currentWorld: World? = null

            while (eventType != XmlPullParser.END_DOCUMENT) {
                when (eventType) {
                    XmlPullParser.START_TAG -> {
                        when (parser.name) {
                            "world" -> currentWorld = World()
                            "name" -> currentWorld?.name = parser.nextText()
                            "description" -> currentWorld?.description = parser.nextText()
                            "image" -> currentWorld?.image = parser.nextText()
                        }
                    }

                    XmlPullParser.END_TAG -> {
                        if (parser.name == "world" && currentWorld != null) {
                            worldsList.add(currentWorld)
                        }
                    }
                }
                eventType = parser.next()
            }

            adapter.notifyDataSetChanged()

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}

