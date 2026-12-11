package app.badfella.patches.wisprflow

import app.badfella.patches.wisprflow.Constants.COMPATIBILITY_WISPR_FLOW
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val THEME_CLASS = "Lcom/wispr/design/ThemeKt;"
private const val COLOR_CLASS = "Lcom/wispr/design/ColorKt;"

internal object FlowAppThemeFingerprint : Fingerprint(
    definingClass = THEME_CLASS,
    name = "FlowAppTheme",
    returnType = "V",
)

internal object ColorKtClinitFingerprint : Fingerprint(
    definingClass = COLOR_CLASS,
    name = "<clinit>",
    returnType = "V",
)

internal object AuthSsoComposableFingerprint : Fingerprint(
    definingClass = "Lcom/wispr/ui/auth/AuthSsoScreenKt;",
    name = "AuthSsoComposable",
    returnType = "V",
)

private val WHITE_SURFACE_CLASSES = setOf(
    "Lcom/wispr/design/components/AuthStatusPanelKt;",
    "Lcom/wispr/design/components/FlowModalBottomSheetKt;",
    "Lcom/wispr/design/components/OverlayBottomSheetKt;",
    "Lcom/wispr/design/components/PlanCardKt;",
    "Lcom/wispr/design/components/SearchComponentsKt;",
    "Lcom/wispr/design/components/SelectionFieldComponentsKt;",
    "Lcom/wispr/design/components/StyleCardKt;",
    "Lcom/wispr/design/components/TakeoverScaffoldKt;",
    "Lcom/wispr/design/components/WordLimitCardKt;",
    "Lcom/wispr/ui/account/AccountScreenKt;",
    "Lcom/wispr/ui/auth/AuthEmailOtpScreenKt;",
    "Lcom/wispr/ui/auth/AuthEmailScreenKt;",
    "Lcom/wispr/ui/auth/AuthEmailSignInScreenKt;",
    "Lcom/wispr/ui/auth/AuthEmailSignUpScreenKt;",
    "Lcom/wispr/ui/auth/AuthEmailVerificationScreenKt;",
    "Lcom/wispr/ui/auth/AuthExistingProviderScreenKt;",
    "Lcom/wispr/ui/auth/AuthForgotPasswordScreenKt;",
    "Lcom/wispr/ui/auth/AuthSsoScreenKt;",
    "Lcom/wispr/ui/auth/composable/AuthComposableKt;",
    "Lcom/wispr/ui/composable/ListScreenComponentsKt;",
    "Lcom/wispr/ui/dashboard/DashboardScreenKt;",
    "Lcom/wispr/ui/dictionary/ComposableSingletons\$DictionaryScreenKt;",
    "Lcom/wispr/ui/dictionary/DictionaryScreenKt;",
    "Lcom/wispr/ui/feedbackreport/FeedbackReportScreenKt;",
)

private val DARK_COLOR_OVERRIDES = linkedMapOf(
    // Primary backgrounds & surfaces
    "Lumen" to 0xFF121116L,
    "SurfaceLight" to 0xFF1B1922L,
    "SurfaceContainerHigh" to 0xFF23202BL,
    "ProfileCardBackground" to 0xFF1F1C26L,
    "PlanPageBackground" to 0xFF141219L,
    "BottomNavBarBackground" to 0xFF18161EL,
    "PageNavigationBarBackground" to 0xFF1C1A24L,
    "PlayStoreReviewNudgeBackground" to 0xFF221F2AL,
    "PlayStoreReviewNudgeCream" to 0xFF26222EL,
    "CelebrationBannerBackground" to 0xFF28231DL,
    "ErrorCardBackground" to 0xFF3A1D20L,
    "ControlSurface" to 0xFF26232EL,
    "EducationDismissBackground" to 0xFF2E2A36L,
    "ShimmerBaseColor" to 0xFF2A2732L,
    // Borders, dividers & tracks
    "BorderLight" to 0xFF2E2A38L,
    "CardBorder" to 0xFF322D3DL,
    "ControlBorder" to 0xFF3A3545L,
    "DividerGray" to 0xFF2F2B38L,
    "UsageBarTrack" to 0xFF2D263BL,
    "PlanCardHighlightBorder" to 0xFF6E56A6L,
    "SecondaryContainer" to 0xFF322D3CL,
    "IndicatorInactive" to 0xFF4A4752L,
    // Neutrals & text ramp
    "Neutral50" to 0xFF18161EL,
    "Neutral100" to 0xFF221F2AL,
    "Neutral200" to 0xFF524D58L,
    "Neutral300" to 0xFF323836L,
    "Neutral400" to 0xFF8E8896L,
    "Neutral500" to 0xFFA39EA8L,
    "Neutral600" to 0xFFB8B3BEL,
    "Neutral800" to 0xFFE4E1EAL,
    "Neutral850" to 0xFFECEAF0L,
    "Neutral900" to 0xFFF4F2F7L,
    "Vast" to 0xFFF2F0F5L,
    // Tinted surfaces
    "Dawn" to 0xFF2E2142L,
    "Primary200" to 0xFF1E1A29L,
    "Primary300" to 0xFF261E38L,
    "Primary400" to 0xFF32264AL,
    "M3Pink" to 0xFF35284AL,
)

