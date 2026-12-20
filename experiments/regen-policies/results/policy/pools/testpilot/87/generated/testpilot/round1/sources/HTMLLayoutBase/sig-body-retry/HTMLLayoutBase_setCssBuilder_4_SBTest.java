package ch.qos.logback.core.html;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class HTMLLayoutBase_setCssBuilder_4_SBTest {

    @Test
    public void testSetCssBuilder() throws Exception {
        // Create a concrete instance of the abstract HTMLLayoutBase via an anonymous subclass
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            protected Map<String, String> getDefaultConverterMap() {
                // For the purpose of this test an empty map is sufficient
                return Collections.emptyMap();
            }
        };

        // Verify that the default cssBuilder field is null
        Field cssField = HTMLLayoutBase.class.getDeclaredField("cssBuilder");
        cssField.setAccessible(true);
        assertNull("cssBuilder should be null before setting", cssField.get(layout));

        // Create a concrete CssBuilder instance and set it
        CssBuilder builder = new CssBuilder() {
            @Override
            public void addRule(String selector, String property, String value) {
                // no‑op for test
            }

            @Override
            public String build() {
                return "";
            }
        };
        layout.setCssBuilder(builder);

        // Verify that the field now holds the same instance
        Object storedBuilder = cssField.get(layout);
        assertSame("cssBuilder should be the instance that was set", builder, storedBuilder);

        // Set the cssBuilder to null and verify the field is cleared
        layout.setCssBuilder(null);
        assertNull("cssBuilder should be null after setting null", cssField.get(layout));
    }
}
