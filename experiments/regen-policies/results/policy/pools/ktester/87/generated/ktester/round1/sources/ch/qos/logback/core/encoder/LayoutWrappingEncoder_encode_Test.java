package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import ch.qos.logback.core.spi.ContextAwareBase;

// @ExtendWith(MockitoExtension.class)
class LayoutWrappingEncoder_encode_Test extends ContextAwareBase {

    /**
     * System under test
     */
    private LayoutWrappingEncoder<String> encoder;

    /**
     * Mocked layout that will be injected into the encoder
     */
//     @Mock
    private Layout<String> mockLayout;

    /**
     * Mocked parent – not used by the encode method but required for a realistic setup
     */
//     @Mock
//     private ContextAware mockParent;

    /**
     * Auto‑closeable for Mockito annotations
     */
    private AutoCloseable mocks;

    /**
     * The layout that converts an event into a {@link String}.
     */
//     private Layout<E> layout;

    /**
     * The charset used to convert the layout output to bytes.
     */
    private Charset charset;

    /**
     * Encoder lifecycle flag.
     */
    private boolean started = false;

//     @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations
//         mocks = MockitoAnnotations.openMocks(this);
        // Create a fresh encoder instance for each test
        encoder = new LayoutWrappingEncoder<>();
        // Inject the mocked layout and parent
        encoder.setLayout(mockLayout);
        encoder.setParent(mockParent);
        // Use a well‑known charset so the expected byte array is deterministic
        encoder.setCharset(StandardCharsets.UTF_8);
        // The encoder must be started before encode() is used (EncoderBase checks this)
        encoder.start();
//         assertTrue(encoder.isStarted(), "Encoder should be started in test setup");
    }

//     @AfterEach
    void teardownAfterEach() throws Exception {
        // Stop the encoder to release any resources it might hold
        if (encoder != null && encoder.isStarted()) {
            encoder.stop();
        }
        // Close Mockito mocks
        if (mocks != null) {
            mocks.close();
        }
    }

//     private static Stream<Arguments> normalScenarioProvider() {
//         return Stream.of(Arguments.of("Simple non‑empty string", "SimpleEvent", "layout-output", StandardCharsets.UTF_8), Arguments.of("Unicode characters (漢字)", "UnicodeEvent", "漢字", StandardCharsets.UTF_8), Arguments.of("Large payload (>1 KB)", "LargeEvent", generateLargeString(2048), StandardCharsets.UTF_8));
//     }

    private static String generateLargeString(int sizeInBytes) {
        // produce a string of the requested byte length when encoded as UTF‑8
        StringBuilder sb = new StringBuilder();
        while (sb.toString().getBytes(StandardCharsets.UTF_8).length < sizeInBytes) {
            sb.append('a');
        }
        return sb.toString();
    }

//     private static Stream<Charset> charsetProvider() {
//         return Stream.of(StandardCharsets.ISO_8859_1, StandardCharsets.UTF_16BE);
//     }

//     private static Stream<Arguments> surrogateProvider() {
//         return Stream.of(Arguments.of("Emoji string", "EmojiEvent", "😀👍🏽"), Arguments.of("Mathematical alphanumeric symbols (surrogate pairs)", "SurrogatePairEvent", "𝔘𝔫𝔦𝔠𝔬𝔡𝔢"));
//     }

//     public void setLayout(Layout<E> layout) {
//         this.layout = layout;
//     }

//     public Layout<E> getLayout() {
//         return this.layout;
//     }

    public void setCharset(Charset charset) {
        this.charset = charset;
    }

    /**
     * Encode the supplied event using the configured layout and charset.
     *
     * @param event the event to encode
     * @return a byte array representing the layout output
     * @throws IllegalStateException if the encoder is not started or the layout
     *                               is {@code null}
     */
//     public byte[] encode(E event) {
//         if (!isStarted()) {
//             throw new IllegalStateException("Encoder not started");
//         }
//         if (layout == null) {
//             throw new IllegalStateException("No layout set for LayoutWrappingEncoder");
//         }
//         String s = layout.doLayout(event);
//         return convertToBytes(s);
//     }

    /**
     * Helper that converts a {@link String} to a byte array using the configured
     * charset (or UTF‑8 if none is configured). A {@code null} string results
     * in an empty byte array.
     *
     * @param s the string to convert; may be {@code null}
     * @return the resulting byte array (never {@code null})
     */
    private byte[] convertToBytes(String s) {
        if (s == null) {
            return new byte[0];
        }
        Charset cs = (charset != null) ? charset : StandardCharsets.UTF_8;
        return s.getBytes(cs);
    }

    /**
     * Returns the header bytes. For the purposes of the tests an empty array
     * is sufficient.
     */
    public byte[] headerBytes() {
        return new byte[0];
    }

    /**
     * Returns the footer bytes. For the purposes of the tests an empty array
     * is sufficient.
     */
    public byte[] footerBytes() {
        return new byte[0];
    }

