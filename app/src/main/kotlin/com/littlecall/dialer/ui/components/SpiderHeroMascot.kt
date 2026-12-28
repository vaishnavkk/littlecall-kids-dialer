package com.littlecall.dialer.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

enum class MascotMood {
    IDLE,
    EXCITED_COUNTDOWN,
    CALLING,
    CANCELED,
    PARENT_LOCK,
    EMPTY,
}

private val HeroRed = Color(0xFFE63946)
private val HeroRedDark = Color(0xFFB71C1C)
private val HeroBlue = Color(0xFF1D4ED8)
private val HeroBlueDark = Color(0xFF1E3A8A)
private val HeroInk = Color(0xFF18181B)
private val HeroWebLight = Color(0xFFFFFFFF)
private val HeroWebDark = Color(0xFF64748B)

private class WebSplash(
    var x: Float,
    var y: Float,
    var age: Float = 0f,
    var maxAge: Float = 0.72f,
    var maxRadius: Float = 26f,
)

private enum class SwingPhase { SWINGING, FLIGHT, HANGING }

/**
 * Real-time damped-pendulum & ballistic-arc physics state for the Spider-Hero.
 * Stepped at fixed sub-steps inside withFrameNanos; read solely inside Canvas draw.
 */
@Stable
private class SpiderPhysicsState {
    var width = 0f
    var height = 0f
    var initialized = false

    // Hero center position & velocity (px, px/s)
    var x = 0f
    var y = 0f
    var vx = 0f
    var vy = 0f

    // Pendulum state
    var phase = SwingPhase.SWINGING
    var anchorX = 0f
    var anchorY = 0f
    var ropeLen = 80f
    var theta = 0.65f     // rad from straight down (+ right, - left)
    var omega = 0f        // rad/s
    var swingCount = 0
    var goingRight = true

    // Web shooting line transition during FLIGHT
    var targetAnchorX = 0f
    var targetAnchorY = 0f
    var shootProgress = 0f

    // Visual timers
    var time = 0f
    var blinkTimer = 0f
    var lastWebSide = 1
    var splashCooldown = 0.6f

    // Active radial web-splash bursts (tiny pooled list)
    val splashes = ArrayList<WebSplash>(6)

    fun configureForMood(mood: MascotMood, w: Float, h: Float) {
        width = w
        height = h
        splashes.clear()
        time = 0f
        blinkTimer = 0f
        swingCount = 0

        if (mood == MascotMood.PARENT_LOCK || mood == MascotMood.CANCELED) {
            phase = SwingPhase.HANGING
            anchorX = w * 0.5f
            anchorY = 0f
            ropeLen = h * (if (mood == MascotMood.PARENT_LOCK) 0.56f else 0.54f)
            theta = 0.22f
            omega = 0.0f
            x = anchorX + ropeLen * sin(theta)
            y = anchorY + ropeLen * cos(theta)
            vx = 0f; vy = 0f
            splashes.add(WebSplash(anchorX, 4f, maxAge = 0.85f, maxRadius = (h * 0.25f).coerceIn(24f, 72f)))
        } else {
            phase = SwingPhase.SWINGING
            goingRight = true
            anchorX = w * 0.36f
            anchorY = 0f
            ropeLen = (h * 0.54f).coerceAtLeast(36f)
            theta = -0.78f
            omega = if (mood == MascotMood.EXCITED_COUNTDOWN || mood == MascotMood.CALLING) 2.2f else 1.55f
            x = anchorX + ropeLen * sin(theta)
            y = anchorY + ropeLen * cos(theta)
            vx = ropeLen * omega * cos(theta)
            vy = -ropeLen * omega * sin(theta)
            splashes.add(WebSplash(anchorX, 4f, maxAge = 0.72f, maxRadius = (h * 0.28f).coerceIn(32f, 80f)))
        }
        initialized = true
    }

