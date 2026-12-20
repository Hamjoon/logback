package ch.qos.logback.core.encoder;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;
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
        assertNull("When layout is null the method must return null", encoder.headerBytes());

        // -----------------------------------------------------------------
        // Helper to compute expected byte array using the encoder charset
        // -----------------------------------------------------------------
        java.util.function.Function<String, byte[]> toBytes = s ->
                s.getBytes(StandardCharsets.UTF_8); // LayoutWrappingEncoder defaults to UTF‑8

        // -----------------------------------------------------------------
        // 2. layout with both headers null → empty byte array (no line separator)
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Layout<Object> layoutBothNull = Mockito.mock(Layout.class);
        Mockito.when(layoutBothNull.getFileHeader()).thenReturn(null);
        Mockito.when(layoutBothNull.getPresentationHeader()).thenReturn(null);
        encoder.setLayout(layoutBothNull);
        assertArrayEquals("Both headers null should yield empty byte array",
                toBytes.apply(""), encoder.headerBytes());

        // -----------------------------------------------------------------
        // 3. layout with only file header set → header + line separator
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Layout<Object> layoutFileOnly = Mockito.mock(Layout.class);
        Mockito.when(layoutFileOnly.getFileHeader()).thenReturn("FILE-HEADER");
        Mockito.when(layoutFileOnly.getPresentationHeader()).thenReturn(null);
        encoder.setLayout(layoutFileOnly);
        String expectedFileOnly = "FILE-HEADER" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals("Only file header should be followed by a line separator",
                toBytes.apply(expectedFileOnly), encoder.headerBytes());

        // -----------------------------------------------------------------
        // 4. layout with only presentation header set → header + line separator
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Layout<Object> layoutPresOnly = Mockito.mock(Layout.class);
        Mockito.when(layoutPresOnly.getFileHeader()).thenReturn(null);
        Mockito.when(layoutPresOnly.getPresentationHeader()).thenReturn("PRES-HEADER");
        encoder.setLayout(layoutPresOnly);
        String expectedPresOnly = "PRES-HEADER" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals("Only presentation header should be followed by a line separator",
                toBytes.apply(expectedPresOnly), encoder.headerBytes());

        // -----------------------------------------------------------------
        // 5. layout with both headers set → fileHeader + presentationHeader + line separator
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Layout<Object> layoutBoth = Mockito.mock(Layout.class);
        Mockito.when(layoutBoth.getFileHeader()).thenReturn("FILE-HEADER");
        Mockito.when(layoutBoth.getPresentationHeader()).thenReturn("PRES-HEADER");
        encoder.setLayout(layoutBoth);
        String expectedBoth = "FILE-HEADERPRES-HEADER" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals("Both headers should be concatenated and followed by a line separator",
                toBytes.apply(expectedBoth), encoder.headerBytes());
    }
}
