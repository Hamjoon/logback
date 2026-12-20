package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class FormattingNode_setFormatInfo_2_SBTest {

    @Test
    public void testSetFormatInfo() throws Exception {
        // Create a mock that calls real methods (so the private field exists)
        FormattingNode node = Mockito.mock(FormattingNode.class, Mockito.CALLS_REAL_METHODS);

        // Prepare a FormatInfo instance (using the 4‑arg constructor that actually exists)
        FormatInfo formatInfo = new FormatInfo(1, 5, true, false);

        // Invoke the method under test
        node.setFormatInfo(formatInfo);

        // Use reflection to read the private 'formatInfo' field
        Field field = FormattingNode.class.getDeclaredField("formatInfo");
        field.setAccessible(true);
        Object actual = field.get(node);

        // Verify that the field now holds the same instance we passed
        assertSame(
                "The formatInfo field should reference the object supplied to setFormatInfo",
                formatInfo, actual);

        // Also verify that setting a different instance replaces the previous value
        FormatInfo anotherInfo = new FormatInfo(2, 10, false, true);
        node.setFormatInfo(anotherInfo);
        Object replaced = field.get(node);
        assertSame(
                "The formatInfo field should be updated to the new instance",
                anotherInfo, replaced);
    }
}
