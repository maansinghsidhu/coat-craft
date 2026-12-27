package com.northfield.coatcraft.domain.catalog

import com.northfield.coatcraft.domain.model.PaintBrand
import com.northfield.coatcraft.domain.model.PaintFinish
import com.northfield.coatcraft.domain.model.PaintItem
import com.northfield.coatcraft.domain.model.PotStockState

object PaintCatalog {
    fun defaultPaints(): List<PaintItem> = listOf(
        // Citadel (Games Workshop)
        paint("gw_abaddon_black", PaintBrand.CITADEL, "Abaddon Black", "21-25", PaintFinish.BASE, "#231F20", PotStockState.FULL),
        paint("gw_corax_white", PaintBrand.CITADEL, "Corax White", "21-52", PaintFinish.BASE, "#FFFFFF", PotStockState.LOW),
        paint("gw_wraithbone", PaintBrand.CITADEL, "Wraithbone", "21-53", PaintFinish.BASE, "#E8DFC8", PotStockState.FULL),
        paint("gw_mephiston_red", PaintBrand.CITADEL, "Mephiston Red", "21-03", PaintFinish.BASE, "#9A1115", PotStockState.FULL),
        paint("gw_khorne_red", PaintBrand.CITADEL, "Khorne Red", "21-02", PaintFinish.BASE, "#6A0002", PotStockState.UNOWNED),
        paint("gw_evil_sunz", PaintBrand.CITADEL, "Evil Sunz Scarlet", "22-03", PaintFinish.LAYER, "#C01411", PotStockState.LOW),
        paint("gw_averland_sunset", PaintBrand.CITADEL, "Averland Sunset", "21-01", PaintFinish.BASE, "#FBB81C", PotStockState.UNOWNED),
        paint("gw_macragge_blue", PaintBrand.CITADEL, "Macragge Blue", "21-09", PaintFinish.BASE, "#0D407F", PotStockState.FULL),
        paint("gw_calgar_blue", PaintBrand.CITADEL, "Calgar Blue", "22-16", PaintFinish.LAYER, "#2A6EC4", PotStockState.WISHLIST),
        paint("gw_caliban_green", PaintBrand.CITADEL, "Caliban Green", "21-12", PaintFinish.BASE, "#003D15", PotStockState.UNOWNED),
        paint("gw_moot_green", PaintBrand.CITADEL, "Moot Green", "22-24", PaintFinish.LAYER, "#3DAF44", PotStockState.UNOWNED),
        paint("gw_bugmans_glow", PaintBrand.CITADEL, "Bugman's Glow", "21-20", PaintFinish.BASE, "#804C3E", PotStockState.FULL),
        paint("gw_cadian_fleshtone", PaintBrand.CITADEL, "Cadian Fleshtone", "22-37", PaintFinish.LAYER, "#C47D61", PotStockState.UNOWNED),
        paint("gw_rhinox_hide", PaintBrand.CITADEL, "Rhinox Hide", "21-23", PaintFinish.BASE, "#462B25", PotStockState.FULL),
        paint("gw_leadbelcher", PaintBrand.CITADEL, "Leadbelcher", "21-28", PaintFinish.METALLIC, "#6D7378", PotStockState.FULL),
        paint("gw_retributor_armour", PaintBrand.CITADEL, "Retributor Armour", "21-35", PaintFinish.METALLIC, "#C3942A", PotStockState.LOW),
        paint("gw_balthasar_gold", PaintBrand.CITADEL, "Balthasar Gold", "21-30", PaintFinish.METALLIC, "#966039", PotStockState.UNOWNED),
        paint("gw_nuln_oil", PaintBrand.CITADEL, "Nuln Oil", "24-14", PaintFinish.SHADE, "#1E1D1B", PotStockState.FULL),
        paint("gw_agrax_earthshade", PaintBrand.CITADEL, "Agrax Earthshade", "24-15", PaintFinish.SHADE, "#543F2B", PotStockState.FULL),
        paint("gw_reikland_flesh", PaintBrand.CITADEL, "Reikland Fleshshade", "24-18", PaintFinish.SHADE, "#8E452C", PotStockState.UNOWNED),
        paint("gw_skeleton_horde", PaintBrand.CITADEL, "Skeleton Horde", "29-26", PaintFinish.CONTRAST, "#C7B28B", PotStockState.UNOWNED),
        paint("gw_lahmian_medium", PaintBrand.CITADEL, "Lahmian Medium", "27-02", PaintFinish.TECHNICAL, "#EAE9E4", PotStockState.FULL),

        // Vallejo Model & Game Color
        paint("vmc_black", PaintBrand.VALLEJO, "Black", "70.950", PaintFinish.BASE, "#1D1E20", PotStockState.FULL),
        paint("vmc_ivory", PaintBrand.VALLEJO, "Ivory", "70.918", PaintFinish.LAYER, "#EDE4CA", PotStockState.FULL),
        paint("vmc_white", PaintBrand.VALLEJO, "Dead White", "72.001", PaintFinish.LAYER, "#FAF9F6", PotStockState.UNOWNED),
        paint("vgc_bloody_red", PaintBrand.VALLEJO, "Bloody Red", "72.010", PaintFinish.BASE, "#A1181C", PotStockState.UNOWNED),
        paint("vmc_carmine_red", PaintBrand.VALLEJO, "Carmine Red", "70.908", PaintFinish.LAYER, "#BD1E24", PotStockState.UNOWNED),
        paint("vmc_sun_yellow", PaintBrand.VALLEJO, "Flat Yellow", "70.953", PaintFinish.BASE, "#F4B41A", PotStockState.UNOWNED),
        paint("vgc_ultramarine", PaintBrand.VALLEJO, "Ultramarine Blue", "72.022", PaintFinish.BASE, "#124284", PotStockState.UNOWNED),
        paint("vgc_magic_blue", PaintBrand.VALLEJO, "Magic Blue", "72.021", PaintFinish.LAYER, "#286CC2", PotStockState.FULL),
        paint("vmc_dark_green", PaintBrand.VALLEJO, "Dark Green", "70.970", PaintFinish.BASE, "#0A421D", PotStockState.UNOWNED),
        paint("vgc_scorpy_green", PaintBrand.VALLEJO, "Scorpy Green", "72.032", PaintFinish.LAYER, "#44B24A", PotStockState.UNOWNED),
        paint("vmc_burnt_red", PaintBrand.VALLEJO, "Flat Flesh", "70.955", PaintFinish.LAYER, "#C58063", PotStockState.UNOWNED),
        paint("vmc_chocolate", PaintBrand.VALLEJO, "Chocolate Brown", "70.872", PaintFinish.BASE, "#492D26", PotStockState.LOW),
        paint("vmc_gunmetal", PaintBrand.VALLEJO, "Gunmetal Grey", "70.863", PaintFinish.METALLIC, "#686E73", PotStockState.UNOWNED),
        paint("vgc_glorious_gold", PaintBrand.VALLEJO, "Glorious Gold", "72.056", PaintFinish.METALLIC, "#C9982F", PotStockState.UNOWNED),
        paint("vgc_black_wash", PaintBrand.VALLEJO, "Black Wash", "73.201", PaintFinish.SHADE, "#201F1D", PotStockState.UNOWNED),
        paint("vgc_umber_wash", PaintBrand.VALLEJO, "Umber Wash", "73.203", PaintFinish.SHADE, "#57412D", PotStockState.UNOWNED),

        // Army Painter Warpaints Fanatic & Speedpaint 2.0
        paint("ap_matt_black", PaintBrand.ARMY_PAINTER, "Matt Black", "WP3001", PaintFinish.BASE, "#212022", PotStockState.UNOWNED),
        paint("ap_brainmatter", PaintBrand.ARMY_PAINTER, "Brainmatter Beige", "WP3008", PaintFinish.BASE, "#EAE2CD", PotStockState.WISHLIST),
        paint("ap_dragon_red", PaintBrand.ARMY_PAINTER, "Dragon Red", "WP3021", PaintFinish.BASE, "#981619", PotStockState.UNOWNED),
        paint("ap_pure_red", PaintBrand.ARMY_PAINTER, "Pure Red", "WP3022", PaintFinish.LAYER, "#C41816", PotStockState.UNOWNED),
        paint("ap_daemonic_yellow", PaintBrand.ARMY_PAINTER, "Daemonic Yellow", "WP3034", PaintFinish.BASE, "#F9BA1E", PotStockState.UNOWNED),
        paint("ap_ultramarine", PaintBrand.ARMY_PAINTER, "Ultramarine Blue", "WP3051", PaintFinish.BASE, "#0F3E7A", PotStockState.UNOWNED),
        paint("ap_angel_green", PaintBrand.ARMY_PAINTER, "Angel Green", "WP3060", PaintFinish.BASE, "#043F18", PotStockState.UNOWNED),
        paint("ap_kobold_skin", PaintBrand.ARMY_PAINTER, "Kobold Skin", "WP3078", PaintFinish.LAYER, "#C17C60", PotStockState.UNOWNED),
        paint("ap_oak_brown", PaintBrand.ARMY_PAINTER, "Oak Brown", "WP3085", PaintFinish.BASE, "#482D26", PotStockState.UNOWNED),
        paint("ap_plate_mail", PaintBrand.ARMY_PAINTER, "Plate Mail Metal", "WP3191", PaintFinish.METALLIC, "#70767B", PotStockState.FULL),
        paint("ap_greedy_gold", PaintBrand.ARMY_PAINTER, "Greedy Gold", "WP3195", PaintFinish.METALLIC, "#C4952D", PotStockState.UNOWNED),
        paint("ap_dark_tone", PaintBrand.ARMY_PAINTER, "Dark Tone", "WP3201", PaintFinish.SHADE, "#1D1C1A", PotStockState.UNOWNED),
        paint("ap_strong_tone", PaintBrand.ARMY_PAINTER, "Strong Tone", "WP3202", PaintFinish.SHADE, "#533E29", PotStockState.LOW),
        paint("ap_pallid_bone", PaintBrand.ARMY_PAINTER, "Pallid Bone", "SP2006", PaintFinish.CONTRAST, "#C8B388", PotStockState.FULL),
        paint("ap_gravelord_grey", PaintBrand.ARMY_PAINTER, "Gravelord Grey", "SP2002", PaintFinish.CONTRAST, "#484B4E", PotStockState.UNOWNED),

        // AK Interactive 3rd Gen
        paint("ak_black", PaintBrand.AK_3RD_GEN, "Black", "AK11029", PaintFinish.BASE, "#1E1D1E", PotStockState.UNOWNED),
        paint("ak_ivory", PaintBrand.AK_3RD_GEN, "Ivory", "AK11004", PaintFinish.LAYER, "#ECE3CB", PotStockState.UNOWNED),
        paint("ak_blood_red", PaintBrand.AK_3RD_GEN, "Blood Red", "AK11088", PaintFinish.BASE, "#9D1418", PotStockState.UNOWNED),
        paint("ak_deep_yellow", PaintBrand.AK_3RD_GEN, "Deep Yellow", "AK11044", PaintFinish.BASE, "#F5B51C", PotStockState.UNOWNED),
        paint("ak_ultramarine", PaintBrand.AK_3RD_GEN, "Ultramarine", "AK11181", PaintFinish.BASE, "#10417D", PotStockState.UNOWNED),
        paint("ak_dark_green", PaintBrand.AK_3RD_GEN, "Dark Green", "AK11145", PaintFinish.BASE, "#073E1A", PotStockState.UNOWNED),
        paint("ak_burnt_umber", PaintBrand.AK_3RD_GEN, "Burnt Umber", "AK11110", PaintFinish.BASE, "#452A23", PotStockState.UNOWNED),
        paint("ak_gunmetal", PaintBrand.AK_3RD_GEN, "Gun Metal", "AK11212", PaintFinish.METALLIC, "#6A7075", PotStockState.UNOWNED),
        paint("ak_old_gold", PaintBrand.AK_3RD_GEN, "Old Gold", "AK11207", PaintFinish.METALLIC, "#BF912C", PotStockState.UNOWNED),
        paint("ak_smoke_black", PaintBrand.AK_3RD_GEN, "Smoke Black", "AK11028", PaintFinish.SHADE, "#222120", PotStockState.UNOWNED),

        // Monument Hobbies Pro Acryl
        paint("pa_coal_black", PaintBrand.PRO_ACRYL, "Coal Black", "PA001", PaintFinish.BASE, "#222021", PotStockState.FULL),
        paint("pa_ivory", PaintBrand.PRO_ACRYL, "Ivory", "PA026", PaintFinish.LAYER, "#EDE4CC", PotStockState.UNOWNED),
        paint("pa_burnt_red", PaintBrand.PRO_ACRYL, "Burnt Red", "PA011", PaintFinish.BASE, "#8E171B", PotStockState.UNOWNED),
        paint("pa_bold_red", PaintBrand.PRO_ACRYL, "Bold Pyrrole Red", "PA003", PaintFinish.LAYER, "#C51C1B", PotStockState.FULL),
        paint("pa_golden_yellow", PaintBrand.PRO_ACRYL, "Golden Yellow", "PA038", PaintFinish.BASE, "#F7B71E", PotStockState.UNOWNED),
        paint("pa_ultramarine", PaintBrand.PRO_ACRYL, "Ultramarine", "PA034", PaintFinish.BASE, "#134280", PotStockState.UNOWNED),
        paint("pa_black_green", PaintBrand.PRO_ACRYL, "Black Green", "PA045", PaintFinish.BASE, "#0A3A19", PotStockState.UNOWNED),
        paint("pa_warm_flesh", PaintBrand.PRO_ACRYL, "Warm Flesh", "PA029", PaintFinish.LAYER, "#C88265", PotStockState.UNOWNED),
        paint("pa_dark_umber", PaintBrand.PRO_ACRYL, "Dark Umber", "PA018", PaintFinish.BASE, "#442923", PotStockState.UNOWNED),
        paint("pa_dark_silver", PaintBrand.PRO_ACRYL, "Dark Silver", "PA040", PaintFinish.METALLIC, "#6B7176", PotStockState.UNOWNED),
        paint("pa_rich_gold", PaintBrand.PRO_ACRYL, "Rich Gold", "PA041", PaintFinish.METALLIC, "#C5962E", PotStockState.UNOWNED),
    )

    private fun paint(
        id: String,
        brand: PaintBrand,
        name: String,
        code: String,
        finish: PaintFinish,
        hex: String,
        stock: PotStockState,
    ): PaintItem = PaintItem(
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