    fun step(dtRaw: Float, mood: MascotMood) {
        if (!initialized || width <= 1f || height <= 1f) return
        val dtTotal = dtRaw.coerceIn(0.001f, 0.032f)
        time += dtTotal
        blinkTimer = (blinkTimer + dtTotal) % 3.6f

        // Advance active web splashes & drop expired ones
        var i = splashes.lastIndex
        while (i >= 0) {
            val s = splashes[i]
            s.age += dtTotal
            if (s.age >= s.maxAge) splashes.removeAt(i)
            i--
        }

        // Sub-step integration (2 steps/frame) for rock-solid pendulum accuracy
        val subSteps = 2
        val dt = dtTotal / subSteps
        val gravity = when (mood) {
            MascotMood.EXCITED_COUNTDOWN, MascotMood.CALLING -> height * 11.5f
            MascotMood.IDLE -> height * 8.2f
            MascotMood.EMPTY -> height * 7.2f
            else -> height * 6.5f
        }

        repeat(subSteps) {
            when (phase) {
                SwingPhase.HANGING -> {
                    // Gentle natural damped sway (keeps alive with subtle breath nudge)
                    val damping = 0.22f
                    val targetExcite = 0.14f * sin(time * 1.4f)
                    val alpha = -(gravity / ropeLen) * sin(theta) - damping * omega + (targetExcite - theta) * 0.8f
                    omega += alpha * dt
                    theta += omega * dt
                    x = anchorX + ropeLen * sin(theta)
                    y = anchorY + ropeLen * cos(theta)
                    vx = ropeLen * omega * cos(theta)
                    vy = -ropeLen * omega * sin(theta)
                }

                SwingPhase.SWINGING -> {
                    val damping = if (mood == MascotMood.EXCITED_COUNTDOWN || mood == MascotMood.CALLING) 0.08f else 0.14f
                    val alpha = -(gravity / ropeLen) * sin(theta) - damping * omega
                    omega += alpha * dt
                    theta += omega * dt

                    // Conserve gentle continuous swing energy so hero never stalls lifelessly
                    val maxSpeed = when (mood) {
                        MascotMood.EXCITED_COUNTDOWN, MascotMood.CALLING -> 2.85f
                        else -> 2.05f
                    }
                    if (abs(theta) < 0.25f && abs(omega) < 1.35f) {
                        val sign = if (omega >= 0f) 1f else -1f
                        omega += sign * 2.2f * dt
                    }
                    omega = omega.coerceIn(-maxSpeed, maxSpeed)

                    x = anchorX + ropeLen * sin(theta)
                    y = anchorY + ropeLen * cos(theta)
                    vx = ropeLen * omega * cos(theta)
                    vy = -ropeLen * omega * sin(theta)

                    // Release into real ballistic flight near the far apex to shoot a new web across!
                    val passedApex = (goingRight && theta > 0.62f && omega > 0f && vy < height * 0.45f) ||
                        (!goingRight && theta < -0.62f && omega < 0f && vy < height * 0.45f)
                    val nearEdge = (goingRight && x > width * 0.82f) || (!goingRight && x < width * 0.18f)

                    if (passedApex || nearEdge) {
                        swingCount++
                        goingRight = !goingRight
                        phase = SwingPhase.FLIGHT
                        shootProgress = 0f

                        // Launch upward-inward slightly so the free-fall arc feels crisp & heroic
                        vx = if (goingRight) abs(vx).coerceAtLeast(width * 0.34f) else -abs(vx).coerceAtLeast(width * 0.34f)
                        vy = -(height * 0.72f)

                        // Pick next anchor point across the ceiling (varied naturally)
                        val jitter = sin(time * 2.7f) * 0.08f
                        val frac = if (goingRight) (0.64f + jitter) else (0.36f + jitter)
                        targetAnchorX = (width * frac).coerceIn(width * 0.18f, width * 0.82f)
                        targetAnchorY = 0f
                    }
                }

                SwingPhase.FLIGHT -> {
                    // True projectile motion under gravity
                    vy += gravity * 0.85f * dt
                    x += vx * dt
                    y += vy * dt

                    // Clamp gently inside visible stage vertically so hero never leaves the frame
                    val minY = height * 0.24f
                    val maxY = height * 0.74f
                    if (y < minY) { y = minY; vy = abs(vy) * 0.35f }
                    if (y > maxY) { y = maxY; vy = -abs(vy) * 0.2f }
                    x = x.coerceIn(width * 0.10f, width * 0.90f)

                    // Shoot web line fast from wrist toward target anchor
                    shootProgress = (shootProgress + dt * 6.2f).coerceAtMost(1f)
                    if (shootProgress >= 1f) {
                        anchorX = targetAnchorX
                        anchorY = targetAnchorY
                        val dx = x - anchorX
                        val dy = y - anchorY
                        ropeLen = sqrt(dx * dx + dy * dy).coerceIn(height * 0.36f, height * 0.62f)
                        theta = atan2(dx, dy).coerceIn(-0.98f, 0.98f)

                        // Preserve tangential velocity into new pendulum swing (seamless handoff!)
                        val vt = vx * cos(theta) - vy * sin(theta)
                        omega = (vt / ropeLen).coerceIn(-2.8f, 2.8f)
                        if (abs(omega) < 1.15f) {
                            omega = if (goingRight) 1.55f else -1.55f
                        }

                        addSplash(anchorX, 4f, (height * 0.28f).coerceIn(32f, 80f))
                        phase = SwingPhase.SWINGING
                    }
                }
            }
        }

        // Occasional playful ambient web splash near stage corners on EXCITED/CALLING
        splashCooldown -= dtTotal
        if ((mood == MascotMood.EXCITED_COUNTDOWN || mood == MascotMood.CALLING) && splashCooldown <= 0f) {
            splashCooldown = 1.25f
            lastWebSide = -lastWebSide
            val sx = if (lastWebSide > 0) width * 0.92f else width * 0.08f
            val sy = height * (0.22f + 0.36f * abs(sin(time * 1.9f)))
            addSplash(sx, sy, (height * 0.26f).coerceIn(30f, 74f))
        }
    }

