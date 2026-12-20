package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DummyEncoder_header_Test {

    private DummyEncoder<String> encoder;

    @BeforeEach
    void setupBeforeEach() {
        // Use the no‑arg constructor; the default charset in EncoderBase is UTF‑8,
        // but we set it explicitly to avoid any implementation‑specific defaults.
        encoder = new DummyEncoder<>();
        encoder.setCharset(StandardCharsets.UTF_8);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test
        encoder = null;
    }

    @Test
    void headerReturnsEmptyWhenFileHeaderIsNull() {
        // GIVEN
        encoder.setFileHeader(null);
        // WHEN
        // package‑private, accessible because test is in same package
        byte[] result = encoder.header();
        // THEN
        assertNotNull(result, "Resulting byte array should not be null");
        assertEquals(0, result.length, "When fileHeader is null, header should be empty");
    }

    @Test
    void headerAppendsLineSeparatorWhenFileHeaderIsPresent() {
        // GIVEN
        String expectedHeader = "myHeader";
        encoder.setFileHeader(expectedHeader);
        // WHEN
        byte[] result = encoder.header();
        // THEN
        assertNotNull(result, "Resulting byte array should not be null");
        String decoded = new String(result, StandardCharsets.UTF_8);
        String expected = expectedHeader + CoreConstants.LINE_SEPARATOR;
        assertEquals(expected, decoded, "Header should contain the fileHeader followed by a line separator");
    }

    @Test
    void headerDoesNotAddExtraLineSeparatorWhenFileHeaderIsEmptyString() {
        // GIVEN
        encoder.setFileHeader("");
        // WHEN
        byte[] result = encoder.header();
        // THEN
        assertNotNull(result, "Resulting byte array should not be null");
        // An empty string is still a non‑null value, so a line separator must be added.
        String decoded = new String(result, StandardCharsets.UTF_8);
        String expected = CoreConstants.LINE_SEPARATOR;
        assertEquals(expected, decoded, "Empty fileHeader should still produce only a line separator");
    }

    /**
     * Group: header method - charset explicitly set to null
     *
     * Setting the charset to {@code null} forces {@code encodeString} to call
     * {@code String#getBytes(null)} which throws a {@link NullPointerException}.
     * The test verifies that the exception propagates out of {@code header()}.
     */
    @Test
    void headerThrowsWhenCharsetIsNull() {
        // GIVEN
        encoder.setFileHeader("anyHeader");
        // explicitly set to null
        encoder.setCharset(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> encoder.header(), "Calling header() with a null charset should throw NullPointerException");
    }
}
