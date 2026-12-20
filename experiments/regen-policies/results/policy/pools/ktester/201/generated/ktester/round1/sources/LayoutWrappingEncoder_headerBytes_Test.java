package ch.qos.logback.core.encoder;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LayoutWrappingEncoder_headerBytes_Test {

    private LayoutWrappingEncoder<String> encoder;

    @Mock
    private Layout<String> layoutMock;

    // default, may be overridden
    private Charset charset = Charset.defaultCharset();

    @BeforeEach
    void setupBeforeEach() {
        encoder = new LayoutWrappingEncoder<>();
        // Use a deterministic charset for byte‑array comparison.
        encoder.setCharset(StandardCharsets.UTF_8);
    }

    /**
     * Provides edge‑case arguments:
     * <ul>
     *   <li>fileHeader – value returned by {@code layout.getFileHeader()}</li>
     *   <li>presentationHeader – value returned by {@code layout.getPresentationHeader()}</li>
     *   <li>charset – charset to set on the encoder (null is allowed for the NPE test)</li>
     *   <li>expectedBytes – the exact byte array we expect from {@code headerBytes()}</li>
     * </ul>
     */
    private static Stream<Arguments> edgeCaseProvider() {
        // Helper to convert a string (or null) + line separator handling to expected bytes.
        // The method under test adds a line separator only when the StringBuilder length > 0.
        return Stream.of(// Both headers empty strings -> empty builder -> empty byte array
        Arguments.of("", "", StandardCharsets.UTF_8, new byte[0]), // Empty file header, non‑empty presentation header
        Arguments.of("", "PRESENTATION_HEADER", StandardCharsets.UTF_8, ("PRESENTATION_HEADER" + CoreConstants.LINE_SEPARATOR).getBytes(StandardCharsets.UTF_8)), // Both non‑empty
        Arguments.of("FILE_HEADER", "", StandardCharsets.UTF_8, ("FILE_HEADER" + CoreConstants.LINE_SEPARATOR).getBytes(StandardCharsets.UTF_8)), // File header already ends with a line separator – method still adds another one
        Arguments.of("FILE_HEADER", "PRESENTATION_HEADER", StandardCharsets.UTF_8, ("FILE_HEADERPRESENTATION_HEADER" + CoreConstants.LINE_SEPARATOR).getBytes(StandardCharsets.UTF_8)), // Duplicate non‑empty strings
        Arguments.of("FILE_HEADER", "PRESENTATION_HEADER", StandardCharsets.UTF_8, ("FILE_HEADERPRESENTATION_HEADER" + CoreConstants.LINE_SEPARATOR).getBytes(StandardCharsets.UTF_8)), // Non‑ASCII character with UTF‑8 charset
        Arguments.of("FILE_HEADER" + CoreConstants.LINE_SEPARATOR, "PRESENTATION_HEADER", StandardCharsets.UTF_8, ("FILE_HEADER" + CoreConstants.LINE_SEPARATOR + "PRESENTATION_HEADER" + CoreConstants.LINE_SEPARATOR).getBytes(StandardCharsets.UTF_8)), // Same non‑ASCII character with ISO‑8859‑1 charset
        Arguments.of("DUPLICATE", "DUPLICATE", StandardCharsets.UTF_8, ("DUPLICATEDUPLICATE" + CoreConstants.LINE_SEPARATOR).getBytes(StandardCharsets.UTF_8)), // Non‑ASCII character with UTF‑8 charset
        Arguments.of("é", "", StandardCharsets.UTF_8, ("é" + CoreConstants.LINE_SEPARATOR).getBytes(StandardCharsets.UTF_8)), // Non‑ASCII character with ISO‑8859‑1 charset
        Arguments.of("é", "", StandardCharsets.ISO_8859_1, ("é" + CoreConstants.LINE_SEPARATOR).getBytes(StandardCharsets.ISO_8859_1)));
    }

    @Test
    void headerBytes_returnsNull_whenLayoutIsNull() {
        // GIVEN: encoder without a layout (default is null)
        // WHEN
        byte[] result = encoder.headerBytes();
        // THEN
        assertNull(result, "headerBytes should return null when layout is not set");
    }

    @Test
    void headerBytes_returnsEmptyArray_whenBothHeadersAreNull() {
        // GIVEN
        when(layoutMock.getFileHeader()).thenReturn(null);
        when(layoutMock.getPresentationHeader()).thenReturn(null);
        encoder.setLayout(layoutMock);
        // WHEN
        byte[] result = encoder.headerBytes();
        // THEN
        assertNotNull(result, "Result should not be null");
        assertEquals(0, result.length, "Result should be an empty byte array when both headers are null");
    }

    @Test
    void headerBytes_includesFileHeaderAndLineSeparator_whenOnlyFileHeaderIsPresent() {
        // GIVEN
        String fileHeader = "FILE_HEADER";
        when(layoutMock.getFileHeader()).thenReturn(fileHeader);
        when(layoutMock.getPresentationHeader()).thenReturn(null);
        encoder.setLayout(layoutMock);
        // WHEN
        byte[] result = encoder.headerBytes();
        // THEN
        String expected = fileHeader + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(StandardCharsets.UTF_8), result);
    }

    @Test
    void headerBytes_includesPresentationHeaderAndLineSeparator_whenOnlyPresentationHeaderIsPresent() {
        // GIVEN
        String presentationHeader = "PRESENTATION_HEADER";
        when(layoutMock.getFileHeader()).thenReturn(null);
        when(layoutMock.getPresentationHeader()).thenReturn(presentationHeader);
        encoder.setLayout(layoutMock);
        // WHEN
        byte[] result = encoder.headerBytes();
        // THEN
        String expected = presentationHeader + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(StandardCharsets.UTF_8), result);
    }

    @Test
    void headerBytes_concatenatesBothHeadersAndAddsLineSeparator_whenBothHeadersArePresent() {
        // GIVEN
        String fileHeader = "FILE_HEADER";
        String presentationHeader = "PRESENTATION_HEADER";
        when(layoutMock.getFileHeader()).thenReturn(fileHeader);
        when(layoutMock.getPresentationHeader()).thenReturn(presentationHeader);
        encoder.setLayout(layoutMock);
        // WHEN
        byte[] result = encoder.headerBytes();
        // THEN
        String expected = fileHeader + presentationHeader + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(StandardCharsets.UTF_8), result);
    }

    @ParameterizedTest(name = "[{index}] fileHeader=''{0}'', presentationHeader=''{1}'', charset={2}")
    @MethodSource("edgeCaseProvider")
    void headerBytes_edgeCases(String fileHeader, String presentationHeader, Charset charset, byte[] expectedBytes) {
        // GIVEN
        when(layoutMock.getFileHeader()).thenReturn(fileHeader);
        when(layoutMock.getPresentationHeader()).thenReturn(presentationHeader);
        encoder.setLayout(layoutMock);
        encoder.setCharset(charset);
        // WHEN
        byte[] result = encoder.headerBytes();
        // THEN
        assertArrayEquals(expectedBytes, result, () -> String.format("Unexpected bytes for fileHeader='%s', presentationHeader='%s', charset=%s", fileHeader, presentationHeader, charset));
    }

    @Test
    void headerBytes_propagatesException_fromGetFileHeader() {
        // GIVEN: layout throws when getFileHeader() is called
        when(layoutMock.getFileHeader()).thenThrow(new IllegalStateException("boom"));
        // No stubbing for getPresentationHeader() – it is never called because the exception is thrown first.
        encoder.setLayout(layoutMock);
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> encoder.headerBytes(), "Exception from layout.getFileHeader() must propagate");
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void headerBytes_propagatesException_fromGetPresentationHeader() {
        // GIVEN: layout throws when getPresentationHeader() is called
        when(layoutMock.getFileHeader()).thenReturn(null);
        when(layoutMock.getPresentationHeader()).thenThrow(new IllegalArgumentException("bad arg"));
        encoder.setLayout(layoutMock);
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> encoder.headerBytes(), "Exception from layout.getPresentationHeader() must propagate");
        assertEquals("bad arg", ex.getMessage());
    }

    @Test
    void headerBytes_throwsNullPointerException_whenCharsetIsNull() {
        // GIVEN: a non‑null header but encoder charset deliberately set to null
        when(layoutMock.getFileHeader()).thenReturn("NON_NULL");
        when(layoutMock.getPresentationHeader()).thenReturn(null);
        encoder.setLayout(layoutMock);
        // force NPE inside conversion
        encoder.setCharset(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> encoder.headerBytes(), "A null charset should cause a NullPointerException during conversion");
    }
}