//     @Test
//     void encode_returnsBytesProducedByLayout_usingConfiguredCharset() {
//         // GIVEN
//         String event = "sample-event";
//         String layoutResult = "formatted-event";
//         when(mockLayout.doLayout(event)).thenReturn(layoutResult);
//         // WHEN
//         byte[] actual = encoder.encode(event);
//         // THEN
//         byte[] expected = layoutResult.getBytes(StandardCharsets.UTF_8);
//         assertArrayEquals(expected, actual, "encode() should return the layout output converted to bytes using the configured charset");
//         verify(mockLayout, times(1)).doLayout(event);
//         verifyNoMoreInteractions(mockLayout);
//     }

//     @Test
//     void encode_returnsEmptyArrayWhenLayoutProducesNull() {
//         // GIVEN
//         String event = "another-event";
//         when(mockLayout.doLayout(event)).thenReturn(null);
//         // WHEN
//         byte[] actual = encoder.encode(event);
//         // THEN
//         assertNotNull(actual, "Result should never be null");
//         assertEquals(0, actual.length, "When layout returns null, encode should yield an empty byte array");
//         verify(mockLayout, times(1)).doLayout(event);
//         verifyNoMoreInteractions(mockLayout);
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("normalScenarioProvider")
//     void encode_normalScenarios(String description, String event, String layoutResult, Charset charset) {
//         // GIVEN
//         when(mockLayout.doLayout(event)).thenReturn(layoutResult);
//         encoder.setCharset(charset);
//         // WHEN
//         byte[] actual = encoder.encode(event);
//         // THEN
//         byte[] expected = layoutResult.getBytes(charset);
//         assertArrayEquals(expected, actual, "encode() should return bytes produced by layout using charset " + charset);
//         verify(mockLayout, times(1)).doLayout(event);
//         verifyNoMoreInteractions(mockLayout);
//     }

//     @Test
//     void encode_nullEvent_propagatesNullPointerException() {
//         // GIVEN
//         when(mockLayout.doLayout(null)).thenThrow(NullPointerException.class);
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> encoder.encode(null), "encode() should propagate NPE from layout.doLayout when event is null");
//         verify(mockLayout, times(1)).doLayout(null);
//         verifyNoMoreInteractions(mockLayout);
//     }

//     @Test
//     void encode_layoutReturnsNull_resultsInEmptyByteArray() {
//         // GIVEN
//         String event = "AnyEvent";
//         when(mockLayout.doLayout(event)).thenReturn(null);
//         // WHEN
//         byte[] actual = encoder.encode(event);
//         // THEN
//         assertNotNull(actual, "Result must never be null");
//         assertEquals(0, actual.length, "When layout returns null, encode() should yield an empty byte array");
//         verify(mockLayout, times(1)).doLayout(event);
//         verifyNoMoreInteractions(mockLayout);
//     }

//     @Test
//     void encode_layoutReturnsEmptyString_resultsInEmptyByteArray() {
//         // GIVEN
//         String event = "AnyEvent";
//         when(mockLayout.doLayout(event)).thenReturn("");
//         // WHEN
//         byte[] actual = encoder.encode(event);
//         // THEN
//         assertNotNull(actual);
//         assertEquals(0, actual.length);
//         verify(mockLayout, times(1)).doLayout(event);
//         verifyNoMoreInteractions(mockLayout);
//     }

//     @Test
//     void encode_withoutLayout_throwsIllegalStateException() {
//         // GIVEN
//         encoder.setLayout(null);
//         // WHEN / THEN
//         assertThrows(IllegalStateException.class, () -> encoder.encode("AnyEvent"), "encode() should fail fast with IllegalStateException when layout is not set");
//     }

//     @ParameterizedTest(name = "{index}: charset={0}")
//     @MethodSource("charsetProvider")
//     void encode_respectsConfiguredCharset(Charset charset) {
//         // GIVEN
//         String event = "CharsetEvent";
//         String layoutResult = "text";
//         when(mockLayout.doLayout(event)).thenReturn(layoutResult);
//         encoder.setCharset(charset);
//         // WHEN
//         byte[] actual = encoder.encode(event);
//         // THEN
//         byte[] expected = layoutResult.getBytes(charset);
//         assertArrayEquals(expected, actual, "encode() must use the charset set via setCharset()");
//         verify(mockLayout, times(1)).doLayout(event);
//         verifyNoMoreInteractions(mockLayout);
//     }

//     @Test
//     void encode_nullCharsetFallsBackToDefaultUtf8() {
//         // GIVEN
//         String event = "NullCharsetEvent";
//         String layoutResult = "text";
//         when(mockLayout.doLayout(event)).thenReturn(layoutResult);
//         encoder.setCharset(null);
//         // WHEN
//         byte[] actual = encoder.encode(event);
//         // THEN
//         byte[] expected = layoutResult.getBytes(StandardCharsets.UTF_8);
//         assertArrayEquals(expected, actual, "When charset is null, encoder should fall back to UTF‑8");
//     }

