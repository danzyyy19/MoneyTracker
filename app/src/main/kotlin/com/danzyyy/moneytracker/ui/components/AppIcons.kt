package com.danzyyy.moneytracker.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.danzyyy.moneytracker.R
import com.danzyyy.moneytracker.domain.AccountKind
import com.danzyyy.moneytracker.domain.CategoryIconKey
import com.danzyyy.moneytracker.domain.CreditFacilityKind
import com.danzyyy.moneytracker.domain.MainTab
import com.danzyyy.moneytracker.domain.QuickActionId
import com.danzyyy.moneytracker.ui.NotifyKind
import com.danzyyy.moneytracker.ui.theme.MoneyRadius
import com.danzyyy.moneytracker.ui.theme.MoneySpacing
import com.danzyyy.moneytracker.ui.theme.MoneyTheme

/**
 * Katalog ikon tunggal aplikasi berbasis Phosphor Icons (MIT License).
 * Semua tab memakai gaya outline saat nonaktif dan terisi (fill) saat aktif.
 */
object AppIcons {
    const val LICENSE_NAME: String = "Phosphor Icons"
    const val LICENSE_TYPE: String = "MIT License"
    const val LICENSE_URL: String = "https://phosphoricons.com"

    // 5 Tab Navigasi (outline + fill)
    @DrawableRes val NavBeranda: Int = R.drawable.ic_ph_house
    @DrawableRes val NavBerandaFilled: Int = R.drawable.ic_ph_house_fill
    @DrawableRes val NavRiwayat: Int = R.drawable.ic_ph_receipt
    @DrawableRes val NavRiwayatFilled: Int = R.drawable.ic_ph_receipt_fill
    @DrawableRes val NavCicilan: Int = R.drawable.ic_ph_credit_card
    @DrawableRes val NavCicilanFilled: Int = R.drawable.ic_ph_credit_card_fill
    @DrawableRes val NavAnalisis: Int = R.drawable.ic_ph_chart_bar
    @DrawableRes val NavAnalisisFilled: Int = R.drawable.ic_ph_chart_bar_fill
    @DrawableRes val NavAkun: Int = R.drawable.ic_ph_user_circle
    @DrawableRes val NavAkunFilled: Int = R.drawable.ic_ph_user_circle_fill

    // Aksi Cepat
    @DrawableRes val ExpenseOut: Int = R.drawable.ic_ph_arrow_up_right
    @DrawableRes val IncomeIn: Int = R.drawable.ic_ph_arrow_down_left
    @DrawableRes val Transfer: Int = R.drawable.ic_ph_arrows_left_right
    @DrawableRes val Target: Int = R.drawable.ic_ph_target
    @DrawableRes val Debt: Int = R.drawable.ic_ph_handshake
    @DrawableRes val Backup: Int = R.drawable.ic_ph_cloud_arrow_up

    // Kontrol UI, Status & Ekspor
    @DrawableRes val Bell: Int = R.drawable.ic_ph_bell
    @DrawableRes val Eye: Int = R.drawable.ic_ph_eye
    @DrawableRes val EyeSlash: Int = R.drawable.ic_ph_eye_slash
    @DrawableRes val Plus: Int = R.drawable.ic_ph_plus
    @DrawableRes val Search: Int = R.drawable.ic_ph_magnifying_glass
    @DrawableRes val Close: Int = R.drawable.ic_ph_x
    @DrawableRes val ChevronRight: Int = R.drawable.ic_ph_caret_right
    @DrawableRes val ChevronLeft: Int = R.drawable.ic_ph_caret_left
    @DrawableRes val ChevronDown: Int = R.drawable.ic_ph_caret_down
    @DrawableRes val Trash: Int = R.drawable.ic_ph_trash
    @DrawableRes val Check: Int = R.drawable.ic_ph_check
    @DrawableRes val Warning: Int = R.drawable.ic_ph_warning_circle
    @DrawableRes val Info: Int = R.drawable.ic_ph_info
    @DrawableRes val Download: Int = R.drawable.ic_ph_download_simple
    @DrawableRes val Share: Int = R.drawable.ic_ph_share_network
    @DrawableRes val ExportPdf: Int = R.drawable.ic_ph_file_pdf
    @DrawableRes val ExportImage: Int = R.drawable.ic_ph_image

    // Rekening, Kartu, Pinjaman, Orang, Jatuh Tempo
    @DrawableRes val Bank: Int = R.drawable.ic_ph_bank
    @DrawableRes val EWallet: Int = R.drawable.ic_ph_wallet
    @DrawableRes val Cash: Int = R.drawable.ic_ph_money
    @DrawableRes val CreditCard: Int = R.drawable.ic_ph_credit_card
    @DrawableRes val PayLater: Int = R.drawable.ic_ph_lightning
    @DrawableRes val People: Int = R.drawable.ic_ph_users
    @DrawableRes val DueDate: Int = R.drawable.ic_ph_calendar_check

