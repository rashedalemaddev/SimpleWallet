package com.uaeaa.rashedalemadsimplewallet.app

import android.app.Application

class WalletApplication : Application() {
    val container: AppContainer by lazy { AppContainer() }
}
