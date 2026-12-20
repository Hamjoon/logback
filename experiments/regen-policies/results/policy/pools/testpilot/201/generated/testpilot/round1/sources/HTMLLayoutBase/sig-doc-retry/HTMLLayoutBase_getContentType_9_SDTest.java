package ch.qos.logback.core.html;

import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.pattern.Converter;
import java.util.Collections;
import java.util.Map;
import java.util.function.Supplier;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link HTMLLayoutBase#getContentType()}.
 */
public class HTMLLayoutBase_getContentType_9_SDTest {

    @Test
    public void testGetContentType() {
        // HTMLLayoutBase is abstract, so we create a minimal concrete subclass.
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Not needed for this test.
                return null;
            }

            @Override
            protected Map<String, Supplier<Converter<Object>>> getDefaultConverterSupplierMap() {
                // No custom converters are needed for this test.
                return Collections.emptyMap();
            }
        };

        // The expected content type according to the Javadoc.
        String expected = "text/html";

        // Verify that getContentType returns the expected value.
        assertEquals("Content type should be text/html", expected, layout.getContentType());

        // Call it a second time to ensure the value is stable.
        assertEquals("Content type should remain constant across calls", expected, layout.getContentType());
    }
}
