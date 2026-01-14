package com.douglas2990.v2024.aula.aulaifood.presentation.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView.Adapter
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.douglas2990.v2024.aula.aulaifood.databinding.ItemRvFiltroCategoriaBinding
import com.douglas2990.v2024.aula.aulaifood.domain.model.FiltroCategoria
import com.squareup.picasso.Picasso

class FiltroCategoriaAdapter : Adapter<FiltroCategoriaAdapter.FiltroCategoriaViewHolder>() {

    class FiltroCategoriaViewHolder(
        private val binding: ItemRvFiltroCategoriaBinding
    ) : ViewHolder( binding.root ){
        fun bind( filtroCategoria: FiltroCategoria ){
            binding.textTituloFiltroCategoria.text = filtroCategoria.nome
            //binding.imageFiltroCategoria.setImageResource( filtroCategoria.url )
            if( filtroCategoria.url.isNotEmpty() ){
                Picasso.get()
                    .load( filtroCategoria.url )
                    .into( binding.imageFiltroCategoria )
            }
        }


    }

    private var listaFiltroCategoria = listOf<FiltroCategoria>()
    fun adicionarItens( listaItens: List<FiltroCategoria>){
        listaFiltroCategoria = listaItens
        notifyDataSetChanged()

    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int): FiltroCategoriaViewHolder {

        val layoutInflater = LayoutInflater.from( parent.context )
        val binding = ItemRvFiltroCategoriaBinding.inflate(
            layoutInflater, parent, false
        )
        return FiltroCategoriaViewHolder( binding )
    }

    override fun getItemCount(): Int {
        return listaFiltroCategoria.size
    }

    override fun onBindViewHolder(holder: FiltroCategoriaViewHolder, position: Int) {
        val filtroCategoria = listaFiltroCategoria[position]
        holder.bind( filtroCategoria )
    }

}