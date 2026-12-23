package top.yogiczy.mytv.tv.migu

import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.security.MessageDigest
import java.util.concurrent.TimeUnit
import java.util.logging.Logger

/**
 * 咪咕视频直播源后端服务
 * 从 migu_video Node.js 后端移植到 Android
 */
object MiguApi {
    const val CATEGORY_LIST_URL = "https://program-sc.miguvideo.com/live/v2/tv-data/1ff892f2b5ab4a79be6e25b69d2f5d05"
    const val CATEGORY_URL = "https://program-sc.miguvideo.com/live/v2/tv-data/"
    const val PLAYURL_URL = "https://play.miguvideo.com/playurl/v1/play/playurl"
    
    const val APP_VERSION = "26000370"
    const val APP_VERSION_720P = "2600034600"
    
    private const val ANDROID_KEYS = "cdabyzwxkl"
    private const val ANDROID_SUFFIX = "&sv=10004&ct=android"
    
    const val RATE_720P = 3
    const val RATE_1080P = 4
    
    val logger: Logger = Logger.getLogger("MiguApi")
    
    private val client: OkHttpClient by lazy {
        val c = OkHttpClient.Builder()
            .dns(top.yogiczy.mytv.core.data.network.Ipv4FirstDns)
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()
        top.yogiczy.mytv.tv.utlis.NetworkMonitor.trackPool(c.connectionPool)
        c
    }
    
    fun md5(input: String): String {
        val md = MessageDigest.getInstance("MD5")
        val digest = md.digest(input.toByteArray())
        return digest.joinToString("") { "%02x".format(it) }
    }
    
