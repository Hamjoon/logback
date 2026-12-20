package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class LayoutWrappingEncoder_setParent_12_SDTest {

    @Test
    public void testSetParent() throws Exception {
        // Arrange: create encoder and its collaborators
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();

        @SuppressWarnings("unchecked")
        Layout<String> layout = (Layout<String>) Mockito.mock(Layout.class);
        encoder.setLayout(layout);

        ContextAware parent = Mockito.mock(ContextAware.class);

        // Act: invoke the method under test
        encoder.setParent(parent);

        // Assert: the private 'parent' field of EncoderBase (super‑class of LayoutWrappingEncoder)
        // must now hold the same reference we passed in.
        Field parentField = encoder.getClass().getSuperclass().getDeclaredField("parent");
        parentField.setAccessible(true);
        Object actualParent = parentField.get(encoder);
        assertSame("Parent should be set to the supplied ContextAware instance", parent, actualParent);
    }
}
