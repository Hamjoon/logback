package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.nio.charset.StandardCharsets;

public class LayoutWrappingEncoder_footerBytes_7_SBTest {

    @Test
    public void testFooterBytes() {
        // ----- Scenario 1: layout is non‑null and both footers are present -----
        @SuppressWarnings("unchecked")
        Layout<String> layout = Mockito.mock(Layout.class);
        Mockito.when(layout.getPresentationFooter()).thenReturn("pres");
        Mockito.when(layout.getFileFooter()).thenReturn("file");

        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(layout);
        // Force a known charset to make byte conversion deterministic
        encoder.setCharset(StandardCharsets.UTF_8);

        byte[] result = encoder.footerBytes();
        String expectedString = "presfile";
        byte[] expectedBytes = expectedString.getBytes(StandardCharsets.UTF_8);
        assertArrayEquals("Footer bytes should be the concatenation of presentation and file footers",
                expectedBytes, result);

        // ----- Scenario 2: layout is null -----
        LayoutWrappingEncoder<String> encoderWithNullLayout = new LayoutWrappingEncoder<>();
        encoderWithNullLayout.setLayout(null);
        assertNull("When layout is null, footerBytes() must return null",
                encoderWithNullLayout.footerBytes());
    }
}
