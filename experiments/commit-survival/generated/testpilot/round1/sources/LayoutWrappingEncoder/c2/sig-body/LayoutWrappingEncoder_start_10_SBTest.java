package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests the {@code start()} method of {@link LayoutWrappingEncoder}.
 */
public class LayoutWrappingEncoder_start_10_SBTest {

    @Test
    public void testStart() {
        // Create a spy of the encoder so we can verify protected calls like addWarn()
        LayoutWrappingEncoder<String> encoder = Mockito.spy(new LayoutWrappingEncoder<>());

        // Configure the encoder: set immediateFlush to true
        encoder.setImmediateFlush(Boolean.TRUE);

        // Mock an OutputStreamAppender and make it the parent of the encoder
        @SuppressWarnings("unchecked")
        OutputStreamAppender<String> mockAppender = Mockito.mock(OutputStreamAppender.class);
        encoder.setParent(mockAppender); // parent is of type ContextAware, mockAppender implements it

        // Call start()
        encoder.start();

        // Verify that the encoder delegated the immediateFlush setting to the parent appender
        Mockito.verify(mockAppender, Mockito.times(1)).setImmediateFlush(true);

        // Verify that a warning was logged about setting immediateFlush
        Mockito.verify(encoder, Mockito.times(1))
                .addWarn(Mockito.matches("Setting the \"immediateFlush\" property of the enclosing appender to .*"));

        // Verify that the encoder is marked as started
        assertTrue("Encoder should be started after start()", encoder.isStarted());
    }
}
