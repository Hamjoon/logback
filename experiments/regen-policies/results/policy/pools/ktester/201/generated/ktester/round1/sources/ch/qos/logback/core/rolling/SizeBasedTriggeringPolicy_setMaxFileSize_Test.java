package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SizeBasedTriggeringPolicy_setMaxFileSize_Test {

    private SizeBasedTriggeringPolicy<Object> policy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        policy = new SizeBasedTriggeringPolicy<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; helps the GC in larger test suites.
        policy = null;
    }

    /**
     * Supplies a stream of arguments: the FileSize to set and the expected
     * size in bytes.  {@code null} is also supplied to verify that the getter
     * returns {@code null} after the call.
     */
    private static Stream<Arguments> fileSizeProvider() {
        return Stream.of(// Typical positive size (5 MB)
        Arguments.of(new FileSize(5L * 1024 * 1024), 5L * 1024 * 1024L, "Typical 5 MB"), // Edge case: zero bytes
        Arguments.of(new FileSize(0L), 0L, "Zero bytes"), // Boundary: maximum long value
        Arguments.of(new FileSize(Long.MAX_VALUE), Long.MAX_VALUE, "Long.MAX_VALUE"), // Negative size (setter does not validate)
        Arguments.of(new FileSize(-1L), -1L, "Negative size"), // Minimal positive size (1 byte)
        Arguments.of(new FileSize(1L), 1L, "One byte"), // Another typical size (2 MB) – used also in sequential test
        Arguments.of(new FileSize(2L * 1024 * 1024), 2L * 1024 * 1024, "Two megabytes"));
    }

    @Test
    void setMaxFileSize_assignsProvidedFileSize() {
        // GIVEN
        // 5 MB
        long expectedSize = 5L * 1024 * 1024;
        FileSize newSize = new FileSize(expectedSize);
        // WHEN
        policy.setMaxFileSize(newSize);
        // THEN
        FileSize actual = policy.getMaxFileSize();
        assertNotNull(actual, "The maxFileSize should not be null after setting it.");
        assertEquals(expectedSize, actual.getSize(), "The maxFileSize should match the value that was set.");
    }

    @Test
    void setMaxFileSize_allowsNullValue() {
        // GIVEN
        // (null is a valid argument for the purpose of this simple test)
        // WHEN
        policy.setMaxFileSize(null);
        // THEN
        assertNull(policy.getMaxFileSize(), "When null is passed, getMaxFileSize should return null.");
    }

    @ParameterizedTest(name = "[{index}] setMaxFileSize with {2}")
    @MethodSource("fileSizeProvider")
    void setMaxFileSize_assignsCorrectFileSize(FileSize input, long expectedSize, String description) {
        // GIVEN – input prepared by the method source
        // WHEN
        policy.setMaxFileSize(input);
        // THEN – the getter must return the *same* instance (reference equality)
        FileSize actual = policy.getMaxFileSize();
        assertNotNull(actual, "maxFileSize should not be null after setting a non‑null value.");
        assertSame(input, actual, "The stored FileSize instance should be the exact object that was passed in.");
        assertEquals(expectedSize, actual.getSize(), "The size stored in the FileSize instance must match the expected value.");
    }

    @Test
    void setMaxFileSize_multipleSequentialCalls_overwritePreviousValue() {
        // FIRST CALL – set to 2 MB
        FileSize first = new FileSize(2L * 1024 * 1024);
        policy.setMaxFileSize(first);
        assertSame(first, policy.getMaxFileSize(), "After first call, getter should return the first FileSize instance.");
        // SECOND CALL – set to 3 MB
        FileSize second = new FileSize(3L * 1024 * 1024);
        policy.setMaxFileSize(second);
        assertSame(second, policy.getMaxFileSize(), "After second call, getter should return the second FileSize instance, overwriting the first.");
        assertEquals(3L * 1024 * 1024, policy.getMaxFileSize().getSize(), "The size after the second call must be 3 MB.");
    }

    @Test
    void setMaxFileSize_usingCurrentInstance_preservesReferenceEquality() {
        // GIVEN – obtain the default instance (created in the constructor)
        FileSize current = policy.getMaxFileSize();
        assertNotNull(current, "Default maxFileSize should not be null before the test.");
        // WHEN – set the same instance again
        policy.setMaxFileSize(current);
        // THEN – the internal reference must still be the same object
        assertSame(current, policy.getMaxFileSize(), "Passing the existing maxFileSize back to setMaxFileSize must keep the same reference.");
    }
}