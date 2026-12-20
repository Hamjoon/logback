package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;

import java.io.ByteArrayOutputStream;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link LayoutWrappingEncoder#setParent(ContextAware)}.
 */
public class LayoutWrappingEncoder_setParent_12_SBDTest {

    @Test
    public void testSetParent() {
        // Arrange: create encoder and mock collaborators
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();

        @SuppressWarnings("unchecked")
        Layout<String> layout = (Layout<String>) mock(Layout.class);
        // Simulate a layout that throws an exception during doLayout
        when(layout.doLayout(anyString())).thenThrow(new RuntimeException("boom"));
        encoder.setLayout(layout);

        // Provide a dummy output stream – otherwise start() will fail
        encoder.setOutputStream(new ByteArrayOutputStream());

        ContextAware parent = mock(ContextAware.class);
        encoder.setParent(parent);

        // Act: start the encoder (which starts the layout) and invoke encode
        encoder.start();
        encoder.encode("test-message");

        // Assert: the parent should have been notified of the error
        verify(parent, times(1)).addError(
                argThat(msg -> msg != null && msg.contains("Failed to do layout")),
                any(RuntimeException.class)
        );
    }
}
