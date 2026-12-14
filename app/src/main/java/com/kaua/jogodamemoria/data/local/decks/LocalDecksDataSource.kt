package com.kaua.jogodamemoria.data.local.decks

import com.kaua.jogodamemoria.R
import com.kaua.jogodamemoria.domain.model.CardDeck
import com.kaua.jogodamemoria.domain.model.CardDefinition

object LocalDecksDataSource {

    val decks: List<CardDeck> by lazy {
        listOf(
            animalsDeck(),
            foodDeck(),
            natureDeck(),
            objectsDeck()
        )
    }

    private fun animalsDeck(): CardDeck {
        val deckId = "animals"
        return CardDeck(
            id = deckId,
            name = "Animais",
            description = "Gatos, cachorros, aves e outros animais.",
            thumbnail = R.drawable.card_animals_dog,
            isDefault = true,
            cards = listOf(
                CardDefinition("animals_dog", deckId, "Cachorro", R.drawable.card_animals_dog, "Ilustração de um cachorro"),
                CardDefinition("animals_cat", deckId, "Gato", R.drawable.card_animals_cat, "Ilustração de um gato"),
                CardDefinition("animals_lion", deckId, "Leão", R.drawable.card_animals_lion, "Ilustração de um leão"),
                CardDefinition("animals_bear", deckId, "Urso", R.drawable.card_animals_bear, "Ilustração de um urso"),
                CardDefinition("animals_rabbit", deckId, "Coelho", R.drawable.card_animals_rabbit, "Ilustração de um coelho"),
                CardDefinition("animals_fox", deckId, "Raposa", R.drawable.card_animals_fox, "Ilustração de uma raposa"),
                CardDefinition("animals_elephant", deckId, "Elefante", R.drawable.card_animals_elephant, "Ilustração de um elefante"),
                CardDefinition("animals_giraffe", deckId, "Girafa", R.drawable.card_animals_giraffe, "Ilustração de uma girafa"),
                CardDefinition("animals_monkey", deckId, "Macaco", R.drawable.card_animals_monkey, "Ilustração de um macaco"),
                CardDefinition("animals_owl", deckId, "Coruja", R.drawable.card_animals_owl, "Ilustração de uma coruja"),
                CardDefinition("animals_panda", deckId, "Panda", R.drawable.card_animals_panda, "Ilustração de um panda"),
                CardDefinition("animals_frog", deckId, "Sapo", R.drawable.card_animals_frog, "Ilustração de um sapo"),
                CardDefinition("animals_penguin", deckId, "Pinguim", R.drawable.card_animals_penguin, "Ilustração de um pinguim"),
                CardDefinition("animals_turtle", deckId, "Tartaruga", R.drawable.card_animals_turtle, "Ilustração de uma tartaruga"),
                CardDefinition("animals_koala", deckId, "Coala", R.drawable.card_animals_koala, "Ilustração de um coala"),
                CardDefinition("animals_whale", deckId, "Baleia", R.drawable.card_animals_whale, "Ilustração de uma baleia"),
                CardDefinition("animals_bee", deckId, "Abelha", R.drawable.card_animals_bee, "Ilustração de uma abelha"),
                CardDefinition("animals_butterfly", deckId, "Borboleta", R.drawable.card_animals_butterfly, "Ilustração de uma borboleta"),
                CardDefinition("animals_pig", deckId, "Porquinho", R.drawable.card_animals_pig, "Ilustração de um porquinho"),
                CardDefinition("animals_chick", deckId, "Pintinho", R.drawable.card_animals_chick, "Ilustração de um pintinho")
            )
        )
    }

