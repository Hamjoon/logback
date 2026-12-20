package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link LayoutWrappingEncoder#isStarted()}.
 */
public class LayoutWrappingEncoder_isStarted_9_STest {

    @Test
    public void testIsStarted() {
        // Create encoder and a mock context (required by EncoderBase)
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        Context mockContext = Mockito.mock(Context.class);
        encoder.setContext(mockContext);

        // 1. Encoder has not been started yet.
        assertFalse("Encoder should be not started initially", encoder.isStarted());

        // 2. Starting without a layout must leave the encoder not started.
        encoder.start();
        assertFalse("Encoder must remain not started when layout is missing", encoder.isStarted());

        // 3. Provide a concrete layout implementation.
        LayoutBase<String> layout = new LayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                return event; // simple pass‑through layout
            }
        };
        encoder.setLayout(layout);

        // 4. Starting now should succeed – both encoder and layout become started.
        encoder.start();
        assertTrue("Encoder should be started when a layout is set and started", encoder.isStarted());

        // 5. Stopping the encoder must reset the started flag.
        encoder.stop();
        assertFalse("Encoder should not be started after stop()", encoder.isStarted());
    }
}
