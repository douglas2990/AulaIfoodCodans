package com.douglas2990.v2024.aula.loja.presentation.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView.Adapter
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.douglas2990.v2024.aula.core.formatarComoMoeda
import com.douglas2990.v2024.aula.loja.databinding.ItemRvOpcionalBinding
import com.douglas2990.v2024.aula.loja.domain.model.Opcional
import com.squareup.picasso.Picasso

class OpcionaisAdapter(
    private val onclickRemover: (Opcional)->Unit
) : Adapter<OpcionaisAdapter.OpcionaisViewHolder>() {

    private var listaOpcionais = listOf<Opcional>()
    fun adicionarItens( listaItens: List<Opcional> ){
        listaOpcionais = listaItens
        notifyDataSetChanged()
    }

    inner class OpcionaisViewHolder(
        private val binding: ItemRvOpcionalBinding
    ) : ViewHolder( binding.root ){
        fun bind( opcional: Opcional ){

            binding.textNomeOpcional.text = opcional.nome
            binding.textDescricaoOpcional.text = opcional.descricao
            binding.textPrecoOpcional.text = opcional.preco.formatarComoMoeda()

            if( opcional.url.isNotEmpty() ){
                Picasso.get()
                    .load( opcional.url )
                    .into( binding.imageOpcional )
            }

            binding.btnRemoverOpcional.setOnClickListener {
                onclickRemover( opcional )
            }

        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OpcionaisViewHolder {
        val layoutInflater = LayoutInflater.from( parent.context )
        val binding = ItemRvOpcionalBinding.inflate(
            layoutInflater, parent, false
        )
        return OpcionaisViewHolder( binding )
    }

    override fun onBindViewHolder(holder: OpcionaisViewHolder, position: Int) {
        val opcional = listaOpcionais[position]
        holder.bind( opcional )
    }

    override fun getItemCount(): Int {
        return listaOpcionais.size
    }

}