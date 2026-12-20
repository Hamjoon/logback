package ch.qos.logback.core.html;

import ch.qos.logback.core.pattern.Converter;
import java.util.Collections;
import java.util.Map;
import java.util.function.Supplier;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link HTMLLayoutBase#getPattern()}.
 *
 * The test verifies that:
 * <ul>
 *   <li>The default pattern is {@code null} when the layout is freshly instantiated.</li>
 *   <li>After invoking {@code setPattern(String)} the same value is returned by {@code getPattern()}.</li>
 * </ul>
 */
public class HTMLLayoutBase_getPattern_2_SBTest {

    @Test
    public void testGetPattern() {
        // Create a minimal concrete subclass of the abstract HTMLLayoutBase.
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Not needed for this test.
                return null;
            }

            @Override
            protected Map<String, Supplier<Converter<Object>>> getDefaultConverterSupplierMap() {
                // No converters are needed for this test.
                return Collections.emptyMap();
            }
        };

        // 1. Verify the initial state – pattern should be null.
        assertNull("Pattern should be null before it is set", layout.getPattern());

        // 2. Set a pattern and verify that getPattern returns the exact value.
        String expectedPattern = "%date %level %msg%n";
        layout.setPattern(expectedPattern);
        assertEquals(
                "Pattern returned by getPattern() must match the value set via setPattern()",
                expectedPattern,
                layout.getPattern()
        );
    }
}
