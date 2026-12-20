package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class LayoutWrappingEncoder_footerBytes_7_STest {

    @Test
    public void testFooterBytes() {
        // ----- scenario 1: encoder has a layout that supplies a footer -----
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = Mockito.mock(Layout.class);
        byte[] expectedFooter = "footer".getBytes(CoreConstants.UTF_8);
        Mockito.when(mockLayout.getFooterBytes()).thenReturn(expectedFooter);

        LayoutWrappingEncoder<Object> encoderWithLayout = new LayoutWrappingEncoder<>();
        encoderWithLayout.setLayout(mockLayout);

        byte[] actualFooter = encoderWithLayout.footerBytes();
        // the encoder should return exactly the byte array supplied by the layout
        assertThat(actualFooter, Matchers.sameInstance(expectedFooter));

        // ----- scenario 2: encoder has no layout set -----
        LayoutWrappingEncoder<Object> encoderWithoutLayout = new LayoutWrappingEncoder<>();
        assertNull("footerBytes() should return null when no layout is configured",
                encoderWithoutLayout.footerBytes());
    }
}