    // Kategori Belanja & Pemasukan
    @DrawableRes val Food: Int = R.drawable.ic_ph_fork_knife
    @DrawableRes val BillReceipt: Int = R.drawable.ic_ph_receipt
    @DrawableRes val Loan: Int = R.drawable.ic_ph_hand_coins
    @DrawableRes val Transport: Int = R.drawable.ic_ph_car
    @DrawableRes val Shopping: Int = R.drawable.ic_ph_shopping_bag
    @DrawableRes val Entertainment: Int = R.drawable.ic_ph_game_controller
    @DrawableRes val Health: Int = R.drawable.ic_ph_heartbeat
    @DrawableRes val Education: Int = R.drawable.ic_ph_graduation_cap
    @DrawableRes val Investment: Int = R.drawable.ic_ph_trend_up
    @DrawableRes val Gift: Int = R.drawable.ic_ph_gift
    @DrawableRes val Salary: Int = R.drawable.ic_ph_money
    @DrawableRes val Project: Int = R.drawable.ic_ph_briefcase
    @DrawableRes val Others: Int = R.drawable.ic_ph_squares_four

    @DrawableRes
    fun forTab(tab: MainTab, active: Boolean): Int = when (tab) {
        MainTab.BERANDA -> if (active) NavBerandaFilled else NavBeranda
        MainTab.RIWAYAT -> if (active) NavRiwayatFilled else NavRiwayat
        MainTab.CICILAN -> if (active) NavCicilanFilled else NavCicilan
        MainTab.ANALISIS -> if (active) NavAnalisisFilled else NavAnalisis
        MainTab.AKUN -> if (active) NavAkunFilled else NavAkun
    }

    @DrawableRes
    fun forQuickAction(action: QuickActionId): Int = when (action) {
        QuickActionId.KELUAR -> ExpenseOut
        QuickActionId.MASUK -> IncomeIn
        QuickActionId.TRANSFER -> Transfer
        QuickActionId.CICILAN -> CreditCard
        QuickActionId.TAGIHAN -> DueDate
        QuickActionId.ANGGARAN -> Target
        QuickActionId.TARGET -> Target
        QuickActionId.HUTANG -> Debt
        QuickActionId.BACKUP -> Backup
    }

    @DrawableRes
    fun forAccountKind(kind: AccountKind): Int = when (kind) {
        AccountKind.BANK -> Bank
        AccountKind.EWALLET -> EWallet
        AccountKind.CASH -> Cash
    }

    @DrawableRes
    fun forFacilityKind(kind: CreditFacilityKind): Int = when (kind) {
        CreditFacilityKind.CREDIT_CARD -> CreditCard
        CreditFacilityKind.PAYLATER -> PayLater
    }

    @DrawableRes
    fun forCategory(iconKey: CategoryIconKey): Int = when (iconKey) {
        CategoryIconKey.MAKAN -> Food
        CategoryIconKey.TAGIHAN -> BillReceipt
        CategoryIconKey.CICILAN -> CreditCard
        CategoryIconKey.PINJAMAN -> Loan
        CategoryIconKey.TRANSPORT -> Transport
        CategoryIconKey.BELANJA -> Shopping
        CategoryIconKey.HIBURAN -> Entertainment
        CategoryIconKey.KESEHATAN -> Health
        CategoryIconKey.PENDIDIKAN -> Education
        CategoryIconKey.INVESTASI -> Investment
        CategoryIconKey.HADIAH -> Gift
        CategoryIconKey.GAJI -> Salary
        CategoryIconKey.PROYEK -> Project
        CategoryIconKey.LAINNYA -> Others
        CategoryIconKey.TRANSFER -> Transfer
    }

    @DrawableRes
    fun forNotifyKind(kind: NotifyKind): Int = when (kind) {
        NotifyKind.SUCCESS -> Check
        NotifyKind.ERROR -> Warning
        NotifyKind.INFO -> Info
        NotifyKind.DOWNLOADING -> Download
    }
}

@Composable
fun AppIcon(
    @DrawableRes resId: Int,
    contentDescription: String? = null,
    tint: Color = MoneyTheme.colors.icoFg,
    modifier: Modifier = Modifier.size(20.dp)
) {
    Icon(
        painter = painterResource(id = resId),
        contentDescription = contentDescription,
        tint = tint,
        modifier = modifier
    )
}

/**
 * Monogram netral 2 huruf untuk rekening/kartu (tanpa logo bank asli — Fase 2.4).
 */
fun buildNeutralMonogram(name: String, fallback: String = "RK"): String {
    val words = name.trim()
        .split(Regex("[\\s\\-_/]+"))
        .map { it.filter { ch -> ch.isLetterOrDigit() } }
        .filter { it.isNotBlank() }
    return when {
        words.isEmpty() -> fallback.take(2).uppercase()
        words.size == 1 -> words[0].take(2).uppercase()
        else -> "${words[0].first()}${words[1].first()}".uppercase()
    }
}

@Composable
fun AccountMonogram(
    name: String,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val c = MoneyTheme.colors
    val initials = buildNeutralMonogram(name)
    Box(
        modifier = modifier
            .size(size)
            .clip(MoneyRadius.mdShape)
            .background(c.icoBg)
            .border(MoneySpacing.borderWidth, c.outlineVariant, MoneyRadius.mdShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = c.icoFg,
            maxLines = 1
        )
    }
}
