package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link LayoutWrappingEncoder#encode(Object)}.
 */
public class LayoutWrappingEncoder_encode_8_SBTest {

    @Test
    public void testEncode() {
        // Arrange: mock a Layout that returns a known string
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = (Layout<Object>) Mockito.mock(Layout.class);
        String expectedText = "Hello Logback!\n";
        Mockito.when(mockLayout.doLayout(Mockito.any())).thenReturn(expectedText);

        // Create the encoder and wire the mock layout
        LayoutWrappingEncoder<Object> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(mockLayout);
        encoder.setCharset(StandardCharsets.UTF_8);
        encoder.start(); // required to make the encoder operational

        // Act: encode a dummy event
        Object dummyEvent = new Object();
        byte[] encoded = encoder.encode(dummyEvent);

        // Assert: the result matches the layout output converted to bytes
        assertNotNull("Encoded byte array should not be null", encoded);
        assertArrayEquals("Encoded bytes should match layout output",
                expectedText.getBytes(StandardCharsets.UTF_8), encoded);

        // Verify that the layout was invoked exactly once with the same event
        Mockito.verify(mockLayout, Mockito.times(1)).doLayout(dummyEvent);
    }
}
