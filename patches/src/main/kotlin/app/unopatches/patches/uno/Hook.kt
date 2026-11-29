package app.unopatches.patches.uno

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod

/**
 * Hooks a fingerprint, without failing the patch when the fingerprint does not match.
 *
 * The game changes its ad code between versions, so every hook is optional.
 * A patch only fails when none of its hooks matched.
 *
 * @param label Name of the hook, used for the log output.
 * @param fingerprint Fingerprint of the method to hook.
 * @param block Code that patches the matched method.
 *
 * @return One when the method was hooked, zero otherwise.
 */
internal fun hook(label: String, fingerprint: Fingerprint, block: (MutableMethod) -> Unit): Int =
    try {
        val match = fingerprint.matchOrNull() ?: return 0

        block(match.method)
        1
    } catch (throwable: Throwable) {
        println("[UNO patches] Skipped $label: ${throwable.message}")
        0
    }
