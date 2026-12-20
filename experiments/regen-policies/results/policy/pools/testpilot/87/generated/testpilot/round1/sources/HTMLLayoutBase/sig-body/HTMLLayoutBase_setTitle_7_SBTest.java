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

import java.lang.reflect.Field;

/**
 * Test class for {@link HTMLLayoutBase#setTitle(String)}.
 */
public class HTMLLayoutBase_setTitle_7_SBTest {

    @Test
    public void testSetTitle() throws Exception {
        // Create a concrete instance of the abstract HTMLLayoutBase via an anonymous subclass.
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Not needed for this test.
                return null;
            }
        };

        // Verify the default title is null (or empty depending on implementation).
        Field titleField = HTMLLayoutBase.class.getDeclaredField("title");
        titleField.setAccessible(true);
        assertNull("Initial title should be null", titleField.get(layout));

        // Set a new title.
        String expectedTitle = "Test HTML Report";
        layout.setTitle(expectedTitle);

        // Retrieve the value via reflection and assert it was set correctly.
        Object actualTitle = titleField.get(layout);
        assertEquals("Title should be set to the provided value", expectedTitle, actualTitle);
    }
}
