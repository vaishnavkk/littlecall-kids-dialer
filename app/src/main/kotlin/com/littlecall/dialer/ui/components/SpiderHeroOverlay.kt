package com.littlecall.dialer.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tanh
import kotlin.random.Random

private val OverlayWebColor = Color(0xFF64748B)

internal class OverlayWebSplash(
    var x: Float,
    var y: Float,
    var age: Float = 0f,
    var maxAge: Float = 0.82f,
    var maxRadius: Float = 52f,
)

/**
 * Smooth C1 soft-knee cap for angular velocity so reversals and flings never spike.
 * Linear up to [knee], then smoothly saturates toward ±[limit].
 */
private fun softKneeCap(value: Float, limit: Float = 3.2f, knee: Float = 2.2f): Float {
    val magnitude = abs(value)
    if (magnitude <= knee) return value
    val sign = if (value >= 0f) 1f else -1f
    val span = (limit - knee).coerceAtLeast(0.01f)
    return sign * (knee + span * tanh((magnitude - knee) / span))
}

/**
 * Root-level anti-gravity damped Hooke-spring pendulum controller for the Spider-Hero.
 * - Fixed delta clamp (<= 0.032s)
 * - Exponential angular damping (~0.92 equivalent per 0.15s) + soft-knee omega cap (±3.2 rad/s)
 * - Damped Hooke spring (stiffness = 18f, radialDamping = 6f)
 * - Blended anchor transitions on re-grapple so momentum carries over with zero jumps
 * - Exact shoulder -> wrist IK so the silk web attaches strictly from anchorOffset to wristOffset
 * - Phase-lagged trailing rotation on torso and legs for a natural pendulum arc
 */
@Stable
class AntiGravityHeroController {
    internal var rootW = 0f
    internal var rootH = 0f
    internal var rootOrigin = Offset.Zero
    internal var ceilingY = 120f
    internal var initialized = false

    // Hero torso/shoulder reference center in root-overlay local coords
    internal var pos = Offset.Zero
    internal var velocity = Offset(110f, 18f)

    // Smoothly blended web anchor and rest length
    internal var anchor = Offset.Zero
    internal var targetAnchor = Offset.Zero
    internal var restLength = 240f
    internal var targetRestLength = 240f

    internal var webAttached = true
    internal var isDragging = false

    // Secondary phase-lagged body orientation (degrees)
    internal var bodyAngleDeg = 0f
    internal var legLagDeg = 0f
    internal var shoulderSide = 1f // smoothly tracks which shoulder faces anchor (-1..+1)

    internal var time = 0f
    internal var grappleTimer = 0f
    internal var blinkTimer = 0f
    internal val splashes = ArrayList<OverlayWebSplash>(6)

    // Exact computed world joints for wrist-to-anchor rendering
    internal var shoulderWorld = Offset.Zero
    internal var wristWorld = Offset.Zero
    internal var shootRad = (-PI / 2.0).toFloat()

    internal val frameTick = mutableLongStateOf(0L)

    fun setRootBounds(width: Float, height: Float, originInRoot: Offset) {
        val wasUninitialized = !initialized
        rootW = width
        rootH = height
        rootOrigin = originInRoot
        if (wasUninitialized && width > 1f && height > 1f) {
            val startAnchorY = ceilingY.coerceIn(24f, height * 0.25f)
            anchor = Offset(width * 0.68f, startAnchorY)
            targetAnchor = anchor
            restLength = (height * 0.14f).coerceIn(180f, 320f)
            targetRestLength = restLength
            pos = Offset(width * 0.78f, startAnchorY + restLength * 0.88f)
            velocity = Offset(-95f, 15f)
            shoulderSide = -1f
            webAttached = true
            initialized = true
            addSplash(anchor.x, anchor.y, 48f)
            updateArmKinematics(heroUnit = (height * 0.04f).coerceIn(1.6f, 3.0f))
        }
    }

    fun setCeilingYInRoot(yInRoot: Float) {
        val localY = (yInRoot - rootOrigin.y).coerceAtLeast(24f)
        val shifted = abs(localY - ceilingY) > 2f
        ceilingY = localY
        if (!initialized) return
        if (shifted && time < 0.05f) {
            anchor = Offset(anchor.x, localY)
            targetAnchor = Offset(targetAnchor.x, localY)
            pos = Offset(pos.x, localY + restLength * 0.85f)
            splashes.firstOrNull()?.let { s -> s.x = anchor.x; s.y = anchor.y }
        } else if (targetAnchor.y < localY) {
            targetAnchor = Offset(targetAnchor.x, localY)
            if (anchor.y < localY) anchor = Offset(anchor.x, localY)
        }
    }

