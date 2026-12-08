package com.nighthaven.app.data

import android.content.Context
import android.content.SharedPreferences
import com.nighthaven.app.domain.engine.CompanionDialogueEngine
import com.nighthaven.app.domain.engine.FlameCompanionEngine
import com.nighthaven.app.domain.engine.NightWindowPolicy
import com.nighthaven.app.domain.model.EmotionTag
import com.nighthaven.app.domain.model.FlameState
import com.nighthaven.app.domain.model.GuardSettings
import com.nighthaven.app.domain.model.NightEvent
import com.nighthaven.app.domain.model.NightHavenState
import com.nighthaven.app.domain.model.NightWindow
import com.nighthaven.app.domain.model.UnlockSanctuaryMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDateTime
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors

/**
 * Local-first, thread-safe, serialized JSON repository.
 * Zero network calls, zero accounts, corruption-resistant with automatic backup.
 */
object NightHavenRepository {

    private const val PREF_NAME = "nighthaven_store_v1"
    private const val KEY_STATE = "state_json"
    private const val KEY_CORRUPTED_BACKUP = "state_json_corrupted_backup"
    private const val MAX_EVENTS = 120

    private val ioExecutor = Executors.newSingleThreadExecutor()
    private val graceUntilMap = ConcurrentHashMap<String, Long>()

    @Volatile
    private var prefs: SharedPreferences? = null

    private val _state = MutableStateFlow(NightHavenState())
    val state: StateFlow<NightHavenState> = _state.asStateFlow()

    fun init(context: Context) {
        if (prefs != null) return
        synchronized(this) {
            if (prefs != null) return
            val sp = context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            prefs = sp
            val loaded = loadFromPrefs(sp)
            val alignedFlame = FlameCompanionEngine.alignNightSession(loaded.flame, currentSessionKey())
            _state.value = loaded.copy(flame = alignedFlame)
        }
    }

    fun currentSessionKey(): String {
        val now = LocalDateTime.now()
        return NightWindowPolicy.nightSessionDateKey(now.year, now.monthValue, now.dayOfMonth, now.hour)
    }

    fun isNightWindowNow(): Boolean {
        val now = LocalDateTime.now()
        return NightWindowPolicy.isInsideNightWindow(now.hour, now.minute, _state.value.settings.nightWindow)
    }

    fun isInGracePeriod(packageName: String): Boolean {
        val until = graceUntilMap[packageName] ?: return false
        return System.currentTimeMillis() < until
    }

    fun updateSettings(transform: (GuardSettings) -> GuardSettings) {
        mutateState { current ->
            current.copy(settings = transform(current.settings))
        }
    }

    fun recordResisted(packageName: String, emotion: EmotionTag? = null) {
        val sessionKey = currentSessionKey()
        mutateState { current ->
            val nextFlame = FlameCompanionEngine.onResistedUrge(current.flame, sessionKey)
            val event = NightEvent(
                timestampMs = System.currentTimeMillis(),
                type = "RESISTED",
                packageName = packageName,
                emotion = emotion?.name ?: ""
            )
            val nextPending = current.pendingPostcardId
                ?: CompanionDialogueEngine.nextUnreadPostcard(current.collectedPostcardIds)?.id
            current.copy(
                flame = nextFlame,
                lastEmotion = emotion ?: current.lastEmotion,
                pendingPostcardId = nextPending,
                recentEvents = (listOf(event) + current.recentEvents).take(MAX_EVENTS)
            )
        }
    }

