package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class FormattingNode_hashCode_4_SBTest {

    @Test
    public void testHashCode() throws Exception {
        // Create a FormattingNode with a placeholder argument (the exact value is not relevant for hashCode)
        FormattingNode node = new FormattingNode(0);

        // Hash code should be stable on repeated calls
        int firstHash = node.hashCode();
        int secondHash = node.hashCode();
        assertEquals("Hash code must be consistent across invocations", firstHash, secondHash);

        // Store the hash code when formatInfo is in its default (null) state
        int hashWithDefaultFormatInfo = firstHash;

        // Inject a non‑null FormatInfo via reflection
        Field formatInfoField = FormattingNode.class.getDeclaredField("formatInfo");
        formatInfoField.setAccessible(true);
        // Use the 4‑argument constructor that exists in this version of Logback
        formatInfoField.set(node, new FormatInfo(1, 2, false, false));

        // Compute hash code again – it must differ because formatInfo changed
        int hashWithNonNullFormatInfo = node.hashCode();
        assertNotEquals("Hash code must change when formatInfo changes",
                hashWithDefaultFormatInfo, hashWithNonNullFormatInfo);

        // The new hash code must also be stable
        assertEquals("New hash code must be consistent", hashWithNonNullFormatInfo, node.hashCode());
    }
}
