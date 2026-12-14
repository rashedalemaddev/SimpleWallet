package com.uaeaa.rashedalemadsimplewallet.feature.wallet.presentation.model

import androidx.annotation.StringRes
import com.uaeaa.rashedalemadsimplewallet.R
import com.uaeaa.rashedalemadsimplewallet.core.format.DateFormatter
import com.uaeaa.rashedalemadsimplewallet.core.format.MoneyFormatter
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.domain.Transaction
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.domain.TransactionType

data class TransactionUiModel(
    val id: String,
    val date: String,
    val time: String,
    val description: String,
    @StringRes val typeLabelRes: Int,
    val amount: String,
    val isCredit: Boolean,
    val balanceAfter: String,
)

fun Transaction.toUiModel(moneyFormatter: MoneyFormatter, dateFormatter: DateFormatter) = TransactionUiModel(
    id = id,
    date = dateFormatter.formatDate(timestamp),
    time = dateFormatter.formatTime(timestamp),
    description = description,
    typeLabelRes = type.labelRes(),
    amount = moneyFormatter.formatSigned(amount, type.isCredit),
    isCredit = type.isCredit,
    balanceAfter = moneyFormatter.format(balanceAfter),
)

@StringRes
private fun TransactionType.labelRes(): Int = when (this) {
    TransactionType.DEPOSIT -> R.string.transaction_type_deposit
    TransactionType.TRANSFER_IN -> R.string.transaction_type_transfer_in
    TransactionType.PAYMENT -> R.string.transaction_type_payment
    TransactionType.TRANSFER_OUT -> R.string.transaction_type_transfer_out
    TransactionType.WITHDRAWAL -> R.string.transaction_type_withdrawal
}
