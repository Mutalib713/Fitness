package com.bloom.fitness.coach

/**
 * A single keyframe for the coach figure. Angles are absolute degrees, measured
 * y-up from the +x axis (down = 270, up = 90, right = 0, left = 180). These
 * numbers were tuned against a rendered preview and match the JS prototype 1:1.
 */
data class Pose(
    val rootX: Float = 0f,
    val rootY: Float = 0.95f,
    val torso: Float = 90f,
    val head: Float = 90f,
    val lUpperArm: Float = 250f,
    val lForeArm: Float = 262f,
    val rUpperArm: Float = 290f,
    val rForeArm: Float = 278f,
    val lThigh: Float = 268f,
    val lShin: Float = 270f,
    val rThigh: Float = 272f,
    val rShin: Float = 270f,
)

/**
 * The library of coach animations, each a list of keyframes that plays as a
 * gentle ping-pong loop (first -> last -> first). Every exercise's `anim` key
 * resolves here, with a couple of aliases and an idle fallback.
 */
object CoachAnimations {

    private fun b(
        rootX: Float = 0f, rootY: Float = 0.95f, torso: Float = 90f, head: Float = 90f,
        lUpperArm: Float = 250f, lForeArm: Float = 262f, rUpperArm: Float = 290f, rForeArm: Float = 278f,
        lThigh: Float = 268f, lShin: Float = 270f, rThigh: Float = 272f, rShin: Float = 270f,
    ) = Pose(rootX, rootY, torso, head, lUpperArm, lForeArm, rUpperArm, rForeArm, lThigh, lShin, rThigh, rShin)

