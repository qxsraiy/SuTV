package top.yogiczy.mytv.core.data.utils

import top.yogiczy.mytv.core.data.entities.epgsource.EpgSource
import top.yogiczy.mytv.core.data.entities.epgsource.EpgSourceList
import top.yogiczy.mytv.core.data.entities.iptvsource.IptvSource
import top.yogiczy.mytv.core.data.entities.iptvsource.IptvSourceList
import top.yogiczy.mytv.core.data.entities.vod.VodSource
import top.yogiczy.mytv.core.data.entities.vod.VodSourceList

/**
 * 常量
 */
object Constants {
    /**
     * 应用 标题
     */
    const val APP_TITLE = "天光云影"

    /**
     * 应用 代码仓库
     */
    const val APP_REPO = "https://github.com/yaoxieyoulei/mytv-android"

    /**
     * 交流群 telegram
     */
    const val GROUP_TELEGRAM = "https://t.me/mytv_android"

    /**
     * 直播源
     */
    val IPTV_SOURCE_LIST = IptvSourceList(
        listOf(
            IptvSource(
                name = "咪咕直播 (内置)",
                url = "http://localhost:10481/migu.m3u",
            ),
            IptvSource(
                name = "江江直播",
                url = "https://tv.xn--9swa.com/live/iptv4-alive.m3u",
            ),
            IptvSource(
                name = "远程直播",
                url = "http://39.98.40.69:51235/",
            ),
        )
    )

    /**
     * 直播源缓存时间（毫秒）
     */
    const val IPTV_SOURCE_CACHE_TIME = 1000 * 60 * 60 * 24L // 24小时

    /**
     * 节目单来源
     */
    val EPG_SOURCE_LIST = EpgSourceList(
        listOf(
            EpgSource(
                name = "默认节目单 fanmingming",
                url = "https://live.fanmingming.com/e.xml",
            ),
        )
    )

    /**
     * 节目单刷新时间阈值（小时）
     */
    const val EPG_REFRESH_TIME_THRESHOLD = 2 // 不到2点不刷新

    /**
     * 频道图标提供
     *
     * {name} 频道名称
     *
     * {name|lowercase} 转成小写
     *
     * {name|uppercase} 转成大写
     *
     */
    const val CHANNEL_LOGO_PROVIDER = "https://live.fanmingming.com/tv/{name|uppercase}.png"

    /**
     * GitHub加速代理地址
     */
    /** GitHub 更新代理（留空=直连） */
    const val GITHUB_PROXY = ""

    /** 更新仓库 owner */
    const val GITHUB_REPO_OWNER = "qxsraiy"

    /** 更新仓库 name */
    const val GITHUB_REPO_NAME = "SuTV"

    /** 更新检查地址（对应 设置 → 更新 → 更新通道） */
    val GIT_RELEASE_LATEST_URL = mapOf(
        "stable" to "https://api.github.com/repos/$GITHUB_REPO_OWNER/$GITHUB_REPO_NAME/releases/latest",
        "beta" to "https://api.github.com/repos/$GITHUB_REPO_OWNER/$GITHUB_REPO_NAME/releases/latest",
        "dev" to "https://api.github.com/repos/$GITHUB_REPO_OWNER/$GITHUB_REPO_NAME/releases/latest",
    )

    /**
     * 网络请求重试次数
     */
    const val NETWORK_RETRY_COUNT = 10L

    /**
     * 网络请求重试间隔时间（毫秒）
     */
    const val NETWORK_RETRY_INTERVAL = 3000L

    /**
     * 播放器 userAgent
     */
    const val VIDEO_PLAYER_USER_AGENT = "okhttp"

    /**
     * 播放器加载超时
     */
    const val VIDEO_PLAYER_LOAD_TIMEOUT = 1000L * 15 // 15秒

    // ==================== 直播源容灾 ====================

    /** 频道所有线路失败后，静默重试的时长 */
    const val IPTV_SOURCE_FAIL_SILENT_DELAY = 1000L * 5 // 5秒

    /** 备用源并发探测超时 */
    const val IPTV_SOURCE_PROBE_TIMEOUT = 1000L * 3 // 3秒

    /** 换源整体看门狗（从首次失败计时） */
    const val IPTV_SOURCE_SWITCH_TOTAL_TIMEOUT = 1000L * 60 // 60秒

    /** 切换源后等待频道列表加载的超时 */
    const val IPTV_SOURCE_LOAD_TIMEOUT = 1000L * 20 // 20秒

    /** WebView 兜底播放失败判定超时 */
    const val WEBVIEW_FALLBACK_TIMEOUT = 1000L * 15 // 15秒

    /** 网络故障蓝屏自动退出倒计时 */
    const val NETWORK_ERROR_EXIT_DELAY = 1000L * 30 // 30秒


    /**
     * 日志历史最大保留条数
     */
    const val LOG_HISTORY_MAX_SIZE = 100

    /**
     * 点播采集源 (苹果CMS API)
     */
    val VOD_SOURCE_LIST = VodSourceList(
        listOf(
            VodSource("boer", "玻尔云端", "http://39.98.40.69:59999/api.php/provide/vod", "clean", true),
            VodSource("cmszz", "slin-v6中转", "https://tv.xtay.cn:9999/api.php/provide/vod", "clean", false, "https://tvs.xtay.cn/api.php/provide/vod"),
            VodSource("xgzy", "西瓜资源", "https://caiji.xgzyapi.com/api.php/provide/vod", "clean"),
        )
    )

    /**
     * 界面 临时频道界面显示时间
     */
    const val UI_TEMP_CHANNEL_SCREEN_SHOW_DURATION = 2000L // 2秒

    /**
     * 界面 超时未操作自动关闭界面
     */
    const val UI_SCREEN_AUTO_CLOSE_DELAY = 1000L * 15 // 15秒

    /**
     * 界面 时间显示前后范围
     */
    const val UI_TIME_SCREEN_SHOW_DURATION = 1000L * 30 // 前后30秒
}