    suspend fun fetchCategories(): List<MiguCategory> {
        return withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url(CATEGORY_LIST_URL)
                .header("User-Agent", "okhttp/4.12.0")
                .get()
                .build()
            
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@use emptyList()
                
                val body = response.body?.string() ?: return@use emptyList()
                val json = JSONObject(body)
                val bodyObj = json.getJSONObject("body")
                val liveList = bodyObj.getJSONArray("liveList")
                
                val categories = mutableListOf<MiguCategory>()
                for (i in 0 until liveList.length()) {
                    categories.add(MiguCategory.fromJson(liveList.getJSONObject(i)))
                }
                
                categories.filter { it.name != "热门" }
                    .sortedBy { if (it.name == "央视") 0 else 1 }
            }
        } catch (e: Exception) {
            logger.severe("获取频道列表失败: ${e.message}")
            emptyList()
        }
        }
    }
    
    suspend fun fetchChannels(categoryId: String): List<MiguChannel> {
        return withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url("$CATEGORY_URL$categoryId")
                .header("User-Agent", "okhttp/4.12.0")
                .get()
                .build()
            
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@use emptyList()
                
                val body = response.body?.string() ?: return@use emptyList()
                val json = JSONObject(body)
                val bodyObj = json.getJSONObject("body")
                val dataList = bodyObj.getJSONArray("dataList")
                
                val channels = mutableListOf<MiguChannel>()
                for (i in 0 until dataList.length()) {
                    channels.add(MiguChannel.fromJson(dataList.getJSONObject(i)))
                }
                
                channels
            }
        } catch (e: Exception) {
            logger.severe("获取频道列表失败: ${e.message}")
            emptyList()
        }
        }
    }
    
    suspend fun getStreamUrl720p(pid: String): MiguStreamResult {
        val timestamp = System.currentTimeMillis().toString()
        val appVersion = APP_VERSION_720P
        val clientId = md5(System.currentTimeMillis().toString())
        
        val headers = mutableMapOf<String, String>(
            "AppVersion" to appVersion,
            "TerminalId" to "android",
            "X-UP-CLIENT-CHANNEL-ID" to "$appVersion-99000-201600010010028",
            "ClientId" to clientId
        )
        
        // 2026-12: 咪咕已拉黑 appCode=miguvideo_default_android (401 BLACK_APP_OR_TERMINAL),
        // 任何频道都不再发送该头; 不发送时所有频道(含原特例 641886683/641886773)均正常返回流地址。

        
        val str = timestamp + pid + appVersion.substring(0, 8)
        val md5Hash = md5(str)
        
        val salt = String.format("%06d", (Math.random() * 1000000).toInt()) + "25"
        val suffix = "2cac4f2c6c3346a5b34e085725ef7e33migu" + salt.substring(0, 4)
        val sign = md5(md5Hash + suffix)
        
        val params = "?sign=$sign&rateType=$RATE_720P&contId=$pid&timestamp=$timestamp&salt=$salt" +
                "&flvEnable=true&super4k=true&h265N=false&4kvivid=false&2Kvivid=false&vivid=0"
        
        return requestPlayUrl(PLAYURL_URL + params, headers, RATE_720P, pid)
    }
    
    suspend fun getStreamUrl(userId: String, token: String, pid: String, rateType: Int): MiguStreamResult {
        val timestamp = System.currentTimeMillis().toString()
        val appVersion = APP_VERSION
        
        val headers = mutableMapOf<String, String>(
            "AppVersion" to appVersion,
            "TerminalId" to "android",
            "X-UP-CLIENT-CHANNEL-ID" to "$appVersion-99000-200300220100002"
        )
        
        // 2026-12: 咪咕已拉黑 appCode=miguvideo_default_android (401 BLACK_APP_OR_TERMINAL),
        // 任何频道都不再发送该头; 不发送时所有频道(含原特例 641886683/641886773)均正常返回流地址。

        
        if (rateType != 2 && userId.isNotEmpty() && token.isNotEmpty()) {
            headers["UserId"] = userId
            headers["UserToken"] = token
        }
        
        val str = timestamp + pid + appVersion
        val md5Hash = md5(str)
        
        val salt = 1230024
        val sign = md5(md5Hash + "3ce941cc3cbc40528bfd1c64f9fdf6c0migu0123")
        
        val params = "?sign=$sign&rateType=$rateType&contId=$pid&timestamp=$timestamp&salt=$salt" +
                "&flvEnable=true&super4k=true${if (rateType == 9) "&ott=true" else ""}" +
                "&h265N=true&4kvivid=true&2Kvivid=true&vivid=2"
        
        return requestPlayUrl(PLAYURL_URL + params, headers, rateType, pid)
    }
    
    private suspend fun requestPlayUrl(url: String, headers: Map<String, String>, rateType: Int, pid: String): MiguStreamResult {
        return try {
            val requestBuilder = Request.Builder()
                .url(url)
                .get()
            
            headers.forEach { (key, value) ->
                requestBuilder.addHeader(key, value)
            }
            
            val request = requestBuilder.build()
            
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@use MiguStreamResult(
                        url = "",
                        rateType = 0,
                        content = null,
                        error = "HTTP ${response.code}"
                    )
                }
                
                val body = response.body?.string() ?: ""
                val json = JSONObject(body)
                
                val rid = json.optString("rid", "")
                var finalRateType = rateType
                
                if (rid == "TIPS_NEED_MEMBER") {
                    logger.info("无会员，降级画质")
                    finalRateType = 3
                }
                
                val bodyObj = json.optJSONObject("body")
                if (bodyObj == null) {
                    return@use MiguStreamResult(
                        url = "",
                        rateType = 0,
                        content = json,
                        error = "接口返回缺少 body 字段（可能被风控/限流）"
                    )
                }

                // urlInfo 可能是 null：会员频道 / 地区限制 / 该清晰度不支持
                val urlInfo = bodyObj.optJSONObject("urlInfo")
                if (urlInfo == null) {
                    val tip = when (rid) {
                        "TIPS_NEED_MEMBER" -> "该频道需要会员"
                        "TIPS_NEED_LOGIN" -> "该频道需要登录"
                        else -> "该频道暂不可用（无播放地址）"
                    }
                    return@use MiguStreamResult(
                        url = "",
                        rateType = 0,
                        content = json,
                        error = tip
                    )
                }

                val streamUrl = urlInfo.optString("url", "")
                val actualRateType = urlInfo.optInt("rateType", rateType)
                val contId = bodyObj.optJSONObject("content")?.optString("contId") ?: pid
                
                if (streamUrl.isEmpty()) {
                    return@use MiguStreamResult(
                        url = "",
                        rateType = 0,
                        content = json,
                        error = "获取地址失败"
                    )
                }
                
                val encryptedUrl = addDdCalcu(streamUrl, contId, "android", finalRateType)
                
                MiguStreamResult(
                    url = encryptedUrl,
                    rateType = actualRateType,
                    content = json,
                    error = null
                )
            }
        } catch (e: Exception) {
            logger.severe("请求播放地址失败: ${e.message}")
            MiguStreamResult(url = "", rateType = 0, content = null, error = e.message)
        }
    }
    
    fun addDdCalcu(puDataURL: String, programId: String, clientType: String, rateType: Int, userId: String = ""): String {
        val puDataSplit = puDataURL.split("&puData=")
        if (puDataSplit.size < 2) return puDataURL
        
        val puData = puDataSplit[1]
        val ddCalcu = generateDdCalcu(puData, programId, clientType, rateType, userId)
        val suffix = if (clientType == "android") ANDROID_SUFFIX else "&sv=10000&ct=www"
        
        return "$puDataURL&ddCalcu=$ddCalcu$suffix"
    }
    
    private fun generateDdCalcu(puData: String, programId: String, clientType: String, rateType: Int, userId: String = ""): String {
        val keys = ANDROID_KEYS
        var word0 = "v"
        val word1 = "a"
        val word2 = "0"
        val word3 = "a"
        
        // 根据 userId 调整 word0
        if (userId.isNotEmpty() && userId.length > 7) {
            val idx = userId[7].toString().toIntOrNull() ?: 0
            if (idx < keys.length) {
                word0 = keys[idx].toString()
            }
        }
        
        // android 标清用 "v"
        if (clientType == "android" && rateType == 2) {
            word0 = "v"
        }
        
        // userId 长度判断
        if (userId.length in 4..8) {
            word0 = "e"
        }
        
        val thirdReplaceIndex = 6
        val puDataLength = puData.length
        val ddCalcu = StringBuilder()
        
        for (i in 0 until puDataLength / 2) {
            ddCalcu.append(puData[puDataLength - i - 1])
            ddCalcu.append(puData[i])
            
            when (i) {
                1 -> ddCalcu.append(word0)
                2 -> {
                    val dateStr = java.text.SimpleDateFormat("yyyyMMdd", java.util.Locale.getDefault()).format(java.util.Date())
                    // 原始 JS 使用 getDateString(new Date())[2] — 第三位字符
                    if (dateStr.length > 2 && dateStr[2].toString().toIntOrNull() != null) {
                        ddCalcu.append(keys[dateStr[2].toString().toInt()])
                    }
                }
                3 -> {
                    if (programId.isNotEmpty() && programId.length > thirdReplaceIndex) {
                        val ch = programId[thirdReplaceIndex]
                        if (ch.toString().toIntOrNull() != null) {
                            ddCalcu.append(keys[ch.toString().toInt()])
                        }
                    }
                }
                4 -> ddCalcu.append(word3) // word3 = "a", 对应 JS words[3]
            }
        }
        
        return ddCalcu.toString()
    }
}

