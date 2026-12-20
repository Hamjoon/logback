package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class FormattingNode_setFormatInfo_2_STest {

    @Test
    public void testSetFormatInfo() throws Exception {
        // create a concrete FormattingNode instance (type and token are arbitrary)
        FormattingNode node = new FormattingNode(0, "testToken");

        // first, set a non‑null FormatInfo and verify the internal field is updated
        // Use the constructor that matches the available signatures in Logback:
        // FormatInfo(int min, int max, boolean leftPad, boolean rightPad)
        FormatInfo fi = new FormatInfo(3, 7, false, false);
        node.setFormatInfo(fi);

        Field formatInfoField = FormattingNode.class.getDeclaredField("formatInfo");
        formatInfoField.setAccessible(true);
        Object stored = formatInfoField.get(node);
        assertSame("The stored FormatInfo should be the same instance that was set", fi, stored);

        // second, set a null FormatInfo and verify the internal field becomes null
        node.setFormatInfo(null);
        assertNull("The stored FormatInfo should be null after setting null", formatInfoField.get(node));
    }
}
