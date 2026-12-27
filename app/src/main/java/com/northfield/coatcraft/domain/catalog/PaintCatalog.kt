package com.northfield.coatcraft.domain.catalog

import com.northfield.coatcraft.domain.model.PaintBrand
import com.northfield.coatcraft.domain.model.PaintFinish
import com.northfield.coatcraft.domain.model.PaintItem
import com.northfield.coatcraft.domain.model.PotStockState

private data class PaintSpec(
    val id: String,
    val brand: PaintBrand,
    val name: String,
    val code: String,
    val finish: PaintFinish,
    val hex: String,
    val stock: PotStockState = PotStockState.UNOWNED,
) {
    fun toItem(): PaintItem = PaintItem(
        id = id,
        brand = brand,
        name = name,
        code = code,
        finish = finish,
        factoryHex = hex,
        stockState = stock,
        updatedAtEpochMs = 1_700_000_000_000L,
    )
}

object PaintCatalog {
    fun defaultPaints(): List<PaintItem> =
        (citadelSpecs() + vallejoSpecs() + armyPainterSpecs() + akSpecs() + proAcrylSpecs())
            .map { it.toItem() }

    private fun citadelSpecs(): List<PaintSpec> = listOf(
        gw("gw_abaddon_black", "Abaddon Black", "21-25", PaintFinish.BASE, "#231F20", PotStockState.FULL),
        gw("gw_corax_white", "Corax White", "21-52", PaintFinish.BASE, "#FFFFFF", PotStockState.LOW),
        gw("gw_wraithbone", "Wraithbone", "21-53", PaintFinish.BASE, "#E8DFC8", PotStockState.FULL),
        gw("gw_mephiston_red", "Mephiston Red", "21-03", PaintFinish.BASE, "#9A1115", PotStockState.FULL),
        gw("gw_khorne_red", "Khorne Red", "21-02", PaintFinish.BASE, "#6A0002"),
        gw("gw_evil_sunz", "Evil Sunz Scarlet", "22-03", PaintFinish.LAYER, "#C01411", PotStockState.LOW),
        gw("gw_averland_sunset", "Averland Sunset", "21-01", PaintFinish.BASE, "#FBB81C"),
        gw("gw_macragge_blue", "Macragge Blue", "21-09", PaintFinish.BASE, "#0D407F", PotStockState.FULL),
        gw("gw_calgar_blue", "Calgar Blue", "22-16", PaintFinish.LAYER, "#2A6EC4", PotStockState.WISHLIST),
        gw("gw_caliban_green", "Caliban Green", "21-12", PaintFinish.BASE, "#003D15"),
        gw("gw_moot_green", "Moot Green", "22-24", PaintFinish.LAYER, "#3DAF44"),
        gw("gw_bugmans_glow", "Bugman's Glow", "21-20", PaintFinish.BASE, "#804C3E", PotStockState.FULL),
        gw("gw_cadian_fleshtone", "Cadian Fleshtone", "22-37", PaintFinish.LAYER, "#C47D61"),
        gw("gw_rhinox_hide", "Rhinox Hide", "21-23", PaintFinish.BASE, "#462B25", PotStockState.FULL),
        gw("gw_leadbelcher", "Leadbelcher", "21-28", PaintFinish.METALLIC, "#6D7378", PotStockState.FULL),
        gw("gw_retributor_armour", "Retributor Armour", "21-35", PaintFinish.METALLIC, "#C3942A", PotStockState.LOW),
        gw("gw_balthasar_gold", "Balthasar Gold", "21-30", PaintFinish.METALLIC, "#966039"),
        gw("gw_nuln_oil", "Nuln Oil", "24-14", PaintFinish.SHADE, "#1E1D1B", PotStockState.FULL),
        gw("gw_agrax_earthshade", "Agrax Earthshade", "24-15", PaintFinish.SHADE, "#543F2B", PotStockState.FULL),
        gw("gw_reikland_flesh", "Reikland Fleshshade", "24-18", PaintFinish.SHADE, "#8E452C"),
        gw("gw_skeleton_horde", "Skeleton Horde", "29-26", PaintFinish.CONTRAST, "#C7B28B"),
        gw("gw_lahmian_medium", "Lahmian Medium", "27-02", PaintFinish.TECHNICAL, "#EAE9E4", PotStockState.FULL),
    )

