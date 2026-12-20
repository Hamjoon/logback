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
        // 1. layout == null  →  headerBytes() should return null
        LayoutWrappingEncoder<Object> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(null);
        assertNull("headerBytes() must return null when layout is null", encoder.headerBytes());

        // 2. layout returns both headers null → empty byte array (no line separator)
        Layout<Object> layoutBothNull = Mockito.mock(Layout.class);
        Mockito.when(layoutBothNull.getFileHeader()).thenReturn(null);
        Mockito.when(layoutBothNull.getPresentationHeader()).thenReturn(null);
        encoder.setLayout(layoutBothNull);
        byte[] bothNullBytes = encoder.headerBytes();
        assertNotNull("headerBytes() must not return null when layout is present", bothNullBytes);
        assertEquals("When both headers are null the result should be an empty byte array",
                0, bothNullBytes.length);

        // 3. layout returns only file header → header + line separator
        Layout<Object> layoutFileOnly = Mockito.mock(Layout.class);
        Mockito.when(layoutFileOnly.getFileHeader()).thenReturn("FILE");
        Mockito.when(layoutFileOnly.getPresentationHeader()).thenReturn(null);
        encoder.setLayout(layoutFileOnly);
        byte[] fileOnlyBytes = encoder.headerBytes();
        assertNotNull(fileOnlyBytes);
        String fileOnlyResult = new String(fileOnlyBytes);
        assertEquals("FILE" + CoreConstants.LINE_SEPARATOR, fileOnlyResult);

        // 4. layout returns both headers → concatenated headers + line separator
        Layout<Object> layoutBoth = Mockito.mock(Layout.class);
        Mockito.when(layoutBoth.getFileHeader()).thenReturn("FILE");
        Mockito.when(layoutBoth.getPresentationHeader()).thenReturn("PRES");
        encoder.setLayout(layoutBoth);
        byte[] bothBytes = encoder.headerBytes();
        assertNotNull(bothBytes);
        String bothResult = new String(bothBytes);
        assertEquals("FILEPRES" + CoreConstants.LINE_SEPARATOR, bothResult);
    }
}