    private fun addSplash(sx: Float, sy: Float, radius: Float) {
        if (splashes.size >= 6) splashes.removeAt(0)
        splashes.add(WebSplash(sx, sy, maxAge = 0.75f, maxRadius = radius))
    }
}

/**
 * Spider-Hero Mascot — pure Compose Canvas with real damped pendulum &
 * ballistic free-flight web-swinging physics, radial web-splash bursts,
 * dynamic limb orientation, and zero recompositions per frame.
 */
@Composable
fun SpiderHeroMascot(
    mood: MascotMood,
    modifier: Modifier = Modifier,
    darkBackdrop: Boolean = false,
) {
    val physics = remember { SpiderPhysicsState() }
    val frameTick = remember { mutableLongStateOf(0L) }
    val webLineColor = if (darkBackdrop) HeroWebLight else HeroWebDark

    // Pre-allocated Path objects (zero GC churn during 60/120fps draw)
    val webPath = remember { Path() }
    val eyePath = remember { Path() }
    val splashPath = remember { Path() }

    LaunchedEffect(mood) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { now ->
                if (lastNanos != 0L) {
                    val dt = (now - lastNanos) / 1_000_000_000f
                    physics.step(dt, mood)
                    frameTick.longValue = now
                }
                lastNanos = now
            }
        }
    }

    Canvas(modifier = modifier) {
        // Read frameTick inside draw scope ONLY -> 0 Compose recompositions per frame
        val unusedTick = frameTick.longValue
        @Suppress("UNUSED_EXPRESSION")
        unusedTick

        val w = size.width
        val h = size.height
        if (w <= 1f || h <= 1f) return@Canvas

        if (!physics.initialized || abs(physics.width - w) > 2f || abs(physics.height - h) > 2f) {
            physics.configureForMood(mood, w, h)
        }

        val heroUnit = (h * (if (mood == MascotMood.PARENT_LOCK) 0.56f else 0.52f))
            .coerceIn(50.dp.toPx(), 96.dp.toPx()) / 100f

        // 1. Draw radial web-splash bursts behind/at anchor points
        for (i in physics.splashes.indices) {
            drawWebSplash(physics.splashes[i], webLineColor, splashPath)
        }

        // 2. Draw subtle corner anchor silk thread in EMPTY mood pointing top-left
        if (mood == MascotMood.EMPTY) {
            val arrowColor = Color(0xFF1D4ED8)
            drawLine(
                color = arrowColor.copy(alpha = 0.72f),
                start = Offset(w * 0.24f, h * 0.34f),
                end = Offset(w * 0.08f, h * 0.14f),
                strokeWidth = 3f,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = arrowColor,
                start = Offset(w * 0.08f, h * 0.14f),
                end = Offset(w * 0.14f, h * 0.15f),
                strokeWidth = 3f,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = arrowColor,
                start = Offset(w * 0.08f, h * 0.14f),
                end = Offset(w * 0.09f, h * 0.22f),
                strokeWidth = 3f,
                cap = StrokeCap.Round,
            )
        }

        // 3. Compute body orientation & exact wrist coordinate so web always starts at the hand!
        val isUpsideDown = mood == MascotMood.PARENT_LOCK
        val thetaDeg = (physics.theta * 180f / PI.toFloat())
        val bodyRotDeg = if (isUpsideDown) {
            180f - thetaDeg * 0.55f
        } else {
            (-thetaDeg * 0.72f + (physics.vx * 0.03f).coerceIn(-18f, 18f))
        }

        val activeAnchorX = if (physics.phase == SwingPhase.FLIGHT) physics.targetAnchorX else physics.anchorX
        val activeAnchorY = if (physics.phase == SwingPhase.FLIGHT) physics.targetAnchorY else physics.anchorY

        // World vector from hero center to active anchor (used to aim shooting arm directly at web)
        val toAnchorAngleRad = atan2(activeAnchorY - physics.y, activeAnchorX - physics.x)
        val wristDist = 34f * heroUnit
        val wristWorldX = if (isUpsideDown) physics.x else physics.x + cos(toAnchorAngleRad) * wristDist
        val wristWorldY = if (isUpsideDown) physics.y - 36f * heroUnit else physics.y + sin(toAnchorAngleRad) * wristDist

        // 4. Draw taut silk web line (or shooting growing web during FLIGHT)
        if (physics.phase == SwingPhase.FLIGHT) {
            val endX = wristWorldX + (activeAnchorX - wristWorldX) * physics.shootProgress
            val endY = wristWorldY + (activeAnchorY - wristWorldY) * physics.shootProgress
            drawLine(
                color = webLineColor.copy(alpha = 0.92f),
                start = Offset(wristWorldX, wristWorldY),
                end = Offset(endX, endY),
                strokeWidth = 2.4.dp.toPx(),
                cap = StrokeCap.Round,
            )
        } else {
            val midX = (wristWorldX + activeAnchorX) * 0.5f + sin(physics.time * 10f) * 1.4f
            val midY = (wristWorldY + activeAnchorY) * 0.5f
            webPath.reset()
            webPath.moveTo(wristWorldX, wristWorldY)
            webPath.quadraticTo(midX, midY, activeAnchorX, activeAnchorY)
            drawPath(
                path = webPath,
                color = webLineColor.copy(alpha = if (darkBackdrop) 0.92f else 0.85f),
                style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round),
            )
            // Tiny web anchor knot
            drawCircle(
                color = webLineColor.copy(alpha = 0.85f),
                radius = 3.5.dp.toPx(),
                center = Offset(activeAnchorX, activeAnchorY + 2.dp.toPx()),
            )
        }

        // 5. Draw the Spider-Hero body rotated along the pendulum tangent
        val localShootAngleDeg = (toAnchorAngleRad * 180f / PI.toFloat()) - bodyRotDeg
        val speedNorm = (abs(physics.omega) / 2.6f).coerceIn(0f, 1f)
        val isBlinking = physics.blinkTimer > 3.30f && physics.blinkTimer < 3.48f

        withTransform({
            translate(left = physics.x, top = physics.y)
            rotate(degrees = bodyRotDeg, pivot = Offset.Zero)
        }) {
            drawSpiderHeroCharacter(
                u = heroUnit,
                mood = mood,
                isUpsideDown = isUpsideDown,
                shootAngleLocalDeg = localShootAngleDeg,
                speedNorm = speedNorm,
                isBlinking = isBlinking,
                swingDir = if (physics.vx >= 0f) 1f else -1f,
                eyePath = eyePath,
            )
        }
    }
}

