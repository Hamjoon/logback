package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.encoder.EncoderBase;
import org.junit.jupiter.api.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DummyEncoder_getCharset_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private DummyEncoder<Object> encoder;

    /**
     * Common charset used in the tests.
     */
    private static final Charset UTF8 = StandardCharsets.UTF_8;

    private static final Charset ISO_8859_1 = StandardCharsets.ISO_8859_1;

    private static final Charset US_ASCII = StandardCharsets.US_ASCII;

    @BeforeEach
    void setupBeforeEach() {
        // Use the no‑arg constructor; the default `val` is fine for these tests.
        encoder = new DummyEncoder<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly discard the reference – helps the GC in larger suites.
        encoder = null;
    }

    /**
     * Provides valid charset values for the parameterised test above.
     */
    private static Stream<Arguments> validCharsetProvider() {
        return Stream.of(Arguments.of(UTF8, "UTF-8"), Arguments.of(ISO_8859_1, "ISO-8859-1"));
    }

    @Test
    @DisplayName("getCharset() returns null when no charset has been set")
    void getCharsetReturnsNullByDefault() {
        // GIVEN – a freshly created encoder (handled by @BeforeEach)
        // WHEN
        Charset result = encoder.getCharset();
        // THEN
        assertNull(result, "Charset should be null before any explicit configuration");
    }

//     @Test
//     @DisplayName("getCharset() returns the charset that was set via setCharset()")
//     void getCharsetReturnsPreviouslySetCharset() {
//         // GIVEN
//         encoder.setCharset(toSet);
//         // WHEN
//         Charset result = encoder.getCharset();
//         // THEN
//         assertNotNull(result, "Charset should not be null after being set");
//         assertEquals(toSet, result, "Returned Charset instance must be the one that was set");
//         assertEquals(expectedName, result.name(), "Charset name should match the expected standard name");
//     }

    @Test
    @DisplayName("Setting charset to null – getCharset() returns null")
    void getCharsetReturnsNullAfterSettingNull() {
        // GIVEN – first set a non‑null charset to ensure the field is mutable
        encoder.setCharset(UTF8);
        assertNotNull(encoder.getCharset(), "Pre‑condition failed: charset should be non‑null");
        // WHEN – reset to null
        encoder.setCharset(null);
        // THEN
        assertNull(encoder.getCharset(), "Charset should be null after calling setCharset(null)");
    }

    /**
     * Verifies that repeated calls to {@code getCharset()} are idempotent.
     *
     * <p>The same Charset instance is set once; the getter is invoked multiple
     * times and must consistently return the identical object.</p>
     */
    @Test
    @DisplayName("Idempotence of getter – multiple getCharset() calls return the same instance")
    void getCharsetIdempotentAfterSetting() {
        // GIVEN
        encoder.setCharset(US_ASCII);
        Charset firstCall = encoder.getCharset();
        assertNotNull(firstCall, "Pre‑condition failed: charset should be set");
        // WHEN – invoke the getter several times
        Charset secondCall = encoder.getCharset();
        Charset thirdCall = encoder.getCharset();
        // THEN
        assertAll("All getter invocations must return the same instance", () -> assertSame(firstCall, secondCall, "Second call should return the same instance as first"), () -> assertSame(firstCall, thirdCall, "Third call should return the same instance as first"));
    }
}