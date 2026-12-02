package com.vadik.raspisanie.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material.icons.outlined.LocalCafe
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vadik.raspisanie.data.Edition
import com.vadik.raspisanie.data.Personal
import com.vadik.raspisanie.data.WeekParity
import com.vadik.raspisanie.data.ScheduleText
import com.vadik.raspisanie.data.Campus
import com.vadik.raspisanie.data.Homework
import com.vadik.raspisanie.data.Lesson
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import com.vadik.raspisanie.data.Prefs
import com.vadik.raspisanie.data.WeekSchedule
import com.vadik.raspisanie.data.timeKey
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.sin

private val DAY_NAMES = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")
private val DAY_FULL = listOf("Понедельник", "Вторник", "Среда", "Четверг", "Пятница", "Суббота", "Воскресенье")
private val DAY_SHORT_LOWER = listOf("пн", "вт", "ср", "чт", "пт", "сб", "вс")
private val DM: DateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM")
/** «пятница, 25 сентября» */
private val HEADER_DATE: DateTimeFormatter = DateTimeFormatter.ofPattern("EEEE, d MMMM", java.util.Locale.forLanguageTag("ru"))
private val DM_HM: DateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM в HH:mm")

private enum class Screen(val depth: Int) { Loading(0), Onboarding(0), Main(0), Picker(1), ThemeEditor(1), Detail(2) }


@Composable
fun AppRoot(state: UiState, vm: MainViewModel) {
    if (state.tampered) {
        TamperScreen()
        return
    }
    val settings = state.settings
    val screen = when {
        state.starting -> Screen.Loading
        state.onboarding != null -> Screen.Onboarding
        state.picker != null || settings == null -> Screen.Picker
        state.detail != null -> Screen.Detail
        state.showThemeEditor -> Screen.ThemeEditor
        else -> Screen.Main
    }
    // последняя открытая пара — чтобы экран не пропал посреди анимации закрытия
    val lastDetail = remember { arrayOfNulls<LessonDetail>(1) }
    state.detail?.let { lastDetail[0] = it }

    AuroraBackground(animated = state.prefs.animatedBackground && !Edition.lite) {
        AnimatedContent(
            targetState = screen,
            transitionSpec = {
                if (Edition.lite) return@AnimatedContent EnterTransition.None togetherWith ExitTransition.None
                val forward = targetState.depth >= initialState.depth
                val dur = 380
                if (forward) {
                    (slideInHorizontally(tween(dur)) { it / 3 } + fadeIn(tween(dur))) togetherWith
                        (slideOutHorizontally(tween(dur)) { -it / 6 } + fadeOut(tween(dur / 2)))
                } else {
                    (slideInHorizontally(tween(dur)) { -it / 6 } + fadeIn(tween(dur))) togetherWith
                        (slideOutHorizontally(tween(dur)) { it / 3 } + fadeOut(tween(dur / 2)))
                }
            },
            label = "screen",
        ) { s ->
            when (s) {
                Screen.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                Screen.Picker -> {
                    BackHandler(enabled = state.settings != null) { vm.closePicker() }
                    PickerScreen(state.picker ?: PickerState(), canClose = state.settings != null, vm = vm)
                }
                Screen.Detail -> lastDetail[0]?.let { d ->
                    BackHandler { vm.closeLesson() }
                    LessonScreen(d, state, vm) { vm.closeLesson() }
                }
                Screen.ThemeEditor -> {
                    BackHandler { vm.closeThemeEditor() }
                    ThemeEditorScreen(state, vm)
                }
                Screen.Main -> MainTabs(state, vm)
                Screen.Onboarding -> state.onboarding?.let { OnboardingScreen(it, vm) }
            }
        }
    }
    state.captcha?.let { CaptchaDialog(it, vm) }
    state.hwDraft?.let { HomeworkEditorDialog(it, vm) }
    if (state.update.showDialog && state.update.info != null) UpdateDialog(state.update, vm)
    state.personalDraft?.let { PersonalEditorDialog(it, vm) }
}

