package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.ConverterUtil;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link HTMLLayoutBase#getTitle()}.
 */
public class HTMLLayoutBase_getTitle_8_STest {

    @Test
    public void testGetTitle() {
        // HTMLLayoutBase is generic; we can use Object as the type argument.
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            // Provide a concrete implementation of the abstract method.
            @Override
            protected Map<String, String> getDefaultConverterMap() {
                // For the purpose of this test an empty map is sufficient.
                return new HashMap<>();
            }
        };

        // The default title should be non‑null (Logback uses a default value internally).
        assertNotNull("Default title must not be null", layout.getTitle());

        // Change the title and verify that the getter returns the new value.
        String newTitle = "My Custom Log Title";
        layout.setTitle(newTitle);
        assertEquals("Title should reflect the value set via setTitle()", newTitle, layout.getTitle());
    }
}