    fun shootWebToInRoot(targetInRoot: Offset) {
        if (!initialized) return
        val localTarget = targetInRoot - rootOrigin
        val clamped = Offset(
            localTarget.x.coerceIn(36f, (rootW - 36f).coerceAtLeast(36f)),
            localTarget.y.coerceIn(ceilingY, (rootH - 48f).coerceAtLeast(ceilingY)),
        )
        // Smoothly blend anchor rather than snapping so momentum carries over
        targetAnchor = clamped
        targetRestLength = (hypot(clamped.x - pos.x, clamped.y - pos.y) * 0.72f).coerceIn(150f, 340f)
        webAttached = true
        grappleTimer = 0f
        addSplash(clamped.x, clamped.y, 54f)

        // Gentle velocity impulse along the new web direction (no hard velocity overwrite)
        val dx = clamped.x - pos.x
        val dy = clamped.y - pos.y
        val dist = hypot(dx, dy).coerceAtLeast(1f)
        velocity = Offset(
            (velocity.x + (dx / dist) * 180f).coerceIn(-680f, 680f),
            (velocity.y + (dy / dist) * 180f).coerceIn(-680f, 680f),
        )
    }

    internal fun step(dtRaw: Float, heroUnit: Float) {
        if (!initialized || rootW <= 1f || rootH <= 1f) return
        val dt = dtRaw.coerceIn(0.001f, 0.032f)
        time += dt
        blinkTimer = (blinkTimer + dt) % 3.8f

        var i = splashes.lastIndex
        while (i >= 0) {
            val s = splashes[i]
            s.age += dt
            if (s.age >= s.maxAge) splashes.removeAt(i)
            i--
        }

        if (!isDragging) {
            // Smoothly blend anchor & rest length during re-grapple transitions
            val anchorBlend = 1f - exp(-7.5f * dt)
            anchor = Offset(
                anchor.x + (targetAnchor.x - anchor.x) * anchorBlend,
                anchor.y + (targetAnchor.y - anchor.y) * anchorBlend,
            )
            restLength += (targetRestLength - restLength) * (1f - exp(-5.0f * dt))

            // Anti-gravity external forces: gentle buoyancy + subtle breeze so arcs stay lively
            val netGravityY = 190f // light anti-gravity pendulum pull (vs 980 Earth gravity)
            val breezeX = sin(time * 0.92f) * 78f + cos(time * 0.43f) * 32f
            val breezeY = sin(time * 1.15f) * 28f

            var fx = breezeX
            var fy = netGravityY + breezeY

            if (webAttached) {
                val dx = pos.x - anchor.x
                val dy = pos.y - anchor.y
                val r = hypot(dx, dy).coerceAtLeast(1f)
                val ux = dx / r
                val uy = dy / r
                // Perpendicular tangential unit vector
                val tx = -uy
                val ty = ux

                val vr = velocity.x * ux + velocity.y * uy
                val vt = velocity.x * tx + velocity.y * ty

                // Damped Hooke spring (stiffness = 18f, radialDamping = 6f)
                val stiffness = 18f
                val radialDamping = 6f
                val stretch = r - restLength
                val radialAcc = -stiffness * stretch - radialDamping * vr

                // Tangential external acceleration -> angular velocity with exponential damping & soft knee
                val rEff = r.coerceAtLeast(130f)
                val extTangentialAcc = fx * tx + fy * ty
                val angDampFactor = 0.92f.pow(dt * 8f) // smooth ~0.92 exponential easing
                val nextOmega = softKneeCap(
                    value = (vt / rEff + (extTangentialAcc / rEff) * dt) * angDampFactor,
                    limit = 3.2f,
                    knee = 2.2f,
                )

                val nextVr = vr + radialAcc * dt
                val nextVt = nextOmega * rEff

                velocity = Offset(
                    ux * nextVr + tx * nextVt,
                    uy * nextVr + ty * nextVt,
                )
            } else {
                val airDamp = 0.92f.pow(dt * 6f)
                velocity = Offset(
                    (velocity.x + fx * dt) * airDamp,
                    (velocity.y + (fy - 90f) * dt) * airDamp,
                )
            }

            // Integrate position
            pos = Offset(pos.x + velocity.x * dt, pos.y + velocity.y * dt)

            // Soft cushioned bounds inside visible workspace below the top bar
            val padX = 64f
            val minY = ceilingY + 56f
            val maxY = (rootH - 96f).coerceAtLeast(minY + 40f)
            if (pos.x < padX) {
                pos = Offset(padX, pos.y)
                velocity = Offset(-velocity.x * 0.62f, velocity.y)
            } else if (pos.x > rootW - padX) {
                pos = Offset(rootW - padX, pos.y)
                velocity = Offset(-velocity.x * 0.62f, velocity.y)
            }
            if (pos.y < minY) {
                pos = Offset(pos.x, minY)
                velocity = Offset(velocity.x, -velocity.y * 0.55f)
            } else if (pos.y > maxY) {
                pos = Offset(pos.x, maxY)
                velocity = Offset(velocity.x, -velocity.y * 0.55f)
            }

            // Gentle periodic re-grapple along the top ceiling bar
            grappleTimer += dt
            if (grappleTimer > 4.2f) {
                grappleTimer = 0f
                val fraction = when (Random.nextInt(3)) {
                    0 -> 0.22f
                    1 -> 0.52f
                    else -> 0.80f
                }
                val nextAnchor = Offset(rootW * fraction, ceilingY)
                targetAnchor = nextAnchor
                targetRestLength = (190f + Random.nextFloat() * 145f).coerceAtMost(rootH * 0.34f)
                webAttached = true
                addSplash(nextAnchor.x, nextAnchor.y, 50f)
            }
        }

        // Smooth shoulder-side selection so the shooting arm stays clear of the mask
        val targetSide = if (anchor.x >= pos.x) 1f else -1f
        shoulderSide += (targetSide - shoulderSide) * (1f - exp(-7.0f * dt))

        // Phase-lagged pendulum rotation on torso & slower trailing rotation on legs
        val dxToHero = pos.x - anchor.x
        val dyToHero = (pos.y - anchor.y).coerceAtLeast(24f)
        val pendulumDeg = Math.toDegrees(atan2(dxToHero.toDouble(), dyToHero.toDouble())).toFloat()
        val bodyTargetDeg = (-pendulumDeg * 0.62f + velocity.x * 0.024f).coerceIn(-36f, 36f)
        bodyAngleDeg += (bodyTargetDeg - bodyAngleDeg) * (1f - exp(-5.8f * dt))
        legLagDeg += (bodyAngleDeg - legLagDeg) * (1f - exp(-3.4f * dt))

        updateArmKinematics(heroUnit)
    }

