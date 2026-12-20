package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link LayoutWrappingEncoder#setParent(ContextAware)}.
 */
public class LayoutWrappingEncoder_setParent_12_SBDTest {

    @Test
    public void testSetParent() throws Exception {
        // Arrange: create a LayoutWrappingEncoder instance and a mock ContextAware
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        // a dummy layout is required for the encoder to be in a usable state,
        // but it is not relevant for the setParent test.
        @SuppressWarnings("unchecked")
        Layout<String> dummyLayout = Mockito.mock(Layout.class);
        encoder.setLayout(dummyLayout);
        ContextAware mockParent = Mockito.mock(ContextAware.class);

        // Act: invoke the method under test
        encoder.setParent(mockParent);

        // Assert: the private field 'parent' must now reference the mockParent
        Field parentField = LayoutWrappingEncoder.class.getDeclaredField("parent");
        parentField.setAccessible(true);
        Object actualParent = parentField.get(encoder);
        assertSame("The parent field should be set to the supplied ContextAware instance",
                mockParent, actualParent);
    }
}