    fun recordProceeded(packageName: String, graceMinutes: Int, emotion: EmotionTag? = null) {
        if (packageName.isNotBlank() && graceMinutes > 0) {
            graceUntilMap[packageName] = System.currentTimeMillis() + graceMinutes * 60_000L
        }
        val sessionKey = currentSessionKey()
        mutateState { current ->
            val nextFlame = FlameCompanionEngine.onProceededAnyway(current.flame, sessionKey)
            val event = NightEvent(
                timestampMs = System.currentTimeMillis(),
                type = "PROCEEDED",
                packageName = packageName,
                emotion = emotion?.name ?: ""
            )
            current.copy(
                flame = nextFlame,
                lastEmotion = emotion ?: current.lastEmotion,
                recentEvents = (listOf(event) + current.recentEvents).take(MAX_EVENTS)
            )
        }
    }

    fun recordBreathingCompleted() {
        val sessionKey = currentSessionKey()
        mutateState { current ->
            val nextFlame = FlameCompanionEngine.onBreathingCompleted(current.flame, sessionKey)
            val event = NightEvent(
                timestampMs = System.currentTimeMillis(),
                type = "BREATHING_DONE"
            )
            val nextPending = current.pendingPostcardId
                ?: CompanionDialogueEngine.nextUnreadPostcard(current.collectedPostcardIds)?.id
            current.copy(
                flame = nextFlame,
                pendingPostcardId = nextPending,
                recentEvents = (listOf(event) + current.recentEvents).take(MAX_EVENTS)
            )
        }
    }

    fun recordHug() {
        val sessionKey = currentSessionKey()
        mutateState { current ->
            val aligned = FlameCompanionEngine.alignNightSession(current.flame, sessionKey)
            val nextFlame = aligned.copy(
                warmth = (aligned.warmth + 2).coerceAtMost(100),
                totalHugs = aligned.totalHugs + 1
            )
            val nextPending = current.pendingPostcardId
                ?: CompanionDialogueEngine.nextUnreadPostcard(current.collectedPostcardIds)?.id
            current.copy(
                flame = nextFlame,
                pendingPostcardId = nextPending
            )
        }
    }

    fun recordWorryReleased(worryText: String, emotion: EmotionTag? = null) {
        val sessionKey = currentSessionKey()
        mutateState { current ->
            val aligned = FlameCompanionEngine.alignNightSession(current.flame, sessionKey)
            val nextFlame = aligned.copy(
                warmth = (aligned.warmth + 3).coerceAtMost(100),
                totalWorriesReleased = aligned.totalWorriesReleased + 1
            )
            val event = NightEvent(
                timestampMs = System.currentTimeMillis(),
                type = "WORRY_RELEASED",
                emotion = emotion?.name ?: "",
                note = worryText.trim().take(80)
            )
            val nextPending = current.pendingPostcardId
                ?: CompanionDialogueEngine.nextUnreadPostcard(current.collectedPostcardIds)?.id
            current.copy(
                flame = nextFlame,
                pendingPostcardId = nextPending,
                recentEvents = (listOf(event) + current.recentEvents).take(MAX_EVENTS)
            )
        }
    }

    fun exportStateJson(): String {
        return serialize(_state.value).toString(2)
    }

    fun importStateJson(raw: String): Boolean {
        return runCatching {
            val parsed = deserialize(JSONObject(raw))
            val aligned = FlameCompanionEngine.alignNightSession(parsed.flame, currentSessionKey())
            mutateState { parsed.copy(flame = aligned) }
            true
        }.getOrDefault(false)
    }

    fun collectPendingPostcard() {
        mutateState { current ->
            val pending = current.pendingPostcardId ?: return@mutateState current
            current.copy(
                collectedPostcardIds = current.collectedPostcardIds + pending,
                pendingPostcardId = null
            )
        }
    }

