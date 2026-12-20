package ch.qos.logback.core.encoder;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link LayoutWrappingEncoder#footerBytes()}.
 */
public class LayoutWrappingEncoder_footerBytes_7_STest {

    @Test
    public void testFooterBytes() {
        // ----- Scenario 1: encoder with a layout that provides a footer -----
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = (Layout<Object>) Mockito.mock(Layout.class);
        byte[] expectedFooter = "my-footer".getBytes();
        Mockito.when(mockLayout.getFooter()).thenReturn(expectedFooter);

        LayoutWrappingEncoder<Object> encoderWithLayout = new LayoutWrappingEncoder<>();
        encoderWithLayout.setLayout(mockLayout);

        byte[] actualFooter = encoderWithLayout.footerBytes();
        assertArrayEquals("Footer bytes should be delegated to the layout", expectedFooter, actualFooter);

        // ----- Scenario 2: encoder without a layout (null) -----
        LayoutWrappingEncoder<Object> encoderWithoutLayout = new LayoutWrappingEncoder<>();
        byte[] actualEmpty = encoderWithoutLayout.footerBytes();
        assertArrayEquals("When no layout is set, footerBytes should return EMPTY_BYTE_ARRAY",
                CoreConstants.EMPTY_BYTE_ARRAY, actualEmpty);
    }
}
