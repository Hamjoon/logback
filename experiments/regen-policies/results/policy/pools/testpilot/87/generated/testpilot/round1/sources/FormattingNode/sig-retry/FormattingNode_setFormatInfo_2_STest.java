package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormattingNode_setFormatInfo_2_STest {

    @Test
    public void testSetFormatInfo() {
        // create a FormattingNode – the concrete type of the first argument is not important for this test
        FormattingNode node = new FormattingNode(0, "dummy");

        // 1. set a non‑null FormatInfo and verify that the same instance is stored
        // the four‑argument constructor is (min, max, leftPad, leftAlign)
        FormatInfo fi = new FormatInfo(5, 10, true, false);
        node.setFormatInfo(fi);
        assertSame("The FormatInfo instance should be stored unchanged", fi, node.getFormatInfo());

        // 2. set a different FormatInfo and verify the change
        FormatInfo fi2 = new FormatInfo(2, 8, false, true);
        node.setFormatInfo(fi2);
        assertSame("The previously stored FormatInfo should be replaced", fi2, node.getFormatInfo());

        // 3. set null and verify that the internal reference becomes null
        node.setFormatInfo(null);
        assertNull("Setting null should clear the stored FormatInfo", node.getFormatInfo());
    }
}
