package ch.qos.logback.core.html;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.HashMap;

/**
 * Test for {@link HTMLLayoutBase#getPattern()} and {@link HTMLLayoutBase#setPattern(String)}.
 *
 * The original test failed because {@code HTMLLayoutBase} is abstract and requires an
 * implementation of {@code getDefaultConverterMap()}.  The anonymous subclass now
 * provides a minimal implementation returning an empty map, which is sufficient for
 * exercising the pattern handling logic.
 */
public class HTMLLayoutBase_getPattern_2_SBDTest {

    @Test
    public void testGetPattern() {
        // Create a minimal concrete instance of HTMLLayoutBase.
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String getContentType() {
                // HTMLLayoutBase requires a concrete content type.
                return "text/html";
            }

            @Override
            protected Map<String, String> getDefaultConverterMap() {
                // For the purpose of this test an empty map is sufficient.
                return new HashMap<>();
            }
        };

        // Verify that the default pattern is non‑null (the class supplies a default).
        assertNotNull("Default pattern should not be null", layout.getPattern());

        // Set a custom conversion pattern and verify that getPattern returns it.
        String customPattern = "%d{HH:mm:ss} %-5level %logger - %msg%n";
        layout.setPattern(customPattern);
        assertEquals(
                "The pattern returned by getPattern() should match the one set via setPattern()",
                customPattern,
                layout.getPattern()
        );
    }
}
