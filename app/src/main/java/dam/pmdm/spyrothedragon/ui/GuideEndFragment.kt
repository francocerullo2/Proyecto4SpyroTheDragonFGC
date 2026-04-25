package dam.pmdm.spyrothedragon.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import dam.pmdm.spyrothedragon.MainActivity
import dam.pmdm.spyrothedragon.databinding.FragmentGuideEndBinding

class GuideEndFragment : Fragment() {

    private var _binding: FragmentGuideEndBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentGuideEndBinding.inflate(inflater, container, false)

        binding.buttonFinishGuide.setOnClickListener {
            (activity as MainActivity).finishGuideAndOpenApp()
        }

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
