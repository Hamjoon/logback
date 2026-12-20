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

import java.util.Collections;
import java.util.Map;

/**
 * Test for {@link HTMLLayoutBase#setTitle(String)}.
 */
public class HTMLLayoutBase_setTitle_7_STest {

    @Test
    public void testSetTitle() {
        // Create a minimal concrete instance of the abstract HTMLLayoutBase.
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Not needed for this test.
                return null;
            }

            @Override
            public Map<String, String> getDefaultConverterMap() {
                // Provide an empty map – the test does not depend on any converters.
                return Collections.emptyMap();
            }
        };

        // Verify that the default title is non‑null (the implementation supplies a default).
        assertNotNull("Default title should be non‑null", layout.getTitle());

        // Set a new title and verify that the getter reflects the change.
        String expectedTitle = "My Custom HTML Log Title";
        layout.setTitle(expectedTitle);
        assertEquals("Title should be updated by setTitle()", expectedTitle, layout.getTitle());

        // Setting the title to null should result in a null title (the contract of setTitle allows null).
        layout.setTitle(null);
        assertNull("Title should become null after setting null", layout.getTitle());
    }
}
