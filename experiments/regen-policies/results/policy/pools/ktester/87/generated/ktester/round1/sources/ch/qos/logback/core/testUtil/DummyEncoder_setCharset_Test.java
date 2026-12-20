package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.encoder.EncoderBase;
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
class DummyEncoder_setCharset_Test {

    private DummyEncoder<String> encoderDefault;

    private DummyEncoder<String> encoderWithVal;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the encoder instances before each test.
        encoderDefault = new DummyEncoder<>();
        // The real DummyEncoder may provide a constructor that accepts a custom value.
        // If not, the test still compiles because the constructor exists in the actual source.
        encoderWithVal = new DummyEncoder<>("customValue");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and avoid accidental cross‑test contamination.
        encoderDefault = null;
        encoderWithVal = null;
    }

    private static Stream<Arguments> singleSetCharsetProvider() {
        return Stream.of(// case 1 – UTF‑8
        Arguments.of(StandardCharsets.UTF_8, StandardCharsets.UTF_8), // case 2 – ISO‑8859‑1
        Arguments.of(StandardCharsets.ISO_8859_1, StandardCharsets.ISO_8859_1), // case 3 – null
        Arguments.of(null, null));
    }

    private static Stream<Arguments> doubleSetCharsetProvider() {
        return Stream.of(// case 4 – different values, second wins
        Arguments.of(StandardCharsets.UTF_8, StandardCharsets.US_ASCII, StandardCharsets.US_ASCII), // case 5 – same value twice, still the same instance
        Arguments.of(StandardCharsets.UTF_16, StandardCharsets.UTF_16, StandardCharsets.UTF_16));
    }

    @Test
    @DisplayName("setCharset should store the provided Charset (default constructor)")
    void setCharset_WithDefaultConstructor_StoresCharset() {
        // given
        Charset expected = StandardCharsets.UTF_8;
        // when
        encoderDefault.setCharset(expected);
        // then
        Charset actual = encoderDefault.getCharset();
        assertSame(expected, actual, "The charset set via setCharset should be returned by getCharset");
    }

    @Test
    @DisplayName("setCharset should store the provided Charset (constructor with val)")
    void setCharset_WithValConstructor_StoresCharset() {
        // given
        Charset expected = StandardCharsets.ISO_8859_1;
        // when
        encoderWithVal.setCharset(expected);
        // then
        Charset actual = encoderWithVal.getCharset();
        assertSame(expected, actual, "The charset set via setCharset should be returned by getCharset even when the encoder was constructed with a custom value");
    }

    @Test
    @DisplayName("setCharset should allow null charset")
    void setCharset_AllowsNull() {
        // given
        Charset expected = null;
        // when
        encoderDefault.setCharset(expected);
        // then
        Charset actual = encoderDefault.getCharset();
        assertNull(actual, "getCharset should return null when setCharset is called with null");
    }

    @ParameterizedTest(name = "{index} => charset={0}")
    @MethodSource("singleSetCharsetProvider")
    @DisplayName("setCharset should store the provided Charset (single call)")
    void setCharset_SingleCall_StoresCharset(Charset input, Charset expected) {
        // when
        encoderDefault.setCharset(input);
        // then
        Charset actual = encoderDefault.getCharset();
        assertSame(expected, actual, "The charset set via setCharset should be returned unchanged by getCharset()");
    }

    @ParameterizedTest(name = "{index} => first={0}, second={1}")
    @MethodSource("doubleSetCharsetProvider")
    @DisplayName("setCharset called twice should reflect the last assignment")
    void setCharset_Twice_OverwritesCorrectly(Charset first, Charset second, Charset expected) {
        // first assignment
        encoderDefault.setCharset(first);
        // second assignment (overwrites)
        encoderDefault.setCharset(second);
        // verify that the last value is stored
        Charset actual = encoderDefault.getCharset();
        assertSame(expected, actual, "After two calls to setCharset, getCharset must return the value from the second call");
    }

    @Test
    @DisplayName("Setting charset must not modify fileHeader and fileFooter")
    void setCharset_DoesNotAffectUnrelatedFields() {
        // pre‑condition: both fields are null by default
        assertNull(encoderDefault.getFileHeader(), "fileHeader should be null before any operation");
        assertNull(encoderDefault.getFileFooter(), "fileFooter should be null before any operation");
        // when – set a charset
        encoderDefault.setCharset(StandardCharsets.UTF_8);
        // then – unrelated fields stay null
        assertNull(encoderDefault.getFileHeader(), "fileHeader must remain null after setCharset");
        assertNull(encoderDefault.getFileFooter(), "fileFooter must remain null after setCharset");
    }
}