/** Три вкладки с нижней панелью; содержимое меняется с лёгким сдвигом. */
@Composable
private fun MainTabs(state: UiState, vm: MainViewModel) {
    val bar = Tabs.bar(state.prefs)
    val onBar = state.tab in bar
    // из раздела, открытого через «Другое», назад — в «Другое»
    BackHandler(enabled = state.tab != Tabs.SCHEDULE) { vm.selectTab(if (onBar) Tabs.SCHEDULE else Tabs.MORE) }
    Column(Modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = state.tab,
            transitionSpec = {
                if (Edition.lite) return@AnimatedContent EnterTransition.None togetherWith ExitTransition.None
                val dir = if (Tabs.order(targetState) > Tabs.order(initialState)) 1 else -1
                (slideInHorizontally(tween(300)) { dir * it / 5 } + fadeIn(tween(300))) togetherWith
                    (slideOutHorizontally(tween(300)) { -dir * it / 5 } + fadeOut(tween(150)))
            },
            modifier = Modifier.weight(1f),
            label = "tab",
        ) { t ->
            when (t) {
                Tabs.SUBJECTS -> SubjectsScreen(state, vm)
                Tabs.TEACHERS -> TeachersScreen(state, vm)
                Tabs.MAP -> MapScreen(state, vm)
                Tabs.SETTINGS -> SettingsScreen(state, vm)
                Tabs.MORE -> MoreScreen(state, vm)
                Tabs.TOOLS -> ToolsScreen(state, vm)
                Tabs.GAMES -> if (com.vadik.raspisanie.data.Edition.beta) GamesScreen() else ScheduleScreen(state, vm)
                else -> ScheduleScreen(state, vm)
            }
        }
        StyledTabBar(
            bar.map { TabItem(Tabs.title(it), Tabs.icon(it)) },
            bar.indexOf(if (onBar) state.tab else Tabs.MORE),
            shape = state.prefs.tabBarShape,
        ) { vm.selectTab(bar[it]) }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ScheduleScreen(state: UiState, vm: MainViewModel) {
    val settings = state.settings ?: return
    val cs = MaterialTheme.colorScheme
    val monday = state.monday
    val today = LocalDate.now()
    val days = remember(monday) { (0..6).map { monday.plusDays(it.toLong()) } }
    val targetPage = state.selectedDate.dayOfWeek.value - 1
    val pagerState = rememberPagerState(initialPage = targetPage, pageCount = { 7 })

    // свайп между днями -> выбранный день
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }.collect { vm.selectDayOfWeek(it) }
    }
    // нажатие на день / «Сегодня» -> листаем
    LaunchedEffect(targetPage) {
        if (pagerState.currentPage != targetPage) pagerState.animateScrollToPage(targetPage)
    }

    val spin = if (state.refreshing) {
        val inf = rememberInfiniteTransition(label = "spin")
        inf.animateFloat(
            0f, 360f, infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Restart), label = "r",
        ).value
    } else 0f

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        // ---------------- шапка: сегодняшняя дата крупно, группа мелко под ней
        Row(
            Modifier.fillMaxWidth().padding(start = 20.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        today.format(HEADER_DATE).replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                    )
                    // тестовая сборка помечена, чтобы не путать с основной
                    if (androidx.compose.ui.platform.LocalContext.current.packageName.endsWith(".beta")) {
                        Text(
                            "beta",
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = Mono,
                            color = cs.onSurfaceVariant,
                            modifier = Modifier.padding(start = 8.dp),
                        )
                    }
                }
                // маленький счётчик пар выбранного дня (без отменённых, чужой подгруппы и своих дел)
                val count = state.week?.lessonsOn(state.selectedDate)
                    ?.count { !it.cancelled && !it.moved && it.personalId == null && state.prefs.concernsMe(it) }
                val sub = listOfNotNull(
                    settings.groupName,
                    count?.let { n ->
                        val day = if (state.selectedDate == today) "сегодня" else DAY_SHORT_LOWER[state.selectedDate.dayOfWeek.value - 1]
                        if (n == 0) "$day пар нет" else "$day ${WeekParity.lessonsWord(n)}"
                    },
                ).joinToString(" · ")
                Text(sub, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant, maxLines = 1)
            }
            GlassIconButton(Icons.Filled.Refresh, "Обновить", size = 38.dp, iconRotation = spin) { vm.refresh(manual = true) }
        }

        // ---------------- неделя и дни
        GlassCard(
            Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
            shape = skinShape(26),
            strong = true,
        ) {
            Column(Modifier.padding(horizontal = 4.dp, vertical = 2.dp)) {
                WeekHeader(
                    monday = monday,
                    weekNumber = state.week?.number ?: WeekParity.numberFor(monday),
                    isCurrentWeek = today in days,
                    onPrev = { vm.shiftWeek(-1) },
                    onNext = { vm.shiftWeek(1) },
                    onToday = { vm.goToday() },
                )
                DayStrip(days, state.selectedDate, today, state.week, state.prefs) { vm.selectDate(it) }
            }
        }

        // ---------------- сообщения
        AnimatedVisibility(
            visible = state.error != null,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            Banner(
                title = state.error.orEmpty(),
                lines = emptyList(),
                tint = cs.error.copy(alpha = 0.16f),
                onClose = { vm.dismissError() },
            )
        }
        AnimatedVisibility(
            visible = state.changes.isNotEmpty(),
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            Banner(
                title = "Расписание изменилось",
                lines = state.changes,
                tint = cs.tertiary.copy(alpha = 0.14f),
                onClose = { vm.dismissChanges() },
            )
        }
        UpdateBanner(state, vm)
        SlowSiteNote(state.refreshing)

        // ---------------- пары
        Spacer(Modifier.height(4.dp))
        // верх списка плавно растворяется, а не обрезается под карточкой с днями
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f).fillMaxWidth().fadeEdges(40f, 70f),
        ) { page ->
            DayPage(days[page], today, state.week, state.refreshing, state.prefs, state.homework, updatedText(state.week?.fetchedAt), onWhere = { vm.showOnMap(it.room) }, groupName = settings.groupName, onAdd = { vm.openPersonalEditor(it) }, noteKeys = state.notes.keys) { d, l -> vm.openLesson(d, l) }
        }

    }
}

