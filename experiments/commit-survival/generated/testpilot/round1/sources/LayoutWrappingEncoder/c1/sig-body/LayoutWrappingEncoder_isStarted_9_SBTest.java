package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link LayoutWrappingEncoder#isStarted()}.
 */
public class LayoutWrappingEncoder_isStarted_9_SBTest {

    @Test
    public void testIsStarted() {
        // Create the encoder and a mock layout
        LayoutWrappingEncoder<Object> encoder = new LayoutWrappingEncoder<>();
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = (Layout<Object>) Mockito.mock(Layout.class);
        encoder.setLayout(mockLayout);

        // Before start the encoder must not be started
        assertFalse("Encoder should not be started before start()", encoder.isStarted());

        // Start the encoder – this should start the layout and set the started flag
        encoder.start();
        assertTrue("Encoder should be started after start()", encoder.isStarted());

        // Stop the encoder – this should clear the started flag
        encoder.stop();
        assertFalse("Encoder should not be started after stop()", encoder.isStarted());
    }
}
