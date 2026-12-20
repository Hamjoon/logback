package ch.qos.logback.core.encoder;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link LayoutWrappingEncoder#setParent(ContextAware)}.
 */
public class LayoutWrappingEncoder_setParent_12_SBDTest {

    @Test
    public void testSetParent() {
        // Arrange: create an encoder instance and a mock ContextAware parent
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        ContextAware mockParent = Mockito.mock(ContextAware.class);

        // Act: set the parent on the encoder
        encoder.setParent(mockParent);

        // Assert: the encoder's parent (inherited from EncoderBase) now references the mock
        assertSame(
                "The parent field should reference the mock ContextAware instance",
                mockParent,
                encoder.getParent()
        );
    }
}
