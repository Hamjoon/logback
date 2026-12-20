package ch.qos.logback.core.html;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class HTMLLayoutBase_getContentType_9_SBTest {

    @Test
    public void testGetContentType() {
        // Create a minimal concrete instance of the abstract HTMLLayoutBase.
        // The only abstract members are doLayout(...) and getDefaultConverterSupplierMap().
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Not needed for this test
                return null;
            }

            @Override
            protected Map<String, Supplier<Converter<Object>>> getDefaultConverterSupplierMap() {
                // Return an empty map – sufficient for the purpose of this test.
                return Collections.emptyMap();
            }
        };

        // Verify that the content type is exactly "text/html".
        String contentType = layout.getContentType();
        assertNotNull("Content type should not be null", contentType);
        assertEquals("text/html", contentType);
    }
}