    private fun vallejoSpecs(): List<PaintSpec> = listOf(
        vmc("vmc_black", "Black", "70.950", PaintFinish.BASE, "#1D1E20", PotStockState.FULL),
        vmc("vmc_ivory", "Ivory", "70.918", PaintFinish.LAYER, "#EDE4CA", PotStockState.FULL),
        vmc("vmc_white", "Dead White", "72.001", PaintFinish.LAYER, "#FAF9F6"),
        vmc("vgc_bloody_red", "Bloody Red", "72.010", PaintFinish.BASE, "#A1181C"),
        vmc("vmc_carmine_red", "Carmine Red", "70.908", PaintFinish.LAYER, "#BD1E24"),
        vmc("vmc_sun_yellow", "Flat Yellow", "70.953", PaintFinish.BASE, "#F4B41A"),
        vmc("vgc_ultramarine", "Ultramarine Blue", "72.022", PaintFinish.BASE, "#124284"),
        vmc("vgc_magic_blue", "Magic Blue", "72.021", PaintFinish.LAYER, "#286CC2", PotStockState.FULL),
        vmc("vmc_dark_green", "Dark Green", "70.970", PaintFinish.BASE, "#0A421D"),
        vmc("vgc_scorpy_green", "Scorpy Green", "72.032", PaintFinish.LAYER, "#44B24A"),
        vmc("vmc_burnt_red", "Flat Flesh", "70.955", PaintFinish.LAYER, "#C58063"),
        vmc("vmc_chocolate", "Chocolate Brown", "70.872", PaintFinish.BASE, "#492D26", PotStockState.LOW),
        vmc("vmc_gunmetal", "Gunmetal Grey", "70.863", PaintFinish.METALLIC, "#686E73"),
        vmc("vgc_glorious_gold", "Glorious Gold", "72.056", PaintFinish.METALLIC, "#C9982F"),
        vmc("vgc_black_wash", "Black Wash", "73.201", PaintFinish.SHADE, "#201F1D"),
        vmc("vgc_umber_wash", "Umber Wash", "73.203", PaintFinish.SHADE, "#57412D"),
    )

    private fun armyPainterSpecs(): List<PaintSpec> = listOf(
        ap("ap_matt_black", "Matt Black", "WP3001", PaintFinish.BASE, "#212022"),
        ap("ap_brainmatter", "Brainmatter Beige", "WP3008", PaintFinish.BASE, "#EAE2CD", PotStockState.WISHLIST),
        ap("ap_dragon_red", "Dragon Red", "WP3021", PaintFinish.BASE, "#981619"),
        ap("ap_pure_red", "Pure Red", "WP3022", PaintFinish.LAYER, "#C41816"),
        ap("ap_daemonic_yellow", "Daemonic Yellow", "WP3034", PaintFinish.BASE, "#F9BA1E"),
        ap("ap_ultramarine", "Ultramarine Blue", "WP3051", PaintFinish.BASE, "#0F3E7A"),
        ap("ap_angel_green", "Angel Green", "WP3060", PaintFinish.BASE, "#043F18"),
        ap("ap_kobold_skin", "Kobold Skin", "WP3078", PaintFinish.LAYER, "#C17C60"),
        ap("ap_oak_brown", "Oak Brown", "WP3085", PaintFinish.BASE, "#482D26"),
        ap("ap_plate_mail", "Plate Mail Metal", "WP3191", PaintFinish.METALLIC, "#70767B", PotStockState.FULL),
        ap("ap_greedy_gold", "Greedy Gold", "WP3195", PaintFinish.METALLIC, "#C4952D"),
        ap("ap_dark_tone", "Dark Tone", "WP3201", PaintFinish.SHADE, "#1D1C1A"),
        ap("ap_strong_tone", "Strong Tone", "WP3202", PaintFinish.SHADE, "#533E29", PotStockState.LOW),
        ap("ap_pallid_bone", "Pallid Bone", "SP2006", PaintFinish.CONTRAST, "#C8B388", PotStockState.FULL),
        ap("ap_gravelord_grey", "Gravelord Grey", "SP2002", PaintFinish.CONTRAST, "#484B4E"),
    )

