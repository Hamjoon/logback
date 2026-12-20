package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link LayoutWrappingEncoder#footerBytes()}.
 */
public class LayoutWrappingEncoder_footerBytes_7_STest {

    @Test
    public void testFooterBytes() {
        // ----- scenario 1: layout provides a footer byte array -----
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = Mockito.mock(Layout.class);
        byte[] expectedFooter = "my-footer".getBytes(CoreConstants.UTF_8);
        Mockito.when(mockLayout.getFooterBytes()).thenReturn(expectedFooter);

        LayoutWrappingEncoder<Object> encoderWithLayout = new LayoutWrappingEncoder<>();
        encoderWithLayout.setLayout(mockLayout);
        encoderWithLayout.start(); // start to mimic normal lifecycle

        byte[] actualFooter = encoderWithLayout.footerBytes();
        assertArrayEquals("The footer bytes returned by the encoder must match the layout's footer bytes",
                expectedFooter, actualFooter);

        // ----- scenario 2: no layout is set -----
        LayoutWrappingEncoder<Object> encoderWithoutLayout = new LayoutWrappingEncoder<>();
        encoderWithoutLayout.start(); // start without a layout

        assertNull("When no layout is configured, footerBytes() should return null",
                encoderWithoutLayout.footerBytes());
    }
}
