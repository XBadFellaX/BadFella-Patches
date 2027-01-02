package app.badfella.patches.brams

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val KEEPER = "Lapp/badfella/extension/brams/ThemeKeeper;"

private fun Method.strings() = implementation?.instructions
    ?.mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }
    ?.toSet().orEmpty()

private fun Method.params() = parameterTypes.map { it.toString() }

@Suppress("unused")
val bramsKeepThemesPatch = bytecodePatch(
    name = "Claim and keep all themes",
    description = "Claims every server theme as it launches and keeps it after the server removes it. " +
        "Themes removed before this patch was first run cannot be brought back.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BRAMS)
    extendWith("extensions/extension.mpe")

    execute {
        // Builds without server themes (e.g. 1.5.44) have nothing to claim or keep.
        if (classDefByStrings("content_owned").isEmpty()) return@execute

        fun single(marker: String, what: String, matches: (Method) -> Boolean) =
            classDefByStrings(marker).flatMap { mutableClassDefBy(it).methods }.singleOrNull(matches)
                ?: throw PatchException("$what not found")

        // The parser reports "itens demais"; its caller takes the downloaded or cached catalogue bytes.
        val parser = classDefByStrings("itens demais").flatMap { mutableClassDefBy(it).methods }
            .singleOrNull { it.params() == listOf("[B", "I") }
            ?: throw PatchException("Catalogue parser not found")
        parser.addInstructions(
            0,
            """
                invoke-static { p0 }, $KEEPER->keep([B)[B
                move-result-object p0
            """,
        )

        val loader = single("content_owned", "Owned content loader") {
            it.strings().containsAll(listOf("content_owned", "stickers_owned")) &&
                it.params().firstOrNull() == "Landroid/content/SharedPreferences;"
        }
        val instructions = loader.implementation!!.instructions.toList()
        val key = instructions.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "content_owned"
        }
        val result = (key + 1..key + 3).singleOrNull {
            instructions[it].opcode == Opcode.MOVE_RESULT_OBJECT
        } ?: throw PatchException("Owned content read not found")
        val owned = (instructions[result] as OneRegisterInstruction).registerA
        loader.addInstructions(
            result + 1,
            """
                invoke-static/range { v$owned .. v$owned }, $KEEPER->claim(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v$owned
            """,
        )

        // Covers a theme that arrives while the app is open, before the owned list is read again.
        val check = single("gratis", "Ownership check") {
            it.returnType == "Z" && it.params().size == 4 && it.params()[2] == "Z" &&
                it.params()[3] == "Ljava/util/Set;" && it.strings().containsAll(listOf("owned", "pass", "bp"))
        }
        val item = check.params()[1]
        val body = check.implementation!!.instructions.toList()
        val contains = body.indexOfLast {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "contains"
        }
        // The id is the item field passed to owned.contains().
        val id = body.take(maxOf(contains, 0)).lastOrNull {
            it.opcode == Opcode.IGET_OBJECT &&
                (it as ReferenceInstruction).reference.toString().startsWith("$item->")
        }?.let { (it as ReferenceInstruction).reference.toString() }
            ?: throw PatchException("Content id field not found")
        check.addInstructionsWithLabels(
            0,
            """
                iget-object v0, p1, $id
                invoke-static { v0 }, $KEEPER->isTheme(Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :stock
                return v0
            """,
            ExternalLabel("stock", check.implementation!!.instructions.first()),
        )
    }
}
