package app.badfella.patches.tickbase

import app.badfella.patches.util.Hermes98Bundle
import app.badfella.patches.util.Hermes98Edit
import app.badfella.patches.util.Hermes98Role
import app.badfella.patches.util.Hermes98Variant
import app.badfella.patches.util.hexBytes

private const val HBC_VERSION = 99

// LoadConstString r0, 0xb8d4 ('premium'); Ret r0
private val RETURN_PREMIUM_TIER = hexBytes("9000d4b87600")
// LoadConstTrue r0; Ret r0
private val RETURN_TRUE = hexBytes("95007600")
// GetParentEnvironment r3, 0; LoadFromEnvironment r3, r3, 4 (Pe); LoadConstString r4, 'premium'; GetByVal r2, r3[r4]; Ret r2
private val RETURN_PE_PREMIUM = hexBytes("3403003b0303049004d4b85d0203047602")

/**
 * Reviewed Tickbase 1.6.3 (build 69) HBC99 entitlement functions.
 * Every variant pins whole-function size and SHA-256 so unreviewed updates fail closed.
 */
private val roles = listOf(
    Hermes98Role("planTier", "planTier", listOf(
        Hermes98Variant(75, "c3ede04c19f55c5112801ca9b1bb7b951076bd407fd2cf46a1c81cc29a57dc3f", listOf(
            Hermes98Edit(0, hexBytes("8904029300d6"), RETURN_PREMIUM_TIER),
        )),
    )),
    Hermes98Role("entitledTier", "entitledTier", listOf(
        Hermes98Variant(162, "a50b95900afb41eced848385545a4f2295f63173eafe87c39063974e9d141bdb", listOf(
            Hermes98Edit(0, hexBytes("8906039300d6"), RETURN_PREMIUM_TIER),
        )),
    )),
    Hermes98Role("limitsFor", "limitsFor", listOf(
        Hermes98Variant(281, "336c2af71490fab658aaf2a7da3b8867f24dc07f9fb88e6584114beb752f938a", listOf(
            Hermes98Edit(0, hexBytes("8908029302d61508023d03480403000700"), RETURN_PE_PREMIUM),
        )),
    )),
    Hermes98Role("entitledLimits", "entitledLimits", listOf(
        Hermes98Variant(382, "50bb98e7c46abe543118dd97dd46919a5dbb95935a7dac6abe77bab3d7d548dc", listOf(
            Hermes98Edit(0, hexBytes("8908039302d61508023d03480403000700"), RETURN_PE_PREMIUM),
        )),
    )),
    Hermes98Role("tierLimits", "tierLimits", listOf(
        Hermes98Variant(193, "0266f214a051eaf6e797c0197d3f416e72e6e7d45cbeb6c479d86d02405b6e8a", listOf(
            Hermes98Edit(0, hexBytes("34020089030190043ab7d7ad0000000304"), RETURN_PE_PREMIUM),
        )),
    )),
    Hermes98Role("hasStorePremium", "hasStorePremium", listOf(
        Hermes98Variant(88, "6e7a6e2f527370df08c696c6bc5e52f42613de8250d2cf51aa6da5f9367a0db2", listOf(
            Hermes98Edit(0, hexBytes("89030145"), RETURN_TRUE),
        )),
    )),
    Hermes98Role("storePremium", "storePremium", listOf(
        Hermes98Variant(97, "6414ecd6cdfce83413eb945904161cec607587168d656b9241b1e7ba752db0c0", listOf(
            Hermes98Edit(0, hexBytes("89030193"), RETURN_TRUE),
        )),
    )),
)

internal fun patchTickbaseBundle(stock: ByteArray): ByteArray {
    val bundle = Hermes98Bundle.parse(stock, expectedVersion = HBC_VERSION)
    check(bundle.findExactEntry("premium") == 0xb8d4) {
        "Tickbase Hermes 'premium' string index changed; this app needs review"
    }
    val patched = bundle.patchRoles(roles)
    bundle.seal(patched)
    return patched
}