    internal fun updateArmKinematics(heroUnit: Float) {
        val angleRad = Math.toRadians(bodyAngleDeg.toDouble()).toFloat()
        val cosA = cos(angleRad)
        val sinA = sin(angleRad)

        // Shooting shoulder pivot in hero-local coords (x = +/-18u, y = 4u so arm stays clear of mask)
        val slx = shoulderSide * 18f * heroUnit
        val sly = 4f * heroUnit
        shoulderWorld = Offset(
            pos.x + slx * cosA - sly * sinA,
            pos.y + slx * sinA + sly * cosA,
        )

        // Aim shooting arm strictly along vector from shoulderWorld to anchor
        shootRad = atan2(anchor.y - shoulderWorld.y, anchor.x - shoulderWorld.x)
        val armLen = 58f * heroUnit
        wristWorld = Offset(
            shoulderWorld.x + cos(shootRad) * armLen,
            shoulderWorld.y + sin(shootRad) * armLen,
        )
    }

    internal fun onDragStart() {
        isDragging = true
        webAttached = false
    }

    internal fun onDrag(dragAmount: Offset, heroUnit: Float) {
        val minY = ceilingY + 32f
        val maxY = (rootH - 64f).coerceAtLeast(minY + 32f)
        pos = Offset(
            (pos.x + dragAmount.x).coerceIn(48f, (rootW - 48f).coerceAtLeast(48f)),
            (pos.y + dragAmount.y).coerceIn(minY, maxY),
        )
        velocity = Offset(
            (dragAmount.x * 20f).coerceIn(-760f, 760f),
            (dragAmount.y * 20f).coerceIn(-760f, 760f),
        )
        updateArmKinematics(heroUnit)
    }

