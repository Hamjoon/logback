package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class SizeBasedTriggeringPolicy_getMaxFileSize_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private SizeBasedTriggeringPolicy<Object> policy;

    @BeforeEach
    void setupBeforeEach() {
        // The policy has a no‑arg constructor; no external dependencies need to be mocked.
        policy = new SizeBasedTriggeringPolicy<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly discard the instance to help the GC and avoid accidental reuse.
        policy = null;
    }

    private static Stream<Arguments> customSizeProvider() {
        return Stream.of(// 5 MB
        Arguments.of(5L * 1024 * 1024), // boundary value 0
        Arguments.of(0L));
    }

    @Test
    @DisplayName("Default max file size is 10 MB")
    void defaultMaxFileSize() {
        // Given – a freshly constructed policy (handled in @BeforeEach)
        // When
        FileSize maxSize = policy.getMaxFileSize();
        // Then
        long expected = SizeBasedTriggeringPolicy.DEFAULT_MAX_FILE_SIZE;
        assertNotNull(maxSize, "maxFileSize should never be null");
        assertEquals(expected, maxSize.getSize(), "Default max file size should be 10 MB");
    }

    @Test
    @DisplayName("maxFileSize reflects value set via setMaxFileSize")
    void setAndGetMaxFileSize() {
        // Given
        // 5 MB
        long customSize = 5L * 1024 * 1024;
        FileSize customFileSize = new FileSize(customSize);
        policy.setMaxFileSize(customFileSize);
        // When
        FileSize retrieved = policy.getMaxFileSize();
        // Then
        assertNotNull(retrieved, "Retrieved maxFileSize should not be null");
        assertSame(customFileSize, retrieved, "Policy should return the exact FileSize instance that was set");
        assertEquals(customSize, retrieved.getSize(), "Returned FileSize should contain the value that was set");
    }

    /**
     * 1. Custom Max File Size – includes 5 MB and 0 bytes **
     */
    @ParameterizedTest(name = "[{index}] customSizeBytes={0}")
    @MethodSource("customSizeProvider")
    @DisplayName("Custom max file size values are reflected by getMaxFileSize")
    void customMaxFileSize(long customSizeBytes) {
        // Given
        FileSize custom = new FileSize(customSizeBytes);
        policy.setMaxFileSize(custom);
        // When
        FileSize result = policy.getMaxFileSize();
        // Then
        assertNotNull(result, "Result must not be null");
        assertEquals(customSizeBytes, result.getSize(), "Returned size should match the custom value that was set");
    }

    /**
     * 2. Multiple Set Calls – last call wins **
     */
    @Test
    @DisplayName("The last call to setMaxFileSize overrides previous values")
    void multipleSetCalls() {
        // First setting: 2 MB
        FileSize first = new FileSize(2L * 1024 * 1024);
        policy.setMaxFileSize(first);
        // Second setting: 8 MB
        FileSize second = new FileSize(8L * 1024 * 1024);
        policy.setMaxFileSize(second);
        // Verify that the second (last) value is returned
        FileSize result = policy.getMaxFileSize();
        assertSame(second, result, "The FileSize instance returned should be the one from the last setMaxFileSize call");
        assertEquals(8L * 1024 * 1024, result.getSize(), "Size should correspond to the last value (8 MB)");
    }

    /**
     * 3. Very Large Size – Long.MAX_VALUE **
     */
    @Test
    @DisplayName("Policy can handle Long.MAX_VALUE as max file size")
    void veryLargeSize() {
        long max = Long.MAX_VALUE;
        FileSize huge = new FileSize(max);
        policy.setMaxFileSize(huge);
        FileSize result = policy.getMaxFileSize();
        assertSame(huge, result, "Result should be the same instance that was set");
        assertEquals(max, result.getSize(), "Result size must equal Long.MAX_VALUE");
    }

    /**
     * 4. Behaviour after start() – default size **
     */
    @Test
    @DisplayName("Calling start() without a custom size retains the default")
    void afterStartWithoutCustomSize() {
        // When
        // start should not modify maxFileSize when none was set
        policy.start();
        FileSize result = policy.getMaxFileSize();
        // Then
        assertEquals(SizeBasedTriggeringPolicy.DEFAULT_MAX_FILE_SIZE, result.getSize(), "Default size must remain after start() when no custom size is set");
    }

    /**
     * 5. Behaviour after start() – with custom size **
     */
    @Test
    @DisplayName("Calling start() after setting a custom size keeps that size")
    void afterStartWithCustomSize() {
        // Given a custom size of 3 MB
        long custom = 3L * 1024 * 1024;
        policy.setMaxFileSize(new FileSize(custom));
        // When
        policy.start();
        FileSize result = policy.getMaxFileSize();
        // Then
        assertEquals(custom, result.getSize(), "Custom size should survive a call to start()");
    }

    /**
     * 6. Null argument handling **
     */
    @Test
    @DisplayName("setMaxFileSize(null) throws IllegalArgumentException")
    void nullMaxFileSizeThrows() {
        assertThrows(IllegalArgumentException.class, () -> policy.setMaxFileSize(null), "Passing null to setMaxFileSize should raise IllegalArgumentException");
    }

    /**
     * 7. Reference Equality – getMaxFileSize returns the exact object set **
     */
    @Test
    @DisplayName("getMaxFileSize returns the same instance that was supplied")
    void referenceEquality() {
        // 1.5 MB
        FileSize ref = new FileSize(1_572_864L);
        policy.setMaxFileSize(ref);
        FileSize result = policy.getMaxFileSize();
        assertSame(ref, result, "The returned FileSize must be the exact same instance that was passed to setMaxFileSize");
    }
}
