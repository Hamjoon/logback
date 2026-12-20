package ch.qos.logback.core.encoder;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link LayoutWrappingEncoder#headerBytes()}.
 */
public class LayoutWrappingEncoder_headerBytes_6_SBTest {

    @Test
    public void testHeaderBytes() {
        // -----------------------------------------------------------------
        // 1. layout == null  →  headerBytes() should return null
        // -----------------------------------------------------------------
        LayoutWrappingEncoder<Object> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(null);
        assertNull("When layout is null, headerBytes() must return null", encoder.headerBytes());

        // -----------------------------------------------------------------
        // 2. layout with both fileHeader and presentationHeader set
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Layout<Object> layoutBoth = (Layout<Object>) Mockito.mock(Layout.class);
        Mockito.when(layoutBoth.getFileHeader()).thenReturn("FILE-HEADER");
        Mockito.when(layoutBoth.getPresentationHeader()).thenReturn("PRES-HEADER");

        encoder.setLayout(layoutBoth);
        byte[] resultBoth = encoder.headerBytes();

        String expectedBoth = "FILE-HEADER" + "PRES-HEADER" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals("Both headers present – bytes should contain both headers followed by a line separator",
                expectedBoth.getBytes(), resultBoth);

        // -----------------------------------------------------------------
        // 3. layout with only fileHeader set (presentationHeader null)
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Layout<Object> layoutFileOnly = (Layout<Object>) Mockito.mock(Layout.class);
        Mockito.when(layoutFileOnly.getFileHeader()).thenReturn("ONLY-FILE");
        Mockito.when(layoutFileOnly.getPresentationHeader()).thenReturn(null);

        encoder.setLayout(layoutFileOnly);
        byte[] resultFileOnly = encoder.headerBytes();

        String expectedFileOnly = "ONLY-FILE" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals("Only file header present – bytes should contain the header followed by a line separator",
                expectedFileOnly.getBytes(), resultFileOnly);

        // -----------------------------------------------------------------
        // 4. layout with only presentationHeader set (fileHeader null)
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Layout<Object> layoutPresOnly = (Layout<Object>) Mockito.mock(Layout.class);
        Mockito.when(layoutPresOnly.getFileHeader()).thenReturn(null);
        Mockito.when(layoutPresOnly.getPresentationHeader()).thenReturn("ONLY-PRES");

        encoder.setLayout(layoutPresOnly);
        byte[] resultPresOnly = encoder.headerBytes();

        String expectedPresOnly = "ONLY-PRES" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals("Only presentation header present – bytes should contain the header followed by a line separator",
                expectedPresOnly.getBytes(), resultPresOnly);
    }
}
