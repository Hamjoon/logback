package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class FormattingNode_hashCode_4_SBTest {

    @Test
    public void testHashCode() throws Exception {
        // Create a FormattingNode with a null FormatInfo
        FormattingNode node = new FormattingNode(null);

        // Hash code should be stable on repeated calls
        int firstHash = node.hashCode();
        int secondHash = node.hashCode();
        assertEquals("Hash code must be consistent across invocations", firstHash, secondHash);

        // Store the hash code when formatInfo is null
        int hashWithNullFormatInfo = firstHash;

        // Inject a non‑null FormatInfo via reflection
        Field formatInfoField = FormattingNode.class.getDeclaredField("formatInfo");
        formatInfoField.setAccessible(true);
        formatInfoField.set(node, new FormatInfo(1, 2, false));

        // Compute hash code again – it must differ because formatInfo changed
        int hashWithNonNullFormatInfo = node.hashCode();
        assertNotEquals("Hash code must change when formatInfo changes",
                hashWithNullFormatInfo, hashWithNonNullFormatInfo);

        // The new hash code must also be stable
        assertEquals("New hash code must be consistent", hashWithNonNullFormatInfo, node.hashCode());
    }
}
