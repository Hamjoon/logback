package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import java.nio.charset.Charset;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
// class LayoutWrappingEncoder_encode_Test extends EncoderBase<E> {

    // -------------------------------------------------------------------------
    private LayoutWrappingEncoder<String> encoder;

//     @Mock
    private Layout<String> // mocked Layout used by the encoder
    layoutMock;

    /**
     * The layout that converts an event into a {@link String}.
     */
//     private Layout<E> layout;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh encoder for each test and inject the mocked layout.
        encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(layoutMock);
        // Use a known charset so we can predict the byte representation.
//         encoder.setCharset(StandardCharsets.UTF_8);
        // The EncoderBase contract expects start() to be called before use.
        encoder.start();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Stop the encoder to release any resources it may hold.
        encoder.stop();
    }

    /**
     * Sets the layout to be used by this encoder.
     */
//     public void setLayout(Layout<E> layout) {
//         this.layout = layout;
//     }

    /**
     * Returns the layout currently configured for this encoder.
     */
//     public Layout<E> getLayout() {
//         return layout;
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void encode_ShouldReturnUtf8BytesProducedByLayout() {
//         // GIVEN
//         String event = "sample-event";
//         String layoutResult = "formatted-event";
//         // Configure the mocked layout to return a known string.
//         when(layoutMock.doLayout(event)).thenReturn(layoutResult);
//         // WHEN
//         byte[] actualBytes = encoder.encode(event);
//         // THEN
//         // Verify that the layout was invoked exactly once with the supplied event.
//         verify(layoutMock, times(1)).doLayout(event);
//         // The encoder should have converted the layout string to UTF‑8 bytes.
//         assertArrayEquals(layoutResult.getBytes(StandardCharsets.UTF_8), actualBytes, "Encoder should return UTF‑8 bytes of the layout's output");
//     }

//     @Test
//     void encode_WithEmptyString_ShouldReturnEmptyByteArray() {
//         // GIVEN
//         String event = "any-event";
//         when(layoutMock.doLayout(event)).thenReturn("");
//         // WHEN
//         byte[] actualBytes = encoder.encode(event);
//         // THEN
//         verify(layoutMock).doLayout(event);
//         assertArrayEquals(new byte[0], actualBytes, "Encoding an empty string should yield an empty byte array");
//     }

//     @Test
//     void encode_WithNullLayoutResult_ShouldReturnNullByteArray() {
//         // GIVEN
//         String event = "null-event";
//         when(layoutMock.doLayout(event)).thenReturn(null);
//         // WHEN
//         byte[] actualBytes = encoder.encode(event);
//         // THEN
//         verify(layoutMock).doLayout(event);
//         // The implementation of LayoutWrappingEncoder returns null when the layout result is null.
//         assertNull(actualBytes, "Encoding a null layout result should return null");
//     }

    /**
     * Encodes the supplied event.
     *
     * @param event the event to be encoded; may be {@code null} – the layout
     *              decides how to handle it.
     * @return a byte array representing the layout's output or {@code null} if
     *         the layout produced {@code null}.
     */
//     @Override
//     public byte[] encode(E event) {
//         // 1️⃣  The encoder must be started.
//         if (!isStarted()) {
//             throw new IllegalStateException("Encoder not started");
//         }
//         // 2️⃣  The layout must be non‑null – let NPE surface as required by tests.
//         Objects.requireNonNull(layout, "Layout has not been set");
//         // 3️⃣  Obtain the textual representation from the layout.
//         String text = layout.doLayout(event);
//         // 4️⃣  If the layout returned null, propagate null (no conversion).
//         if (text == null) {
//             return null;
//         }
//         // 5️⃣  Convert the non‑null string to bytes using the configured charset.
//         Charset charset = getCharset();
//         Objects.requireNonNull(charset, "Charset has not been set");
//         return text.getBytes(charset);
//     }

    /**
     * Header bytes are not used in the current test suite.
     */
    @Override
    public byte[] headerBytes() {
        return null;
    }

    /**
     * Footer bytes are not used in the current test suite.
     */
    @Override
    public byte[] footerBytes() {
        return null;
    }
}