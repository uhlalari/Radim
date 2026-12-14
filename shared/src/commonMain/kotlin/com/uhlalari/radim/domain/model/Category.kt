package com.uhlalari.radim.domain.model

/**
 * Categoria criada pela pessoa (ex.: Funk, Treino) para agrupar músicas do aparelho.
 * [icon] é uma chave de ícone: um emoji ou um ícone desenhado pelo app (ex.: "juliet").
 */
data class Category(
    val id: Long,
    val name: String,
    val icon: String,
    val trackIds: List<String>,
)
