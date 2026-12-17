package top.yogiczy.mytv.tv.ui.utils

import androidx.compose.runtime.mutableIntStateOf

/**
 * 源列表变更通知。
 *
 * 网页端（本地 HttpServer）增删源时只写了 SharedPreferences，
 * 设置页的内存状态不会自动刷新 —— 表现为「推送成功但列表里看不到」。
 * 这里用版本号把变更广播给正在显示的页面，触发重新读取。
 */
object SourceChangeNotifier {
    val version = mutableIntStateOf(0)

    fun notifyChanged() {
        version.intValue = version.intValue + 1
    }
}