    fun recordEmotionCheckIn(emotion: EmotionTag, note: String = "") {
        val sessionKey = currentSessionKey()
        mutateState { current ->
            val nextFlame = if (emotion == EmotionTag.POST_SLIP_EMPTY) {
                FlameCompanionEngine.onSlipRepaired(current.flame, sessionKey)
            } else {
                FlameCompanionEngine.alignNightSession(current.flame, sessionKey)
            }
            val event = NightEvent(
                timestampMs = System.currentTimeMillis(),
                type = if (emotion == EmotionTag.POST_SLIP_EMPTY) "SLIP_REPAIRED" else "EMOTION_CHECKIN",
                emotion = emotion.name,
                note = note.trim()
            )
            current.copy(
                flame = nextFlame,
                lastEmotion = emotion,
                recentEvents = (listOf(event) + current.recentEvents).take(MAX_EVENTS)
            )
        }
    }

    fun markCardRead(cardId: String) {
        mutateState { current ->
            current.copy(readCardIds = current.readCardIds + cardId)
        }
    }

    private fun mutateState(transform: (NightHavenState) -> NightHavenState) {
        val next = synchronized(this) {
            val updated = transform(_state.value)
            _state.value = updated
            updated
        }
        val sp = prefs ?: return
        ioExecutor.execute {
            runCatching {
                sp.edit().putString(KEY_STATE, serialize(next).toString()).apply()
            }
        }
    }

    private fun loadFromPrefs(sp: SharedPreferences): NightHavenState {
        val raw = sp.getString(KEY_STATE, null) ?: return NightHavenState()
        return runCatching {
            deserialize(JSONObject(raw))
        }.getOrElse {
            sp.edit().putString(KEY_CORRUPTED_BACKUP, raw).apply()
            NightHavenState()
        }
    }

    private fun serialize(state: NightHavenState): JSONObject {
        val s = state.settings
        val f = state.flame
        return JSONObject().apply {
            put("settings", JSONObject().apply {
                put("guardEnabled", s.guardEnabled)
                put("startHour", s.nightWindow.startHour)
                put("startMinute", s.nightWindow.startMinute)
                put("endHour", s.nightWindow.endHour)
                put("endMinute", s.nightWindow.endMinute)
                put("hapticsEnabled", s.hapticsEnabled)
                put("unlockSanctuaryMode", s.unlockSanctuaryMode.name)
                put("sanctuaryLockActive", s.sanctuaryLockActive)
                put("hasCompletedOnboarding", s.hasCompletedOnboarding)
                put("keepAliveNotification", s.keepAliveNotification)
                put("hyperOsRecentsLockedConfirmed", s.hyperOsRecentsLockedConfirmed)
                put("monitoredPackages", JSONArray(s.monitoredPackages.toList()))
                put("pinnedUtilityPackages", JSONArray(s.pinnedUtilityPackages.toList()))
            })
            put("flame", JSONObject().apply {
                put("warmth", f.warmth)
                put("totalResisted", f.totalResisted)
                put("totalBreathingSessions", f.totalBreathingSessions)
                put("totalSlipsRepaired", f.totalSlipsRepaired)
                put("totalHugs", f.totalHugs)
                put("totalWorriesReleased", f.totalWorriesReleased)
                put("tonightAttempts", f.tonightAttempts)
                put("tonightResisted", f.tonightResisted)
                put("lastSessionDateKey", f.lastSessionDateKey)
            })
            put("lastEmotion", state.lastEmotion?.name ?: "")
            put("readCardIds", JSONArray(state.readCardIds.toList()))
            put("collectedPostcardIds", JSONArray(state.collectedPostcardIds.toList()))
            put("pendingPostcardId", state.pendingPostcardId ?: "")
            put("recentEvents", JSONArray().apply {
                state.recentEvents.forEach { ev ->
                    put(JSONObject().apply {
                        put("timestampMs", ev.timestampMs)
                        put("type", ev.type)
                        put("packageName", ev.packageName)
                        put("emotion", ev.emotion)
                        put("note", ev.note)
                    })
                }
            })
        }
    }

