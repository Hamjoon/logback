package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class LayoutWrappingEncoder_setParent_12_SDTest {

    @Test
    public void testSetParent() {
        // Arrange: create encoder and its collaborators
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();

        @SuppressWarnings("unchecked")
        Layout<String> layout = (Layout<String>) Mockito.mock(Layout.class);
        encoder.setLayout(layout);

        ContextAware parent = Mockito.mock(ContextAware.class);

        // Act: invoke the method under test
        encoder.setParent(parent);

        // Assert: the parent set via setParent should be retrievable through the public getter
        // (EncoderBase#getParent). This works for all supported Logback versions.
        assertSame("Parent should be set to the supplied ContextAware instance",
                parent,
                ((EncoderBase<?>) encoder).getParent());
    }
}
