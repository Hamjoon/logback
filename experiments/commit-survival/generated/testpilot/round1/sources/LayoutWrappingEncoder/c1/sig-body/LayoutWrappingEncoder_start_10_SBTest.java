package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.OutputStreamAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code start()} method of {@link LayoutWrappingEncoder}.
 * The test verifies that when {@code immediateFlush} is set and the parent
 * appender is an {@link OutputStreamAppender}, the encoder forwards the
 * {@code immediateFlush} value to the parent and marks itself as started.
 */
public class LayoutWrappingEncoder_start_10_SBTest {

    @Test
    public void testStart() {
        // Arrange ------------------------------------------------------------
        // Mock parent appender
        @SuppressWarnings("unchecked")
        OutputStreamAppender<String> mockParent = Mockito.mock(OutputStreamAppender.class);

        // Mock layout (required by the encoder, but not used in start())
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = Mockito.mock(Layout.class);

        // Create the encoder under test
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();

        // Set required collaborators
        encoder.setParent(mockParent);
        encoder.setLayout(mockLayout);
        encoder.setImmediateFlush(Boolean.TRUE); // non‑null value triggers the branch

        // Act ----------------------------------------------------------------
        encoder.start();

        // Assert -------------------------------------------------------------
        // Verify that the encoder delegated the immediateFlush flag to the parent
        Mockito.verify(mockParent, Mockito.times(1)).setImmediateFlush(true);

        // Verify that the encoder reports itself as started
        assertTrue("Encoder should be marked as started after start()", encoder.isStarted());
    }
}
