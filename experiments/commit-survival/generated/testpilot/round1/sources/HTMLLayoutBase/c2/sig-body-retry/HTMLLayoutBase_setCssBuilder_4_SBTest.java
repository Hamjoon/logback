package ch.qos.logback.core.html;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;

/**
 * Tests for {@link HTMLLayoutBase#setCssBuilder(CssBuilder)}.
 */
public class HTMLLayoutBase_setCssBuilder_4_SBTest {

    @Test
    public void testSetCssBuilder() throws Exception {
        // Create a minimal concrete instance of the abstract HTMLLayoutBase
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override public String getHeader() { return ""; }
            @Override public String getFooter() { return ""; }
            @Override public String getRowStart() { return ""; }
            @Override public String getRowEnd() { return ""; }
            @Override public String getColumnStart() { return ""; }
            @Override public String getColumnEnd() { return ""; }
            @Override public String getTitle() { return ""; }
            @Override public String getPattern() { return ""; }
            @Override public Map<String, String> getDefaultConverterMap() {
                // Return an empty map – the concrete implementation does not need any converters for this test
                return Collections.emptyMap();
            }
        };

        // Mock a CssBuilder instance
        CssBuilder mockBuilder = Mockito.mock(CssBuilder.class);

        // Set the mock builder and verify the internal field is updated
        layout.setCssBuilder(mockBuilder);
        Field cssBuilderField = HTMLLayoutBase.class.getDeclaredField("cssBuilder");
        cssBuilderField.setAccessible(true);
        Object storedBuilder = cssBuilderField.get(layout);
        assertSame("The cssBuilder field should reference the mock instance", mockBuilder, storedBuilder);

        // Set null and verify the field is cleared
        layout.setCssBuilder(null);
        assertNull("The cssBuilder field should be null after setting null", cssBuilderField.get(layout));
    }
}
