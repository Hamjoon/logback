package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link LayoutWrappingEncoder#setCharset(java.nio.charset.Charset)}.
 */
public class LayoutWrappingEncoder_setCharset_4_SDTest {

    @Test
    public void testSetCharset() {
        // Arrange ------------------------------------------------------------
        // Create the encoder under test
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();

        // Mock a Layout that the encoder will wrap
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = (Layout<String>) Mockito.mock(Layout.class);
        // The layout should return a known string when doLayout is called
        String event = "sample-event";
        String layoutResult = "encoded-message";
        Mockito.when(mockLayout.doLayout(event)).thenReturn(layoutResult);
        // layout.start() is called during encoder.start()
        Mockito.doNothing().when(mockLayout).start();

        // Wire the mock layout into the encoder
        encoder.setLayout(mockLayout);
        // Start the encoder so that it is ready for encoding
        encoder.start();

        // Act ----------------------------------------------------------------
        // Set a specific charset
        Charset charset = StandardCharsets.UTF_16;
        encoder.setCharset(charset);

        // Encode the event
        byte[] encodedBytes = encoder.encode(event);

        // Assert -------------------------------------------------------------
        // Verify that the layout received the charset via setCharset
        Mockito.verify(mockLayout).setCharset(charset);

        // Verify that the layout's doLayout method was invoked
        Mockito.verify(mockLayout).doLayout(event);

        // The bytes produced must be exactly the layout string encoded with the chosen charset
        byte[] expectedBytes = layoutResult.getBytes(charset);
        assertThat(encodedBytes, is(equalTo(expectedBytes)));
    }
}
