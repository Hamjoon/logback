package ch.qos.logback.core.encoder;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link LayoutWrappingEncoder#footerBytes()}.
 */
public class LayoutWrappingEncoder_footerBytes_7_STest {

    @Test
    public void testFooterBytes() {
        // ----- Scenario 1: layout is set and returns a footer byte array -----
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = (Layout<Object>) Mockito.mock(Layout.class);
        byte[] expectedFooter = "my-footer".getBytes(StandardCharsets.UTF_8);
        Mockito.when(mockLayout.getFooter()).thenReturn(expectedFooter);

        LayoutWrappingEncoder<Object> encoderWithLayout = new LayoutWrappingEncoder<>();
        encoderWithLayout.setLayout(mockLayout);

        byte[] actualFooter = encoderWithLayout.footerBytes();

        // The encoder should delegate to the layout and return the exact same array.
        assertSame("footerBytes should return the same array provided by the layout", expectedFooter, actualFooter);
        assertArrayEquals("footerBytes content should match the layout's footer", expectedFooter, actualFooter);

        // ----- Scenario 2: no layout is set -----
        LayoutWrappingEncoder<Object> encoderWithoutLayout = new LayoutWrappingEncoder<>();

        byte[] footerWhenNoLayout = encoderWithoutLayout.footerBytes();

        // When no layout is configured the method must return null.
        assertNull("footerBytes should return null when layout is not set", footerWhenNoLayout);
    }
}
