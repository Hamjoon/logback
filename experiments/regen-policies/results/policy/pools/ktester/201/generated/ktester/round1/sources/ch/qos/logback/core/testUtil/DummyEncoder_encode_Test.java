package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

// kept from the template, though not strictly required
@ExtendWith(MockitoExtension.class)
class DummyEncoder_encode_Test {

    private DummyEncoder<String> defaultEncoder;

    private DummyEncoder<String> customEncoder;

    @BeforeEach
    void setupBeforeEach() {
        // Encoder that uses the default constructor (val = DummyEncoder.DUMMY)
        defaultEncoder = new DummyEncoder<>();
        defaultEncoder.setCharset(StandardCharsets.UTF_8);
        // Encoder that uses a constructor that accepts a custom string.
        // The test harness assumes such a constructor exists.
        customEncoder = new DummyEncoder<>("custom");
        customEncoder.setCharset(StandardCharsets.UTF_8);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent
        defaultEncoder = null;
        customEncoder = null;
    }

    private static Stream<Arguments> provideEventsForDefaultVal() {
        return Stream.of(Arguments.of("anyObject"), Arguments.of(null));
    }

    @Test
    void encode_shouldReturnBytesOfDefaultDummyString() {
        // given
        // "dummy" + line separator
        String expected = DummyEncoder.DUMMY;
        // when
        byte[] actual = defaultEncoder.encode("any-event");
        // then
        assertArrayEquals(expected.getBytes(StandardCharsets.UTF_8), actual, "encode() should return the UTF‑8 bytes of the default dummy string");
    }

    @Test
    void encode_shouldReturnBytesOfProvidedCustomString() {
        // given
        String expected = "custom";
        // when
        // event is ignored by encode(E)
        byte[] actual = customEncoder.encode(null);
        // then
        assertArrayEquals(expected.getBytes(StandardCharsets.UTF_8), actual, "encode() should return the UTF‑8 bytes of the custom string supplied via constructor");
    }

    @Test
    void encode_afterChangingValToCustomValue_returnsCorrespondingBytes() {
        // given: change the package‑private field `val`
        defaultEncoder.val = "customValue" + CoreConstants.LINE_SEPARATOR;
        String expected = "customValue" + CoreConstants.LINE_SEPARATOR;
        // when
        byte[] actual = defaultEncoder.encode("sampleEvent");
        // then
        assertArrayEquals(expected.getBytes(StandardCharsets.UTF_8), actual, "encode() must use the updated value of `val`");
    }

    @Test
    void encode_whenValIsEmptyString_returnsEmptyByteArray() {
        // given
        defaultEncoder.val = "";
        // when
        byte[] actual = defaultEncoder.encode("anotherEvent");
        // then
        assertArrayEquals(new byte[0], actual, "An empty `val` should result in an empty byte array");
    }

    @Test
    void encode_withCharsetUTF16LE_encodesAccordingly() {
        // given
        defaultEncoder.setCharset(StandardCharsets.UTF_16LE);
        String expected = DummyEncoder.DUMMY;
        byte[] expectedBytes = expected.getBytes(StandardCharsets.UTF_16LE);
        // when
        byte[] actual = defaultEncoder.encode("anyObject");
        // then
        assertArrayEquals(expectedBytes, actual, "encode() must respect the charset set to UTF‑16LE");
    }

    @Test
    void encode_withCharsetISO_8859_1_encodesIdenticallyToUTF8_forASCII() {
        // given
        defaultEncoder.setCharset(StandardCharsets.ISO_8859_1);
        String expected = DummyEncoder.DUMMY;
        byte[] expectedBytes = expected.getBytes(StandardCharsets.ISO_8859_1);
        // when
        byte[] actual = defaultEncoder.encode("anyObject");
        // then
        assertArrayEquals(expectedBytes, actual, "For pure ASCII the ISO‑8859‑1 and UTF‑8 byte sequences are identical");
    }

    @Test
    void encode_afterResettingCharsetToNull_usesDefaultUTF8() {
        // given
        // change first
        defaultEncoder.setCharset(StandardCharsets.UTF_16LE);
        // reset to default handling
        defaultEncoder.setCharset(null);
        String expected = DummyEncoder.DUMMY;
        byte[] expectedBytes = expected.getBytes(StandardCharsets.UTF_8);
        // when
        byte[] actual = defaultEncoder.encode("resetCharset");
        // then
        assertArrayEquals(expectedBytes, actual, "Resetting charset to null should fall back to UTF‑8 (default)");
    }

    @Test
    void encode_withHeaderAndFooterSet_stillReturnsDefaultBytes() {
        // given
        defaultEncoder.setFileHeader("HEADER");
        defaultEncoder.setFileFooter("FOOTER");
        String expected = DummyEncoder.DUMMY;
        byte[] expectedBytes = expected.getBytes(StandardCharsets.UTF_8);
        // when
        byte[] actual = defaultEncoder.encode("sampleEvent");
        // then
        assertArrayEquals(expectedBytes, actual, "fileHeader/fileFooter must not influence encode(E)");
    }

    @Test
    void encode_withHeaderAndFooterSet_again_stillReturnsDefaultBytes() {
        // given
        defaultEncoder.setFileHeader("HEADER");
        defaultEncoder.setFileFooter("FOOTER");
        String expected = DummyEncoder.DUMMY;
        byte[] expectedBytes = expected.getBytes(StandardCharsets.UTF_8);
        // when
        byte[] actual = defaultEncoder.encode("anotherEvent");
        // then
        assertArrayEquals(expectedBytes, actual, "Repeated calls after setting header/footer must still be unaffected");
    }

    @Test
    void encode_withUnicodeCharactersInVal_encodesCorrectlyInUTF8() {
        // given
        defaultEncoder.val = "µñ∂" + CoreConstants.LINE_SEPARATOR;
        String expected = "µñ∂" + CoreConstants.LINE_SEPARATOR;
        byte[] expectedBytes = expected.getBytes(StandardCharsets.UTF_8);
        // when
        byte[] actual = defaultEncoder.encode("unicodeEvent");
        // then
        assertArrayEquals(expectedBytes, actual, "Unicode characters must be encoded using the current charset (UTF‑8 by default)");
    }

    @Test
    void encode_whenValIsNull_throwsNullPointerException() throws Exception {
        // given: set the package‑private field `val` to null via reflection
        Field valField = DummyEncoder.class.getDeclaredField("val");
        valField.setAccessible(true);
        valField.set(defaultEncoder, null);
        // when / then
        assertThrows(NullPointerException.class, () -> defaultEncoder.encode("nullValEvent"), "encode() should propagate NPE when internal `val` is null");
    }

    @ParameterizedTest(name = "{index} => event={0}")
    @MethodSource("provideEventsForDefaultVal")
    void encode_defaultValWithVariousEvents_returnsDefaultBytes(String event) {
        // given
        String expected = DummyEncoder.DUMMY;
        byte[] expectedBytes = expected.getBytes(StandardCharsets.UTF_8);
        // when
        byte[] actual = defaultEncoder.encode(event);
        // then
        assertArrayEquals(expectedBytes, actual, "encode() must ignore the event argument and always return bytes for the default `val`");
    }
}