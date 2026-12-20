package ch.qos.logback.core.helpers;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ThrowableToStringArray_convert_1_STest {

    @Test
    public void testConvertNonNull() {
        // 1. Normal throwable conversion
        RuntimeException ex = new RuntimeException("test");
        String[] result = ThrowableToStringArray.convert(ex);

        // The result must contain at least one line (the exception header)
        assertNotNull("Result should not be null", result);
        assertTrue("Result should contain at least one line", result.length > 0);

        // The first line should contain the exception class name and the message
        assertThat("First line should contain exception type and message",
                result[0], Matchers.containsString("RuntimeException: test"));

        // Subsequent lines (if any) should start with a tab and 'at' (standard stack‑trace format)
        if (result.length > 1) {
            for (int i = 1; i < result.length; i++) {
                assertThat("Stack trace line should start with a tab and 'at'",
                        result[i], Matchers.startsWith("\tat"));
            }
        }
    }

    @Test
    public void testConvertNull() {
        // 2. Null throwable conversion should throw NullPointerException (current behaviour)
        assertThrows(NullPointerException.class,
                () -> ThrowableToStringArray.convert(null));
    }
}