    private fun akSpecs(): List<PaintSpec> = listOf(
        ak("ak_black", "Black", "AK11029", PaintFinish.BASE, "#1E1D1E"),
        ak("ak_ivory", "Ivory", "AK11004", PaintFinish.LAYER, "#ECE3CB"),
        ak("ak_blood_red", "Blood Red", "AK11088", PaintFinish.BASE, "#9D1418"),
        ak("ak_deep_yellow", "Deep Yellow", "AK11044", PaintFinish.BASE, "#F5B51C"),
        ak("ak_ultramarine", "Ultramarine", "AK11181", PaintFinish.BASE, "#10417D"),
        ak("ak_dark_green", "Dark Green", "AK11145", PaintFinish.BASE, "#073E1A"),
        ak("ak_burnt_umber", "Burnt Umber", "AK11110", PaintFinish.BASE, "#452A23"),
        ak("ak_gunmetal", "Gun Metal", "AK11212", PaintFinish.METALLIC, "#6A7075"),
        ak("ak_old_gold", "Old Gold", "AK11207", PaintFinish.METALLIC, "#BF912C"),
        ak("ak_smoke_black", "Smoke Black", "AK11028", PaintFinish.SHADE, "#222120"),
    )

    private fun proAcrylSpecs(): List<PaintSpec> = listOf(
        pa("pa_coal_black", "Coal Black", "PA001", PaintFinish.BASE, "#222021", PotStockState.FULL),
        pa("pa_ivory", "Ivory", "PA026", PaintFinish.LAYER, "#EDE4CC"),
        pa("pa_burnt_red", "Burnt Red", "PA011", PaintFinish.BASE, "#8E171B"),
        pa("pa_bold_red", "Bold Pyrrole Red", "PA003", PaintFinish.LAYER, "#C51C1B", PotStockState.FULL),
        pa("pa_golden_yellow", "Golden Yellow", "PA038", PaintFinish.BASE, "#F7B71E"),
        pa("pa_ultramarine", "Ultramarine", "PA034", PaintFinish.BASE, "#134280"),
        pa("pa_black_green", "Black Green", "PA045", PaintFinish.BASE, "#0A3A19"),
        pa("pa_warm_flesh", "Warm Flesh", "PA029", PaintFinish.LAYER, "#C88265"),
        pa("pa_dark_umber", "Dark Umber", "PA018", PaintFinish.BASE, "#442923"),
        pa("pa_dark_silver", "Dark Silver", "PA040", PaintFinish.METALLIC, "#6B7176"),
        pa("pa_rich_gold", "Rich Gold", "PA041", PaintFinish.METALLIC, "#C5962E"),
    )

    private fun gw(
        id: String,
        name: String,
        code: String,
        finish: PaintFinish,
        hex: String,
        stock: PotStockState = PotStockState.UNOWNED,
    ) = PaintSpec(id, PaintBrand.CITADEL, name, code, finish, hex, stock)

    private fun vmc(
        id: String,
        name: String,
        code: String,
        finish: PaintFinish,
        hex: String,
        stock: PotStockState = PotStockState.UNOWNED,
    ) = PaintSpec(id, PaintBrand.VALLEJO, name, code, finish, hex, stock)

    private fun ap(
        id: String,
        name: String,
        code: String,
        finish: PaintFinish,
        hex: String,
        stock: PotStockState = PotStockState.UNOWNED,
    ) = PaintSpec(id, PaintBrand.ARMY_PAINTER, name, code, finish, hex, stock)

    private fun ak(
        id: String,
        name: String,
        code: String,
        finish: PaintFinish,
        hex: String,
        stock: PotStockState = PotStockState.UNOWNED,
    ) = PaintSpec(id, PaintBrand.AK_3RD_GEN, name, code, finish, hex, stock)

    private fun pa(
        id: String,
        name: String,
        code: String,
        finish: PaintFinish,
        hex: String,
        stock: PotStockState = PotStockState.UNOWNED,
    ) = PaintSpec(id, PaintBrand.PRO_ACRYL, name, code, finish, hex, stock)
}