    private fun foodDeck(): CardDeck {
        val deckId = "food"
        return CardDeck(
            id = deckId,
            name = "Alimentos",
            description = "Frutas, doces e alimentos.",
            thumbnail = R.drawable.card_food_apple,
            cards = listOf(
                CardDefinition("food_apple", deckId, "Maçã", R.drawable.card_food_apple, "Ilustração de uma maçã"),
                CardDefinition("food_banana", deckId, "Banana", R.drawable.card_food_banana, "Ilustração de uma banana"),
                CardDefinition("food_burger", deckId, "Hambúrguer", R.drawable.card_food_burger, "Ilustração de um hambúrguer"),
                CardDefinition("food_pizza", deckId, "Pizza", R.drawable.card_food_pizza, "Ilustração de uma fatia de pizza"),
                CardDefinition("food_icecream", deckId, "Sorvete", R.drawable.card_food_icecream, "Ilustração de um sorvete"),
                CardDefinition("food_donut", deckId, "Rosquinha", R.drawable.card_food_donut, "Ilustração de uma rosquinha"),
                CardDefinition("food_cupcake", deckId, "Cupcake", R.drawable.card_food_cupcake, "Ilustração de um cupcake"),
                CardDefinition("food_watermelon", deckId, "Melancia", R.drawable.card_food_watermelon, "Ilustração de uma melancia"),
                CardDefinition("food_carrot", deckId, "Cenoura", R.drawable.card_food_carrot, "Ilustração de uma cenoura"),
                CardDefinition("food_cake", deckId, "Bolo", R.drawable.card_food_cake, "Ilustração de uma fatia de bolo"),
                CardDefinition("food_strawberry", deckId, "Morango", R.drawable.card_food_strawberry, "Ilustração de um morango"),
                CardDefinition("food_cheese", deckId, "Queijo", R.drawable.card_food_cheese, "Ilustração de um queijo"),
                CardDefinition("food_grapes", deckId, "Uvas", R.drawable.card_food_grapes, "Ilustração de um cacho de uvas"),
                CardDefinition("food_orange", deckId, "Laranja", R.drawable.card_food_orange, "Ilustração de uma laranja"),
                CardDefinition("food_pineapple", deckId, "Abacaxi", R.drawable.card_food_pineapple, "Ilustração de um abacaxi"),
                CardDefinition("food_cherry", deckId, "Cereja", R.drawable.card_food_cherry, "Ilustração de cerejas"),
                CardDefinition("food_cookie", deckId, "Biscoito", R.drawable.card_food_cookie, "Ilustração de um biscoito com gotas de chocolate"),
                CardDefinition("food_popcorn", deckId, "Pipoca", R.drawable.card_food_popcorn, "Ilustração de um balde de pipoca"),
                CardDefinition("food_avocado", deckId, "Abacate", R.drawable.card_food_avocado, "Ilustração de um abacate"),
                CardDefinition("food_croissant", deckId, "Croissant", R.drawable.card_food_croissant, "Ilustração de um croissant")
            )
        )
    }

    private fun natureDeck(): CardDeck {
        val deckId = "nature"
        return CardDeck(
            id = deckId,
            name = "Natureza",
            description = "Flores, árvores, clima e elementos naturais.",
            thumbnail = R.drawable.card_nature_flower,
            cards = listOf(
                CardDefinition("nature_flower", deckId, "Flor", R.drawable.card_nature_flower, "Ilustração de uma flor"),
                CardDefinition("nature_tree", deckId, "Árvore", R.drawable.card_nature_tree, "Ilustração de uma árvore"),
                CardDefinition("nature_raincloud", deckId, "Nuvem de Chuva", R.drawable.card_nature_raincloud, "Ilustração de uma nuvem com chuva"),
                CardDefinition("nature_sun", deckId, "Sol", R.drawable.card_nature_sun, "Ilustração do sol"),
                CardDefinition("nature_leaf", deckId, "Folha", R.drawable.card_nature_leaf, "Ilustração de uma folha"),
                CardDefinition("nature_mushroom", deckId, "Cogumelo", R.drawable.card_nature_mushroom, "Ilustração de um cogumelo"),
                CardDefinition("nature_star", deckId, "Estrela", R.drawable.card_nature_star, "Ilustração de uma estrela"),
                CardDefinition("nature_rainbow", deckId, "Arco-íris", R.drawable.card_nature_rainbow, "Ilustração de um arco-íris"),
                CardDefinition("nature_cactus", deckId, "Cacto", R.drawable.card_nature_cactus, "Ilustração de um cacto"),
                CardDefinition("nature_snowflake", deckId, "Floco de Neve", R.drawable.card_nature_snowflake, "Ilustração de um floco de neve"),
                CardDefinition("nature_moon", deckId, "Lua", R.drawable.card_nature_moon, "Ilustração da lua"),
                CardDefinition("nature_mountain", deckId, "Montanha", R.drawable.card_nature_mountain, "Ilustração de uma montanha"),
                CardDefinition("nature_volcano", deckId, "Vulcão", R.drawable.card_nature_volcano, "Ilustração de um vulcão"),
                CardDefinition("nature_wave", deckId, "Onda", R.drawable.card_nature_wave, "Ilustração de uma onda do mar"),
                CardDefinition("nature_lightning", deckId, "Raio", R.drawable.card_nature_lightning, "Ilustração de um raio"),
                CardDefinition("nature_clover", deckId, "Trevo", R.drawable.card_nature_clover, "Ilustração de um trevo de quatro folhas"),
                CardDefinition("nature_tulip", deckId, "Tulipa", R.drawable.card_nature_tulip, "Ilustração de uma tulipa"),
                CardDefinition("nature_palm", deckId, "Palmeira", R.drawable.card_nature_palm, "Ilustração de uma palmeira"),
                CardDefinition("nature_comet", deckId, "Cometa", R.drawable.card_nature_comet, "Ilustração de um cometa"),
                CardDefinition("nature_acorn", deckId, "Bolota", R.drawable.card_nature_acorn, "Ilustração de uma bolota")
            )
        )
    }

