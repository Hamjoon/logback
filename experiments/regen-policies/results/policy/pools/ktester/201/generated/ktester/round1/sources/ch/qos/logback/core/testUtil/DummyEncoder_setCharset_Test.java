package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DummyEncoder_setCharset_Test {

    private DummyEncoder<String> encoder;

    @BeforeEach
    void setupBeforeEach() {
        // Use the no‑arg constructor – it creates a fresh instance for each test
        encoder = new DummyEncoder<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse between tests
        encoder = null;
    }

    /**
     * Provides a stream of different Charset objects to be used in the
     * parameterized test above.
     */
    static Stream<Charset> charsetProvider() {
        return Stream.of(StandardCharsets.UTF_8, StandardCharsets.ISO_8859_1, StandardCharsets.US_ASCII, Charset.forName("UTF-16"));
    }

    @Test
    @DisplayName("setCharset should store the provided Charset")
    void setCharset_storesProvidedCharset() {
        // given
        Charset expected = StandardCharsets.UTF_8;
        // when
        encoder.setCharset(expected);
        // then
        assertSame(expected, encoder.getCharset(), "Encoder#getCharset() should return the Charset that was set via setCharset");
    }

    @Test
    @DisplayName("setCharset should allow a null Charset")
    void setCharset_allowsNull() {
        // given
        Charset nullCharset = null;
        // when
        encoder.setCharset(nullCharset);
        // then
        assertNull(encoder.getCharset(), "Encoder#getCharset() should return null when setCharset(null) is called");
    }

    @Test
    @DisplayName("setCharset does not affect other encoder state")
    void setCharset_doesNotAffectOtherState() {
        // given
        Charset charset = StandardCharsets.ISO_8859_1;
        // default value of 'val' field
        String originalHeader = DummyEncoder.DUMMY;
        encoder.setFileHeader("header");
        encoder.setFileFooter("footer");
        // when
        encoder.setCharset(charset);
        // then
        assertSame(charset, encoder.getCharset(), "Charset should be stored correctly");
        assertEquals("header", encoder.getFileHeader(), "File header must stay unchanged");
        assertEquals("footer", encoder.getFileFooter(), "File footer must stay unchanged");
        // The internal 'val' field is not accessible; we only verify that public behaviour
        // (header/footer) is unchanged.
    }

    @ParameterizedTest(name = "setCharset stores charset [{0}]")
    @MethodSource("charsetProvider")
    @DisplayName("setCharset works for a variety of Charset instances")
    void setCharset_parameterized(Charset charset) {
        // when
        encoder.setCharset(charset);
        // then
        assertSame(charset, encoder.getCharset(), "The charset returned by getCharset() must be the same instance that was set");
    }

    @Test
    @DisplayName("Repeated calls to setCharset with the same value are idempotent")
    void setCharset_idempotentRepeatedCalls() {
        // given
        Charset charset = StandardCharsets.UTF_8;
        encoder.setCharset(charset);
        // when
        // second call with the same instance
        encoder.setCharset(charset);
        // then
        assertSame(charset, encoder.getCharset(), "Repeated setting of the same charset should leave the stored charset unchanged");
    }
}
