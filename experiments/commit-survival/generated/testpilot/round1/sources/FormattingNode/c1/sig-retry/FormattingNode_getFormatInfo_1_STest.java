package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormattingNode_getFormatInfo_1_STest {

    @Test
    public void testGetFormatInfo() {
        // Arrange: create a FormatInfo instance with known values
        int expectedMin = 5;
        int expectedMax = 12;
        boolean expectedLeftAlign = true;
        // the fourth argument (trim) is not relevant for this test; set it to false
        FormatInfo expectedFormatInfo = new FormatInfo(expectedMin, expectedMax, expectedLeftAlign, false);

        // The concrete type value is not relevant for this test; use a dummy value
        int dummyType = 0;
        String dummyToken = "dummy";

        // Act: create a FormattingNode, set its FormatInfo and retrieve it
        FormattingNode formattingNode = new FormattingNode(dummyType, dummyToken);
        formattingNode.setFormatInfo(expectedFormatInfo);
        FormatInfo actualFormatInfo = formattingNode.getFormatInfo();

        // Assert: the returned FormatInfo should be the same instance and have the same properties
        assertSame(
                "The returned FormatInfo should be the same instance that was supplied to the setter",
                expectedFormatInfo,
                actualFormatInfo);
        assertEquals("Minimum width should match", expectedMin, actualFormatInfo.getMin());
        assertEquals("Maximum width should match", expectedMax, actualFormatInfo.getMax());
        assertEquals("Left alignment flag should match", expectedLeftAlign, actualFormatInfo.isLeftAlign());
    }
}
