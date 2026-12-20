package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.OutputStreamAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link LayoutWrappingEncoder#setImmediateFlush(boolean)}.
 */
public class LayoutWrappingEncoder_setImmediateFlush_5_SDTest {

    @Test
    public void testSetImmediateFlush() {
        // Create the encoder and a dummy layout (required for a functional encoder)
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        @SuppressWarnings("unchecked")
        Layout<String> dummyLayout = Mockito.mock(Layout.class);
        encoder.setLayout(dummyLayout);

        // Verify the default value is true
        assertTrue("Default immediateFlush should be true", encoder.isImmediateFlush());

        // Mock an OutputStreamAppender and attach it to the encoder
        @SuppressWarnings("unchecked")
        OutputStreamAppender<String> mockAppender = Mockito.mock(OutputStreamAppender.class);
        encoder.setAppender(mockAppender);

        // Change the flag to false and verify both the encoder state and the appender interaction
        encoder.setImmediateFlush(false);
        assertFalse("immediateFlush should be false after setter", encoder.isImmediateFlush());
        Mockito.verify(mockAppender, Mockito.times(1)).setImmediateFlush(false);

        // Reset interactions and set the flag back to true
        Mockito.reset(mockAppender);
        encoder.setImmediateFlush(true);
        assertTrue("immediateFlush should be true after setter", encoder.isImmediateFlush());
        Mockito.verify(mockAppender, Mockito.times(1)).setImmediateFlush(true);
    }
}
