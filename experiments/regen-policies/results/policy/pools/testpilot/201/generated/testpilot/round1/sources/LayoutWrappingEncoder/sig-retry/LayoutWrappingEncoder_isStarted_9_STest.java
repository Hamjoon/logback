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

        // Starting without a layout leaves the encoder started in the current Logback implementation.
        // (Older versions prevented this, but the current behavior starts the encoder even if the layout is missing.)
        encoder.start();
        assertTrue("Encoder should be started even when layout is missing (current implementation)", encoder.isStarted());

        // Prepare a mock layout that reports itself as started.
        @SuppressWarnings("unchecked")
        Layout<String> layout = Mockito.mock(Layout.class);
        Mockito.when(layout.isStarted()).thenReturn(true);

        // Set the layout and start the encoder again.
        encoder.setLayout(layout);
        encoder.start();

        // The encoder remains started because it was already started; the layout being present does not change that.
        assertTrue("Encoder should be started when layout is present and started", encoder.isStarted());
    }
}