    internal fun onDragEnd() {
        isDragging = false
        webAttached = true
        val nextAnchor = Offset(
            pos.x.coerceIn(48f, (rootW - 48f).coerceAtLeast(48f)),
            ceilingY,
        )
        targetAnchor = nextAnchor
        targetRestLength = (pos.y - ceilingY).coerceIn(150f, 440f)
        grappleTimer = 0f
        addSplash(nextAnchor.x, nextAnchor.y, 56f)
    }

    internal fun addSplash(sx: Float, sy: Float, maxRadius: Float) {
        if (splashes.size >= 6) splashes.removeAt(0)
        splashes.add(OverlayWebSplash(sx, sy, maxRadius = maxRadius))
    }
}

@Composable
fun rememberAntiGravityHeroController(): AntiGravityHeroController =
    remember { AntiGravityHeroController() }

/**
 * Unclipped root-level overlay rendering the radial web splashes, the exact
 * anchor-to-wrist silk web line, the wrist/shoulder-pivoted Spider-Hero, and a
 * minimal drag handle that lets taps pass through cleanly to underlying cards.
 */
@Composable
fun SpiderHeroOverlay(
    controller: AntiGravityHeroController,
    mood: MascotMood,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val hitSizeDp = 96.dp
    val hitSizePx = with(density) { hitSizeDp.toPx() }
    val heroUnit = with(density) { 86.dp.toPx() } / 100f

    val splashPath = remember { Path() }
    val webPath = remember { Path() }
    val eyePath = remember { Path() }

    LaunchedEffect(controller, heroUnit) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { now ->
                if (lastNanos != 0L) {
                    val dt = (now - lastNanos) / 1_000_000_000f
                    controller.step(dt, heroUnit)
                    controller.frameTick.longValue = now
                } else {
                    controller.updateArmKinematics(heroUnit)
                }
                lastNanos = now
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Non-interactive unclipped full-screen web & hero Canvas (100% tap pass-through)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val unusedTick = controller.frameTick.longValue
            @Suppress("UNUSED_EXPRESSION")
            unusedTick

            if (!controller.initialized) return@Canvas

            // Ensure joint positions stay exact even on static first-frame preview renders
            controller.updateArmKinematics(heroUnit)

            // 1. Radial scalloped web splashes at anchor points
            for (i in controller.splashes.indices) {
                drawOverlayWebSplash(controller.splashes[i], OverlayWebColor, splashPath)
            }

            // 2. Silk web line strictly from anchorOffset to wristOffset
            if (controller.webAttached) {
                val ax = controller.anchor.x
                val ay = controller.anchor.y
                val wx = controller.wristWorld.x
                val wy = controller.wristWorld.y
                val sag = sin(controller.time * 7.5f) * 1.4f
                webPath.reset()
                webPath.moveTo(ax, ay)
                webPath.quadraticTo((ax + wx) * 0.5f + sag, (ay + wy) * 0.5f, wx, wy)
                drawPath(
                    path = webPath,
                    color = OverlayWebColor.copy(alpha = 0.78f),
                    style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round),
                )
                drawCircle(
                    color = OverlayWebColor.copy(alpha = 0.90f),
                    radius = 3.5.dp.toPx(),
                    center = controller.anchor,
                )
            }

            // 3. Shooting arm rendered BEHIND head/mask so it never crosses over the eyes
            val speedNorm = (hypot(controller.velocity.x, controller.velocity.y) / 480f).coerceIn(0f, 1f)
            val isBlinking = controller.blinkTimer > 3.50f && controller.blinkTimer < 3.68f
            val armLen = 58f * heroUnit
            val shootDeg = Math.toDegrees(controller.shootRad.toDouble()).toFloat()
            withTransform({
                translate(left = controller.shoulderWorld.x, top = controller.shoulderWorld.y)
                rotate(degrees = shootDeg - 90f, pivot = Offset.Zero)
            }) {
                drawRoundRect(
                    color = Color(0xFF1D4ED8),
                    topLeft = Offset(-5.8f * heroUnit, -2f * heroUnit),
                    size = Size(11.6f * heroUnit, armLen + 2f * heroUnit),
                    cornerRadius = CornerRadius(5.8f * heroUnit),
                )
                // Gloved wrist & hand centered precisely at wristWorld
                drawCircle(
                    color = Color(0xFFE63946),
                    radius = 7.2f * heroUnit,
                    center = Offset(0f, armLen),
                )
                drawCircle(
                    color = Color(0xFFB71C1C),
                    radius = 7.2f * heroUnit,
                    center = Offset(0f, armLen),
                    style = Stroke(width = 1.6f * heroUnit),
                )
            }

            // 4. Draw hero torso/legs/head with phase-lagged trailing rotation
            val legRelativeDeg = (controller.legLagDeg - controller.bodyAngleDeg) * 2.2f
            withTransform({
                translate(left = controller.pos.x, top = controller.pos.y)
                rotate(degrees = controller.bodyAngleDeg, pivot = Offset.Zero)
            }) {
                drawHeroBodyAndHead(
                    u = heroUnit,
                    mood = mood,
                    shoulderSide = controller.shoulderSide,
                    legRelativeDeg = legRelativeDeg,
                    speedNorm = speedNorm,
                    isBlinking = isBlinking,
                    swingDir = if (controller.velocity.x >= 0f) 1f else -1f,
                    eyePath = eyePath,
                )
            }
        }

        // Minimal drag handle following the hero; passes taps through before drag slop
        Box(
            modifier = Modifier
                .offset {
                    val unusedTick = controller.frameTick.longValue
                    @Suppress("UNUSED_EXPRESSION")
                    unusedTick
                    IntOffset(
                        (controller.pos.x - hitSizePx / 2f).roundToInt(),
                        (controller.pos.y - hitSizePx / 2f).roundToInt(),
                    )
                }
                .size(hitSizeDp)
                .pointerInput(controller, heroUnit) {
                    detectDragGestures(
                        onDragStart = { controller.onDragStart() },
                        onDragEnd = { controller.onDragEnd() },
                        onDragCancel = { controller.onDragEnd() },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            controller.onDrag(dragAmount, heroUnit)
                        },
                    )
                },
        )
    }
}

