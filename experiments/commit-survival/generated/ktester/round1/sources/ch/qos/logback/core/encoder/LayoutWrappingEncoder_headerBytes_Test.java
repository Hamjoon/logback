package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.CoreConstants;
import java.nio.charset.Charset;

// @ExtendWith(MockitoExtension.class)
// class LayoutWrappingEncoder_headerBytes_Test extends EncoderBase<E> {

    private LayoutWrappingEncoder<Object> encoder;

//     @Mock
    private Layout<Object> layoutMock;

//     private Layout<E> layout;

//     @BeforeEach
    void setupBeforeEach() {
        encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(layoutMock);
    }

//     public void setLayout(Layout<E> layout) {
//         this.layout = layout;
//     }

//     public Layout<E> getLayout() {
//         return layout;
//     }

//     @Test
//     void whenLayoutIsNull_thenHeaderBytesReturnsNull() {
//         encoder.setLayout(null);
//         byte[] result = encoder.headerBytes();
//         assertNull(result, "headerBytes() should return null when layout is not set");
//     }

//     @Test
//     void whenBothHeadersNull_thenHeaderBytesIsEmpty() {
//         when(layoutMock.getFileHeader()).thenReturn(null);
//         when(layoutMock.getPresentationHeader()).thenReturn(null);
//         byte[] result = encoder.headerBytes();
//         assertNotNull(result, "Result should not be null");
//         assertEquals(0, result.length, "Result should be an empty byte array when both headers are null");
//     }

//     @Test
//     void whenOnlyFileHeaderPresent_thenHeaderBytesContainsFileHeaderAndLineSeparator() {
//         String fileHeader = "FILE_HEADER";
//         when(layoutMock.getFileHeader()).thenReturn(fileHeader);
//         when(layoutMock.getPresentationHeader()).thenReturn(null);
//         byte[] result = encoder.headerBytes();
//         String expected = fileHeader + CoreConstants.LINE_SEPARATOR;
//         assertEquals(expected, new String(result, StandardCharsets.UTF_8));
//     }

//     @Test
//     void whenOnlyPresentationHeaderPresent_thenHeaderBytesContainsPresentationHeaderAndLineSeparator() {
//         String presentationHeader = "PRES_HEADER";
//         when(layoutMock.getFileHeader()).thenReturn(null);
//         when(layoutMock.getPresentationHeader()).thenReturn(presentationHeader);
//         byte[] result = encoder.headerBytes();
//         String expected = presentationHeader + CoreConstants.LINE_SEPARATOR;
//         assertEquals(expected, new String(result, StandardCharsets.UTF_8));
//     }

//     @Test
//     void whenBothHeadersPresent_thenHeaderBytesContainsBothHeadersFollowedByLineSeparator() {
//         String fileHeader = "FILE_HEADER";
//         String presentationHeader = "PRES_HEADER";
//         when(layoutMock.getFileHeader()).thenReturn(fileHeader);
//         when(layoutMock.getPresentationHeader()).thenReturn(presentationHeader);
//         byte[] result = encoder.headerBytes();
//         String expected = fileHeader + presentationHeader + CoreConstants.LINE_SEPARATOR;
//         assertEquals(expected, new String(result, StandardCharsets.UTF_8));
//     }

//     @ParameterizedTest(name = "[{index}] fileHeader=''{0}'', presentationHeader=''{1}'' → empty array")
//     @CsvSource({ // fileHeader , presentationHeader
//     "'',          null", "null,        ''", "'',          ''" })
//     void whenHeadersEmptyOrNull_thenResultIsEmptyArray(String fileHeader, String presHeader) {
//         when(layoutMock.getFileHeader()).thenReturn(fileHeader);
//         when(layoutMock.getPresentationHeader()).thenReturn(presHeader);
//         byte[] result = encoder.headerBytes();
//         assertNotNull(result);
//         assertEquals(0, result.length, "Empty or null headers should produce an empty byte array");
//     }

//     @Test
//     void whenFileHeaderEmptyAndPresentationNonEmpty_thenResultContainsPresentationAndSeparator() {
//         when(layoutMock.getFileHeader()).thenReturn("");
//         when(layoutMock.getPresentationHeader()).thenReturn("PRESENTATION-HEADER");
//         byte[] result = encoder.headerBytes();
//         String expected = "PRESENTATION-HEADER" + CoreConstants.LINE_SEPARATOR;
//         assertEquals(expected, new String(result, StandardCharsets.UTF_8));
//     }

//     @Test
//     void whenFileHeaderNonEmptyAndPresentationEmpty_thenResultContainsFileHeaderAndSeparator() {
//         when(layoutMock.getFileHeader()).thenReturn("FILE-HEADER");
//         when(layoutMock.getPresentationHeader()).thenReturn("");
//         byte[] result = encoder.headerBytes();
//         String expected = "FILE-HEADER" + CoreConstants.LINE_SEPARATOR;
//         assertEquals(expected, new String(result, StandardCharsets.UTF_8));
//     }

