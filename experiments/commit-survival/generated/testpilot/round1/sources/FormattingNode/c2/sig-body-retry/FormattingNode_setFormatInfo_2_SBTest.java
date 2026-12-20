package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class FormattingNode_setFormatInfo_2_SBTest {

    @Test
    public void testSetFormatInfo() throws Exception {
        // create a FormattingNode instance (type value is arbitrary for the test)
        FormattingNode node = new FormattingNode(0);

        // first, set a non‑null FormatInfo and verify the internal field is updated
        // Use the constructor that matches the available signatures in Logback:
        // (int min, int max, boolean leftPad, boolean leftTruncate)
        FormatInfo info = new FormatInfo(5, 10, true, false);
        node.setFormatInfo(info);

        Field formatInfoField = FormattingNode.class.getDeclaredField("formatInfo");
        formatInfoField.setAccessible(true);
        Object storedInfo = formatInfoField.get(node);
        assertSame(
                "The formatInfo field should reference the object passed to setFormatInfo",
                info,
                storedInfo
        );

        // second, set null and verify the field becomes null
        node.setFormatInfo(null);
        assertNull(
                "The formatInfo field should be null after setting null",
                formatInfoField.get(node)
        );
    }
}
