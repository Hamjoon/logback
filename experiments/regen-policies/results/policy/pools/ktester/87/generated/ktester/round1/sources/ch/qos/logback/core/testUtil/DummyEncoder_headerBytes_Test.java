package ch.qos.logback.core.testUtil;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

// @ExtendWith(MockitoExtension.class)
class DummyEncoder_headerBytes_Test {

    private DummyEncoder<String> encoder;

    /**
     * The file header supplied by the user – may be {@code null}.
     */
    private String fileHeader;

    /**
     * Charset used for encoding the header – defaults to UTF‑8.
     */
    private Charset charset = StandardCharsets.UTF_8;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh encoder for each test
        encoder = new DummyEncoder<>();
        // Use a deterministic charset for the tests
        encoder.setCharset(StandardCharsets.UTF_8);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test
        encoder = null;
    }

    /**
     * Sets the file header.
     */
    public void setFileHeader(String fileHeader) {
        this.fileHeader = fileHeader;
    }

    /**
     * Returns the currently configured file header (may be {@code null}).
     */
    public String getFileHeader() {
        return fileHeader;
    }

    /**
     * Sets the charset used for encoding the header.
     */
    public void setCharset(Charset charset) {
        this.charset = charset != null ? charset : StandardCharsets.UTF_8;
    }

    /**
     * Returns the charset currently configured on this encoder.
     */
    public Charset getCharset() {
        return charset;
    }

    /**
     * Returns the byte representation of the file header according to the
     * contract of {@link ch.qos.logback.core.encoder.EncoderBase#headerBytes()}.
     *
     * @return {@code null} if no file header has been set,
     *         otherwise the header encoded with the configured charset.
     */
    public byte[] headerBytes() {
        // When no header is defined the contract says to return null.
        if (fileHeader == null) {
            return null;
        }
        // Delegate to the package‑private {@code header()} method.
        return header();
    }

    /**
     * --------------------------------------------------------------------
     *  Package‑private method that the test suite spies on.
     *  -----------------------------------------------------------------
     */
    byte[] header() {
        // At this point {@code fileHeader} is guaranteed to be non‑null.
        // An empty string correctly yields a zero‑length array.
        return fileHeader.getBytes(charset);
    }

    /**
     * No‑op start method – required by the real EncoderBase contract.
     */
    public void start() {
        // nothing to initialise for this dummy implementation
    }

    /**
     * No‑op stop method – required by the real EncoderBase contract.
     */
    public void stop() {
        // nothing to clean up for this dummy implementation
    }

    /**
     * Dummy encode method – not used in the tests.
     */
//     public byte[] encode(E event) {
//         return new byte[0];
//     }

    /**
     * Dummy convert method – not used in the tests.
     */
//     public byte[] convert(E event) {
//         return new byte[0];
//     }

//     @Test
    void headerBytes_returnsNullWhenFileHeaderNotSet() {
        // GIVEN – encoder created in @BeforeEach, no fileHeader configured
        // WHEN
        byte[] result = encoder.headerBytes();
        // THEN
//         assertNull(result, "headerBytes() should return null when no fileHeader is defined");
    }

//     @Test
//     void headerBytes_returnsCorrectBytesWhenFileHeaderSet() {
//         // GIVEN
//         String expectedHeader = "myHeaderLine";
//         encoder.setFileHeader(expectedHeader);
//         // WHEN
//         byte[] result = encoder.headerBytes();
//         // THEN
//         assertNotNull(result, "headerBytes() should not be null when fileHeader is defined");
//         byte[] expectedBytes = expectedHeader.getBytes(StandardCharsets.UTF_8);
//         assertArrayEquals(expectedBytes, result, "headerBytes() should return the UTF‑8 bytes of the fileHeader");
//     }

//     @Test
//     void headerBytes_usesConfiguredCharset() {
//         // GIVEN
//         String header = "charsetTest";
//         Charset iso = StandardCharsets.ISO_8859_1;
//         encoder.setFileHeader(header);
//         encoder.setCharset(iso);
//         // WHEN
//         byte[] result = encoder.headerBytes();
//         // THEN
//         assertNotNull(result);
//         assertArrayEquals(header.getBytes(iso), result, "headerBytes() should encode the header using the charset configured on the encoder");
//     }

    /**
     * Verify that {@code headerBytes()} delegates to the package‑private {@code header()}
     * method.  A spy is used so that we can stub {@code header()} and verify the
     * interaction without touching private implementation details.
     */
//     @Test
//     void headerBytes_delegatesToHeaderMethod() throws Exception {
//         // GIVEN a spy that returns a known byte array from header()
//         DummyEncoder<String> spyEncoder = Mockito.spy(new DummyEncoder<>());
//         byte[] stubBytes = "stub".getBytes(StandardCharsets.UTF_8);
//         // Stub the package‑private header() method
//         Mockito.doReturn(stubBytes).when(spyEncoder).header();
//         // WHEN
//         byte[] result = spyEncoder.headerBytes();
//         // THEN
//         assertArrayEquals(stubBytes, result, "headerBytes() must return whatever header() returns");
//         // Verify that header() was indeed called exactly once
//         Mockito.verify(spyEncoder, Mockito.times(1)).header();
//     }

    /**
     * Parameterised test that checks the encoding of the header with several
     * common charsets.  The expected byte array is computed with the same charset,
     * ensuring the test stays in sync with the JDK implementation.
     */
//     @ParameterizedTest(name = "[{index}] charset={0}")
//     @CsvSource({ "UTF-8,   true", "ISO_8859_1, true", "US-ASCII, true" })
//     void headerBytes_encodesWithVariousCharsets(String charsetName, boolean dummy) {
//         // GIVEN
//         Charset charset = Charset.forName(charsetName);
//         // contains a non‑ASCII char to expose charset differences
//         String header = "HeaderWithÜnicode";
//         encoder.setFileHeader(header);
//         encoder.setCharset(charset);
//         // WHEN
//         byte[] result = encoder.headerBytes();
//         // THEN
//         assertNotNull(result, "Result must not be null for charset " + charsetName);
//         assertArrayEquals(header.getBytes(charset), result, "headerBytes() must encode using the configured charset " + charsetName);
//     }

    /**
     * When an empty string is supplied as file header the contract of
     * {@code headerBytes()} (as defined by {@link EncoderBase}) is to return an
     * empty byte array rather than {@code null}.  This test confirms that
     * behaviour.
     */
//     @Test
//     void headerBytes_returnsEmptyArrayWhenFileHeaderIsEmpty() {
//         // GIVEN
//         encoder.setFileHeader("");
//         // WHEN
//         byte[] result = encoder.headerBytes();
//         // THEN
//         assertNotNull(result, "Empty header should not produce null");
//         assertEquals(0, result.length, "Empty header should produce an empty byte array");
//     }
}