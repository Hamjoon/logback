package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.encoder.EncoderBase;
import org.junit.jupiter.api.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class DummyEncoder_headerBytes_Test {

    private DummyEncoder<String> encoder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh encoder for each test
        encoder = new DummyEncoder<>();
        // Use a deterministic charset for the tests
        encoder.setCharset(StandardCharsets.UTF_8);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test
        encoder = null;
    }

    @Test
    void headerBytes_returnsNullWhenFileHeaderNotSet() {
        // GIVEN – encoder created in @BeforeEach, no fileHeader configured
        // WHEN
        byte[] result = encoder.headerBytes();
        // THEN
        assertNull(result, "headerBytes() should return null when no fileHeader is defined");
    }

    @Test
    void headerBytes_returnsCorrectBytesWhenFileHeaderSet() {
        // GIVEN
        String expectedHeader = "myHeaderLine";
        encoder.setFileHeader(expectedHeader);
        // WHEN
        byte[] result = encoder.headerBytes();
        // THEN
        assertNotNull(result, "headerBytes() should not be null when fileHeader is defined");
        byte[] expectedBytes = expectedHeader.getBytes(StandardCharsets.UTF_8);
        assertArrayEquals(expectedBytes, result, "headerBytes() should return the UTF‑8 bytes of the fileHeader");
    }

    @Test
    void headerBytes_usesConfiguredCharset() {
        // GIVEN
        String header = "charsetTest";
        Charset iso = StandardCharsets.ISO_8859_1;
        encoder.setFileHeader(header);
        encoder.setCharset(iso);
        // WHEN
        byte[] result = encoder.headerBytes();
        // THEN
        assertNotNull(result);
        assertArrayEquals(header.getBytes(iso), result, "headerBytes() should encode the header using the charset configured on the encoder");
    }

    /**
     * Verify that {@code headerBytes()} delegates to the package‑private {@code header()}
     * method.  A spy is used so that we can stub {@code header()} and verify the
     * interaction without touching private implementation details.
     */
    @Test
    void headerBytes_delegatesToHeaderMethod() throws Exception {
        // GIVEN a spy that returns a known byte array from header()
        DummyEncoder<String> spyEncoder = Mockito.spy(new DummyEncoder<>());
        byte[] stubBytes = "stub".getBytes(StandardCharsets.UTF_8);
        // Stub the package‑private header() method
        Mockito.doReturn(stubBytes).when(spyEncoder).header();
        // WHEN
        byte[] result = spyEncoder.headerBytes();
        // THEN
        assertArrayEquals(stubBytes, result, "headerBytes() must return whatever header() returns");
        // Verify that header() was indeed called exactly once
        Mockito.verify(spyEncoder, Mockito.times(1)).header();
    }

    /**
     * Parameterised test that checks the encoding of the header with several
     * common charsets.  The expected byte array is computed with the same charset,
     * ensuring the test stays in sync with the JDK implementation.
     */
    @ParameterizedTest(name = "[{index}] charset={0}")
    @CsvSource({ "UTF-8,   true", "ISO_8859_1, true", "US-ASCII, true" })
    void headerBytes_encodesWithVariousCharsets(String charsetName, boolean dummy) {
        // GIVEN
        Charset charset = Charset.forName(charsetName);
        // contains a non‑ASCII char to expose charset differences
        String header = "HeaderWithÜnicode";
        encoder.setFileHeader(header);
        encoder.setCharset(charset);
        // WHEN
        byte[] result = encoder.headerBytes();
        // THEN
        assertNotNull(result, "Result must not be null for charset " + charsetName);
        assertArrayEquals(header.getBytes(charset), result, "headerBytes() must encode using the configured charset " + charsetName);
    }

    /**
     * When an empty string is supplied as file header the contract of
     * {@code headerBytes()} (as defined by {@link EncoderBase}) is to return an
     * empty byte array rather than {@code null}.  This test confirms that
     * behaviour.
     */
    @Test
    void headerBytes_returnsEmptyArrayWhenFileHeaderIsEmpty() {
        // GIVEN
        encoder.setFileHeader("");
        // WHEN
        byte[] result = encoder.headerBytes();
        // THEN
        assertNotNull(result, "Empty header should not produce null");
        assertEquals(0, result.length, "Empty header should produce an empty byte array");
    }
}