    private fun objectsDeck(): CardDeck {
        val deckId = "objects"
        return CardDeck(
            id = deckId,
            name = "Objetos",
            description = "Objetos cotidianos e elementos variados.",
            thumbnail = R.drawable.card_objects_soccer_ball,
            cards = listOf(
                CardDefinition("objects_soccer_ball", deckId, "Bola", R.drawable.card_objects_soccer_ball, "Ilustração de uma bola de futebol"),
                CardDefinition("objects_key", deckId, "Chave", R.drawable.card_objects_key, "Ilustração de uma chave"),
                CardDefinition("objects_backpack", deckId, "Mochila", R.drawable.card_objects_backpack, "Ilustração de uma mochila"),
                CardDefinition("objects_sunglasses", deckId, "Óculos de Sol", R.drawable.card_objects_sunglasses, "Ilustração de óculos de sol"),
                CardDefinition("objects_umbrella", deckId, "Guarda-chuva", R.drawable.card_objects_umbrella, "Ilustração de um guarda-chuva"),
                CardDefinition("objects_gamepad", deckId, "Controle", R.drawable.card_objects_gamepad, "Ilustração de um controle de videogame"),
                CardDefinition("objects_camera", deckId, "Câmera", R.drawable.card_objects_camera, "Ilustração de uma câmera fotográfica"),
                CardDefinition("objects_book", deckId, "Livro", R.drawable.card_objects_book, "Ilustração de um livro"),
                CardDefinition("objects_watch", deckId, "Relógio", R.drawable.card_objects_watch, "Ilustração de um relógio de pulso"),
                CardDefinition("objects_scissors", deckId, "Tesoura", R.drawable.card_objects_scissors, "Ilustração de uma tesoura"),
                CardDefinition("objects_headphones", deckId, "Fones", R.drawable.card_objects_headphones, "Ilustração de fones de ouvido"),
                CardDefinition("objects_bulb", deckId, "Lâmpada", R.drawable.card_objects_bulb, "Ilustração de uma lâmpada"),
                CardDefinition("objects_rocket", deckId, "Foguete", R.drawable.card_objects_rocket, "Ilustração de um foguete"),
                CardDefinition("objects_guitar", deckId, "Violão", R.drawable.card_objects_guitar, "Ilustração de um violão"),
                CardDefinition("objects_clock", deckId, "Despertador", R.drawable.card_objects_clock, "Ilustração de um despertador"),
                CardDefinition("objects_bicycle", deckId, "Bicicleta", R.drawable.card_objects_bicycle, "Ilustração de uma bicicleta"),
                CardDefinition("objects_trophy", deckId, "Troféu", R.drawable.card_objects_trophy, "Ilustração de um troféu"),
                CardDefinition("objects_magnet", deckId, "Ímã", R.drawable.card_objects_magnet, "Ilustração de um ímã"),
                CardDefinition("objects_compass", deckId, "Bússola", R.drawable.card_objects_compass, "Ilustração de uma bússola"),
                CardDefinition("objects_crown", deckId, "Coroa", R.drawable.card_objects_crown, "Ilustração de uma coroa")
            )
        )
    }
}
