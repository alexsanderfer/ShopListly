package io.alexsander.shoplistly.navigation

import kotlinx.serialization.Serializable

interface Destination

@Serializable
object Home : Destination

@Serializable
object NewList : Destination


@Serializable
data class ListDetails(val listId: Int) : Destination

@Serializable
data class AddItem(val listId: Int) : Destination