package ch.qos.logback.core.encoder;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.Charset;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.nio.charset.StandardCharsets;

@ExtendWith(MockitoExtension.class)
class LayoutWrappingEncoder_headerBytes_Test {

    private LayoutWrappingEncoder<Object> encoder;

    @Mock
    private Layout<Object> mockLayout;

    @BeforeEach
    void setupBeforeEach() {
        encoder = new LayoutWrappingEncoder<>();
        // EncoderBase defaults to UTF‑8; we set it explicitly to avoid a null charset.
        encoder.setCharset(StandardCharsets.UTF_8);
        encoder.setLayout(mockLayout);
    }

    @Test
    void headerBytes_returnsNull_whenLayoutIsNull() {
        // given
        encoder.setLayout(null);
        // when
        byte[] result = encoder.headerBytes();
        // then
        assertNull(result, "headerBytes should return null when layout is not set");
    }

    @Test
    void headerBytes_returnsEmptyArray_whenBothHeadersAreNull() {
        // given
        when(mockLayout.getFileHeader()).thenReturn(null);
        when(mockLayout.getPresentationHeader()).thenReturn(null);
        Charset charset = encoder.getCharset();
        // when
        byte[] result = encoder.headerBytes();
        // then
        assertNotNull(result, "Result should not be null");
        assertEquals(0, result.length, "Resulting byte array should be empty");
        // sanity check – converting empty string with the same charset yields the same array
        assertArrayEquals("".getBytes(charset), result);
    }

    @Test
    void headerBytes_includesFileHeaderAndLineSeparator_whenOnlyFileHeaderIsPresent() {
        // given
        String fileHeader = "FILE_HEADER";
        when(mockLayout.getFileHeader()).thenReturn(fileHeader);
        when(mockLayout.getPresentationHeader()).thenReturn(null);
        Charset charset = encoder.getCharset();
        String expected = fileHeader + CoreConstants.LINE_SEPARATOR;
        byte[] expectedBytes = expected.getBytes(charset);
        // when
        byte[] result = encoder.headerBytes();
        // then
        assertArrayEquals(expectedBytes, result);
    }

    @Test
    void headerBytes_includesBothHeadersAndLineSeparator_whenBothHeadersArePresent() {
        // given
        String fileHeader = "FILE_HEADER";
        String presentationHeader = "PRES_HEADER";
        when(mockLayout.getFileHeader()).thenReturn(fileHeader);
        when(mockLayout.getPresentationHeader()).thenReturn(presentationHeader);
        Charset charset = encoder.getCharset();
        String expected = fileHeader + presentationHeader + CoreConstants.LINE_SEPARATOR;
        byte[] expectedBytes = expected.getBytes(charset);
        // when
        byte[] result = encoder.headerBytes();
        // then
        assertArrayEquals(expectedBytes, result);
    }

    @Test
    void headerBytes_includesPresentationHeaderAndLineSeparator_whenOnlyPresentationHeaderIsPresent() {
        // given
        String presentationHeader = "PRES_HEADER";
        when(mockLayout.getFileHeader()).thenReturn(null);
        when(mockLayout.getPresentationHeader()).thenReturn(presentationHeader);
        Charset charset = encoder.getCharset();
        String expected = presentationHeader + CoreConstants.LINE_SEPARATOR;
        byte[] expectedBytes = expected.getBytes(charset);
        // when
        byte[] result = encoder.headerBytes();
        // then
        assertArrayEquals(expectedBytes, result);
    }

    /**
     * Parameters:
     * <ul>
     *   <li>fileHeader – value returned by {@code getFileHeader()}</li>
     *   <li>presentationHeader – value returned by {@code getPresentationHeader()}</li>
     *   <li>expected – the exact string that should be produced before charset conversion</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] fileHeader=''{0}'', presentationHeader=''{1}'' → expected=''{2}''")
    @CsvSource({ // both empty strings → nothing, no line separator
    // file header non‑empty, presentation header empty → line separator added
    // file header empty, presentation header non‑empty → line separator added
    "'','', ''", // both non‑empty (already covered elsewhere, but kept for completeness)
    "'FileHeader','', 'FileHeader\n'", "'','PresentationHeader', 'PresentationHeader\n'", "'FileHeader','PresentationHeader', 'FileHeaderPresentationHeader\n'" })
    void headerBytes_handlesEmptyStringHeaders(String fileHeader, String presentationHeader, String expected) {
        // given
        when(mockLayout.getFileHeader()).thenReturn(fileHeader);
        when(mockLayout.getPresentationHeader()).thenReturn(presentationHeader);
        Charset charset = encoder.getCharset();
        byte[] expectedBytes = expected.getBytes(charset);
        // when
        byte[] result = encoder.headerBytes();
        // then
        assertArrayEquals(expectedBytes, result);
    }

    @Test
    void headerBytes_propagatesRuntimeException_fromFileHeader() {
        // given
        RuntimeException ex = new RuntimeException("fileHeader failure");
        when(mockLayout.getFileHeader()).thenThrow(ex);
        // when / then
        RuntimeException thrown = assertThrows(RuntimeException.class, encoder::headerBytes, "RuntimeException from getFileHeader() must propagate");
        assertSame(ex, thrown, "The same exception instance should be propagated");
    }

    @Test
    void headerBytes_propagatesRuntimeException_fromPresentationHeader() {
        // given
        when(mockLayout.getFileHeader()).thenReturn(null);
        RuntimeException ex = new RuntimeException("presentationHeader failure");
        when(mockLayout.getPresentationHeader()).thenThrow(ex);
        // when / then
        RuntimeException thrown = assertThrows(RuntimeException.class, encoder::headerBytes, "RuntimeException from getPresentationHeader() must propagate");
        assertSame(ex, thrown, "The same exception instance should be propagated");
    }

    @Test
    @Disabled("Requires Mockito inline mock maker to mock private methods; enable when the environment supports it")
    void headerBytes_propagatesException_whenConvertToBytesThrows() throws Exception {
        // given: a real encoder wrapped in a spy
        LayoutWrappingEncoder<Object> realEncoder = new LayoutWrappingEncoder<>();
        realEncoder.setCharset(StandardCharsets.UTF_8);
        realEncoder.setLayout(mockLayout);
        LayoutWrappingEncoder<Object> spyEncoder = spy(realEncoder);
        // layout returns a non‑null header so that convertToBytes is invoked
        when(mockLayout.getFileHeader()).thenReturn("header");
        when(mockLayout.getPresentationHeader()).thenReturn(null);
        // NOTE: Mocking a private method via Mockito's `when(mock, "methodName", ...)` overload
        // is not available in the version of Mockito used for compilation. Since this test
        // is disabled, we replace the unsupported call with a comment to keep the source
        // compilable.
        // doThrow(new java.io.UnsupportedEncodingException("unsupported"))
        //         .when(spyEncoder, "convertToBytes", anyString());
        // when / then
        RuntimeException thrown = assertThrows(RuntimeException.class, spyEncoder::headerBytes, "Exception from convertToBytes should be wrapped in RuntimeException");
        assertTrue(thrown.getCause() instanceof java.io.UnsupportedEncodingException, "Root cause must be UnsupportedEncodingException");
    }
}
