package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class LayoutWrappingEncoder_getCharset_Test {

    private LayoutWrappingEncoder<String> encoder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh encoder instance for each test
        encoder = new LayoutWrappingEncoder<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the encoder is stopped after each test to avoid side‑effects
        if (encoder != null && encoder.isStarted()) {
            encoder.stop();
        }
    }

    private static Stream<Arguments> charsetProvider() {
        return Stream.of(Arguments.of(StandardCharsets.UTF_8), Arguments.of(StandardCharsets.ISO_8859_1), Arguments.of(StandardCharsets.UTF_16LE));
    }

    private static Stream<Arguments> multipleChangesProvider() {
        return Stream.of(// Set UTF‑8 then ISO‑8859‑1 → expect ISO‑8859‑1
        Arguments.of(new Charset[] { StandardCharsets.UTF_8, StandardCharsets.ISO_8859_1 }, StandardCharsets.ISO_8859_1), // Set UTF‑8 then null → expect null
        Arguments.of(new Charset[] { StandardCharsets.UTF_8, null }, null));
    }

    @Test
    void getCharset_returnsNullWhenNotSet() {
        // Given: a newly created encoder (charset not set)
        // When
        Charset result = encoder.getCharset();
        // Then
        assertNull(result, "Charset should be null when it has not been set");
    }

    @Test
    void getCharset_returnsCharsetPreviouslySet() {
        // Given
        Charset expected = StandardCharsets.UTF_8;
        encoder.setCharset(expected);
        // When
        Charset actual = encoder.getCharset();
        // Then
        assertEquals(expected, actual, "Charset returned should match the one set via setCharset()");
    }

    @Test
    void getCharset_allowsChangingCharset() {
        // Given
        Charset first = StandardCharsets.ISO_8859_1;
        Charset second = StandardCharsets.UTF_16;
        encoder.setCharset(first);
        assertEquals(first, encoder.getCharset(), "Initial charset should be the first value");
        // When
        encoder.setCharset(second);
        // Then
        assertEquals(second, encoder.getCharset(), "Charset should reflect the most recent value set");
    }

    /* -------------------------------------------------------------
     *  Group: Default charset behavior
     * ------------------------------------------------------------- */
    @Test
    void defaultCharset_isNullWhenNotSet() {
        // Given: a newly created encoder (charset not set)
        // When
        Charset result = encoder.getCharset();
        // Then
        assertNull(result, "Charset should be null when it has not been set");
    }

    /* -------------------------------------------------------------
     *  Group: Charset set and retrieval
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] setCharset({0}) → getCharset() = {0}")
    @MethodSource("charsetProvider")
    void charsetSetAndRetrievedCorrectly(Charset charsetToSet) {
        // Given
        encoder.setCharset(charsetToSet);
        // When
        Charset result = encoder.getCharset();
        // Then
        assertEquals(charsetToSet, result, () -> "Expected charset to be " + charsetToSet + " after setCharset()");
    }

    /* -------------------------------------------------------------
     *  Group: Charset reset to null
     * ------------------------------------------------------------- */
    @Test
    void charsetCanBeResetToNull() {
        // Given: a charset has been set
        encoder.setCharset(StandardCharsets.UTF_8);
        assertNotNull(encoder.getCharset(), "Pre‑condition: charset should be non‑null");
        // When: we explicitly set it to null
        encoder.setCharset(null);
        // Then
        assertNull(encoder.getCharset(), "Charset should be null after being reset to null");
    }

    /* -------------------------------------------------------------
     *  Group: Multiple charset changes
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] sequence → final charset = {1}")
    @MethodSource("multipleChangesProvider")
    void multipleCharsetChanges(Charset[] sequence, Charset expectedFinal) {
        // Apply each charset in the sequence (null values are allowed)
        for (Charset c : sequence) {
            encoder.setCharset(c);
        }
        // Verify the final state matches expectation
        assertEquals(expectedFinal, encoder.getCharset(), () -> "After applying sequence " + java.util.Arrays.toString(sequence) + " the final charset should be " + expectedFinal);
    }
}