private fun DrawScope.drawOverlayWebSplash(
    splash: OverlayWebSplash,
    color: Color,
    path: Path,
) {
    val p = (splash.age / splash.maxAge).coerceIn(0f, 1f)
    val eased = if (p < 0.01f) 0.6f else (1f - (1f - p) * (1f - p))
    val alpha = if (p < 0.01f) 0.72f else (1f - p) * 0.78f
    val r = 6f + splash.maxRadius * eased

    for (k in 0 until 8) {
        val ang = k * (PI.toFloat() / 4f)
        drawLine(
            color = color.copy(alpha = alpha),
            start = Offset(splash.x, splash.y),
            end = Offset(splash.x + cos(ang) * r, splash.y + sin(ang) * r),
            strokeWidth = 1.6.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }

    for (ringScale in listOf(0.45f, 0.82f)) {
        val rr = r * ringScale
        path.reset()
        for (k in 0..8) {
            val ang = (k % 8) * (PI.toFloat() / 4f)
            val px = splash.x + cos(ang) * rr
            val py = splash.y + sin(ang) * rr
            if (k == 0) path.moveTo(px, py) else {
                val midAng = ang - (PI.toFloat() / 8f)
                path.quadraticTo(
                    splash.x + cos(midAng) * (rr * 0.78f),
                    splash.y + sin(midAng) * (rr * 0.78f),
                    px,
                    py,
                )
            }
        }
        drawPath(
            path = path,
            color = color.copy(alpha = alpha * 0.82f),
            style = Stroke(width = 1.3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}

private fun DrawScope.drawHeroBodyAndHead(
    u: Float,
    mood: MascotMood,
    shoulderSide: Float,
    legRelativeDeg: Float,
    speedNorm: Float,
    isBlinking: Boolean,
    swingDir: Float,
    eyePath: Path,
) {
    val red = Color(0xFFE63946)
    val redDark = Color(0xFFB71C1C)
    val blue = Color(0xFF1D4ED8)
    val blueDark = Color(0xFF1E3A8A)
    val ink = Color(0xFF18181B)

    val leadLegDeg = (-18f - speedNorm * 22f * swingDir + legRelativeDeg).coerceIn(-56f, 56f)
    val trailLegDeg = (16f - speedNorm * 16f * swingDir + legRelativeDeg * 1.15f).coerceIn(-56f, 56f)

    // Back leg (phase-lagged trailing swing)
    withTransform({ rotate(trailLegDeg, Offset(-8f * u, 24f * u)) }) {
        drawRoundRect(blueDark, Offset(-15f * u, 20f * u), Size(13f * u, 22f * u), CornerRadius(6f * u))
        drawRoundRect(red, Offset(-16f * u, 34f * u), Size(15f * u, 13f * u), CornerRadius(6f * u))
    }
    // Front leg
    withTransform({ rotate(leadLegDeg, Offset(8f * u, 24f * u)) }) {
        drawRoundRect(blue, Offset(2f * u, 20f * u), Size(13f * u, 22f * u), CornerRadius(6f * u))
        drawRoundRect(red, Offset(1f * u, 34f * u), Size(15f * u, 13f * u), CornerRadius(6f * u))
    }
    // Free arm on opposite side from shooting shoulder
    val freeSide = if (shoulderSide >= 0f) -1f else 1f
    val freeArmDeg = if (mood == MascotMood.CANCELED) {
        freeSide * 125f
    } else {
        (freeSide * (32f + speedNorm * 22f)) + legRelativeDeg * 0.5f
    }
    withTransform({ rotate(freeArmDeg, Offset(freeSide * 14f * u, 5f * u)) }) {
        drawRoundRect(
            blue,
            Offset(freeSide * 14f * u - 5.5f * u, 2f * u),
            Size(11f * u, 23f * u),
            CornerRadius(5.5f * u),
        )
        drawCircle(red, 6.8f * u, Offset(freeSide * 14f * u, 25f * u))
    }

    // Torso
    drawRoundRect(blue, Offset(-18f * u, 0f), Size(36f * u, 30f * u), CornerRadius(12f * u))
    drawRoundRect(red, Offset(-11f * u, 0f), Size(22f * u, 28f * u), CornerRadius(9f * u))
    drawOval(ink, Offset(-3.2f * u, 11f * u), Size(6.4f * u, 8.2f * u))
    drawLine(ink, Offset(-8f * u, 12f * u), Offset(8f * u, 18f * u), 1.6f * u, StrokeCap.Round)
    drawLine(ink, Offset(-8f * u, 18f * u), Offset(8f * u, 12f * u), 1.6f * u, StrokeCap.Round)

    // Mask / Head
    drawCircle(red, 27f * u, Offset(0f, -18f * u))
    drawCircle(redDark, 27f * u, Offset(0f, -18f * u), style = Stroke(2.6f * u))
    val grid = redDark.copy(alpha = 0.55f)
    drawLine(grid, Offset(0f, -45f * u), Offset(0f, 8f * u), 1.6f * u)
    drawLine(grid, Offset(-24f * u, -29f * u), Offset(24f * u, -7f * u), 1.5f * u)
    drawLine(grid, Offset(24f * u, -29f * u), Offset(-24f * u, -7f * u), 1.5f * u)
    drawArc(grid, 200f, 140f, false, Offset(-20f * u, -34f * u), Size(40f * u, 28f * u), style = Stroke(1.4f * u))
    drawOval(Color.White.copy(alpha = 0.25f), Offset(-13f * u, -41f * u), Size(16f * u, 6.5f * u))

    // Eyes
    if (mood == MascotMood.CANCELED) {
        for (sign in listOf(-1f, 1f)) {
            drawArc(
                Color.White,
                205f,
                130f,
                false,
                Offset(sign * 10.5f * u - 8.5f * u, -23f * u),
                Size(17f * u, 13f * u),
                style = Stroke(5.2f * u, cap = StrokeCap.Round),
            )
            drawArc(
                ink,
                205f,
                130f,
                false,
                Offset(sign * 10.5f * u - 8.5f * u, -23f * u),
                Size(17f * u, 13f * u),
                style = Stroke(2.0f * u, cap = StrokeCap.Round),
            )
        }
    } else if (isBlinking) {
        for (sign in listOf(-1f, 1f)) {
            drawLine(ink, Offset(sign * 10.5f * u - 7f * u, -16f * u), Offset(sign * 10.5f * u + 7f * u, -16f * u), 3.2f * u, StrokeCap.Round)
        }
    } else {
        for (sign in listOf(-1f, 1f)) {
            eyePath.reset()
            eyePath.moveTo(sign * 3.5f * u, -13f * u)
            eyePath.quadraticTo(sign * 10f * u, -29f * u, sign * 20.5f * u, -26f * u)
            eyePath.quadraticTo(sign * 19.5f * u, -10f * u, sign * 3.5f * u, -13f * u)
            eyePath.close()
            drawPath(eyePath, Color.White)
            drawPath(eyePath, ink, style = Stroke(2.8f * u, join = StrokeJoin.Round))
        }
    }
}