@Composable
private fun WeekHeader(
    monday: LocalDate,
    weekNumber: Int,
    isCurrentWeek: Boolean,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onToday: () -> Unit,
) {
    Row(Modifier.fillMaxWidth().height(48.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onPrev) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Предыдущая неделя")
        }
        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
            AnimatedContent(
                targetState = monday,
                transitionSpec = {
                    val dir = if (targetState > initialState) 1 else -1
                    (slideInHorizontally(tween(300, easing = Ease)) { dir * it / 6 } + fadeIn(tween(300, easing = Ease))) togetherWith
                        (slideOutHorizontally(tween(220, easing = Ease)) { -dir * it / 6 } + fadeOut(tween(160, easing = Ease)))
                },
                label = "week",
            ) { m ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "${m.format(DM)} – ${m.plusDays(6).format(DM)}",
                        style = MaterialTheme.typography.titleSmall,
                        fontFamily = Mono,
                        fontWeight = FontWeight.Medium,
                    )
                    // чётная / нечётная неделя: тихая подпись и точка своего цвета
                    val even = WeekParity.isEven(weekNumber)
                    val cs = MaterialTheme.colorScheme
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(6.dp).clip(CircleShape).background(if (even) cs.primary else cs.tertiary))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "$weekNumber-я неделя · ${if (even) "чётная" else "нечётная"}",
                            style = MaterialTheme.typography.labelMedium,
                            color = cs.onSurfaceVariant,
                        )
                    }
                }
            }
        }
        AnimatedVisibility(visible = !isCurrentWeek, enter = fadeIn(tween(180, easing = Ease)), exit = fadeOut(tween(160, easing = Ease))) {
            GlassPill("Сегодня", selected = true, onClick = onToday)
        }
        IconButton(onClick = onNext) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Следующая неделя")
        }
    }
}

