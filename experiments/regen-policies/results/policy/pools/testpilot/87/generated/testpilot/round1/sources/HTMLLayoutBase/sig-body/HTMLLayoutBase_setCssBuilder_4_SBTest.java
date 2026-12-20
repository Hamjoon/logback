package ch.qos.logback.core.html;

import ch.qos.logback.core.html.HTMLLayoutBase;
import ch.qos.logback.core.html.CssBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class HTMLLayoutBase_setCssBuilder_4_SBTest {

    @Test
    public void testSetCssBuilder() throws Exception {
        // Create a concrete instance of the abstract HTMLLayoutBase via an anonymous subclass
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            // No additional behaviour needed for this test
        };

        // Verify that the default cssBuilder field is null
        Field cssField = HTMLLayoutBase.class.getDeclaredField("cssBuilder");
        cssField.setAccessible(true);
        assertNull("cssBuilder should be null before setting", cssField.get(layout));

        // Create a CssBuilder instance and set it
        CssBuilder builder = new CssBuilder();
        layout.setCssBuilder(builder);

        // Verify that the field now holds the same instance
        Object storedBuilder = cssField.get(layout);
        assertSame("cssBuilder should be the instance that was set", builder, storedBuilder);

        // Set the cssBuilder to null and verify the field is cleared
        layout.setCssBuilder(null);
        assertNull("cssBuilder should be null after setting null", cssField.get(layout));
    }
}
