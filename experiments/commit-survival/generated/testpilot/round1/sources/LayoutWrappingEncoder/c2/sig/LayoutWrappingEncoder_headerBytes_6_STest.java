package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link LayoutWrappingEncoder#headerBytes()}.
 */
public class LayoutWrappingEncoder_headerBytes_6_STest {

    @Test
    public void testHeaderBytes() {
        // Create the encoder under test
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();

        // Mock a Layout that returns a non‑null header
        @SuppressWarnings("unchecked")
        Layout<String> layoutWithHeader = (Layout<String>) Mockito.mock(Layout.class);
        Mockito.when(layoutWithHeader.getHeader()).thenReturn("HEADER");

        // Wire the mock layout into the encoder and start it (initialises charset)
        encoder.setLayout(layoutWithHeader);
        encoder.start();

        // Verify that headerBytes() returns the correct byte representation
        byte[] headerBytes = encoder.headerBytes();
        assertNotNull("headerBytes should not be null when layout provides a header", headerBytes);
        byte[] expected = "HEADER".getBytes(encoder.getCharset());
        assertArrayEquals("headerBytes should match the layout header encoded with the encoder charset",
                expected, headerBytes);

        // Now change the mock to return null and verify that headerBytes() returns null
        Mockito.when(layoutWithHeader.getHeader()).thenReturn(null);
        byte[] nullHeader = encoder.headerBytes();
        assertNull("headerBytes should be null when layout header is null", nullHeader);
    }
}