/** Дни недели: выбранный день подсвечен плашкой акцентного цвета, она плавно переезжает. */
@Composable
private fun DayStrip(
    days: List<LocalDate>,
    selected: LocalDate,
    today: LocalDate,
    week: WeekSchedule?,
    prefs: Prefs,
    onClick: (LocalDate) -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    BoxWithConstraints(Modifier.fillMaxWidth().padding(bottom = 4.dp)) {
        val cell = maxWidth / 7
        val index = days.indexOf(selected).coerceAtLeast(0)
        val x by animateDpAsState(cell * index, tween(220, easing = Ease), label = "indicator")
        Box(
            Modifier
                .offset(x = x)
                .width(cell)
                .height(56.dp)
                .padding(horizontal = 4.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(cs.primary),
        )
        Row(Modifier.fillMaxWidth()) {
            days.forEachIndexed { i, d ->
                val isSel = d == selected
                val hasLessons = week?.lessonsOn(d)?.any { !it.cancelled && prefs.concernsMe(it) } == true
                val fg by animateColorAsState(
                    when {
                        isSel -> cs.onPrimary
                        d == today -> cs.primary
                        else -> cs.onSurface
                    },
                    tween(180, easing = Ease),
                    label = "dayFg",
                )
                Column(
                    Modifier
                        .width(cell)
                        .height(56.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { onClick(d) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(DAY_NAMES[i], style = MaterialTheme.typography.labelMedium, color = fg.copy(alpha = 0.85f))
                    Text(
                        d.dayOfMonth.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = Mono,
                        fontWeight = if (d == today || isSel) FontWeight.Medium else FontWeight.Normal,
                        color = fg,
                    )
                    Box(
                        Modifier
                            .padding(top = 2.dp)
                            .size(4.dp)
                            .clip(CircleShape)
                            .background(if (hasLessons) fg else Color.Transparent),
                    )
                }
            }
        }
    }
}

@Composable
private fun Banner(title: String, lines: List<String>, tint: Color, onClose: () -> Unit) {
    GlassCard(
        Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 8.dp),
        shape = skinShape(22),
        tint = tint,
    ) {
        Column(Modifier.padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f).padding(top = 6.dp),
                )
                GlassPill("Скрыть", selected = false, onClick = onClose)
            }
            lines.take(5).forEach {
                Text("• $it", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(end = 10.dp, top = 2.dp))
            }
            if (lines.size > 5) Text("…и ещё ${lines.size - 5}", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun DayPage(
    date: LocalDate,
    today: LocalDate,
    week: WeekSchedule?,
    refreshing: Boolean,
    prefs: Prefs,
    homework: List<Homework>,
    updated: String,
    onWhere: (Lesson) -> Unit,
    groupName: String? = null,
    onAdd: (LocalDate) -> Unit = {},
    noteKeys: Set<String> = emptySet(),
    onOpen: (LocalDate, Lesson) -> Unit,
) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val title = DAY_FULL[date.dayOfWeek.value - 1] + ", " + date.format(DM) +
        if (date == today) " · сегодня" else if (date == today.plusDays(1)) " · завтра" else ""
    if (week == null) {
        EmptyState(
            if (refreshing) null else Icons.Outlined.CloudOff,
            title,
            if (refreshing) "Загружаю расписание" else "Расписание этой недели ещё не загружено — обновите его кнопкой вверху",
            updated,
            action = "Своё дело" to { onAdd(date) },
        )
        return
    }
    val lessons = week.lessonsOn(date).filter { prefs.shows(it) }
    if (lessons.isEmpty()) {
        EmptyState(Icons.Outlined.EventAvailable, title, "Пар нет", updated, action = "Своё дело" to { onAdd(date) })
        return
    }
    // раз в 30 секунд обновляем «идёт сейчас» и прогресс
    var tick by remember { mutableIntStateOf(0) }
    LaunchedEffect(date) {
        while (true) {
            delay(30_000)
            tick++
        }
    }
    val nowMin = LocalTime.now().let { it.hour * 60 + it.minute } + tick * 0
    val nextStart = if (date == today) lessons
        .filter { !it.cancelled && !it.moved && !prefs.isOtherSubgroup(it) && timeKey(it.start) > nowMin }
        .minByOrNull { timeKey(it.start) } else null

    // При открытии сегодняшнего дня сразу прокручиваем к паре, которая идёт сейчас
    // (или к ближайшей следующей), чтобы не листать вручную.
    // пары и перемены между ними одним списком
    val gaps = remember(lessons) { Personal.gapsAfter(lessons) }
    val rows: List<Any> = remember(lessons) {
        buildList { lessons.forEachIndexed { i, l -> add(l); gaps[i]?.let { add(it) } } }
    }
    val listState = rememberLazyListState()
    LaunchedEffect(date, lessons.size) {
        if (date != today) return@LaunchedEffect
        // сейчас перемена — к ней, иначе к текущей / следующей паре
        val gapIdx = rows.indexOfFirst { r -> r is Personal.Gap && nowMin in timeKey(r.start) until timeKey(r.end) }
        val idx = if (gapIdx >= 0) gapIdx else rows.indexOfFirst { r ->
            val l = r as? Lesson ?: return@indexOfFirst false
            val s = timeKey(l.start)
            val e = timeKey(l.end.ifBlank { l.start })
            !l.cancelled && !l.moved && !prefs.isOtherSubgroup(l) && nowMin < e && (nowMin >= s || l == nextStart)
        }
        if (idx > 0) {
            delay(250) // даём карточкам начать появляться
            listState.animateScrollToItem(idx + 1) // +1 — заголовок дня
        }
    }
    LazyColumn(
        Modifier.fillMaxSize(),
        state = listState,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 40.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(start = 4.dp, bottom = 4.dp),
            )
        }
        itemsIndexed(rows, key = { i, _ -> "$date-$i" }) { i, row ->
            // одно короткое появление: проявление и подъём на 8dp, небольшая очередь (максимум шесть карточек)
            val appear = remember(date) { Animatable(if (Edition.lite) 1f else 0f) }
            LaunchedEffect(date) {
                delay(minOf(i, 6) * 40L)
                appear.animateTo(1f, tween(300, easing = Ease))
            }
            val rise = with(androidx.compose.ui.platform.LocalDensity.current) { 8.dp.toPx() }
            val appearMod = Modifier.graphicsLayer {
                alpha = appear.value
                translationY = (1f - appear.value) * rise
            }
            if (row is Personal.Gap) {
                val gs = timeKey(row.start)
                val ge = timeKey(row.end)
                BreakCard(row, isNow = date == today && nowMin in gs until ge, minutesLeft = ge - nowMin, modifier = appearMod)
                return@itemsIndexed
            }
            val l = row as Lesson
            val other = prefs.isOtherSubgroup(l)
            val s = timeKey(l.start)
            val e = timeKey(l.end.ifBlank { l.start })
            val isNow = date == today && !l.cancelled && !l.moved && !other && nowMin in s until e
            val progress = if (isNow && e > s) (nowMin - s).toFloat() / (e - s) else 0f
            val nextIn = if (l == nextStart) formatIn(s - nowMin) else null
            val hw = homework.filter { !it.done && it.subject == l.subject && it.due == date }
            LessonCard(
                homework = hw,
                l = l,
                isNow = isNow,
                progress = progress,
                minutesLeft = e - nowMin,
                nextIn = nextIn,
                otherSubgroup = other,
                hasNote = com.vadik.raspisanie.data.LessonNote.keyOf(date, l) in noteKeys,
                onWhere = { onWhere(l) },
                modifier = appearMod,
            ) { onOpen(date, l) }
        }
        // «Обновлено …» и копирование — в самом конце списка, уезжают вместе с парами
        item {
            Column(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                val cs = MaterialTheme.colorScheme
                val red = changedColor()
                GlassPill("Своё дело", selected = true, icon = Icons.Outlined.Add) { onAdd(date) }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassPill("Текстом", selected = false, icon = Icons.Outlined.ContentCopy) {
                        copyText(ctx, ScheduleText.day(date, lessons, groupName))
                    }
                    GlassPill("Картинкой", selected = false, icon = Icons.Outlined.Image) {
                        val colors = ImageColors(
                            primary = cs.primary.toArgb(), onPrimary = cs.onPrimary.toArgb(),
                            tertiary = cs.tertiary.toArgb(), background = cs.surface.toArgb(),
                            card = cs.surfaceContainerHigh.toArgb(), text = cs.onSurface.toArgb(),
                            muted = cs.onSurfaceVariant.toArgb(), red = red.toArgb(),
                        )
                        DayImage.share(ctx, DayImage.render(ctx, date, lessons, groupName, colors), date)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    updated,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

private fun updatedText(fetched: Long?): String =
    if (fetched != null && fetched > 0) {
        "Обновлено " + Instant.ofEpochMilli(fetched).atZone(ZoneId.systemDefault()).format(DM_HM)
    } else "Ещё не загружено"

private fun formatIn(min: Int): String = when {
    min < 60 -> "через $min мин"
    min % 60 == 0 -> "через ${min / 60} ч"
    else -> "через ${min / 60} ч ${min % 60} мин"
}

/** Пустой день: спокойная иконка, заголовок дня и одно действие. */
@Composable
private fun EmptyState(icon: ImageVector?, title: String, text: String, updated: String, action: Pair<String, () -> Unit>? = null) {
    val cs = MaterialTheme.colorScheme
    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        GlassCard(Modifier.fillMaxWidth(), shape = skinShape(32)) {
            Column(
                Modifier.fillMaxWidth().padding(vertical = 32.dp, horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (icon != null) Icon(icon, contentDescription = null, tint = cs.onSurfaceVariant, modifier = Modifier.size(32.dp))
                else androidx.compose.material3.CircularProgressIndicator(Modifier.size(28.dp), strokeWidth = 2.dp)
                Spacer(Modifier.height(16.dp))
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(4.dp))
                Text(
                    text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = cs.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                action?.let { (label, onClick) ->
                    Spacer(Modifier.height(16.dp))
                    GlassPill(label, selected = true, icon = Icons.Outlined.Add, onClick = onClick)
                }
                Spacer(Modifier.height(16.dp))
                Text(updated, style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
            }
        }
    }
}

/** Перемена между парами: та же форма и обводка, что у пары; идущая сейчас — с тонкой акцентной рамкой. */
@Composable
private fun BreakCard(g: Personal.Gap, isNow: Boolean, minutesLeft: Int, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    val shape = skinShape(26)
    val stripe = when (g.kind) {
        "lunch" -> cs.tertiary
        else -> cs.outlineVariant
    }
    val dur = when {
        g.minutes < 60 -> "${g.minutes} мин"
        g.minutes % 60 == 0 -> "${g.minutes / 60} ч"
        else -> "${g.minutes / 60} ч ${g.minutes % 60} мин"
    }
    GlassCard(
        modifier
            .fillMaxWidth()
            .then(if (isNow) Modifier.border(1.dp, cs.primary.copy(alpha = 0.6f), shape) else Modifier),
        shape = shape,
    ) {
        CompositionLocalProvider(LocalContentColor provides cs.onSurface) {
            Row(
                Modifier.padding(horizontal = 16.dp, vertical = 12.dp).height(IntrinsicSize.Min),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .width(4.dp)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(2.dp))
                        .background(stripe),
                )
                Spacer(Modifier.width(12.dp))
                Box(Modifier.width(56.dp)) {
                    Icon(
                        when (g.kind) {
                            "lunch" -> Icons.Outlined.Restaurant
                            "window" -> Icons.Outlined.HourglassEmpty
                            else -> Icons.Outlined.LocalCafe
                        },
                        contentDescription = null,
                        tint = cs.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        if (isNow) "${g.title} · сейчас" else g.title,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        color = if (isNow) cs.primary else cs.onSurface,
                    )
                    Text(
                        "${g.start}–${g.end} · $dur",
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = Mono,
                        color = cs.onSurfaceVariant,
                    )
                }
                if (isNow) Text(
                    "ещё $minutesLeft мин",
                    style = MaterialTheme.typography.labelLarge,
                    fontFamily = Mono,
                    color = cs.primary,
                )
            }
        }
    }
}

/** Цвет полоски слева — по типу занятия. */
@Composable
private fun kindColor(kind: String?): Color {
    val cs = MaterialTheme.colorScheme
    val k = kind?.lowercase().orEmpty()
    return when {
        k.startsWith("лек") -> cs.primary
        k.startsWith("сем") || k.startsWith("прак") -> cs.tertiary
        k.startsWith("лаб") -> cs.secondary
        k.startsWith("своё") -> androidx.compose.ui.graphics.lerp(cs.primary, cs.error, 0.45f)
        else -> cs.outline
    }
}

@Composable
private fun LessonCard(
    homework: List<Homework>,
    l: Lesson,
    isNow: Boolean,
    progress: Float,
    minutesLeft: Int,
    nextIn: String?,
    otherSubgroup: Boolean,
    modifier: Modifier = Modifier,
    hasNote: Boolean = false,
    onWhere: () -> Unit = {},
    onClick: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val red = changedColor()
    val inactive = l.cancelled || l.moved
    val alpha = if (inactive || otherSubgroup) 0.5f else 1f
    val stripe = kindColor(l.kind)
    val shape = skinShape(26)
    val loc = remember(l.room) { Campus.locate(l.room) }

    GlassCard(
        modifier
            .fillMaxWidth()
            .then(if (isNow) Modifier.border(1.dp, cs.primary.copy(alpha = 0.6f), shape) else Modifier),
        shape = shape,
        strong = isNow,
        onClick = onClick,
    ) {
        CompositionLocalProvider(LocalContentColor provides cs.onSurface) {
            Column(Modifier.padding(16.dp)) {
                Row(Modifier.height(IntrinsicSize.Min)) {
                    Box(
                        Modifier
                            .width(4.dp)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(2.dp))
                            .background(stripe.copy(alpha = alpha)),
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.width(56.dp)) {
                        Text(
                            l.start,
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = Mono,
                            fontWeight = FontWeight.Medium,
                            color = contentColor(alpha),
                        )
                        if (l.end.isNotBlank()) {
                            Text(l.end, style = MaterialTheme.typography.bodySmall, fontFamily = Mono, color = contentColor(alpha * 0.6f))
                        }
                    }
                    Column(Modifier.weight(1f)) {
                        if (isNow) {
                            Text("Сейчас", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Medium, color = cs.primary)
                        } else if (nextIn != null) {
                            Text("Следующая · $nextIn", style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant)
                        }
                        Text(
                            l.subject,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Medium,
                            textDecoration = if (inactive) TextDecoration.LineThrough else null,
                            color = contentColor(alpha),
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                        )
                        // тип, подгруппа и заметка — одной тихой строкой, без плашек
                        val meta = listOfNotNull(
                            l.kind,
                            l.subgroup?.let { "$it подгр." + if (otherSubgroup) " (не ваша)" else "" },
                        ).joinToString(" · ")
                        if (meta.isNotEmpty() || hasNote) Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 2.dp),
                        ) {
                            if (meta.isNotEmpty()) Text(meta, style = MaterialTheme.typography.bodySmall, color = contentColor(alpha * 0.6f))
                            if (hasNote) {
                                if (meta.isNotEmpty()) Spacer(Modifier.width(8.dp))
                                Icon(
                                    Icons.Outlined.AttachFile,
                                    contentDescription = "Есть заметка",
                                    tint = contentColor(alpha * 0.6f),
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        // у идущей пары аудитория вынесена ниже табличкой, у остальных — строкой
                        if (!isNow) l.room?.let {
                            InfoRow(
                                Icons.Outlined.Place, it, alpha,
                                mono = true,
                                highlight = if (l.roomChanged) red else null,
                                note = l.oldRoom?.let { o -> "было ${o.substringBefore(" - ")}" },
                                trailing = loc?.summary,
                                onTrailing = onWhere,
                            )
                        }
                        l.teacher?.let {
                            InfoRow(
                                Icons.Outlined.Person, it, alpha,
                                highlight = if (l.teacherChanged) red else null,
                                note = l.oldTeacher?.let { o -> "вместо $o" },
                            )
                        }
                        val flags = buildList {
                            if (l.cancelled) add("Пара отменена")
                            if (l.moved) add(l.movedTo?.let { "Перенесена на $it" } ?: "Пара перенесена")
                            l.movedFrom?.let { add("Перенесено с $it") }
                        }
                        if (flags.isNotEmpty()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                flags.joinToString(" · "),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Medium,
                                color = red,
                            )
                        }
                        val shown = l.roomChanged || l.teacherChanged || l.movedFrom != null
                        val otherLines = l.changeLines.filterNot {
                            it.startsWith("Аудитория") || it.startsWith("Преподаватель") || it.startsWith("Перенесено")
                        }
                        otherLines.firstOrNull()?.let {
                            Text(
                                it + if (otherLines.size > 1) " (ещё ${otherLines.size - 1})" else "",
                                style = MaterialTheme.typography.bodySmall,
                                color = red,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (l.changed && !shown && otherLines.isEmpty()) {
                            Text("Есть изменения — нажмите, чтобы посмотреть", style = MaterialTheme.typography.labelMedium, color = red)
                        }
                        if (homework.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            Row(
                                verticalAlignment = Alignment.Top,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(cs.onSurface.copy(alpha = 0.05f))
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                            ) {
                                Icon(
                                    Icons.Outlined.EditNote,
                                    contentDescription = "Домашнее задание",
                                    tint = cs.tertiary,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    homework.joinToString(" · ") { it.text },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = cs.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
                if (isNow) {
                    l.room?.let { RoomPlate(it, loc?.summary, l.roomChanged, l.oldRoom, onWhere) }
                    Spacer(Modifier.height(12.dp))
                    ProgressBar(progress)
                    Row(Modifier.fillMaxWidth().padding(top = 6.dp)) {
                        Text("до конца пары", style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant, modifier = Modifier.weight(1f))
                        Text("$minutesLeft мин", style = MaterialTheme.typography.labelMedium, fontFamily = Mono, color = cs.onSurface)
                    }
                }
            }
        }
    }
}

/**
 * Табличка на двери: номер аудитории идущей пары крупно моноширинным шрифтом,
 * рядом корпус и этаж. Главный момент экрана — всё остальное вокруг тихое.
 */
@Composable
private fun RoomPlate(room: String, where: String?, changed: Boolean, oldRoom: String?, onWhere: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val number = room.substringBefore(" - ").trim()
    Row(
        Modifier
            .padding(top = 12.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(cs.surfaceContainerHighest)
            .border(1.dp, cs.onSurface.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
            .clickable(enabled = where != null, onClick = onWhere)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text("Аудитория", style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant)
            Text(
                number,
                fontFamily = Mono,
                fontWeight = FontWeight.Medium,
                fontSize = 32.sp,
                lineHeight = 36.sp,
                color = if (changed) changedColor() else cs.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (changed && oldRoom != null) {
                Text("было ${oldRoom.substringBefore(" - ")}", style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant)
            }
        }
        if (where != null) Column(horizontalAlignment = Alignment.End) {
            Text(where, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
            Text("на карте", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Medium, color = cs.primary)
        }
    }
}

@Composable
internal fun ProgressBar(progress: Float) {
    val cs = MaterialTheme.colorScheme
    val p by animateFloatAsState(progress.coerceIn(0f, 1f), tween(600, easing = Ease), label = "progress")
    Box(
        Modifier
            .fillMaxWidth()
            .height(4.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(cs.onSurface.copy(alpha = 0.08f)),
    ) {
        Box(
            Modifier
                .fillMaxWidth(p)
                .fillMaxHeight()
                .clip(RoundedCornerShape(2.dp))
                .background(cs.primary),
        )
    }
}

/** Метка «1 подгр.»: тихий текст, своя подгруппа — основным цветом, чужая — приглушённым. */
@Composable
fun SubgroupBadge(n: Int, other: Boolean) {
    val cs = MaterialTheme.colorScheme
    Text(
        "$n подгр.",
        style = MaterialTheme.typography.labelMedium,
        color = if (other) cs.onSurfaceVariant.copy(alpha = 0.7f) else cs.onSurfaceVariant,
        maxLines = 1,
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .border(1.dp, cs.onSurface.copy(alpha = 0.1f), RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 2.dp),
    )
}

@Composable
private fun InfoRow(
    icon: ImageVector,
    text: String,
    alpha: Float,
    highlight: Color? = null,
    note: String? = null,
    mono: Boolean = false,
    trailing: String? = null,
    onTrailing: () -> Unit = {},
) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp), tint = highlight ?: contentColor(alpha * 0.6f))
        Spacer(Modifier.width(8.dp))
        Text(
            text,
            style = MaterialTheme.typography.bodyMedium,
            fontFamily = if (mono) Mono else null,
            color = highlight?.copy(alpha = alpha) ?: contentColor(alpha * 0.9f),
            fontWeight = if (highlight != null) FontWeight.Medium else null,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
        )
        if (note != null) {
            Spacer(Modifier.width(8.dp))
            Text(
                note,
                style = MaterialTheme.typography.bodySmall,
                color = contentColor(alpha * 0.6f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            Text(
                trailing,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary.copy(alpha = alpha),
                maxLines = 1,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(onClick = onTrailing)
                    .padding(horizontal = 4.dp, vertical = 2.dp),
            )
        }
    }
}

@Composable
private fun contentColor(alpha: Float): Color = LocalContentColor.current.copy(alpha = alpha)
