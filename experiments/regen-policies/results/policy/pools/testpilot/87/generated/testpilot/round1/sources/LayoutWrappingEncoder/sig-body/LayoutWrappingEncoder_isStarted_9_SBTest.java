package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class LayoutWrappingEncoder_isStarted_9_SBTest {

    @Test
    public void testIsStarted() {
        // Create the encoder instance (generic type String is sufficient for the test)
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();

        // Initially the encoder must not be started
        assertFalse("Encoder should not be started before start()", encoder.isStarted());

        // Prepare the required collaborators: a mock Layout and a mock Context
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = (Layout<String>) Mockito.mock(Layout.class);
        Context mockContext = Mockito.mock(Context.class);

        // Wire the encoder with its layout and context
        encoder.setLayout(mockLayout);
        encoder.setContext(mockContext);

        // Start the encoder – this should set the internal 'started' flag to true
        encoder.start();
        assertTrue("Encoder should be started after successful start()", encoder.isStarted());

        // Stop the encoder – the flag must be cleared again
        encoder.stop();
        assertFalse("Encoder should not be started after stop()", encoder.isStarted());
    }
}
