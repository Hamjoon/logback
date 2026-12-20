package ch.qos.logback.core.encoder;

import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link LayoutWrappingEncoder#footerBytes()}.
 */
public class LayoutWrappingEncoder_footerBytes_7_STest {

    @Test
    public void testFooterBytes() {
        // ----- scenario 1: layout provides a footer byte array -----
        LayoutBase<Object> layout = new LayoutBase<>();
        layout.setFooter("my-footer");
        layout.start(); // Layout must be started before use

        LayoutWrappingEncoder<Object> encoderWithLayout = new LayoutWrappingEncoder<>();
        encoderWithLayout.setLayout(layout);
        encoderWithLayout.start(); // start to mimic normal lifecycle

        byte[] expectedFooter = "my-footer".getBytes(StandardCharsets.UTF_8);
        byte[] actualFooter = encoderWithLayout.footerBytes();

        assertArrayEquals(
                "The footer bytes returned by the encoder must match the layout's footer bytes",
                expectedFooter,
                actualFooter
        );

        // ----- scenario 2: no layout is set -----
        LayoutWrappingEncoder<Object> encoderWithoutLayout = new LayoutWrappingEncoder<>();
        encoderWithoutLayout.start(); // start without a layout

        assertNull(
                "When no layout is configured, footerBytes() should return null",
                encoderWithoutLayout.footerBytes()
        );
    }
}
