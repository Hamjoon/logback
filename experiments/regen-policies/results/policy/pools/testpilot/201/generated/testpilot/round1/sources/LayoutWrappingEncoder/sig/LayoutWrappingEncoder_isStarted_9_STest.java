package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link LayoutWrappingEncoder#isStarted()}.
 */
public class LayoutWrappingEncoder_isStarted_9_STest {

    @Test
    public void testIsStarted() {
        // Create the encoder without a layout.
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();

        // Initially the encoder is not started.
        assertFalse("Encoder should not be started before start()", encoder.isStarted());

        // Starting without a layout must leave the encoder not started.
        encoder.start();
        assertFalse("Encoder should not be started when layout is missing", encoder.isStarted());

        // Prepare a mock layout that reports itself as started.
        @SuppressWarnings("unchecked")
        Layout<String> layout = Mockito.mock(Layout.class);
        Mockito.when(layout.isStarted()).thenReturn(true);

        // Set the layout and start the encoder again.
        encoder.setLayout(layout);
        encoder.start();

        // Now the encoder should be started because both the encoder and the layout are started.
        assertTrue("Encoder should be started when layout is present and started", encoder.isStarted());
    }
}
