package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.spi.ContextAware;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class LayoutWrappingEncoder_setCharset_Test {

    private LayoutWrappingEncoder<String> encoder;

    @Mock
    private Layout<String> mockLayout;

    @Mock
    private ContextAware mockParent;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        encoder = new LayoutWrappingEncoder<>();
        // Optional: configure other dependencies that are not the focus of this test.
        encoder.setLayout(mockLayout);
        encoder.setParent(mockParent);
    }

    /**
     * Supplies the arguments for {@link #setCharset_assignsProvidedCharset(Charset, Charset)}.
     *
     * Each entry corresponds to a test case from the provided JSON specification.
     *
     * @return a stream of arguments (input charset, expected charset)
     */
    private static Stream<Arguments> charsetProvider() {
        return Stream.of(// UTF‑8 – normal non‑null charset
        Arguments.of(StandardCharsets.UTF_8, StandardCharsets.UTF_8), // null – clearing the charset
        Arguments.of(null, null), // ISO‑8859‑1 – another supported charset
        Arguments.of(StandardCharsets.ISO_8859_1, StandardCharsets.ISO_8859_1), // US‑ASCII – different supported charset
        Arguments.of(StandardCharsets.US_ASCII, StandardCharsets.US_ASCII), // UTF‑16 obtained via Charset.forName
        Arguments.of(Charset.forName("UTF-16"), Charset.forName("UTF-16")));
    }

    @Test
    void setCharset_assignsProvidedCharset() {
        // given
        Charset expected = StandardCharsets.UTF_8;
        // when
        encoder.setCharset(expected);
        // then
        assertEquals(expected, encoder.getCharset(), "The charset set via setCharset should be returned by getCharset");
    }

    @Test
    void setCharset_allowsNullCharset() {
        // given
        Charset expected = null;
        // when
        encoder.setCharset(expected);
        // then
        assertNull(encoder.getCharset(), "Setting a null charset should result in a null value from getCharset");
    }

    /**
     * Verifies that a later call to {@code setCharset} overwrites a previously
     * set value. This corresponds to the JSON case where two different charsets
     * are set sequentially.
     */
    @Test
    void setCharset_overwritesPreviousValue() {
        // first assignment
        encoder.setCharset(StandardCharsets.UTF_8);
        assertEquals(StandardCharsets.UTF_8, encoder.getCharset(), "Initial charset should be UTF‑8");
        // second assignment with a different charset
        encoder.setCharset(StandardCharsets.ISO_8859_1);
        assertEquals(StandardCharsets.ISO_8859_1, encoder.getCharset(), "Second charset should overwrite the first one");
    }

    /**
     * Ensures that a null assignment does not prevent a subsequent non‑null
     * charset from being stored. This mirrors the JSON case with a null reset
     * followed by UTF‑8.
     */
    @Test
    void setCharset_nullThenNonNull_isHandledCorrectly() {
        // reset to null
        encoder.setCharset(null);
        assertNull(encoder.getCharset(), "Charset should be null after setting null");
        // set a valid charset after the null reset
        encoder.setCharset(StandardCharsets.UTF_8);
        assertEquals(StandardCharsets.UTF_8, encoder.getCharset(), "Charset should be UTF‑8 after setting it following a null reset");
    }
}
