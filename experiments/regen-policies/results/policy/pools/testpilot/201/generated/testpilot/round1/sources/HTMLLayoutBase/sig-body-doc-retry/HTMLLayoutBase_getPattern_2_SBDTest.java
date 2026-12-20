package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.ConverterUtil;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Tests for {@link HTMLLayoutBase#getPattern()}.
 */
public class HTMLLayoutBase_getPattern_2_SBDTest {

    /**
     * Verifies that {@code getPattern()} returns {@code null} before a pattern is set,
     * and returns the exact value that was supplied via {@code setPattern(String)}.
     */
    @Test
    public void testGetPattern() {
        // Create a minimal concrete subclass of the abstract HTMLLayoutBase.
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            /**
             * Provide a concrete implementation of the abstract method required by
             * {@link HTMLLayoutBase}. For the purpose of this test an empty map is
             * sufficient because we never invoke the conversion machinery.
             */
            @Override
            protected Map<String, Supplier<Converter<Object>>> getDefaultConverterSupplierMap() {
                return Collections.emptyMap();
            }
        };

        // By contract the pattern should be {@code null} before any explicit configuration.
        assertNull("Pattern should be null before being set", layout.getPattern());

        // Define a test pattern and assign it to the layout.
        String testPattern = "%d{HH:mm:ss.SSS} %-5level %logger - %msg%n";
        layout.setPattern(testPattern);

        // Verify that getPattern() now returns the exact string we set.
        assertEquals(
                "Pattern returned by getPattern() does not match the value set via setPattern()",
                testPattern,
                layout.getPattern()
        );
    }
}
