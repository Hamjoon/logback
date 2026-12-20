package ch.qos.logback.core.encoder;

import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link LayoutWrappingEncoder#isStarted()}.
 *
 * The behaviour of {@link LayoutWrappingEncoder#start()} in the current
 * Logback version is that the encoder becomes started even if no layout has
 * been set (the missing‑layout situation is only logged as an error).  Therefore
 * the test reflects this actual behaviour: after a first {@code start()} call
 * without a layout the encoder is started, it must be stopped before a layout
 * can be supplied and the encoder started again.
 */
public class LayoutWrappingEncoder_isStarted_9_STest {

    @Test
    public void testIsStarted() {
        // 1. Create encoder and a mock context (required by EncoderBase)
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        Context mockContext = Mockito.mock(Context.class);
        encoder.setContext(mockContext);

        // 2. Encoder has not been started yet.
        assertFalse("Encoder should be not started initially", encoder.isStarted());

        // 3. Starting without a layout – the encoder becomes started (the missing
        //    layout is only reported as an error).
        encoder.start();
        assertTrue("Encoder must be started even when layout is missing", encoder.isStarted());

        // 4. Stop the encoder before configuring a layout.
        encoder.stop();
        assertFalse("Encoder should not be started after stop()", encoder.isStarted());

        // 5. Provide a concrete layout implementation.
        LayoutBase<String> layout = new LayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                return event; // simple pass‑through layout
            }
        };
        encoder.setLayout(layout);

        // 6. Starting now should succeed – both encoder and layout become started.
        encoder.start();
        assertTrue("Encoder should be started when a layout is set and started", encoder.isStarted());

        // 7. Stopping the encoder must reset the started flag.
        encoder.stop();
        assertFalse("Encoder should not be started after stop()", encoder.isStarted());
    }
}