data class MiguCategory(
    val name: String = "",
    val vomsID: String = "",
    val fitArea: List<String> = emptyList(),
    val dataList: MutableList<MiguChannel> = mutableListOf()
) {
    companion object {
        fun fromJson(json: JSONObject): MiguCategory {
            val fitArea = mutableListOf<String>()
            val fitAreaJson = json.optJSONArray("fitArea")
            if (fitAreaJson != null) {
                for (i in 0 until fitAreaJson.length()) {
                    fitArea.add(fitAreaJson.getString(i))
                }
            }
            
            return MiguCategory(
                name = json.optString("name", ""),
                vomsID = json.optString("vomsID", ""),
                fitArea = fitArea
            )
        }
    }
}

data class MiguChannel(
    val name: String = "",
    val pid: String = "",
    val logo: String = "",
    val groupName: String = ""
) {
    companion object {
        fun fromJson(json: JSONObject): MiguChannel {
            // 从 pics 对象提取 logo
            var logo = json.optString("logo", "")
            if (logo.isEmpty()) {
                val pics = json.optJSONObject("pics")
                if (pics != null) {
                    logo = pics.optString("highResolutionH", pics.optString("lowResolutionH", ""))
                }
            }
            
            return MiguChannel(
                name = json.optString("name", ""),
                pid = json.optString("pID", ""),
                logo = logo
            )
        }
    }
}

data class MiguStreamResult(
    val url: String = "",
    val rateType: Int = 0,
    val content: JSONObject? = null,
    val error: String? = null
) {
    val isSuccess: Boolean get() = url.isNotEmpty() && error == null
}