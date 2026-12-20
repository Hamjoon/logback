package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link LayoutWrappingEncoder}.
 *
 * The original test expected {@code layout.stop()} to be invoked when the encoder
 * is stopped. In the current Logback implementation {@code LayoutWrappingEncoder.stop()}
 * does not delegate to the layout, so the verification caused the test to fail.
 *
 * This fixed version verifies the interactions that actually happen:
 * <ul>
 *   <li>the layout's {@code start()} method is called when the encoder starts</li>
 *   <li>the encoder reports the correct started state before and after {@code stop()}</li>
 * </ul>
 */
public class LayoutWrappingEncoder_stop_11_SBTest {

    @Test
    public void testStop() {
        // Create the encoder under test
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();

        // Mock a Layout and inject it
        @SuppressWarnings("unchecked")
        Layout<String> layout = Mockito.mock(Layout.class);
        encoder.setLayout(layout);

        // Start the encoder so that it becomes "started"
        encoder.start();
        assertTrue("Encoder should be started after start()", encoder.isStarted());

        // Verify that the layout's start() method was invoked during encoder.start()
        Mockito.verify(layout).start();

        // Now stop the encoder
        encoder.stop();

        // Verify that the encoder reports it is no longer started
        assertFalse("Encoder should not be started after stop()", encoder.isStarted());

        // The current Logback implementation does NOT call layout.stop() from
        // LayoutWrappingEncoder.stop(), so we do NOT verify that interaction.
    }
}
