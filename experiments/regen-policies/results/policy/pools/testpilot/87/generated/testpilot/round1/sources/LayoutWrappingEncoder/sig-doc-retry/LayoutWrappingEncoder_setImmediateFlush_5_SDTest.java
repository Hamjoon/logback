package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class LayoutWrappingEncoder_setImmediateFlush_5_SDTest {

    @Test
    public void testSetImmediateFlush() throws Exception {
        // Create the encoder under test
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();

        // Mock a Layout – the encoder needs a layout but its behaviour is irrelevant for this test
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = (Layout<String>) Mockito.mock(Layout.class);
        encoder.setLayout(mockLayout);

        // Verify default state (immediateFlush should be true)
        assertTrue("Default immediateFlush should be true", encoder.isImmediateFlush());

        // Call the method under test
        encoder.setImmediateFlush(false);

        // The encoder's own immediateFlush flag must be updated
        assertFalse("immediateFlush should be false after setter call", encoder.isImmediateFlush());
    }
}
