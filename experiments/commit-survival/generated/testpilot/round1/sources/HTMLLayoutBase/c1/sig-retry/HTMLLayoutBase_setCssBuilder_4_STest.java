package ch.qos.logback.core.html;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link HTMLLayoutBase#setCssBuilder(CssBuilder)}.
 */
public class HTMLLayoutBase_setCssBuilder_4_STest {

    /**
     * A minimal concrete implementation of {@link HTMLLayoutBase} so that we can
     * instantiate it. The {@code doLayout} method is not used in this test.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {

        @Override
        public String doLayout(Object event) {
            return "";
        }

        /**
         * {@link HTMLLayoutBase} requires subclasses to provide a default
         * converter map. For the purpose of this test an empty map is sufficient.
         */
        @Override
        public Map<String, String> getDefaultConverterMap() {
            return Collections.emptyMap();
        }
    }

    @Test
    public void testSetCssBuilder() throws Exception {
        // Arrange: create layout instance and a mock CssBuilder
        TestHTMLLayout layout = new TestHTMLLayout();
        CssBuilder mockBuilder = Mockito.mock(CssBuilder.class);

        // Act: set the mock builder
        layout.setCssBuilder(mockBuilder);

        // Assert: the private field "cssBuilder" now holds the mock instance
        Field cssBuilderField = HTMLLayoutBase.class.getDeclaredField("cssBuilder");
        cssBuilderField.setAccessible(true);
        Object fieldValue = cssBuilderField.get(layout);
        assertSame("cssBuilder field should reference the mock instance", mockBuilder, fieldValue);

        // Act again: set the builder to null
        layout.setCssBuilder(null);

        // Assert: the field is now null
        Object nullFieldValue = cssBuilderField.get(layout);
        assertSame("cssBuilder field should be null after setting null", null, nullFieldValue);
    }
}
