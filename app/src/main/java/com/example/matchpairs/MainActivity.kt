package com.example.matchpairs

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.view.*
import android.widget.Toast
import androidx.core.view.isVisible

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private val emojis = listOf("🐶", "🐱", "🐭", "🐹", "🦊", "🐻", "🐼", "🐸")
    private var cards = mutableListOf<Card>()
    private var selectedCards = mutableListOf<Card>()
    private lateinit var adapter: CardAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        recyclerView = findViewById(R.id.recyclerView)

        startGame()
    }

    private fun startGame() {
        val temp = (emojis + emojis).shuffled()
        cards = temp.mapIndexed { index, emoji -> Card(id = index, emoji = emoji) }.toMutableList()
        adapter = CardAdapter(cards)
        recyclerView.layoutManager = GridLayoutManager(this, 4)
        recyclerView.adapter = adapter
    }

    inner class CardAdapter(private val items: List<Card>) :
        RecyclerView.Adapter<CardAdapter.CardViewHolder>() {

        inner class CardViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val cardText: TextView = itemView.findViewById(R.id.cardText)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CardViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_card, parent, false)
            return CardViewHolder(view)
        }

        override fun onBindViewHolder(holder: CardViewHolder, position: Int) {
            val card = items[position]
            holder.cardText.text = if (card.isFaceUp || card.isMatched) card.emoji else "?"

            holder.cardText.setOnClickListener {
                if (card.isMatched || card.isFaceUp || selectedCards.size == 2) return@setOnClickListener

                card.isFaceUp = true
                selectedCards.add(card)
                notifyItemChanged(position)

                if (selectedCards.size == 2) {
                    val (first, second) = selectedCards
                    if (first.emoji == second.emoji) {
                        first.isMatched = true
                        second.isMatched = true
                        selectedCards.clear()
                        if (cards.all { it.isMatched }) {
                            Toast.makeText(this@MainActivity, "You Win! 🎉", Toast.LENGTH_LONG).show()
                        }
                    } else {
                        Handler(Looper.getMainLooper()).postDelayed({
                            first.isFaceUp = false
                            second.isFaceUp = false
                            selectedCards.clear()
                            notifyDataSetChanged()
                        }, 800)
                    }
                }
            }
        }

        override fun getItemCount(): Int = items.size
    }

    data class Card(
        val id: Int,
        val emoji: String,
        var isFaceUp: Boolean = false,
        var isMatched: Boolean = false
    )
}
