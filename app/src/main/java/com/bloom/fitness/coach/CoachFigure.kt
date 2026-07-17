package com.bloom.fitness.coach

import androidx.compose.animation.core.InfiniteRepeatableSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

// Segment lengths in figure units (mirrors the JS prototype exactly).
private const val L_TORSO = 0.58f
private const val L_NECK_HEAD = 0.20f
private const val L_HEAD_R = 0.135f
private const val L_SHOULDER = 0.17f
private const val L_UPPER_ARM = 0.27f
private const val L_FORE_ARM = 0.25f
private const val L_HIP = 0.12f
private const val L_THIGH = 0.36f
private const val L_SHIN = 0.36f
private const val L_FOOT = 0.13f

private val SKIN = Color(0xFFE8A98C)
private val LEOTARD = Color(0xFFE86A92)
private val HAIR = Color(0xFF4A2C36)

private data class Joints(
    val p: Offset, val neck: Offset, val head: Offset,
    val lSh: Offset, val rSh: Offset, val lElb: Offset, val lHand: Offset, val rElb: Offset, val rHand: Offset,
    val lHip: Offset, val rHip: Offset, val lKnee: Offset, val lAnk: Offset, val rKnee: Offset, val rAnk: Offset,
    val lToe: Offset, val rToe: Offset
)

private fun dir(deg: Float): Offset {
    val r = Math.toRadians(deg.toDouble())
    return Offset(cos(r).toFloat(), sin(r).toFloat())
}

private fun fk(p: Pose): Joints {
    val root = Offset(p.rootX, p.rootY)
    val td = dir(p.torso)
    val neck = root + td * L_TORSO
    val head = neck + dir(p.head) * L_NECK_HEAD
    val perp = dir(p.torso + 90f)
    val lSh = neck + perp * L_SHOULDER
    val rSh = neck + perp * (-L_SHOULDER)
    val lElb = lSh + dir(p.lUpperArm) * L_UPPER_ARM
    val lHand = lElb + dir(p.lForeArm) * L_FORE_ARM
    val rElb = rSh + dir(p.rUpperArm) * L_UPPER_ARM
    val rHand = rElb + dir(p.rForeArm) * L_FORE_ARM
    val lHip = root + perp * L_HIP
    val rHip = root + perp * (-L_HIP)
    val lKnee = lHip + dir(p.lThigh) * L_THIGH
    val lAnk = lKnee + dir(p.lShin) * L_SHIN
    val rKnee = rHip + dir(p.rThigh) * L_THIGH
    val rAnk = rKnee + dir(p.rShin) * L_SHIN
    val lToe = lAnk + dir(p.lShin + 70f) * L_FOOT
    val rToe = rAnk + dir(p.rShin + 70f) * L_FOOT
    return Joints(root, neck, head, lSh, rSh, lElb, lHand, rElb, rHand, lHip, rHip, lKnee, lAnk, rKnee, rAnk, lToe, rToe)
}

private fun lerpAngle(a: Float, b: Float, t: Float): Float {
    var d = ((b - a + 540f) % 360f) - 180f
    return a + d * t
}

private fun lf(a: Float, b: Float, t: Float): Float = a + (b - a) * t

private fun lerpPose(a: Pose, b: Pose, t: Float): Pose = Pose(
    rootX = lf(a.rootX, b.rootX, t),
    rootY = lf(a.rootY, b.rootY, t),
    torso = lerpAngle(a.torso, b.torso, t),
    head = lerpAngle(a.head, b.head, t),
    lUpperArm = lerpAngle(a.lUpperArm, b.lUpperArm, t),
    lForeArm = lerpAngle(a.lForeArm, b.lForeArm, t),
    rUpperArm = lerpAngle(a.rUpperArm, b.rUpperArm, t),
    rForeArm = lerpAngle(a.rForeArm, b.rForeArm, t),
    lThigh = lerpAngle(a.lThigh, b.lThigh, t),
    lShin = lerpAngle(a.lShin, b.lShin, t),
    rThigh = lerpAngle(a.rThigh, b.rThigh, t),
    rShin = lerpAngle(a.rShin, b.rShin, t),
)

private fun poseAt(frames: List<Pose>, t: Float): Pose =
    if (frames.size < 2) frames.first() else lerpPose(frames[0], frames[1], t)

private fun DrawScope.drawFigure(pose: Pose) {
    val j = fk(pose)
    val pad = size.minDimension * 0.10f
    val scale = min((size.width - 2 * pad) / 1.8f, (size.height - 2 * pad) / 2.05f)
    val cx = size.width / 2f
    val baseY = size.height - pad
    fun t(o: Offset) = Offset(cx + o.x * scale, baseY - o.y * scale)
    val limbW = 0.11f * scale
    val torsoW = 0.20f * scale

    fun limb(a: Offset, b: Offset, color: Color, w: Float) =
        drawLine(color, t(a), t(b), strokeWidth = w, cap = StrokeCap.Round)

    // Hair behind head
    drawCircle(HAIR, radius = L_HEAD_R * 1.25f * scale, center = t(j.head))
    // Legs
    limb(j.lHip, j.lKnee, SKIN, limbW)
    limb(j.lKnee, j.lAnk, SKIN, limbW)
    limb(j.lAnk, j.lToe, SKIN, limbW * 0.9f)
    limb(j.rHip, j.rKnee, SKIN, limbW)
    limb(j.rKnee, j.rAnk, SKIN, limbW)
    limb(j.rAnk, j.rToe, SKIN, limbW * 0.9f)
    // Torso + shorts
    limb(j.p, j.neck, LEOTARD, torsoW)
    limb(j.lHip, j.rHip, LEOTARD, torsoW * 0.9f)
    // Arms
    limb(j.lSh, j.lElb, SKIN, limbW)
    limb(j.lElb, j.lHand, SKIN, limbW)
    limb(j.rSh, j.rElb, SKIN, limbW)
    limb(j.rElb, j.rHand, SKIN, limbW)
    // Head
    drawCircle(SKIN, radius = L_HEAD_R * scale, center = t(j.head))
}

/**
 * The animated coach: draws the figure looping through an exercise animation.
 * When [playing] is false it holds the first frame (used for previews).
 */
@Composable
fun CoachAnimation(
    animKey: String,
    modifier: Modifier = Modifier,
    playing: Boolean = true,
    cycleMillis: Int = 1300,
) {
    val frames = remember(animKey) { CoachAnimations.frames(animKey) }
    val transition = rememberInfiniteTransition(label = "coach")
    val spec: InfiniteRepeatableSpec<Float> =
        infiniteRepeatable(tween(cycleMillis, easing = LinearEasing), RepeatMode.Reverse)
    val phase by transition.animateFloat(0f, 1f, spec, label = "phase")
    val pose = poseAt(frames, if (playing) phase else 0f)
    Canvas(modifier) { drawFigure(pose) }
}
