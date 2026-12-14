package com.uaeaa.rashedalemadsimplewallet.feature.wallet.presentation.model

import com.uaeaa.rashedalemadsimplewallet.core.format.DateFormatter
import com.uaeaa.rashedalemadsimplewallet.core.format.MoneyFormatter
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.domain.AccountStatement

data class StatementUiModel(
    val account: AccountUiModel,
    val transactions: List<TransactionUiModel>,
)

fun AccountStatement.toUiModel(moneyFormatter: MoneyFormatter, dateFormatter: DateFormatter) = StatementUiModel(
    account = account.toUiModel(moneyFormatter),
    transactions = transactions.map { it.toUiModel(moneyFormatter, dateFormatter) },
)
