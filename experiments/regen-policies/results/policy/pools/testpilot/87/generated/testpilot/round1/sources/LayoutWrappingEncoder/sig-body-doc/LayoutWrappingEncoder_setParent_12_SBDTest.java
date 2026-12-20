package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link LayoutWrappingEncoder#setParent(ContextAware)}.
 */
public class LayoutWrappingEncoder_setParent_12_SBDTest {

    @Test
    public void testSetParent() throws Exception {
        // Arrange: create an encoder instance and a mock ContextAware parent
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        ContextAware mockParent = Mockito.mock(ContextAware.class);

        // Act: set the parent on the encoder
        encoder.setParent(mockParent);

        // Assert: the private 'parent' field of EncoderBase (superclass) now holds the mock
        Field parentField = encoder.getClass().getSuperclass().getDeclaredField("parent");
        parentField.setAccessible(true);
        Object actualParent = parentField.get(encoder);

        assertSame("The parent field should reference the mock ContextAware instance",
                mockParent, actualParent);
    }
}
