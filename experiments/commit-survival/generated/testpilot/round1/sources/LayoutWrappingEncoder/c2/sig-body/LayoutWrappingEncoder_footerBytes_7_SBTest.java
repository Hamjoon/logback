package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.charset.Charset;

import static org.junit.Assert.*;

public class LayoutWrappingEncoder_footerBytes_7_SBTest {

    @Test
    public void testFooterBytes() {
        // -----------------------------------------------------------------
        // 1. When layout is null the method must return null
        // -----------------------------------------------------------------
        LayoutWrappingEncoder<Object> encoderWithNoLayout = new LayoutWrappingEncoder<>();
        encoderWithNoLayout.setCharset(Charset.forName("UTF-8"));
        assertNull("footerBytes() should return null when layout is not set",
                encoderWithNoLayout.footerBytes());

        // -----------------------------------------------------------------
        // 2. When layout provides presentation and file footers they must be
        //    concatenated (in that order) and converted to bytes using the
        //    encoder's charset.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = Mockito.mock(Layout.class);
        Mockito.when(mockLayout.getPresentationFooter()).thenReturn("PRE");
        Mockito.when(mockLayout.getFileFooter()).thenReturn("FOOT");

        LayoutWrappingEncoder<Object> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(mockLayout);
        encoder.setCharset(Charset.forName("UTF-8"));

        byte[] footerBytes = encoder.footerBytes();

        assertNotNull("footerBytes() should not be null when layout is set", footerBytes);
        byte[] expected = "PREFOOT".getBytes(Charset.forName("UTF-8"));
        assertArrayEquals("footerBytes() should contain concatenated footers", expected, footerBytes);
    }
}
