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
import java.util.HashMap;
import java.util.Map;

/**
 * Test for {@link HTMLLayoutBase#setTitle(String)}.
 */
public class HTMLLayoutBase_setTitle_7_STest {

    @Test
    public void testSetTitle() throws Exception {
        // HTMLLayoutBase is abstract, so we create a minimal concrete subclass.
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Not needed for this test.
                return "";
            }

            @Override
            public Map<String, Converter<?>> getDefaultConverterMap() {
                // Provide an empty converter map – sufficient for this test.
                return new HashMap<>();
            }
        };

        // Verify the initial state (title may be null or a default value; we only care that it changes).
        Field titleField = HTMLLayoutBase.class.getDeclaredField("title");
        titleField.setAccessible(true);
        Object initialTitle = titleField.get(layout);

        // Set a new title.
        String newTitle = "My Custom Log Title";
        layout.setTitle(newTitle);

        // Retrieve the title field again and assert it was updated.
        Object updatedTitle = titleField.get(layout);
        assertEquals("The title should be updated by setTitle()", newTitle, updatedTitle);

        // Ensure that setting the title to null does not throw and results in a null field.
        layout.setTitle(null);
        Object nullTitle = titleField.get(layout);
        assertNull("The title should be null after setting null", nullTitle);

        // Restore the original title (if any) to avoid side‑effects for other tests.
        if (initialTitle != null) {
            layout.setTitle(initialTitle.toString());
            assertEquals("Title should be restored to its original value", initialTitle, titleField.get(layout));
        }
    }
}
