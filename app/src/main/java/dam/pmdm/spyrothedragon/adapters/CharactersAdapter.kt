package dam.pmdm.spyrothedragon.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import dam.pmdm.spyrothedragon.R
import dam.pmdm.spyrothedragon.models.Character
import dam.pmdm.spyrothedragon.ui.RiptoMagicView

class CharactersAdapter(
    private val list: List<Character>
) : RecyclerView.Adapter<CharactersAdapter.CharactersViewHolder>() {

    private val characterImages = mapOf(
        "spyro" to R.drawable.spyro,
        "hunter" to R.drawable.hunter,
        "elora" to R.drawable.elora,
        "ripto" to R.drawable.ripto
    )

    private var animatedPosition = RecyclerView.NO_POSITION

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CharactersViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.cardview, parent, false)
        return CharactersViewHolder(view)
    }

    override fun onBindViewHolder(holder: CharactersViewHolder, position: Int) {
        val character = list[position]
        holder.nameTextView.text = character.name

        val drawableRes = characterImages[character.image] ?: R.drawable.placeholder
        holder.imageImageView.setImageResource(drawableRes)

        val isRipto = character.name.equals("Ripto", ignoreCase = true)
        val shouldAnimate = isRipto && position == animatedPosition

        if (shouldAnimate) {
            holder.riptoMagicView.showMagic()
        } else {
            holder.riptoMagicView.hideMagic()
        }

        holder.itemView.setOnLongClickListener {
            if (isRipto) {
                val previousPosition = animatedPosition
                animatedPosition = if (animatedPosition == position) {
                    RecyclerView.NO_POSITION
                } else {
                    position
                }

                if (previousPosition != RecyclerView.NO_POSITION) {
                    notifyItemChanged(previousPosition)
                }
                notifyItemChanged(position)
                true
            } else {
                false
            }
        }

        holder.riptoMagicView.setOnClickListener {
            val previousPosition = animatedPosition
            animatedPosition = RecyclerView.NO_POSITION
            if (previousPosition != RecyclerView.NO_POSITION) {
                notifyItemChanged(previousPosition)
            }
        }
    }

    override fun getItemCount(): Int = list.size

    class CharactersViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val nameTextView: TextView = itemView.findViewById(R.id.name)
        val imageImageView: ImageView = itemView.findViewById(R.id.image)
        val riptoMagicView: RiptoMagicView = itemView.findViewById(R.id.riptoMagicView)
    }
}
