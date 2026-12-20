package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.nio.charset.StandardCharsets;

public class LayoutWrappingEncoder_footerBytes_7_STest {

    @Test
    public void testFooterBytes() {
        // ----- scenario 1: encoder has a layout that supplies a footer -----
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = Mockito.mock(Layout.class);
        String footerString = "footer";
        byte[] expectedFooter = footerString.getBytes(StandardCharsets.UTF_8);
        Mockito.when(mockLayout.getFooter()).thenReturn(footerString);

        LayoutWrappingEncoder<Object> encoderWithLayout = new LayoutWrappingEncoder<>();
        encoderWithLayout.setLayout(mockLayout);

        byte[] actualFooter = encoderWithLayout.footerBytes();
        // the encoder should return a byte array equal to the layout's footer string encoded in UTF‑8
        assertArrayEquals("footerBytes() should return the UTF‑8 bytes of the layout footer",
                expectedFooter, actualFooter);

        // ----- scenario 2: encoder has no layout set -----
        LayoutWrappingEncoder<Object> encoderWithoutLayout = new LayoutWrappingEncoder<>();
        assertNull("footerBytes() should return null when no layout is configured",
                encoderWithoutLayout.footerBytes());
    }
}
