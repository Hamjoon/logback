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
        // Create the encoder – it should not be started initially.
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        assertFalse("Encoder should not be started before start()", encoder.isStarted());

        // Mock a Layout and inject it.
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = (Layout<String>) Mockito.mock(Layout.class);
        encoder.setLayout(mockLayout);

        // Start the encoder – now it must be started.
        encoder.start();
        assertTrue("Encoder should be started after successful start()", encoder.isStarted());

        // Stop the encoder – it should report not started again.
        encoder.stop();
        assertFalse("Encoder should not be started after stop()", encoder.isStarted());
    }
}
