package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormattingNode_getFormatInfo_1_SBTest {

    @Test
    public void testGetFormatInfo() {
        // Arrange: create a FormatInfo with known values.
        // The constructor with three booleans does not exist; use the four‑argument one.
        // leftPad = true, leftAlign = false (the typical default for left‑padding only).
        FormatInfo expected = new FormatInfo(3, 8, true, false);

        // FormattingNode does not have a constructor that accepts a literal and a FormatInfo.
        // Use the (int, Object) constructor for the literal and then set the FormatInfo
        // via the setter method.
        FormattingNode node = new FormattingNode(0, "dummy");
        node.setFormatInfo(expected);

        // Act: retrieve the FormatInfo from the node.
        FormatInfo actual = node.getFormatInfo();

        // Assert: the returned object is the same instance and its fields match.
        assertNotNull("FormatInfo should not be null", actual);
        assertSame("getFormatInfo should return the same FormatInfo instance supplied to the constructor",
                expected, actual);
        assertEquals(3, actual.getMin());
        assertEquals(8, actual.getMax());
        assertTrue(actual.isLeftPad());
    }
}
