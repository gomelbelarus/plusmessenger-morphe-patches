// Plus Messenger Morphe patches — автор: Айфона нет
// 4PDA: https://4pda.to/forum/index.php?showuser=1696789 · Telegram: https://t.me/DroidModded

package app.plus.patches.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.instanceOf
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

/**
 * MessageObject.needDrawBluredPreview() (if8.t5()Z) — размытие исчезающих медиа.
 */
internal object NeedDrawBluredPreviewFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        instanceOf("Lorg/telegram/tgnet/TLRPC\$TL_message_secret;"),
        fieldAccess(definingClass = "Lorg/telegram/tgnet/TLRPC\$Message;", name = "ttl"),
        fieldAccess(definingClass = "Lorg/telegram/tgnet/TLRPC\$MessageMedia;", name = "ttl_seconds"),
        methodCall(definingClass = "Ljava/lang/Math;", name = "max"),
    )
)

/**
 * MessageObject.isSecretMedia() (if8.p4()Z) — открывать медиа в
 * SecretMediaViewer с таймером самоуничтожения.
 */
internal object IsSecretMediaFingerprint : Fingerprint(
    classFingerprint = NeedDrawBluredPreviewFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        instanceOf("Lorg/telegram/tgnet/TLRPC\$TL_message_secret;"),
        instanceOf("Lorg/telegram/tgnet/TLRPC\$TL_messageMediaPhoto;"),
        fieldAccess(definingClass = "Lorg/telegram/tgnet/TLRPC\$Message;", name = "ttl"),
        literal(0x3c),
    )
)

/**
 * ChatActivity.createMenu(View, boolean, boolean, float, float, boolean, boolean, boolean)
 * (d72.A6) — построение контекстного меню сообщения.
 */
internal object CreateMessageMenuFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Landroid/view/View;", "Z", "Z", "F", "F", "Z", "Z", "Z"),
    filters = listOf(
        fieldAccess(
            definingClass = "this",
            type = "Lorg/telegram/tgnet/TLRPC\$EncryptedChat;",
            opcode = Opcode.IGET_OBJECT
        )
    )
)
