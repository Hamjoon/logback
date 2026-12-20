package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormattingNode_getFormatInfo_1_SBTest {

    @Test
    public void testGetFormatInfo() {
        // create a FormattingNode – the concrete constructor signature in Logback is
        // FormattingNode(int type, String token)
        FormattingNode node = new FormattingNode(0, "dummy-token");

        // create a custom FormatInfo instance
        FormatInfo expected = new FormatInfo(5, 10, true);

        // set the custom FormatInfo on the node (the setter exists in Logback)
        node.setFormatInfo(expected);

        // retrieve the FormatInfo via the method under test
        FormatInfo actual = node.getFormatInfo();

        // verify that the same instance is returned
        assertSame("getFormatInfo should return the instance that was set", expected, actual);

        // additionally verify the fields to guard against accidental copying
        assertEquals(5, actual.getMinLength());
        assertEquals(10, actual.getMaxLength());
        assertTrue(actual.isLeftAligned());
    }
}
