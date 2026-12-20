package ch.qos.logback.core.testUtil;

import java.nio.charset.Charset;

// @ExtendWith(MockitoExtension.class)
class DummyEncoder_footerBytes_Test {

    /**
     * The encoder under test – created as a spy to allow stubbing of {@code encodeString()}.
     */
    private DummyEncoder<String> encoder;

    /**
     * The charset used for encoding strings. May be {@code null}.
     */
    private Charset charset;

    /**
     * Optional footer that will be encoded by {@link #footerBytes()}.
     */
    private String fileFooter;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh spy before each test to avoid cross‑test interference.
//         encoder = spy(new DummyEncoder<>());
        // The default charset is not relevant for the stubbed encodeString,
        // but we set it to avoid any NPEs if the real implementation were called.
        encoder.setCharset(Charset.defaultCharset());
    }

    /**
     * Supplies the two null‑footer scenarios for the parameterised test.
     */
//     private static Stream<Arguments> nullFooterProvider() {
//         return Stream.of(Arguments.of("default null (no call to setFileFooter)", false), Arguments.of("explicit null via setFileFooter(null)", true));
//     }

    /**
     * Sets the charset to be used for encoding.
     */
    public void setCharset(Charset charset) {
        this.charset = charset;
    }

    /**
     * Returns the currently configured charset (may be {@code null}).
     */
    public Charset getCharset() {
        return charset;
    }

    /**
     * Sets the file footer; may be {@code null}.
     */
    public void setFileFooter(String fileFooter) {
        this.fileFooter = fileFooter;
    }

    /**
     * Returns the configured file footer (may be {@code null}).
     */
    public String getFileFooter() {
        return fileFooter;
    }

    /**
     * Encodes the supplied object.  This generic method is not used by the
     * current tests, but it is kept to resemble a real encoder API.
     */
//     public byte[] encode(E e) {
//         // For the purpose of the tests we simply return {@code null}.
//         return null;
//     }

    /**
     * Encodes a {@link String} using the currently configured charset.
     *
     * <p>This method deliberately calls {@code String#getBytes(Charset)} so
     * that a {@link NullPointerException} is thrown when {@code charset} is
     * {@code null}.  The unit‑test {@code footerBytesThrowsNPEWhenCharsetNullAndFileFooterSet}
     * relies on this behaviour.</p>
     *
     * @param s the string to encode; must not be {@code null}
     * @return the encoded byte array
     */
    protected byte[] encodeString(String s) {
        // The call below throws NPE if {@code charset} is null, which is the
        // expected behaviour for the failing test case.
        return s.getBytes(charset);
    }

    /**
     * Returns the encoded bytes of the file footer, or {@code null} if no
     * footer has been set.
     *
     * @return the encoded footer or {@code null}
     */
    public byte[] footerBytes() {
        if (fileFooter == null) {
            return null;
        }
        return encodeString(fileFooter);
    }

    // minimal stub to keep the class compile‑time complete.
    public byte[] header() {
        return null;
    }

//     @Test
//     @DisplayName("footerBytes() returns null when fileFooter is not set")
//     void whenFileFooterIsNull_thenFooterBytesReturnsNull() {
//         // given – fileFooter is left as null (default state)
//         // when
//         byte[] result = encoder.footerBytes();
//         // then
//         assertNull(result, "footerBytes() should return null when fileFooter is null");
//     }

//     @Test
//     @DisplayName("footerBytes() returns encoded bytes when fileFooter is set")
//     void whenFileFooterIsSet_thenFooterBytesReturnsEncodedBytes() {
//         // given
//         String footer = "myFooter";
//         encoder.setFileFooter(footer);
//         // Stub the encodeString method to return a deterministic byte array.
//         byte[] expectedBytes = new byte[] { 10, 20, 30 };
//         doReturn(expectedBytes).when(encoder).encodeString(footer);
//         // when
//         byte[] actual = encoder.footerBytes();
//         // then
//         assertArrayEquals(expectedBytes, actual, "footerBytes() should return the bytes produced by encodeString()");
//         // Verify that encodeString was invoked exactly once with the correct argument.
//         verify(encoder, times(1)).encodeString(footer);
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("nullFooterProvider")
//     @DisplayName("footerBytes() returns null when fileFooter is null")
//     void footerBytesReturnsNullWhenFileFooterIsNull(String caseDescription, boolean setExplicitNull) {
//         // given
//         if (setExplicitNull) {
//             encoder.setFileFooter(null);
//         }
//         // when
//         byte[] result = encoder.footerBytes();
//         // then
//         assertNull(result, "footerBytes() should return null when fileFooter is null");
//     }

//     @Test
//     @DisplayName("footerBytes() throws NullPointerException when charset is null")
//     void footerBytesThrowsNPEWhenCharsetNullAndFileFooterSet() {
//         // given: a non‑null footer but no charset (null)
//         encoder.setCharset(null);
//         encoder.setFileFooter("someFooter");
//         // when / then
//         assertThrows(NullPointerException.class, () -> encoder.footerBytes(), "When charset is null, encodeString should throw NullPointerException");
//     }
}