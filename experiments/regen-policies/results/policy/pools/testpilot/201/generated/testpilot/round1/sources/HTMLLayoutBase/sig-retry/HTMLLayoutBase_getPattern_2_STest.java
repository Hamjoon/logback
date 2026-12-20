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

import java.util.Collections;
import java.util.Map;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class HTMLLayoutBase_getPattern_2_STest {

    @Test
    public void testGetPattern() {
        // Create a minimal concrete subclass of the abstract HTMLLayoutBase
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // No real formatting needed for this test
                return "";
            }

            // HTMLLayoutBase has an abstract method that must be implemented.
            // For the purpose of this test we can safely return an empty map.
            @Override
            protected Map<String, Supplier<Converter>> getDefaultConverterSupplierMap() {
                return Collections.emptyMap();
            }
        };

        // Before start() the pattern is not initialised (null)
        assertNull("Pattern should be null before the layout is started", layout.getPattern());

        // Start the layout – this should initialise the default pattern
        layout.start();

        // Verify that the default pattern defined by HTMLLayoutBase is applied
        assertEquals("Default pattern should be applied after start()", "%date %level %logger %msg", layout.getPattern());

        // Change the pattern and verify that the getter reflects the new value
        String customPattern = "%thread %msg %n";
        layout.setPattern(customPattern);
        assertEquals("Getter should return the pattern that was set", customPattern, layout.getPattern());

        // Clean up
        layout.stop();
    }
}