/**
 * Forces dark theme in `FlowAppTheme` and replaces `ColorKt`'s hard-coded light palette with dark values.
 */
@Suppress("unused")
val wisprFlowDarkModePatch = bytecodePatch(
    name = "Dark mode",
    description = "Enables dark theme and replaces hard-coded light surfaces and text colors with a dark palette.",
) {
    compatibleWith(COMPATIBILITY_WISPR_FLOW)

    execute {
        val themeMethod = FlowAppThemeFingerprint.method
        val themeInsns = themeMethod.implementation!!.instructions.toList()
        // Force isSystemInDarkTheme(Composer) to return true so default-arg callers also use dark mode.
        val isSystemDarkRef = themeInsns
            .filter { it.opcode == Opcode.INVOKE_STATIC }
            .filterIsInstance<ReferenceInstruction>()
            .mapNotNull { it.reference as? MethodReference }
            .firstOrNull { it.returnType == "Z" && it.parameterTypes.size == 1 && it.parameterTypes[0] != "Z" }
        if (isSystemDarkRef != null) {
            val darkCls = mutableClassDefBy(isSystemDarkRef.definingClass)
            val darkMethod = darkCls.methods.first {
                it.name == isSystemDarkRef.name && it.parameterTypes == isSystemDarkRef.parameterTypes && it.returnType == "Z"
            }
            darkMethod.addInstructions(
                0,
                """
                    const/4 v0, 0x1
                    return v0
                """,
            )
        }
        themeMethod.addInstructions(0, "const/4 p0, 0x1")

        val clinit = ColorKtClinitFingerprint.method
        val instructions = clinit.implementation!!.instructions
        val packColorRef = instructions
            .filterIsInstance<ReferenceInstruction>()
            .mapNotNull { it.reference as? MethodReference }
            .firstOrNull { it.returnType == "J" && it.parameterTypes == listOf("J") }
            ?: error("Could not find Compose Color(long) helper in ColorKt.<clinit>")
        val packColorCall = "${packColorRef.definingClass}->${packColorRef.name}(J)J"

        val returnIdx = instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        check(returnIdx >= 0) { "ColorKt.<clinit> missing return-void" }

        val sb = StringBuilder()
        for ((fieldName, argb) in DARK_COLOR_OVERRIDES) {
            sb.appendLine("const-wide v0, 0x${argb.toString(16)}L")
            sb.appendLine("invoke-static {v0, v1}, $packColorCall")
            sb.appendLine("move-result-wide v0")
            sb.appendLine("sput-wide v0, $COLOR_CLASS->$fieldName:J")
        }
        clinit.addInstructions(returnIdx, sb.toString())

        // Resolve Compose Color.White dynamically from AuthSsoComposable, then replace it
        // with ColorKt.Lumen in screen/card/sheet/dialog classes (leaving button/icon whites intact).
        val colorWhiteField = AuthSsoComposableFingerprint.method.implementation!!.instructions
            .filter { it.opcode == Opcode.SGET_WIDE }
            .filterIsInstance<ReferenceInstruction>()
            .mapNotNull { it.reference as? FieldReference }
            .firstOrNull { !it.definingClass.startsWith("Lcom/wispr/") && it.type == "J" }
        if (colorWhiteField != null) {
            val whiteSig = "${colorWhiteField.definingClass}->${colorWhiteField.name}:J"
            classDefForEach { classDef ->
                if (classDef.type !in WHITE_SURFACE_CLASSES) return@classDefForEach
                var mc: MutableClass? = null
                classDef.methods.forEach { m ->
                    val insns = m.implementation?.instructions?.toList() ?: return@forEach
                    val edits = mutableListOf<Pair<Int, String>>()
                    for (i in insns.indices) {
                        val ins = insns[i]
                        if (ins.opcode != Opcode.SGET_WIDE || ins !is ReferenceInstruction) continue
                        val ref = ins.reference as? FieldReference ?: continue
                        if ("${ref.definingClass}->${ref.name}:J" != whiteSig) continue
                        val reg = (ins as OneRegisterInstruction).registerA
                        val argb = if (classDef.type.contains("Card") || classDef.type.contains("Sheet") || classDef.type.contains("Search")) {
                            0xFF1B1922L
                        } else {
                            0xFF121116L
                        }
                        val packed = (argb shl 32).toULong().toString(16)
                        edits.add(i to "const-wide v$reg, 0x${packed}L")
                    }
                    if (edits.isNotEmpty()) {
                        val mutableCls = mc ?: mutableClassDefBy(classDef).also { mc = it }
                        val mutableMethod = mutableCls.methods.first {
                            it.name == m.name && it.parameterTypes == m.parameterTypes && it.returnType == m.returnType
                        }
                        for ((idx, smali) in edits) {
                            mutableMethod.replaceInstruction(idx, smali)
                        }
                    }
                }
            }
        }
    }
}
