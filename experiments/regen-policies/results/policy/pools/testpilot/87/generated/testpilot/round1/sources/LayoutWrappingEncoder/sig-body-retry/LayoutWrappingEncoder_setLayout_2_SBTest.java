package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link LayoutWrappingEncoder#setLayout(Layout)}.
 */
public class LayoutWrappingEncoder_setLayout_2_SBTest {

    @Test
    public void testSetLayout() {
        // Arrange: create a mock Layout and a fresh encoder instance
        Layout<String> mockLayout = Mockito.mock(Layout.class);
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();

        // Pre‑condition: the encoder should have no layout assigned
        assertNull("Layout should be null before setLayout()", encoder.getLayout());

        // Act: assign the mock layout
        encoder.setLayout(mockLayout);

        // Assert: the layout field is now the mock we supplied
        assertSame("Layout should be the one set via setLayout()", mockLayout, encoder.getLayout());

        // Further behaviour: ensure encode() delegates to the layout
        String input = "testMessage";
        String formatted = "formattedMessage";
        Mockito.when(mockLayout.doLayout(input)).thenReturn(formatted);

        byte[] result = encoder.encode(input);
        byte[] expected = formatted.getBytes(StandardCharsets.UTF_8);
        assertArrayEquals("Encoded bytes should match layout output", expected, result);

        // Verify that the layout's doLayout method was invoked exactly once
        Mockito.verify(mockLayout, Mockito.times(1)).doLayout(input);
    }
}