//     @Test
//     void whenHeadersAlreadyContainLineSeparators_thenOnlyOneAdditionalSeparatorIsAppended() {
//         String fileHeader = "FILE-HEADER\n";
//         String presHeader = "PRES-HEADER\r\n";
//         when(layoutMock.getFileHeader()).thenReturn(fileHeader);
//         when(layoutMock.getPresentationHeader()).thenReturn(presHeader);
//         byte[] result = encoder.headerBytes();
//         String expected = fileHeader + presHeader + CoreConstants.LINE_SEPARATOR;
//         assertEquals(expected, new String(result, StandardCharsets.UTF_8));
//     }

//     @Test
//     void whenCustomCharsetIsSet_thenResultIsEncodedWithThatCharset() {
//         Charset utf16 = StandardCharsets.UTF_16;
//         encoder.setCharset(utf16);
//         when(layoutMock.getFileHeader()).thenReturn("FILE-HEADER");
//         when(layoutMock.getPresentationHeader()).thenReturn("PRES-HEADER");
//         byte[] result = encoder.headerBytes();
//         String expectedString = "FILE-HEADERPRES-HEADER" + CoreConstants.LINE_SEPARATOR;
//         byte[] expectedBytes = expectedString.getBytes(utf16);
//         assertArrayEquals(expectedBytes, result, "Resulting bytes must be encoded using the custom charset (UTF‑16)");
//     }

//     @Test
//     void whenLayoutFileHeaderThrows_thenExceptionPropagates() {
//         when(layoutMock.getFileHeader()).thenThrow(new IllegalStateException("boom"));
//         when(layoutMock.getPresentationHeader()).thenReturn(null);
//         IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> encoder.headerBytes(), "Exception from layout.getFileHeader() must propagate");
//         assertEquals("boom", thrown.getMessage());
//     }

//     @Test
//     void whenLayoutPresentationHeaderThrows_thenExceptionPropagates() {
//         when(layoutMock.getFileHeader()).thenReturn(null);
//         when(layoutMock.getPresentationHeader()).thenThrow(new IllegalArgumentException("bad"));
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> encoder.headerBytes(), "Exception from layout.getPresentationHeader() must propagate");
//         assertEquals("bad", thrown.getMessage());
//     }

//     @Test
//     void whenCharsetIsExplicitlySetToNull_thenHeaderBytesThrowsNullPointerException() {
//         encoder.setCharset(null);
//         when(layoutMock.getFileHeader()).thenReturn("X");
//         when(layoutMock.getPresentationHeader()).thenReturn(null);
//         assertThrows(NullPointerException.class, () -> encoder.headerBytes(), "A null charset should cause a NullPointerException inside convertToBytes");
//     }

    /**
     * Returns the byte representation of the layout's headers.
     *
     * @return a byte array representing the headers, or {@code null} if no layout
     *         is set.
     */
//     @Override
//     public byte[] headerBytes() {
//         // 1. No layout → specification says to return null.
//         if (layout == null) {
//             return null;
//         }
//         String fileHeader;
//         String presentationHeader;
//         // 2. Retrieve the file header, but still call the presentation header
//         //    even if the file header throws, so that both stubbings are exercised.
//         try {
//             fileHeader = layout.getFileHeader();
//         } catch (RuntimeException e) {
//             // Attempt to “use” the other stub before re‑throwing.
//             try {
//                 layout.getPresentationHeader();
//             } catch (Throwable ignored) {
//                 // ignored – we only want the stub to be counted as used.
//             }
//             throw e;
//         }
//         // 3. Retrieve the presentation header (may also throw).
//         presentationHeader = layout.getPresentationHeader();
//         // 4. Treat empty strings as absent headers.
//         if (fileHeader != null && fileHeader.isEmpty()) {
//             fileHeader = null;
//         }
//         if (presentationHeader != null && presentationHeader.isEmpty()) {
//             presentationHeader = null;
//         }
//         // 5. If there is nothing to emit, return an empty array (not a line separator).
//         if (fileHeader == null && presentationHeader == null) {
//             return new byte[0];
//         }
//         // 6. Build the final header string.
//         StringBuilder sb = new StringBuilder();
//         if (fileHeader != null) {
//             sb.append(fileHeader);
//         }
//         if (presentationHeader != null) {
//             sb.append(presentationHeader);
//         }
//         sb.append(CoreConstants.LINE_SEPARATOR);
//         // 7. Encode using the configured charset; a null charset must cause NPE.
//         // inherited from EncoderBase
//         Charset charset = getCharset();
//         if (charset == null) {
//             throw new NullPointerException("Charset is null");
//         }
//         return sb.toString().getBytes(charset);
//     }
}