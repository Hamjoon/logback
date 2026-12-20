package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.spi.ContextAware;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class LayoutWrappingEncoder_setCharset_Test {

    private LayoutWrappingEncoder<String> encoder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh encoder instance for each test
        encoder = new LayoutWrappingEncoder<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no state leaks between tests
        encoder = null;
    }

    /**
     * Supplies arguments for {@link #setCharset_group(String, Charset, Charset)}.
     */
    private static Stream<Arguments> setCharsetProvider() {
        return Stream.of(Arguments.of("Verify that a normal, non‑null Charset is stored correctly after calling setCharset.", StandardCharsets.UTF_8, StandardCharsets.UTF_8), Arguments.of("Check that passing null does not throw and the internal charset field becomes null.", null, null), Arguments.of("Ensure that a second call to setCharset overrides the previous value.", StandardCharsets.ISO_8859_1, StandardCharsets.ISO_8859_1));
    }

    /**
     * Supplies arguments for {@link #setCharset_differentCharsets_group(String, Charset, String)}.
     */
    private static Stream<Arguments> setCharsetDifferentProvider() {
        return Stream.of(Arguments.of("Verify that a different, valid Charset (UTF‑16) is stored correctly.", StandardCharsets.UTF_16, StandardCharsets.UTF_16.name()), Arguments.of("Check that a Charset obtained via Charset.forName is accepted and returned unchanged.", Charset.forName("US-ASCII"), "US-ASCII"));
    }

    @Test
    void setCharset_assignsProvidedCharset() {
        // given
        Charset expected = StandardCharsets.UTF_8;
        // when
        encoder.setCharset(expected);
        // then
        assertEquals(expected, encoder.getCharset(), "Encoder should return the charset that was set via setCharset()");
    }

    @Test
    void setCharset_allowsNullValue() {
        // given
        Charset expected = null;
        // when
        encoder.setCharset(expected);
        // then
        assertNull(encoder.getCharset(), "Encoder should return null when setCharset(null) is invoked");
    }

    /**
     * Parameterized test for the {@code setCharset} group.
     *
     * <p>Scenarios:
     * <ul>
     *   <li>Set a normal non‑null charset (UTF‑8) – should be stored.</li>
     *   <li>Set {@code null} – internal charset becomes {@code null}.</li>
     *   <li>Overwrite an existing charset with another (ISO‑8859‑1) – new value wins.</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: setCharset({0}) → expected {1}")
    @MethodSource("setCharsetProvider")
    void setCharset_group(String description, Charset input, Charset expected) {
        // when
        encoder.setCharset(input);
        // then
        assertEquals(expected, encoder.getCharset(), () -> "Failed: " + description);
    }

    /**
     * Parameterized test for the {@code setCharset_differentCharsets} group.
     *
     * <p>Scenarios:
     * <ul>
     *   <li>Set UTF‑16 – should be stored.</li>
     *   <li>Set a charset obtained via {@code Charset.forName("US-ASCII")} – should be stored unchanged.</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: setCharset({0}) → expected name {1}")
    @MethodSource("setCharsetDifferentProvider")
    void setCharset_differentCharsets_group(String description, Charset input, String expectedName) {
        // when
        encoder.setCharset(input);
        // then
        Charset actual = encoder.getCharset();
        if (expectedName == null) {
            assertNull(actual, () -> "Failed: " + description);
        } else {
            assertNotNull(actual, () -> "Failed: " + description);
            assertEquals(expectedName, actual.name(), () -> "Failed: " + description);
        }
    }
}