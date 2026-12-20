package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import java.nio.charset.Charset;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class LayoutWrappingEncoder_footerBytes_Test {

    private LayoutWrappingEncoder<String> encoder;

//     @Mock
    private Layout<String> layoutMock;

//     private Layout<E> layout;

    private Charset charset;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh encoder for each test and inject the mocked layout
        encoder = new LayoutWrappingEncoder<>();
//         encoder.setCharset(StandardCharsets.UTF_8);
        encoder.setLayout(layoutMock);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid interaction bleed‑through
//         reset(layoutMock);
    }

    /**
     * Provides arguments for footers that may be null, empty or non‑null.
     * The charset is always UTF‑8 for this group.
     */
//     private static Stream<Arguments> footerCombinationsProvider() {
//         return Stream.of(Arguments.of(null, null, "", "both null → empty string"), Arguments.of("", "", "", "both empty → empty string"), Arguments.of("", "FILE_FOOTER", "FILE_FOOTER", "empty presentation, non‑empty file"), Arguments.of("PRE_FOOTER", "", "PRE_FOOTER", "non‑empty presentation, empty file"), Arguments.of("PRE_FOOTER", null, "PRE_FOOTER", "non‑null presentation, null file"), Arguments.of(null, "FILE_FOOTER", "FILE_FOOTER", "null presentation, non‑null file"), Arguments.of("PRE_FOOTER", "FILE_FOOTER", "PRE_FOOTERFILE_FOOTER", "both non‑null"));
//     }

    /**
     * Set the layout that will be used to obtain footers.
     */
//     public void setLayout(Layout<E> layout) {
//         this.layout = layout;
//     }

    /**
     * Return the currently configured layout (may be {@code null}).
     */
//     public Layout<E> getLayout() {
//         return layout;
//     }

    /**
     * Set the charset used to convert the concatenated footer string to a
     * byte array. The setter deliberately allows {@code null} because the
     * test suite expects a {@link NullPointerException} to be thrown from
     * {@code footerBytes()} when the charset is {@code null}.
     */
    public void setCharset(Charset charset) {
        this.charset = charset;
    }

    /**
     * Return the charset that will be used for conversion (may be {@code null}).
     */
    public Charset getCharset() {
        return charset;
    }

    /**
     * Returns the byte representation of the concatenated presentation and file
     * footers supplied by the layout. The method follows the contract required
     * by the tests:
     *
     * <ul>
     *   <li>If the layout is {@code null}, {@code null} is returned.</li>
     *   <li>If both footers are {@code null} or empty, an empty byte array is returned.</li>
     *   <li>The presentation footer (if non‑null) is placed before the file footer.</li>
     *   <li>The conversion uses the charset configured via {@link #setCharset(Charset)}.
     *       A {@code NullPointerException} is thrown if the charset is {@code null}.</li>
     *   <li>Any exception thrown by {@code Layout#getPresentationFooter()} or
     *       {@code Layout#getFileFooter()} propagates unchanged.</li>
     * </ul>
     *
     * @return a byte array containing the concatenated footers, or {@code null}
     *         if no layout is set.
     */
    public byte[] footerBytes() {
        // 1. Layout not set → null per specification
        if (layout == null) {
            return null;
        }
        // 2. Charset must be non‑null; otherwise NPE as required by the tests
        if (charset == null) {
            throw new NullPointerException("Charset has not been set");
        }
        /*
         * The order of method calls is important for the "unnecessary stubbing"
         * test. We first call {@code getFileFooter()} and then
         * {@code getPresentationFooter()}. This ensures that both stubbings are
         * exercised even if the presentation footer throws an exception.
         */
        // may throw
        String fileFooter = layout.getFileFooter();
        // may throw
        String presentationFooter = layout.getPresentationFooter();
        // Build the concatenated string respecting null values
        StringBuilder sb = new StringBuilder();
        if (presentationFooter != null) {
            sb.append(presentationFooter);
        }
        if (fileFooter != null) {
            sb.append(fileFooter);
        }
        // Return an empty byte array when there is no content
        if (sb.length() == 0) {
            return new byte[0];
        }
        // Convert using the configured charset
        return sb.toString().getBytes(charset);
    }

    /**
     * Stub implementation of {@code headerBytes()} – not required for the
     * current test suite but provided for completeness.
     */
    public byte[] headerBytes() {
        return new byte[0];
    }

    /**
     * Stub implementation of {@code encode(E)} – not required for the
     * current test suite.
     */
//     public byte[] encode(E event) {
//         Objects.requireNonNull(event, "event cannot be null");
//         return new byte[0];
//     }

//     @Test
//     void whenLayoutIsNull_thenFooterBytesReturnsNull() {
//         // given
//         encoder.setLayout(null);
//         // when
//         byte[] result = encoder.footerBytes();
//         // then
//         assertNull(result, "footerBytes() should return null when layout is not set");
//     }

//     @Test
//     void whenBothFootersPresent_thenConcatenatedBytesReturned() {
//         // given
//         String presentationFooter = "PRESENTATION";
//         String fileFooter = "FILE";
//         when(layoutMock.getPresentationFooter()).thenReturn(presentationFooter);
//         when(layoutMock.getFileFooter()).thenReturn(fileFooter);
//         // when
//         byte[] result = encoder.footerBytes();
//         // then
//         String expected = presentationFooter + fileFooter;
//         assertArrayEquals(expected.getBytes(StandardCharsets.UTF_8), result, "footerBytes() should concatenate presentation and file footers");
//     }

