package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormattingNode_setFormatInfo_2_SBTest {

    @Test
    public void testSetFormatInfo() {
        // create a FormattingNode instance (type and token values are arbitrary for the test)
        FormattingNode node = new FormattingNode(0, "dummyToken");

        // verify the default formatInfo is not null (the class initializes it)
        FormatInfo defaultInfo = node.getFormatInfo();
        assertNotNull("Default FormatInfo should be non‑null", defaultInfo);

        // create a custom FormatInfo and set it
        // FormatInfo has a 4‑argument constructor: (min, max, leftPad, leftAlign)
        FormatInfo customInfo = new FormatInfo(5, 10, true, false);
        node.setFormatInfo(customInfo);

        // the node should now return the same instance that was set
        assertSame("setFormatInfo should store the provided FormatInfo instance",
                customInfo, node.getFormatInfo());

        // setting a null FormatInfo should result in a null value being stored
        node.setFormatInfo(null);
        assertNull("setFormatInfo(null) should result in a null FormatInfo", node.getFormatInfo());
    }
}
