package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.encoder.EncoderBase;
import org.junit.jupiter.api.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DummyEncoder_getCharset_Test {

    // using String as a concrete type for E
    private DummyEncoder<String> encoder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        encoder = new DummyEncoder<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference; helps GC in long test suites.
        encoder = null;
    }

    @Test
    @DisplayName("getCharset() returns null when no charset has been set")
    void getCharset_returnsNullByDefault() {
        // Given: a freshly created DummyEncoder (setup in @BeforeEach)
        // When
        Charset result = encoder.getCharset();
        // Then
        assertNull(result, "Charset should be null before any call to setCharset()");
    }

    @Test
    @DisplayName("getCharset() returns the charset that was set via setCharset()")
    void getCharset_returnsPreviouslySetCharset() {
        // Given
        Charset expected = StandardCharsets.UTF_8;
        encoder.setCharset(expected);
        // When
        Charset actual = encoder.getCharset();
        // Then
        assertNotNull(actual, "Charset should not be null after being set");
        assertEquals(expected, actual, "getCharset() should return the charset that was set");
    }

    @Test
    @DisplayName("getCharset() reflects subsequent changes to charset")
    void getCharset_reflectsCharsetChanges() {
        // Given
        Charset first = StandardCharsets.ISO_8859_1;
        Charset second = StandardCharsets.UTF_16;
        encoder.setCharset(first);
        assertEquals(first, encoder.getCharset(), "Initial charset should match first setting");
        // When
        encoder.setCharset(second);
        // Then
        assertEquals(second, encoder.getCharset(), "Charset should be updated to the second value");
    }
}
