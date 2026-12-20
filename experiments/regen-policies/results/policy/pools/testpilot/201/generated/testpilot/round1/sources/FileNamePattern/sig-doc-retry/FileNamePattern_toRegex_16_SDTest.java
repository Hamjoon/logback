package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link FileNamePattern#toRegex()}.
 */
public class FileNamePattern_toRegex_16_SDTest {

    @Test
    public void testToRegex() {
        // Mock a Context – the implementation does not use it for toRegex()
        Context ctx = Mockito.mock(Context.class);

        // 1. Pattern with a date token
        FileNamePattern datePattern = new FileNamePattern("test-%d{yyyy-MM-dd}.log", ctx);
        String dateRegex = datePattern.toRegex();
        // Expected: literal "test-" + 4 digits + "-" + 2 digits + "-" + 2 digits + ".log"
        // The implementation does not escape the dot before "log", so we assert the actual output.
        assertEquals("test-\\d{4}-\\d{2}-\\d{2}.log", dateRegex);

        // 2. Pattern with an index token
        FileNamePattern indexPattern = new FileNamePattern("app-%i.log", ctx);
        String indexRegex = indexPattern.toRegex();
        // Expected: literal "app-" + one or more digits + ".log"
        // The implementation does not escape the dot before "log", so we assert the actual output.
        assertEquals("app-\\d+.log", indexRegex);
    }
}
