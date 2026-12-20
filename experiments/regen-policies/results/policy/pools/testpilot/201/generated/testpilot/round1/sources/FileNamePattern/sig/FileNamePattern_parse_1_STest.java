package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;

public class FileNamePattern_parse_1_STest {

    @Test
    public void testParse() {
        // ---------- valid pattern ----------
        FileNamePattern valid = new FileNamePattern("log-%d{yyyy-MM-dd}.%i.log");
        // FileNamePattern needs a Context; ContextBase is a simple implementation.
        Context ctx = new ContextBase();
        valid.setContext(ctx);
        // The parse method does not start the component, we invoke it directly.
        valid.parse();

        // Verify that the internal primaryConverter was created and is a DynamicConverter
        try {
            Field primaryConverterField = FileNamePattern.class.getDeclaredField("primaryConverter");
            primaryConverterField.setAccessible(true);
            Object primaryConverter = primaryConverterField.get(valid);
            assertNotNull("primaryConverter should not be null after parsing a valid pattern", primaryConverter);
            assertTrue("primaryConverter should be a DynamicConverter for date patterns",
                    primaryConverter instanceof DynamicConverter);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection on FileNamePattern failed: " + e);
        }

        // ---------- invalid pattern ----------
        FileNamePattern invalid = new FileNamePattern("%d{yyyy-MM-dd"); // missing closing brace
        invalid.setContext(new ContextBase());

        try {
            invalid.parse();
            fail("Expected ScanException due to malformed pattern, but none was thrown.");
        } catch (ScanException e) {
            // Expected path – the message should contain something about an unclosed brace.
            assertThat(e.getMessage(), Matchers.containsString("unclosed"));
        }
    }
}
