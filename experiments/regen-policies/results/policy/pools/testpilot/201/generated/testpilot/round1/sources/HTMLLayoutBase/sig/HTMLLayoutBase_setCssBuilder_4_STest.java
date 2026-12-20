package ch.qos.logback.core.html;

import ch.qos.logback.core.html.HTMLLayoutBase;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class HTMLLayoutBase_setCssBuilder_4_STest {

    @Test
    public void testSetCssBuilder() throws Exception {
        // Create a concrete instance of the abstract HTMLLayoutBase using an anonymous subclass
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            // No additional implementation needed for this test
        };

        // Create a CssBuilder instance (the nested static class of HTMLLayoutBase)
        HTMLLayoutBase.CssBuilder builder = new HTMLLayoutBase.CssBuilder();

        // Invoke the method under test
        layout.setCssBuilder(builder);

        // Use reflection to access the private/protected field that stores the builder
        Field cssBuilderField = HTMLLayoutBase.class.getDeclaredField("cssBuilder");
        cssBuilderField.setAccessible(true);
        Object fieldValue = cssBuilderField.get(layout);

        // Verify that the field now holds the same instance that was passed to setCssBuilder
        assertNotNull("cssBuilder field should not be null after setCssBuilder", fieldValue);
        assertSame("cssBuilder field should reference the builder passed to setCssBuilder",
                builder, fieldValue);
    }
}
