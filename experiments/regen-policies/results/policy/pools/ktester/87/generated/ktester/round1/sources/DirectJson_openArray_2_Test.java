package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.mockito.InOrder;

@ExtendWith(MockitoExtension.class)
class DirectJson_openArray_2_Test {

    /**
     * Instance under test.
     */
    private DirectJson directJson;

    /**
     * Simple holder for parameterised test data.
     */
    private static final class TestCase {

        final String description;

        final String input;

        // retained for compatibility with existing test data
        final boolean dummy;

        TestCase(String description, String input, boolean dummy) {
            this.description = description;
            this.input = input;
            this.dummy = dummy;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh DirectJson for every test to avoid state leakage.
        directJson = new DirectJson();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; the underlying direct ByteBuffer
        // will be garbage‑collected after the test finishes.
        directJson = null;
    }

    /**
     * Provides test cases for normal behaviour (including special characters).
     */
    private static Stream<TestCase> normalBehaviourProvider() {
        return Stream.of(new TestCase("regular non‑empty key", "key", false), new TestCase("empty string key", "", false), new TestCase("very long string – forces buffer growth", "aVeryLongStringThatExceedsTypicalBufferSizesAndForcesTheUnderlyingCheckSpaceLogicToAllocateMoreSpaceIfNeeded", false), new TestCase("string containing double quotes", "\"quoted\"", false), new TestCase("string containing backslash", "back\\slash", false), new TestCase("string with Unicode characters", "unicode‑✓‑🚀", false), new TestCase("string with leading/trailing spaces", "   leading and trailing spaces   ", false));
    }

    /**
     * Verifies that {@code openArray(String)} appends the '[' character
     * as the final byte of the JSON output.
     */
    @Test
    void openArray_writesOpeningBracketAsLastByte() {
        // given
        String key = "myKey";
        // when
        directJson.openArray(key);
        byte[] output = directJson.flush();
        // then
        assertNotNull(output, "flush() should not return null");
        assertTrue(output.length > 0, "Output should contain at least one byte");
        assertEquals((byte) '[', output[output.length - 1], "The last byte of the output must be the opening array token '['");
    }

    /**
     * Ensures that calling {@code openArray} twice results in two opening
     * brackets, each appearing at the end of the respective flushed
     * output segment.
     */
    @Test
    void openArray_multipleCalls_appendMultipleBrackets() {
        // given
        String firstKey = "first";
        String secondKey = "second";
        // when – first call
        directJson.openArray(firstKey);
        byte[] firstFlush = directJson.flush();
        // when – second call (continuing on the same buffer)
        directJson.openArray(secondKey);
        byte[] secondFlush = directJson.flush();
        // then – each flush should end with '['
        assertEquals((byte) '[', firstFlush[firstFlush.length - 1], "First call should end with '['");
        assertEquals((byte) '[', secondFlush[secondFlush.length - 1], "Second call should also end with '['");
        // the buffer must have grown after the second call
        assertTrue(secondFlush.length > firstFlush.length, "Buffer should grow after the second openArray call");
    }

    /**
     * Verifies that {@code openArray(String)} writes the supplied key,
     * then the entry separator, and finally the opening bracket '['.
     *
     * <p>We use a Mockito spy to ensure the internal helper methods are
     * called exactly once and in the expected order.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("normalBehaviourProvider")
    void openArray_writesKeyAndBracket(TestCase tc) {
        // Arrange – create a spy so we can verify internal calls
        DirectJson spy = spy(new DirectJson());
        // Act – invoke the method under test
        assertDoesNotThrow(() -> spy.openArray(tc.input), tc.description);
        // Flush the buffer to obtain the raw bytes
        byte[] output = spy.flush();
        // Assert – the last byte must be '[' (0x5B)
        assertNotNull(output, "flush() must not return null");
        assertTrue(output.length > 0, "Output must contain at least one byte");
        assertEquals((byte) '[', output[output.length - 1], "The last byte of the output must be the opening array token '['");
        // Verify that writeString and writeEntrySep were each called exactly once
        verify(spy, times(1)).writeString(tc.input);
        verify(spy, times(1)).writeEntrySep();
        // Verify call order: writeString -> writeEntrySep
        InOrder inOrder = inOrder(spy);
        inOrder.verify(spy).writeString(tc.input);
        inOrder.verify(spy).writeEntrySep();
    }

    @Test
    void openArray_nullArgument_throwsNullPointerException() {
        // Arrange
        DirectJson json = new DirectJson();
        // Act & Assert
        assertThrows(NullPointerException.class, () -> json.openArray(null), "Passing null as the key should result in NPE");
    }

    @Test
    void openArray_nullInternalBuffer_throwsNullPointerException() throws Exception {
        // Arrange – create a DirectJson and then nullify its internal ByteBuffer via reflection
        DirectJson json = new DirectJson();
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        // simulate missing buffer
        bufferField.set(json, null);
        // Act & Assert – the method should attempt to write to the null buffer and throw NPE
        assertThrows(NullPointerException.class, () -> json.openArray("key"), "If the internal ByteBuffer is null, openArray should propagate NPE");
    }
}
