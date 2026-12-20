package com.highcom.passwordmemo.ui.util

import android.os.Bundle
import androidx.annotation.IdRes
import androidx.navigation.NavController
import androidx.navigation.NavDirections
import androidx.navigation.NavOptions

/**
 * 現在の Destination に該当のアクションが存在する場合のみ画面遷移を行う安全な拡張関数
 */
fun NavController.navigateSafe(directions: NavDirections) {
    if (currentDestination?.getAction(directions.actionId) != null) {
        try {
            navigate(directions)
        } catch (_: IllegalArgumentException) {
            // 重複遷移などで例外が発生した場合は安全に無視
        }
    }
}

/**
 * 指定された resId への画面遷移を安全に行う拡張関数
 */
fun NavController.navigateSafe(
    @IdRes resId: Int,
    args: Bundle? = null,
    navOptions: NavOptions? = null,
) {
    val currentDestId = currentDestination?.id
    if (currentDestId != null && currentDestId != resId) {
        try {
            navigate(resId, args, navOptions)
        } catch (_: IllegalArgumentException) {
            // 重複遷移などで例外が発生した場合は安全に無視
        }
    }
}
