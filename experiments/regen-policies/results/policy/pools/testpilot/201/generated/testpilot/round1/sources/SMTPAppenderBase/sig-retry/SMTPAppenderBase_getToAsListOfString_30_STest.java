package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests for {@link SMTPAppenderBase#getToAsListOfString()}.
 */
public class SMTPAppenderBase_getToAsListOfString_30_STest {

    /**
     * Utility that sets the private {@code to} field of {@link SMTPAppenderBase}
     * via reflection. This avoids reliance on a public {@code setTo} method,
     * which may not be present in all versions of Logback.
     */
    private static void setToField(SMTPAppenderBase<?> appender, String to) throws Exception {
        Field toField = SMTPAppenderBase.class.getDeclaredField("to");
        toField.setAccessible(true);
        toField.set(appender, to);
    }

    @Test
    public void testGetToAsListOfString() throws Exception {
        // Create a mock of the abstract class that calls real methods
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = Mockito.mock(SMTPAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // 1. When 'to' is null the method should return an empty list
        setToField(appender, null);
        List<String> result = appender.getToAsListOfString();
        assertTrue("Result should be empty when 'to' is null", result.isEmpty());

        // 2. Single address – list size 1 and the address unchanged
        setToField(appender, "single@example.com");
        result = appender.getToAsListOfString();
        assertEquals("List should contain exactly one element", 1, result.size());
        assertEquals("single@example.com", result.get(0));

        // 3. Multiple addresses separated by commas and optional spaces – all trimmed
        setToField(appender, "first@example.com, second@example.com ,third@example.com");
        result = appender.getToAsListOfString();
        assertEquals("List should contain three elements", 3, result.size());
        assertThat("Elements should be correctly split and trimmed",
                result, Matchers.contains("first@example.com", "second@example.com", "third@example.com"));
    }
}
