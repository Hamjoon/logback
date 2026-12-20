package ch.qos.logback.core.html;

import ch.qos.logback.core.html.HTMLLayoutBase;
import ch.qos.logback.core.html.CssBuilder;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class HTMLLayoutBase_setCssBuilder_4_STest {

    @Test
    public void testSetCssBuilder() throws Exception {
        // Arrange: create a mock CssBuilder and a real‑method mock of the abstract HTMLLayoutBase
        CssBuilder mockCssBuilder = Mockito.mock(CssBuilder.class);
        HTMLLayoutBase<?> layout = Mockito.mock(HTMLLayoutBase.class, Mockito.CALLS_REAL_METHODS);

        // Act: set the CssBuilder
        layout.setCssBuilder(mockCssBuilder);

        // Use reflection to read the protected field 'cssBuilder' from the layout instance
        Field cssBuilderField = HTMLLayoutBase.class.getDeclaredField("cssBuilder");
        cssBuilderField.setAccessible(true);
        Object fieldValue = cssBuilderField.get(layout);

        // Assert: the field should contain the same instance we passed in
        assertSame("The cssBuilder field should be set to the provided instance", mockCssBuilder, fieldValue);

        // Act again: set the CssBuilder to null
        layout.setCssBuilder(null);
        Object nullFieldValue = cssBuilderField.get(layout);

        // Assert: the field should now be null
        assertNull("The cssBuilder field should be null after setting null", nullFieldValue);
    }
}
