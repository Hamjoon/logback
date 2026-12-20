package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormattingNode_getFormatInfo_1_SBTest {

    @Test
    public void testGetFormatInfo() {
        // Arrange: create a FormatInfo with known values.
        // The available constructors are FormatInfo() , FormatInfo(int,int) and
        // FormatInfo(int,int,boolean,boolean).  We use the 4‑arg constructor and set
        // the left‑pad flag to true (the last boolean is the right‑pad flag, which we
        // keep false for this test).
        FormatInfo expected = new FormatInfo(3, 7, true, false);

        // FormattingNode does not have a constructor that directly accepts a
        // FormatInfo.  Instead we create the node with the (int type, Object value)
        // constructor and then inject the FormatInfo via the setter.
        FormattingNode node = new FormattingNode(0, "sampleLiteral");
        node.setFormatInfo(expected);

        // Act: retrieve the FormatInfo from the node.
        FormatInfo actual = node.getFormatInfo();

        // Assert: the returned instance should be the same object we passed in.
        assertSame(
                "FormattingNode should return the same FormatInfo instance it was constructed with",
                expected, actual);

        // Additionally verify that the fields are preserved correctly.
        assertEquals("Min value should be preserved", 3, actual.getMin());
        assertEquals("Max value should be preserved", 7, actual.getMax());
        assertTrue("Left‑pad flag should be preserved", actual.isLeftPad());
    }
}
