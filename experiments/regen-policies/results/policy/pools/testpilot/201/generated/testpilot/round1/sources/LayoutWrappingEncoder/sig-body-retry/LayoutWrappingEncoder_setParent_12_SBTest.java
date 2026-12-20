package ch.qos.logback.core.encoder;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests for {@link LayoutWrappingEncoder#setParent(ContextAware)}.
 */
public class LayoutWrappingEncoder_setParent_12_SBTest {

    @Test
    public void testSetParent() throws Exception {
        // Arrange: create the encoder and a mock ContextAware
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        ContextAware mockParent = Mockito.mock(ContextAware.class);

        // Act: set the parent
        encoder.setParent(mockParent);

        // Assert: the private 'parent' field (declared in EncoderBase) now holds the mock
        // Locate the field in EncoderBase (the direct superclass of LayoutWrappingEncoder)
        Field parentField = EncoderBase.class.getDeclaredField("parent");
        parentField.setAccessible(true);
        Object actualParent = parentField.get(encoder);
        assertSame("Parent should be the mock instance set via setParent()", mockParent, actualParent);

        // Act again: set parent to null
        encoder.setParent(null);

        // Assert: the field is now null
        Object afterNull = parentField.get(encoder);
        assertNull("Parent should be null after setting null", afterNull);
    }
}