    private fun deserialize(root: JSONObject): NightHavenState {
        val sj = root.optJSONObject("settings")
        val settings = if (sj != null) {
            GuardSettings(
                guardEnabled = sj.optBoolean("guardEnabled", true),
                nightWindow = NightWindow(
                    startHour = sj.optInt("startHour", 22),
                    startMinute = sj.optInt("startMinute", 30),
                    endHour = sj.optInt("endHour", 2),
                    endMinute = sj.optInt("endMinute", 30)
                ),
                hapticsEnabled = sj.optBoolean("hapticsEnabled", true),
                unlockSanctuaryMode = UnlockSanctuaryMode.entries.firstOrNull {
                    it.name == sj.optString("unlockSanctuaryMode", "")
                } ?: UnlockSanctuaryMode.NIGHT_ONLY,
                sanctuaryLockActive = sj.optBoolean("sanctuaryLockActive", false),
                hasCompletedOnboarding = sj.optBoolean("hasCompletedOnboarding", false),
                monitoredPackages = sj.optJSONArray("monitoredPackages")?.toStringSet()
                    ?: GuardSettings.DEFAULT_MONITORED_PACKAGES,
                pinnedUtilityPackages = sj.optJSONArray("pinnedUtilityPackages")?.toStringSet()
                    ?: GuardSettings.DEFAULT_UTILITY_PACKAGES,
                keepAliveNotification = sj.optBoolean("keepAliveNotification", true),
                hyperOsRecentsLockedConfirmed = sj.optBoolean("hyperOsRecentsLockedConfirmed", false)
            )
        } else {
            GuardSettings()
        }

        val fj = root.optJSONObject("flame")
        val flame = if (fj != null) {
            FlameState(
                warmth = fj.optInt("warmth", 55),
                totalResisted = fj.optInt("totalResisted", 0),
                totalBreathingSessions = fj.optInt("totalBreathingSessions", 0),
                totalSlipsRepaired = fj.optInt("totalSlipsRepaired", 0),
                totalHugs = fj.optInt("totalHugs", 0),
                totalWorriesReleased = fj.optInt("totalWorriesReleased", 0),
                tonightAttempts = fj.optInt("tonightAttempts", 0),
                tonightResisted = fj.optInt("tonightResisted", 0),
                lastSessionDateKey = fj.optString("lastSessionDateKey", "")
            )
        } else {
            FlameState()
        }

        val lastEmotionName = root.optString("lastEmotion", "")
        val lastEmotion = EmotionTag.entries.firstOrNull { it.name == lastEmotionName }
        val readIds = root.optJSONArray("readCardIds")?.toStringSet() ?: emptySet()
        val collectedPostcards = root.optJSONArray("collectedPostcardIds")?.toStringSet() ?: emptySet()
        val pendingPostcardRaw = if (root.has("pendingPostcardId")) {
            root.optString("pendingPostcardId", "").ifBlank { null }
        } else {
            CompanionDialogueEngine.nextUnreadPostcard(collectedPostcards)?.id
        }

        val events = mutableListOf<NightEvent>()
        val ej = root.optJSONArray("recentEvents")
        if (ej != null) {
            for (i in 0 until ej.length()) {
                runCatching {
                    val obj = ej.getJSONObject(i)
                    events.add(
                        NightEvent(
                            timestampMs = obj.optLong("timestampMs", 0L),
                            type = obj.optString("type", ""),
                            packageName = obj.optString("packageName", ""),
                            emotion = obj.optString("emotion", ""),
                            note = obj.optString("note", "")
                        )
                    )
                }
            }
        }

        return NightHavenState(
            settings = settings,
            flame = flame,
            recentEvents = events,
            readCardIds = readIds,
            collectedPostcardIds = collectedPostcards,
            pendingPostcardId = pendingPostcardRaw,
            lastEmotion = lastEmotion
        )
    }

    private fun JSONArray.toStringSet(): Set<String> {
        val result = linkedSetOf<String>()
        for (i in 0 until length()) {
            optString(i).takeIf { it.isNotBlank() }?.let { result.add(it) }
        }
        return result
    }
}