    private val anims: Map<String, List<Pose>> = mapOf(
        "idle" to listOf(b()),

        "squat" to listOf(
            b(rootY = 0.95f),
            b(rootY = 0.60f, torso = 78f, lThigh = 300f, lShin = 210f, rThigh = 300f, rShin = 210f,
                lUpperArm = 20f, lForeArm = 15f, rUpperArm = 20f, rForeArm = 15f),
        ),

        "jumping_jack" to listOf(
            b(lThigh = 272f, lShin = 270f, rThigh = 268f, rShin = 270f,
                lUpperArm = 255f, lForeArm = 258f, rUpperArm = 285f, rForeArm = 282f),
            b(rootY = 0.90f, lThigh = 235f, lShin = 240f, rThigh = 305f, rShin = 300f,
                lUpperArm = 150f, lForeArm = 140f, rUpperArm = 30f, rForeArm = 40f),
        ),

        "high_knees" to listOf(
            b(lThigh = 330f, lShin = 300f, rThigh = 272f, rShin = 270f,
                lUpperArm = 300f, lForeArm = 330f, rUpperArm = 230f, rForeArm = 210f),
            b(lThigh = 268f, lShin = 270f, rThigh = 330f, rShin = 300f,
                lUpperArm = 230f, lForeArm = 210f, rUpperArm = 300f, rForeArm = 330f),
        ),

        "march" to listOf(
            b(lThigh = 300f, lShin = 285f, rThigh = 272f, rShin = 270f,
                lUpperArm = 285f, lForeArm = 300f, rUpperArm = 250f, rForeArm = 235f),
            b(lThigh = 268f, lShin = 270f, rThigh = 300f, rShin = 285f,
                lUpperArm = 250f, lForeArm = 235f, rUpperArm = 285f, rForeArm = 300f),
        ),

        "lunge" to listOf(
            b(rootY = 0.95f),
            b(rootY = 0.72f, torso = 92f, lThigh = 250f, lShin = 200f, rThigh = 315f, rShin = 250f),
        ),

        "glute_bridge" to listOf(
            Pose(0.15f, 0.28f, 178f, 178f, 200f, 195f, 200f, 195f, 320f, 250f, 320f, 250f),
            Pose(0.15f, 0.45f, 200f, 205f, 195f, 190f, 195f, 190f, 305f, 250f, 305f, 250f),
        ),

        "crunch" to listOf(
            Pose(0.1f, 0.28f, 172f, 172f, 150f, 120f, 150f, 120f, 330f, 220f, 330f, 220f),
            Pose(0.1f, 0.28f, 150f, 140f, 130f, 95f, 130f, 95f, 330f, 220f, 330f, 220f),
        ),

        "leg_raise" to listOf(
            Pose(0.15f, 0.30f, 180f, 180f, 205f, 205f, 205f, 205f, 350f, 350f, 350f, 350f),
            Pose(0.15f, 0.30f, 180f, 180f, 205f, 205f, 205f, 205f, 290f, 290f, 290f, 290f),
        ),

        "donkey_kick" to listOf(
            Pose(0.05f, 0.55f, 160f, 155f, 250f, 265f, 250f, 265f, 300f, 220f, 300f, 250f),
            Pose(0.05f, 0.55f, 160f, 155f, 250f, 265f, 250f, 265f, 300f, 220f, 350f, 30f),
        ),

        "fire_hydrant" to listOf(
            Pose(0.05f, 0.55f, 160f, 155f, 250f, 265f, 250f, 265f, 300f, 220f, 300f, 250f),
            Pose(0.05f, 0.55f, 160f, 155f, 250f, 265f, 250f, 265f, 300f, 220f, 320f, 340f),
        ),

        "bird_dog" to listOf(
            Pose(0.0f, 0.55f, 160f, 158f, 250f, 265f, 250f, 265f, 300f, 250f, 300f, 250f),
            Pose(0.0f, 0.55f, 165f, 168f, 160f, 160f, 250f, 265f, 300f, 250f, 5f, 5f),
        ),

        "knee_pushup" to listOf(
            Pose(0.2f, 0.5f, 168f, 172f, 250f, 265f, 250f, 265f, 320f, 250f, 320f, 250f),
            Pose(0.2f, 0.40f, 172f, 176f, 235f, 300f, 235f, 300f, 322f, 250f, 322f, 250f),
        ),

        "plank" to listOf(
            Pose(0.2f, 0.5f, 170f, 174f, 250f, 250f, 250f, 250f, 345f, 345f, 345f, 345f),
            Pose(0.2f, 0.505f, 170f, 174f, 250f, 250f, 250f, 250f, 345f, 345f, 345f, 345f),
        ),

        "wall_pushup" to listOf(
            b(torso = 90f, lUpperArm = 60f, lForeArm = 60f, rUpperArm = 120f, rForeArm = 120f),
            b(rootX = -0.06f, lUpperArm = 55f, lForeArm = 100f, rUpperArm = 125f, rForeArm = 80f),
        ),

        "arm_circles" to listOf(
            b(lUpperArm = 150f, lForeArm = 150f, rUpperArm = 30f, rForeArm = 30f),
            b(lUpperArm = 200f, lForeArm = 200f, rUpperArm = 340f, rForeArm = 340f),
        ),

        "chest_squeeze" to listOf(
            b(lUpperArm = 10f, lForeArm = 70f, rUpperArm = 170f, rForeArm = 110f),
            b(lUpperArm = 20f, lForeArm = 80f, rUpperArm = 160f, rForeArm = 100f),
        ),

        "standing_kickback" to listOf(
            b(torso = 82f),
            b(torso = 74f, rootY = 0.93f, lThigh = 265f, lShin = 268f, rThigh = 330f, rShin = 335f,
                lUpperArm = 240f, lForeArm = 250f, rUpperArm = 300f, rForeArm = 290f),
        ),

        "side_leg_raise" to listOf(
            b(),
            b(rThigh = 315f, rShin = 320f, lUpperArm = 250f, rUpperArm = 320f, rForeArm = 320f),
        ),

        "mountain_climber" to listOf(
            Pose(0.2f, 0.5f, 168f, 172f, 250f, 250f, 250f, 250f, 345f, 345f, 300f, 210f),
            Pose(0.2f, 0.5f, 168f, 172f, 250f, 250f, 250f, 250f, 300f, 210f, 345f, 345f),
        ),

        "superman" to listOf(
            Pose(0.1f, 0.34f, 183f, 186f, 178f, 178f, 178f, 178f, 352f, 352f, 352f, 352f),
            Pose(0.1f, 0.34f, 188f, 194f, 165f, 160f, 165f, 160f, 340f, 335f, 340f, 335f),
        ),

        "cobra" to listOf(
            Pose(0.1f, 0.30f, 182f, 185f, 250f, 300f, 250f, 300f, 356f, 356f, 356f, 356f),
            Pose(0.1f, 0.30f, 205f, 225f, 250f, 280f, 250f, 280f, 356f, 356f, 356f, 356f),
        ),

        "child_pose" to listOf(
            Pose(0.15f, 0.36f, 150f, 145f, 168f, 168f, 168f, 168f, 320f, 60f, 320f, 60f),
            Pose(0.15f, 0.37f, 152f, 147f, 166f, 166f, 166f, 166f, 320f, 60f, 320f, 60f),
        ),

        "hamstring_stretch" to listOf(
            b(),
            b(torso = 30f, head = 20f, rootY = 0.98f, lThigh = 250f, lShin = 268f, rThigh = 250f, rShin = 268f),
        ),

        "calf_raise" to listOf(
            b(rootY = 0.95f),
            b(rootY = 1.02f, lShin = 262f, rShin = 278f),
        ),

        "cat_cow" to listOf(
            Pose(0.0f, 0.56f, 158f, 150f, 250f, 265f, 250f, 265f, 300f, 250f, 300f, 250f),
            Pose(0.0f, 0.52f, 168f, 190f, 255f, 270f, 255f, 270f, 305f, 255f, 305f, 255f),
        ),

        "neck_roll" to listOf(b(head = 70f), b(head = 110f)),

        "shoulder_roll" to listOf(
            b(lUpperArm = 235f, lForeArm = 250f, rUpperArm = 305f, rForeArm = 290f),
            b(lUpperArm = 265f, lForeArm = 280f, rUpperArm = 275f, rForeArm = 260f),
        ),
    )

    private val aliases = mapOf(
        "bicycle_crunch" to "crunch",
        "side_plank" to "plank",
        "generic" to "idle",
    )

    fun frames(key: String): List<Pose> =
        anims[key] ?: anims[aliases[key]] ?: anims.getValue("idle")
}
