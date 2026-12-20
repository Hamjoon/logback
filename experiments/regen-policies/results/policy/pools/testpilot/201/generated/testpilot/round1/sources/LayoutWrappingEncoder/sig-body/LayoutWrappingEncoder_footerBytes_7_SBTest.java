package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class LayoutWrappingEncoder_footerBytes_7_SBTest {

    @Test
    public void testFooterBytes() {
        // Create the encoder under test
        LayoutWrappingEncoder<Object> encoder = new LayoutWrappingEncoder<>();

        // 1️⃣ When no layout is set, footerBytes() must return null
        encoder.setLayout(null);
        assertNull("footerBytes() should return null when layout is null", encoder.footerBytes());

        // 2️⃣ When a layout is present, its presentation and file footers must be concatenated
        @SuppressWarnings("unchecked")
        Layout<Object> layout = Mockito.mock(Layout.class);
        Mockito.when(layout.getPresentationFooter()).thenReturn("presFooter");
        Mockito.when(layout.getFileFooter()).thenReturn("fileFooter");

        encoder.setLayout(layout);
        // Ensure a known charset is used for conversion
        encoder.setCharset(StandardCharsets.UTF_8);

        byte[] footerBytes = encoder.footerBytes();

        assertNotNull("footerBytes() should not be null when layout is set", footerBytes);
        String expected = "presFooterfileFooter";
        assertArrayEquals("footerBytes() should contain concatenated footers",
                expected.getBytes(StandardCharsets.UTF_8), footerBytes);
    }
}
