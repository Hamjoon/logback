package ch.qos.logback.core.encoder;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class LayoutWrappingEncoder_headerBytes_6_SBTest {

    @Test
    public void testHeaderBytes() {
        // 1. layout == null  →  null
        LayoutWrappingEncoder<Object> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(null);
        assertNull("headerBytes() should return null when layout is null", encoder.headerBytes());

        // 2. layout present but both headers null → empty byte array
        @SuppressWarnings("unchecked")
        Layout<Object> layoutBothNull = Mockito.mock(Layout.class);
        Mockito.when(layoutBothNull.getFileHeader()).thenReturn(null);
        Mockito.when(layoutBothNull.getPresentationHeader()).thenReturn(null);
        encoder.setLayout(layoutBothNull);
        byte[] emptyResult = encoder.headerBytes();
        assertNotNull("headerBytes() should not be null when layout is set", emptyResult);
        assertEquals("When both headers are null, headerBytes() should be empty", 0, emptyResult.length);

        // 3. only file header present
        @SuppressWarnings("unchecked")
        Layout<Object> layoutFileOnly = Mockito.mock(Layout.class);
        Mockito.when(layoutFileOnly.getFileHeader()).thenReturn("FILE");
        Mockito.when(layoutFileOnly.getPresentationHeader()).thenReturn(null);
        encoder.setLayout(layoutFileOnly);
        byte[] fileOnlyBytes = encoder.headerBytes();
        String fileOnlyString = new String(fileOnlyBytes, StandardCharsets.UTF_8);
        assertEquals("FILE" + CoreConstants.LINE_SEPARATOR, fileOnlyString);

        // 4. both headers present
        @SuppressWarnings("unchecked")
        Layout<Object> layoutBoth = Mockito.mock(Layout.class);
        Mockito.when(layoutBoth.getFileHeader()).thenReturn("FILE");
        Mockito.when(layoutBoth.getPresentationHeader()).thenReturn("PRES");
        encoder.setLayout(layoutBoth);
        byte[] bothBytes = encoder.headerBytes();
        String bothString = new String(bothBytes, StandardCharsets.UTF_8);
        assertEquals("FILEPRES" + CoreConstants.LINE_SEPARATOR, bothString);
    }
}