private fun DrawScope.drawWebSplash(
    splash: WebSplash,
    color: Color,
    path: Path,
) {
    val p = (splash.age / splash.maxAge).coerceIn(0f, 1f)
    val eased = if (p < 0.01f) 0.62f else (1f - (1f - p) * (1f - p))
    val alpha = if (p < 0.01f) 0.82f else (1f - p) * 0.85f
    val r = 6f + splash.maxRadius * eased

    // 8 radial silk spokes
    for (k in 0 until 8) {
        val ang = k * (PI.toFloat() / 4f)
        val ex = splash.x + cos(ang) * r
        val ey = splash.y + sin(ang) * r
        drawLine(
            color = color.copy(alpha = alpha),
            start = Offset(splash.x, splash.y),
            end = Offset(ex, ey),
            strokeWidth = 1.8.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }

    // Two concentric scalloped spider-web rings
    for (ringScale in listOf(0.45f, 0.82f)) {
        val rr = r * ringScale
        path.reset()
        for (k in 0..8) {
            val ang = (k % 8) * (PI.toFloat() / 4f)
            val px = splash.x + cos(ang) * rr
            val py = splash.y + sin(ang) * rr
            if (k == 0) path.moveTo(px, py) else {
                val midAng = ang - (PI.toFloat() / 8f)
                val cx = splash.x + cos(midAng) * (rr * 0.78f)
                val cy = splash.y + sin(midAng) * (rr * 0.78f)
                path.quadraticTo(cx, cy, px, py)
            }
        }
        drawPath(
            path = path,
            color = color.copy(alpha = alpha * 0.88f),
            style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}

private fun DrawScope.drawSpiderHeroCharacter(
    u: Float,
    mood: MascotMood,
    isUpsideDown: Boolean,
    shootAngleLocalDeg: Float,
    speedNorm: Float,
    isBlinking: Boolean,
    swingDir: Float,
    eyePath: Path,
) {
    // Dynamic leg tuck during fast swings (classic agile Spider-Hero silhouette!)
    val leadLegDeg = -28f - speedNorm * 22f * swingDir
    val trailLegDeg = 22f - speedNorm * 16f * swingDir

    // --- Back (trailing) leg ---
    withTransform({
        rotate(degrees = trailLegDeg, pivot = Offset(-8f * u, 24f * u))
    }) {
        drawRoundRect(
            color = HeroBlueDark,
            topLeft = Offset(-15f * u, 20f * u),
            size = Size(13f * u, 22f * u),
            cornerRadius = CornerRadius(6f * u, 6f * u),
        )
        drawRoundRect(
            color = HeroRed,
            topLeft = Offset(-16f * u, 34f * u),
            size = Size(15f * u, 13f * u),
            cornerRadius = CornerRadius(6f * u, 6f * u),
        )
    }

    // --- Front (leading) leg ---
    withTransform({
        rotate(degrees = leadLegDeg, pivot = Offset(8f * u, 24f * u))
    }) {
        drawRoundRect(
            color = HeroBlue,
            topLeft = Offset(2f * u, 20f * u),
            size = Size(13f * u, 22f * u),
            cornerRadius = CornerRadius(6f * u, 6f * u),
        )
        drawRoundRect(
            color = HeroRed,
            topLeft = Offset(1f * u, 34f * u),
            size = Size(15f * u, 13f * u),
            cornerRadius = CornerRadius(6f * u, 6f * u),
        )
    }

    // --- Free balance arm ---
    val freeArmDeg = if (mood == MascotMood.CANCELED) -125f else (42f + speedNorm * 25f) * -swingDir
    withTransform({
        rotate(degrees = freeArmDeg, pivot = Offset(-16f * u, 6f * u))
    }) {
        drawRoundRect(
            color = HeroBlue,
            topLeft = Offset(-22f * u, 2f * u),
            size = Size(12f * u, 24f * u),
            cornerRadius = CornerRadius(6f * u, 6f * u),
        )
        drawCircle(
            color = HeroRed,
            radius = 7f * u,
            center = Offset(-16f * u, 26f * u),
        )
    }

    // --- Shooting arm aimed STRICTLY toward the active web anchor ---
    if (!isUpsideDown) {
        withTransform({
            rotate(degrees = shootAngleLocalDeg - 90f, pivot = Offset(0f, 4f * u))
        }) {
            drawRoundRect(
                color = HeroBlue,
                topLeft = Offset(-6f * u, 0f),
                size = Size(12f * u, 28f * u),
                cornerRadius = CornerRadius(6f * u, 6f * u),
            )
            drawCircle(
                color = HeroRed,
                radius = 7.2f * u,
                center = Offset(0f, 30f * u),
            )
        }
    }

    // --- Compact Hero Torso ---
    drawRoundRect(
        color = HeroBlue,
        topLeft = Offset(-18f * u, 0f),
        size = Size(36f * u, 30f * u),
        cornerRadius = CornerRadius(12f * u, 12f * u),
    )
    drawRoundRect(
        color = HeroRed,
        topLeft = Offset(-11f * u, 0f),
        size = Size(22f * u, 28f * u),
        cornerRadius = CornerRadius(9f * u, 9f * u),
    )
    // Tiny cute spider emblem on chest
    drawOval(
        color = HeroInk,
        topLeft = Offset(-3.2f * u, 11f * u),
        size = Size(6.4f * u, 8.2f * u),
    )
    drawLine(HeroInk, Offset(-8f * u, 12f * u), Offset(8f * u, 18f * u), strokeWidth = 1.6f * u, cap = StrokeCap.Round)
    drawLine(HeroInk, Offset(-8f * u, 18f * u), Offset(8f * u, 12f * u), strokeWidth = 1.6f * u, cap = StrokeCap.Round)

    // --- Big Cute Rounded Head / Mask ---
    drawCircle(
        color = HeroRed,
        radius = 27f * u,
        center = Offset(0f, -18f * u),
    )
    // Subtle dark mask outline
    drawCircle(
        color = HeroRedDark,
        radius = 27f * u,
        center = Offset(0f, -18f * u),
        style = Stroke(width = 2.6f * u),
    )
    // Signature web-grid lines across mask
    val webGridColor = HeroRedDark.copy(alpha = 0.55f)
    drawLine(webGridColor, Offset(0f, -45f * u), Offset(0f, 8f * u), strokeWidth = 1.6f * u)
    drawLine(webGridColor, Offset(-24f * u, -29f * u), Offset(24f * u, -7f * u), strokeWidth = 1.5f * u)
    drawLine(webGridColor, Offset(24f * u, -29f * u), Offset(-24f * u, -7f * u), strokeWidth = 1.5f * u)
    drawArc(
        color = webGridColor,
        startAngle = 200f,
        sweepAngle = 140f,
        useCenter = false,
        topLeft = Offset(-20f * u, -34f * u),
        size = Size(40f * u, 28f * u),
        style = Stroke(width = 1.4f * u),
    )

    // Soft mask top shine
    drawOval(
        color = Color.White.copy(alpha = 0.25f),
        topLeft = Offset(-13f * u, -41f * u),
        size = Size(16f * u, 6.5f * u),
    )

    // --- Expressive White Hero Mask Eyes ---
    if (mood == MascotMood.CALLING || mood == MascotMood.CANCELED) {
        // Joyful squinting ^ ^ hero eyes
        for (sign in listOf(-1f, 1f)) {
            drawArc(
                color = HeroWebLight,
                startAngle = 205f,
                sweepAngle = 130f,
                useCenter = false,
                topLeft = Offset(sign * 10.5f * u - 8.5f * u, -23f * u),
                size = Size(17f * u, 13f * u),
                style = Stroke(width = 5.2f * u, cap = StrokeCap.Round),
            )
            drawArc(
                color = HeroInk,
                startAngle = 205f,
                sweepAngle = 130f,
                useCenter = false,
                topLeft = Offset(sign * 10.5f * u - 8.5f * u, -23f * u),
                size = Size(17f * u, 13f * u),
                style = Stroke(width = 2.0f * u, cap = StrokeCap.Round),
            )
        }
    } else if (isBlinking) {
        for (sign in listOf(-1f, 1f)) {
            drawLine(
                color = HeroInk,
                start = Offset(sign * 10.5f * u - 7f * u, -16f * u),
                end = Offset(sign * 10.5f * u + 7f * u, -16f * u),
                strokeWidth = 3.2f * u,
                cap = StrokeCap.Round,
            )
        }
    } else {
        // Iconic bold teardrop mask eyes with crisp black rim
        val eyeHeightSquint = if (mood == MascotMood.PARENT_LOCK || mood == MascotMood.EXCITED_COUNTDOWN) 0.86f else 1f
        for (sign in listOf(-1f, 1f)) {
            eyePath.reset()
            eyePath.moveTo(sign * 3.5f * u, -13f * u)
            eyePath.quadraticTo(sign * 10f * u, -29f * u * eyeHeightSquint, sign * 20.5f * u, -26f * u * eyeHeightSquint)
            eyePath.quadraticTo(sign * 19.5f * u, -10f * u, sign * 3.5f * u, -13f * u)
            eyePath.close()

            drawPath(path = eyePath, color = HeroWebLight)
            drawPath(
                path = eyePath,
                color = HeroInk,
                style = Stroke(width = 2.8f * u, join = StrokeJoin.Round),
            )
        }
    }
}