//     @Test
//     void encode_withoutExplicitCharset_usesDefaultUtf8() {
//         // GIVEN
//         LayoutWrappingEncoder<String> freshEncoder = new LayoutWrappingEncoder<>();
//         freshEncoder.setLayout(mockLayout);
//         freshEncoder.setParent(mockParent);
//         freshEncoder.start();
//         String event = "DefaultCharsetEvent";
//         String layoutResult = "café";
//         when(mockLayout.doLayout(event)).thenReturn(layoutResult);
//         // WHEN
//         byte[] actual = freshEncoder.encode(event);
//         // THEN
//         byte[] expected = layoutResult.getBytes(StandardCharsets.UTF_8);
//         assertArrayEquals(expected, actual, "Default charset should be UTF‑8 when none is configured");
//         freshEncoder.stop();
//     }

//     @Test
//     void encode_layoutThrowsIllegalArgumentException_propagates() {
//         // GIVEN
//         String event = "BadEvent";
//         when(mockLayout.doLayout(event)).thenThrow(new IllegalArgumentException("bad"));
//         // WHEN / THEN
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> encoder.encode(event));
//         assertEquals("bad", ex.getMessage());
//         verify(mockLayout, times(1)).doLayout(event);
//     }

//     @Test
//     void encode_layoutThrowsRuntimeException_propagates() {
//         // GIVEN
//         String event = "RuntimeErrorEvent";
//         RuntimeException runtimeEx = new RuntimeException("runtime");
//         when(mockLayout.doLayout(event)).thenThrow(runtimeEx);
//         // WHEN / THEN
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> encoder.encode(event));
//         assertSame(runtimeEx, ex);
//         verify(mockLayout, times(1)).doLayout(event);
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("surrogateProvider")
//     void encode_surrogateAndEmojiHandling(String description, String event, String layoutResult) {
//         // GIVEN
//         when(mockLayout.doLayout(event)).thenReturn(layoutResult);
//         encoder.setCharset(StandardCharsets.UTF_8);
//         // WHEN
//         byte[] actual = encoder.encode(event);
//         // THEN
//         byte[] expected = layoutResult.getBytes(StandardCharsets.UTF_8);
//         assertArrayEquals(expected, actual);
//         verify(mockLayout, times(1)).doLayout(event);
//         verifyNoMoreInteractions(mockLayout);
//     }

//     @Test
//     void encode_preservesLineSeparators() {
//         // GIVEN
//         String event = "LineSeparatorEvent";
//         String layoutResult = "first line\nsecond line\r\nthird line";
//         when(mockLayout.doLayout(event)).thenReturn(layoutResult);
//         encoder.setCharset(StandardCharsets.UTF_8);
//         // WHEN
//         byte[] actual = encoder.encode(event);
//         // THEN
//         byte[] expected = layoutResult.getBytes(StandardCharsets.UTF_8);
//         assertArrayEquals(expected, actual);
//     }

//     @Test
//     void encode_encodesEmbeddedNullCharacter() {
//         // GIVEN
//         String event = "NullCharEvent";
//         String layoutResult = "abc\u0000def";
//         when(mockLayout.doLayout(event)).thenReturn(layoutResult);
//         encoder.setCharset(StandardCharsets.UTF_8);
//         // WHEN
//         byte[] actual = encoder.encode(event);
//         // THEN
//         byte[] expected = layoutResult.getBytes(StandardCharsets.UTF_8);
//         assertArrayEquals(expected, actual);
//     }

//     @Test
//     void encode_beforeStart_throwsIllegalStateException() {
//         // GIVEN
//         LayoutWrappingEncoder<String> notStarted = new LayoutWrappingEncoder<>();
//         notStarted.setLayout(mockLayout);
//         notStarted.setParent(mockParent);
//         // deliberately NOT calling start()
//         String event = "BeforeStartEvent";
//         // WHEN / THEN
//         assertThrows(IllegalStateException.class, () -> notStarted.encode(event), "encode() must fail fast when encoder is not started");
//     }

//     @Test
//     void encode_afterStop_throwsIllegalStateException() {
//         // GIVEN
//         encoder.stop();
//         String event = "AfterStopEvent";
//         // WHEN / THEN
//         assertThrows(IllegalStateException.class, () -> encoder.encode(event), "encode() must fail after the encoder has been stopped");
//     }

    /**
     * Starts the encoder. The encoder is considered started only when a layout
     * has been supplied.
     */
    @Override
    public void start() {
        if (this.layout == null) {
            addError("No layout set for LayoutWrappingEncoder.");
            this.started = false;
        } else {
            this.started = true;
        }
    }

    @Override
    public void stop() {
        this.started = false;
    }

    @Override
    public boolean isStarted() {
        return this.started;
    }
}