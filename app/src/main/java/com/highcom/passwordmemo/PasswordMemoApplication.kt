package com.highcom.passwordmemo

import android.app.Application
import android.util.Log
import androidx.lifecycle.ProcessLifecycleOwner
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dagger.hilt.android.HiltAndroidApp

/**
 * パスワードメモアプリ用Applicationクラス
 * * データベースやリポジトリの初期化処理を行う
 *
 */
@HiltAndroidApp
class PasswordMemoApplication : Application() {
    companion object {
        lateinit var instance: PasswordMemoApplication
    }
    override fun onCreate() {
        super.onCreate()
        setupSafeUncaughtExceptionHandler()
        System.loadLibrary("sqlcipher")
        ProcessLifecycleOwner.get().lifecycle.addObserver(PasswordMemoLifecycle())
        instance = this
    }

    /**
     * Android OS 内部の既知のバグ（ViewRootImpl）によるクラッシュを保護する UncaughtExceptionHandler
     */
    private fun setupSafeUncaughtExceptionHandler() {
        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            val isViewRootImplNpe = (throwable is NullPointerException) &&
                    throwable.stackTrace.any {
                        it.className.contains("ViewRootImpl") &&
                                it.methodName.contains("fireAccessibilityFocusEventIfHasFocusedNode")
                    }

            if (isViewRootImplNpe) {
                // OS 内部の Accessibility 関連の既知バグによる NPE のため、クラッシュさせずに Crashlytics へ非致命的エラーとして記録
                Log.e("PasswordMemoApp", "Suppressed OS ViewRootImpl NPE", throwable)
                try {
                    FirebaseCrashlytics.getInstance().recordException(throwable)
                } catch (e: Exception) {
                    Log.e("PasswordMemoApp", "Failed to record non-fatal exception to Crashlytics", e)
                }
                return@setDefaultUncaughtExceptionHandler
            }
            defaultHandler?.uncaughtException(thread, throwable)
        }
    }
}