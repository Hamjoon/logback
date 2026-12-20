package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.spi.ContextAware;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LayoutWrappingEncoder_getCharset_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private LayoutWrappingEncoder<String> encoder;

    @Mock
    private Layout<String> mockLayout;

    @Mock
    private ContextAware mockParent;

    @BeforeEach
    void setupBeforeEach() {
        // Create a new encoder for every test to guarantee isolation.
        encoder = new LayoutWrappingEncoder<>();
        // The encoder does not need a Layout, ContextAware, etc. for the charset tests.
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the encoder is stopped after each test to avoid side‑effects
        // in case a future test adds start/stop logic.
        if (encoder != null && encoder.isStarted()) {
            encoder.stop();
        }
    }

    private static Stream<Arguments> charsetRetrievalProvider() {
        return Stream.of(// 1. Default – no charset set
        Arguments.of("When a new LayoutWrappingEncoder is instantiated and no charset has been set, getCharset() should return null.", null, null), // 2. UTF‑8 set
        Arguments.of("After calling setCharset(StandardCharsets.UTF_8), getCharset() must return the same UTF-8 charset instance.", StandardCharsets.UTF_8, StandardCharsets.UTF_8), // 3. ISO‑8859‑1 set
        Arguments.of("After setting a different charset (ISO‑8859‑1), getCharset() should return that charset.", StandardCharsets.ISO_8859_1, StandardCharsets.ISO_8859_1), // 4. Explicit null reset
        Arguments.of("Explicitly setting the charset to null via setCharset(null) must reset the field, so getCharset() returns null again.", null, null), // 5. UTF‑16LE created by name
        Arguments.of("Using a charset created by name (UTF‑16LE) verifies that getCharset() returns the exact instance provided by the caller.", Charset.forName("UTF-16LE"), Charset.forName("UTF-16LE")));
    }

    @Test
    @DisplayName("getCharset() returns null when no charset has been set")
    void getCharsetReturnsNullByDefault() {
        // Given: a freshly created encoder (set up in @BeforeEach)
        // When
        Charset result = encoder.getCharset();
        // Then
        assertNull(result, "Charset should be null before any charset is configured");
    }

    @Test
    @DisplayName("getCharset() returns the charset that was set via setCharset")
    void getCharsetReturnsConfiguredCharset() {
        // Given
        Charset expected = StandardCharsets.UTF_8;
        encoder.setCharset(expected);
        // When
        Charset actual = encoder.getCharset();
        // Then
        assertSame(expected, actual, "getCharset() should return the exact Charset instance that was set");
    }

    /* -------------------------------------------------------------
     *  Group: Charset Retrieval
     *  ---------------------------------------------------------- */
    @ParameterizedTest(name = "{index} ⇒ {1}")
    @MethodSource("charsetRetrievalProvider")
    @DisplayName("Charset Retrieval – various inputs")
    void charsetRetrievalTests(String description, Charset input, Charset expected) {
        // Given
        if (input != null) {
            encoder.setCharset(input);
        } else if (description.contains("no charset has been set")) {
            // leave encoder untouched – default state
        } else {
            // explicit null assignment
            encoder.setCharset(null);
        }
        // When
        Charset actual = encoder.getCharset();
        // Then
        if (expected == null) {
            assertNull(actual, description);
        } else {
            assertSame(expected, actual, description);
        }
    }

    /* -------------------------------------------------------------
     *  Group: Charset Multiple Updates
     *  ---------------------------------------------------------- */
    @Test
    @DisplayName("Multiple updates – getter reflects the last set charset")
    void charsetMultipleUpdates() {
        // Given: set UTF‑8 first, then ISO‑8859‑1
        encoder.setCharset(StandardCharsets.UTF_8);
        encoder.setCharset(StandardCharsets.ISO_8859_1);
        // When
        Charset actual = encoder.getCharset();
        // Then
        assertSame(StandardCharsets.ISO_8859_1, actual, "After multiple setCharset calls, getCharset() should return the most recent value.");
    }

    /* -------------------------------------------------------------
     *  Group: Charset Idempotent Set
     *  ---------------------------------------------------------- */
    @Test
    @DisplayName("Idempotent set – repeated identical charset assignments")
    void charsetIdempotentSet() {
        // Given: set UTF‑8 twice
        encoder.setCharset(StandardCharsets.UTF_8);
        encoder.setCharset(StandardCharsets.UTF_8);
        // When
        Charset actual = encoder.getCharset();
        // Then
        assertSame(StandardCharsets.UTF_8, actual, "Repeated identical setCharset calls must not change the stored reference.");
    }

    /* -------------------------------------------------------------
     *  Group: Charset After Start
     *  ---------------------------------------------------------- */
    @Test
    @DisplayName("Charset remains unchanged after start()")
    void charsetAfterStart() {
        // Given
        encoder.setCharset(StandardCharsets.UTF_8);
        // lifecycle start – should not touch charset
        encoder.start();
        // When
        Charset actual = encoder.getCharset();
        // Then
        assertSame(StandardCharsets.UTF_8, actual, "Calling start() must not modify the previously configured charset.");
    }

    /* -------------------------------------------------------------
     *  Group: Charset After Stop
     *  ---------------------------------------------------------- */
    @Test
    @DisplayName("Charset remains unchanged after stop()")
    void charsetAfterStop() {
        // Given
        encoder.setCharset(StandardCharsets.UTF_8);
        encoder.start();
        // lifecycle stop – should not modify charset
        encoder.stop();
        // When
        Charset actual = encoder.getCharset();
        // Then
        assertSame(StandardCharsets.UTF_8, actual, "Calling stop() must not modify the previously configured charset.");
    }

    /* -------------------------------------------------------------
     *  Group: Charset Unchanged By Other Setters
     *  ---------------------------------------------------------- */
    @Test
    @DisplayName("Unrelated setters do not affect charset")
    void charsetUnchangedByOtherSetters() {
        // Given
        encoder.setCharset(StandardCharsets.UTF_8);
        encoder.setImmediateFlush(true);
        encoder.setLayout(mockLayout);
        encoder.setParent(mockParent);
        // When
        Charset actual = encoder.getCharset();
        // Then
        assertSame(StandardCharsets.UTF_8, actual, "Calling other setters must leave the charset unchanged.");
    }

    /* -------------------------------------------------------------
     *  Group: Charset Default Charset
     *  ---------------------------------------------------------- */
    @Test
    @DisplayName("Getter returns the JVM default charset when set")
    void charsetDefaultCharset() {
        // Given
        Charset defaultCs = Charset.defaultCharset();
        encoder.setCharset(defaultCs);
        // When
        Charset actual = encoder.getCharset();
        // Then
        assertSame(defaultCs, actual, "The getter should return exactly the default charset instance that was set.");
    }

    /* -------------------------------------------------------------
     *  Group: Charset Reset To Null After Non‑Null
     *  ---------------------------------------------------------- */
    @Test
    @DisplayName("Setting a non‑null charset then resetting to null")
    void charsetResetToNullAfterNonNull() {
        // Given: set a non‑null charset first
        encoder.setCharset(StandardCharsets.UTF_8);
        // Then reset to null
        encoder.setCharset(null);
        // When
        Charset actual = encoder.getCharset();
        // Then
        assertNull(actual, "After setting a non‑null charset and then calling setCharset(null), the getter must return null.");
    }
}
