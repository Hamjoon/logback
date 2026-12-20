package ch.qos.logback.core.encoder;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link LayoutWrappingEncoder#footerBytes()}.
 */
public class LayoutWrappingEncoder_footerBytes_7_STest {

    @Test
    public void testFooterBytes() {
        // ----- Scenario 1: encoder with a layout that provides a footer -----
        Layout<Object> layoutWithFooter = new Layout<Object>() {
            @Override
            public byte[] getHeader() {
                return null;
            }

            @Override
            public byte[] getFooter() {
                return "my-footer".getBytes();
            }

            @Override
            public String doLayout(Object event) {
                return null;
            }
        };

        LayoutWrappingEncoder<Object> encoderWithLayout = new LayoutWrappingEncoder<>();
        encoderWithLayout.setLayout(layoutWithFooter);

        byte[] actualFooter = encoderWithLayout.footerBytes();
        assertArrayEquals("Footer bytes should be delegated to the layout",
                "my-footer".getBytes(), actualFooter);

        // ----- Scenario 2: encoder without a layout (null) -----
        LayoutWrappingEncoder<Object> encoderWithoutLayout = new LayoutWrappingEncoder<>();
        byte[] actualEmpty = encoderWithoutLayout.footerBytes();
        assertArrayEquals("When no layout is set, footerBytes should return an empty array",
                new byte[0], actualEmpty);
    }
}
