package com.pocketin.app.core.ui.format

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.pocketin.app.R

internal data class CategoryIcon(val key: String, @DrawableRes val drawable: Int, @StringRes val label: Int)

internal val categoryIcons = listOf(
    CategoryIcon("tag", R.drawable.saku_tag, R.string.icon_tag),
    CategoryIcon("utensils", R.drawable.saku_utensils, R.string.icon_utensils),
    CategoryIcon("bus", R.drawable.saku_bus, R.string.icon_bus),
    CategoryIcon("shopping_bag", R.drawable.saku_shopping_bag, R.string.icon_shopping_bag),
    CategoryIcon("briefcase", R.drawable.saku_briefcase, R.string.icon_briefcase),
    CategoryIcon("gift", R.drawable.saku_gift, R.string.icon_gift),
    CategoryIcon("banknote", R.drawable.saku_banknote, R.string.icon_banknote),
    CategoryIcon("house", R.drawable.saku_house, R.string.icon_house),
    CategoryIcon("coffee", R.drawable.saku_coffee, R.string.icon_coffee),
    CategoryIcon("plane", R.drawable.saku_plane, R.string.icon_plane),
    CategoryIcon("heart", R.drawable.saku_heart, R.string.icon_heart),
    CategoryIcon("graduation_cap", R.drawable.saku_graduation_cap, R.string.icon_graduation_cap),
    CategoryIcon("noodles", R.drawable.saku_noodles, R.string.icon_noodles),
    CategoryIcon("paw", R.drawable.saku_paw, R.string.icon_paw),
    CategoryIcon("gamepad", R.drawable.saku_gamepad, R.string.icon_gamepad),
    CategoryIcon("sprout", R.drawable.saku_sprout, R.string.icon_sprout),
)

@DrawableRes
internal fun categoryIconResource(key: String?): Int =
    categoryIcons.firstOrNull { it.key == key }?.drawable ?: R.drawable.saku_tag
