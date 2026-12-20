package ch.qos.logback.core.encoder;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EchoEncoder_footerBytes_Test {

    private EchoEncoder<Object> encoder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        encoder = new EchoEncoder<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC (not strictly necessary)
        encoder = null;
    }

    private static Stream<Arguments> footerBytesProvider() {
        return Stream.of(// fileFooter is null – already tested separately, but kept for completeness
        Arguments.of("fileFooter is null → footerBytes() should return null.", null, null), // empty string
        Arguments.of("fileFooter is an empty string → footerBytes() should return an empty byte array.", "", new byte[0]), // ASCII "Hello World"
        Arguments.of("fileFooter = \"Hello World\" (ASCII) → footerBytes() should return the UTF‑8 byte representation of the string.", "Hello World", "Hello World".getBytes(StandardCharsets.UTF_8)), // Unicode snowmen "☃☃"
        Arguments.of("fileFooter contains Unicode characters (e.g., \"☃☃\") → footerBytes() should return the UTF‑8 bytes of the string.", "☃☃", "☃☃".getBytes(StandardCharsets.UTF_8)), // Immutability test – modify fileFooter after call
        Arguments.of("After calling footerBytes(), modifying fileFooter should not affect the previously returned byte array (immutability test).", "Immutable", "Immutable".getBytes(StandardCharsets.UTF_8)), // Special characters with newlines, CRLF, tab
        Arguments.of("String containing newline (\\n), carriage return + newline (\\r\\n) and tab (\\t) should be encoded to its UTF‑8 byte sequence.", "Line1\nLine2\r\nTab\tEnd", "Line1\nLine2\r\nTab\tEnd".getBytes(StandardCharsets.UTF_8)), // Emoji supplementary character
        Arguments.of("A supplementary Unicode character (emoji) must be encoded to its four‑byte UTF‑8 representation.", "😀", "😀".getBytes(StandardCharsets.UTF_8)), // Large string: "abc" repeated 1000 times
        Arguments.of("A very long ASCII string (\"abc\" repeated 1000 times) should produce a byte array whose length equals the number of characters (3000).", generateRepeatedString("abc", 1000), generateRepeatedString("abc", 1000).getBytes(StandardCharsets.UTF_8)), // Set to non‑null then back to null
        Arguments.of("Setting fileFooter to a non‑null value and then resetting it to null should cause footerBytes() to return null.", null, // placeholder, handled in dedicated test
        null));
    }

    /* Helper to generate repeated strings for the large‑string test          */
    private static String generateRepeatedString(String fragment, int repetitions) {
        StringBuilder sb = new StringBuilder(fragment.length() * repetitions);
        for (int i = 0; i < repetitions; i++) {
            sb.append(fragment);
        }
        return sb.toString();
    }

    @Test
    void footerBytes_returnsNull_whenFileFooterIsNull() {
        // given: fileFooter is left as null (default state)
        // when
        byte[] result = encoder.footerBytes();
        // then
        assertNull(result, "footerBytes() should return null when fileFooter is null");
    }

    @Test
    void footerBytes_returnsBytes_whenFileFooterIsSet() {
        // given
        String expectedFooter = "my-footer";
        // package‑private field, accessible in same package
        encoder.fileFooter = expectedFooter;
        // when
        byte[] result = encoder.footerBytes();
        // then
        assertNotNull(result, "footerBytes() should not return null when fileFooter is set");
        assertArrayEquals(expectedFooter.getBytes(), result, "footerBytes() should return the byte representation of fileFooter");
    }

    /* Parameterized tests for the various input / expected byte arrays     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("footerBytesProvider")
    void footerBytes_variousScenarios(String description, String footerValue, byte[] expectedBytes) {
        // given
        // package‑private access
        encoder.fileFooter = footerValue;
        // when
        byte[] result = encoder.footerBytes();
        // then
        if (expectedBytes == null) {
            assertNull(result, description);
        } else {
            assertNotNull(result, description);
            assertArrayEquals(expectedBytes, result, description);
        }
    }

    /* Test that two consecutive calls return distinct array instances      */
    @Test
    void footerBytes_newInstances_returnsDistinctArrays() {
        // given
        encoder.fileFooter = "Repeated";
        // when
        byte[] first = encoder.footerBytes();
        byte[] second = encoder.footerBytes();
        // then
        assertNotNull(first);
        assertNotNull(second);
        assertArrayEquals("Repeated".getBytes(StandardCharsets.UTF_8), first);
        assertArrayEquals("Repeated".getBytes(StandardCharsets.UTF_8), second);
        assertNotSame(first, second, "Each call should return a new byte[] instance");
    }

    /* Consistency after changing the underlying field                        */
    @Test
    void footerBytes_consistencyAfterChange() {
        // given initial footer
        encoder.fileFooter = "First";
        // when first call
        byte[] first = encoder.footerBytes();
        // change the field
        encoder.fileFooter = "Second";
        // second call
        byte[] second = encoder.footerBytes();
        // then
        assertArrayEquals("First".getBytes(StandardCharsets.UTF_8), first, "First call should reflect the initial footer");
        assertArrayEquals("Second".getBytes(StandardCharsets.UTF_8), second, "Second call should reflect the updated footer");
    }

    /* Null after having set a value                                            */
    @Test
    void footerBytes_nullAfterSet() {
        // set a non‑null value first
        encoder.fileFooter = "temp";
        assertNotNull(encoder.footerBytes(), "Should return bytes when footer is set");
        // reset to null
        encoder.fileFooter = null;
        // now should be null
        assertNull(encoder.footerBytes(), "After resetting to null, footerBytes() should return null");
    }

    /* Modifying the returned array must not affect subsequent calls          */
    @Test
    void footerBytes_modifyReturnedArray_doesNotAffectSubsequentCalls() {
        // given
        encoder.fileFooter = "Modify";
        // when first call
        byte[] first = encoder.footerBytes();
        // mutate the returned array
        for (int i = 0; i < first.length; i++) {
            first[i] = (byte) (first[i] + 1);
        }
        // second call – should give original bytes again
        byte[] second = encoder.footerBytes();
        // then
        assertArrayEquals("Modify".getBytes(StandardCharsets.UTF_8), second, "Second call should return original bytes, unaffected by mutation of first array");
    }
}