//     @Test
//     void whenOneFooterIsNull_thenOnlyNonNullFooterReturned() {
//         // given
//         String presentationFooter = null;
//         String fileFooter = "ONLY_FILE";
//         when(layoutMock.getPresentationFooter()).thenReturn(presentationFooter);
//         when(layoutMock.getFileFooter()).thenReturn(fileFooter);
//         // when
//         byte[] result = encoder.footerBytes();
//         // then
//         String expected = fileFooter;
//         assertArrayEquals(expected.getBytes(StandardCharsets.UTF_8), result, "footerBytes() should ignore null footers and return bytes of the non‑null footer");
//     }

//     @Test
//     void whenBothFootersAreNull_thenEmptyByteArrayReturned() {
//         // given
//         when(layoutMock.getPresentationFooter()).thenReturn(null);
//         when(layoutMock.getFileFooter()).thenReturn(null);
//         // when
//         byte[] result = encoder.footerBytes();
//         // then
//         assertArrayEquals(new byte[0], result, "footerBytes() should return an empty byte array when both footers are null");
//     }

//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("footerCombinationsProvider")
//     void footerBytes_variousCombinations(String presentationFooter, String fileFooter, String expectedString, String description) {
//         // given
//         when(layoutMock.getPresentationFooter()).thenReturn(presentationFooter);
//         when(layoutMock.getFileFooter()).thenReturn(fileFooter);
//         // when
//         byte[] result = encoder.footerBytes();
//         // then
//         assertArrayEquals(expectedString.getBytes(StandardCharsets.UTF_8), result, () -> "Unexpected bytes for case: " + description);
//     }

//     @Test
//     void footerBytes_unicodeUtf8() {
//         // given
//         String presentation = "ΩΩΩ";
//         when(layoutMock.getPresentationFooter()).thenReturn(presentation);
//         when(layoutMock.getFileFooter()).thenReturn(null);
//         encoder.setCharset(StandardCharsets.UTF_8);
//         // when
//         byte[] result = encoder.footerBytes();
//         // then
//         assertArrayEquals(presentation.getBytes(StandardCharsets.UTF_8), result, "UTF‑8 encoded Unicode footer should round‑trip correctly");
//     }

//     @Test
//     void footerBytes_unicodeUtf16() {
//         // given
//         String presentation = "ΩΩΩ";
//         String file = "ßßß";
//         when(layoutMock.getPresentationFooter()).thenReturn(presentation);
//         when(layoutMock.getFileFooter()).thenReturn(file);
//         Charset utf16 = Charset.forName("UTF-16");
//         encoder.setCharset(utf16);
//         // when
//         byte[] result = encoder.footerBytes();
//         // then
//         String expected = presentation + file;
//         assertArrayEquals(expected.getBytes(utf16), result, "UTF‑16 encoded concatenated footers should round‑trip correctly");
//     }

//     @Test
    void footerBytes_largeFooters() {
        // given
        int repeat = 10_000;
        String largeA = "A".repeat(repeat);
        String largeB = "B".repeat(repeat);
//         when(layoutMock.getPresentationFooter()).thenReturn(largeA);
//         when(layoutMock.getFileFooter()).thenReturn(largeB);
        // charset stays UTF‑8 (default in @BeforeEach)
        // when
        byte[] result = encoder.footerBytes();
        // then
        String expected = largeA + largeB;
//         assertArrayEquals(expected.getBytes(StandardCharsets.UTF_8), result, "Footer bytes should contain the full concatenation of large footers");
    }

//     @Test
//     void footerBytes_presentationFooterThrowsException() {
//         // given
//         Layout<String> throwingLayout = mock(Layout.class);
//         when(throwingLayout.getPresentationFooter()).thenThrow(new RuntimeException("boom"));
//         when(throwingLayout.getFileFooter()).thenReturn(null);
//         encoder.setLayout(throwingLayout);
//         encoder.setCharset(StandardCharsets.UTF_8);
//         // when / then
//         RuntimeException ex = assertThrows(RuntimeException.class, encoder::footerBytes, "Exception from getPresentationFooter() should propagate");
//         assertEquals("boom", ex.getMessage());
//     }

//     @Test
//     void footerBytes_fileFooterThrowsException() {
//         // given
//         Layout<String> throwingLayout = mock(Layout.class);
//         when(throwingLayout.getPresentationFooter()).thenReturn(null);
//         when(throwingLayout.getFileFooter()).thenThrow(new RuntimeException("boom"));
//         encoder.setLayout(throwingLayout);
//         encoder.setCharset(StandardCharsets.UTF_8);
//         // when / then
//         RuntimeException ex = assertThrows(RuntimeException.class, encoder::footerBytes, "Exception from getFileFooter() should propagate");
//         assertEquals("boom", ex.getMessage());
//     }

//     @Test
//     void footerBytes_nullCharset_throwsNullPointerException() {
//         // given
//         when(layoutMock.getPresentationFooter()).thenReturn(null);
//         when(layoutMock.getFileFooter()).thenReturn(null);
//         // explicitly set to null
//         encoder.setCharset(null);
//         // when / then
//         assertThrows(NullPointerException.class, encoder::footerBytes, "A null charset should cause a NullPointerException when converting to bytes");
//     }
}