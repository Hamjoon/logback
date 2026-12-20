package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link FormattingNode#setFormatInfo(FormatInfo)}.
 */
public class FormattingNode_setFormatInfo_2_STest {

    /**
     * Verifies that {@code setFormatInfo} stores the supplied {@link FormatInfo}
     * instance in the internal {@code formatInfo} field and that passing {@code null}
     * clears the field.
     */
    @Test
    public void testSetFormatInfo() throws Exception {
        // FormattingNode does not have a no‑arg constructor; use the constructor that
        // accepts a token type (any int value is acceptable for the purpose of this test).
        FormattingNode node = new FormattingNode(0);

        // prepare a non‑null FormatInfo
        FormatInfo fi = new FormatInfo();
        fi.setMin(5);
        fi.setMax(10);
        fi.setLeftPad(true);

        // set the format info
        node.setFormatInfo(fi);

        // obtain the private field via reflection
        Field formatInfoField = FormattingNode.class.getDeclaredField("formatInfo");
        formatInfoField.setAccessible(true);
        Object stored = formatInfoField.get(node);

        // the stored reference must be the same as the one we passed
        assertSame("formatInfo should be the same instance that was set", fi, stored);

        // now clear the format info by passing null
        node.setFormatInfo(null);
        Object cleared = formatInfoField.get(node);
        assertNull("formatInfo should be null after setting null", cleared);
    }
}
