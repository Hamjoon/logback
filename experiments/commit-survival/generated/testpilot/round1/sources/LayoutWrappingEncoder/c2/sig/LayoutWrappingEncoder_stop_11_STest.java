package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@link LayoutWrappingEncoder#stop()} method.
 */
public class LayoutWrappingEncoder_stop_11_STest {

    @Test
    public void testStop() {
        // Arrange: create mocks for Layout and Context
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = (Layout<Object>) Mockito.mock(Layout.class);
        Context mockContext = Mockito.mock(Context.class);

        // Create the encoder and wire the mocks
        LayoutWrappingEncoder<Object> encoder = new LayoutWrappingEncoder<>();
        encoder.setContext(mockContext);
        encoder.setLayout(mockLayout);

        // Act: start the encoder (so it becomes started) and then stop it
        encoder.start();
        assertTrue("Encoder should be started after start()", encoder.isStarted());

        encoder.stop();

        // Assert: layout.stop() must have been invoked exactly once
        Mockito.verify(mockLayout, Mockito.times(1)).stop();

        // Encoder must report that it is no longer started
        assertFalse("Encoder should be stopped after stop()", encoder.isStarted());
    }
}
