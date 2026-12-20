package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.jupiter.api.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class LayoutWrappingEncoder_setCharset_Test {

    // Instance under test
    private LayoutWrappingEncoder<Object> encoder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh encoder for each test case
        encoder = new LayoutWrappingEncoder<>();
        // The encoder does not need a layout or parent for the charset tests,
        // but we initialise them with harmless mocks to keep the object in a
        // consistent state if future tests depend on them.
        encoder.setLayout(Mockito.mock(Layout.class));
        encoder.setParent(Mockito.mock(ContextAware.class));
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference – helps GC in large test suites
        encoder = null;
    }

    /**
     * Provides the arguments for {@link #setCharset_parameterized_shouldStoreAndRetrieve}.
     */
    private static Stream<Arguments> charsetProvider() {
        return Stream.of(// case 1 – UTF‑8
        Arguments.of(StandardCharsets.UTF_8, StandardCharsets.UTF_8), // case 2 – ISO‑8859‑1
        Arguments.of(StandardCharsets.ISO_8859_1, StandardCharsets.ISO_8859_1), // case 3 – null (system default charset)
        Arguments.of(null, null));
    }

    @Test
    void setCharset_shouldUpdateInternalCharset() {
        // given
        Charset expected = StandardCharsets.UTF_16;
        // when
        encoder.setCharset(expected);
        // then
        assertEquals(expected, encoder.getCharset(), "The charset set via setCharset should be returned by getCharset");
    }

    @Test
    void setCharset_withNull_shouldAllowNullCharset() {
        // given
        Charset nullCharset = null;
        // when
        encoder.setCharset(nullCharset);
        // then
        assertNull(encoder.getCharset(), "Setting a null charset should result in getCharset returning null");
    }

    /**
     * Parameterized test that covers the three basic scenarios:
     * <ul>
     *   <li>setting a non‑null charset (UTF‑8)</li>
     *   <li>setting another non‑null charset (ISO‑8859‑1)</li>
     *   <li>setting {@code null}</li>
     * </ul>
     *
     * The expected charset after the call is asserted via {@link #getCharset()}.
     */
    @ParameterizedTest(name = "{index} => charset={0}, expected={1}")
    @MethodSource("charsetProvider")
    void setCharset_parameterized_shouldStoreAndRetrieve(Charset input, Charset expected) {
        // when
        encoder.setCharset(input);
        // then
        assertEquals(expected, encoder.getCharset(), () -> "After setCharset(" + input + "), getCharset() should return " + expected);
    }

    /**
     * Verifies that calling {@code setCharset} multiple times overwrites the previous value.
     * The test follows the JSON case where the first charset is US‑ASCII and the second
     * charset is UTF‑16; the final value must be UTF‑16.
     */
    @Test
    void setCharset_multipleCalls_shouldOverwritePreviousValue() {
        // given – first charset
        encoder.setCharset(StandardCharsets.US_ASCII);
        assertEquals(StandardCharsets.US_ASCII, encoder.getCharset(), "Initial charset should be US_ASCII");
        // when – second charset
        encoder.setCharset(StandardCharsets.UTF_16);
        // then – the second charset overwrites the first one
        assertEquals(StandardCharsets.UTF_16, encoder.getCharset(), "After second setCharset call, getCharset() should return UTF_16");
    }
}
