package com.highcom.passwordmemo.ui.customview

import android.content.Context
import android.util.AttributeSet
import androidx.core.widget.NestedScrollView

/**
 * AndroidX の NestedScrollView に存在する既知のクラッシュを防止するカスタム ScrollView。
 *
 * 【発生原因】
 * NestedScrollView#onSizeChanged() の内部で、focus を持つ View (findFocus()) が
 * 自身 (NestedScrollView) の descendant (子孫) であるかを事前に検証せずに
 * offsetDescendantRectToMyCoords(currentFocused) を呼び出します。
 * フォーカスを持つビューがツリーから削除または切り離されたタイミング等でレイアウト変更が起きると、
 * IllegalArgumentException: parameter must be a descendant of this view が発生します。
 *
 * 【対応策】
 * onSizeChanged 呼び出し時に発生する IllegalArgumentException をキャッチして吸収します。
 */
class SafeNestedScrollView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : NestedScrollView(context, attrs, defStyleAttr) {

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        try {
            super.onSizeChanged(w, h, oldw, oldh)
        } catch (_: IllegalArgumentException) {
            // Android OS / AndroidX の NestedScrollView 内での不具合によるクラッシュを保護
        }
    }
}
