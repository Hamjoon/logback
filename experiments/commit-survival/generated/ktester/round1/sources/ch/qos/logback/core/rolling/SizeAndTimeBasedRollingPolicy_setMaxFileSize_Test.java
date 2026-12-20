package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SizeAndTimeBasedRollingPolicy_setMaxFileSize_Test {

    /**
     * Instance under test.
     */
    private SizeAndTimeBasedRollingPolicy<Object> policy;

    @BeforeEach
    void setupBeforeEach() {
        // The policy has a public no‑arg constructor (inherited from TimeBasedRollingPolicy).
        policy = new SizeAndTimeBasedRollingPolicy<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse between tests.
        policy = null;
    }

    /**
     * Provides a stream of arguments for {@link #setMaxFileSize_variousValues}.
     *
     * Each argument consists of:
     * <ul>
     *   <li>a description (used only for readability in the test report)</li>
     *   <li>the {@link FileSize} instance to pass to {@code setMaxFileSize}</li>
     *   <li>the expected {@link FileSize} stored in the policy after the call</li>
     *   <li>a flag indicating whether reference equality (assertSame) should be used</li>
     * </ul>
     */
    private static Stream<Arguments> sizeArguments() {
        // Helper to create a FileSize from a string using the library's valueOf method.
        // The method trims whitespace and is case‑insensitive, matching the expectations.
        return Stream.of(// typical positive size
        Arguments.of("Typical positive size (10MB)", FileSize.valueOf("10MB"), FileSize.valueOf("10MB"), false), // zero byte size – use a format accepted by FileSize.valueOf
        Arguments.of("Zero size expressed as bytes (0)", FileSize.valueOf("0"), FileSize.valueOf("0"), false), // extremely large size
        Arguments.of("Very large size (5TB)", FileSize.valueOf("5TB"), FileSize.valueOf("5TB"), false), // small kilobyte size
        Arguments.of("Small size in kilobytes (1KB)", FileSize.valueOf("1KB"), FileSize.valueOf("1KB"), false), // fractional megabytes
        Arguments.of("Fractional megabytes (1.5MB)", FileSize.valueOf("1.5MB"), FileSize.valueOf("1.5MB"), false), // explicit byte count without suffix
        Arguments.of("Explicit byte count without suffix (1024B)", FileSize.valueOf("1024B"), FileSize.valueOf("1024B"), false), // gigabyte‑scale size
        Arguments.of("Gigabyte scale size (2GB)", FileSize.valueOf("2GB"), FileSize.valueOf("2GB"), false), // whitespace / mixed‑case handling
        Arguments.of("Whitespace and mixed‑case unit (\"  3 mb  \")", FileSize.valueOf("  3 mb  "), FileSize.valueOf("3 MB"), false), // already‑constructed instance – we expect the same reference
        Arguments.of("Pre‑constructed FileSize instance (4KB)", preConstructedFileSize(), preConstructedFileSize(), true), // zero expressed in kilobytes
        Arguments.of("Zero size expressed as kilobytes (0KB)", FileSize.valueOf("0KB"), FileSize.valueOf("0KB"), false));
    }

    /**
     * Returns a freshly constructed {@link FileSize} representing 4KB.
     * The method is used for the test case that verifies reference equality.
     */
    private static FileSize preConstructedFileSize() {
        return FileSize.valueOf("4KB");
    }

    @Test
    void setMaxFileSize_assigns_given_FileSize_instance() {
        // given
        // 5 MB
        long expectedSize = 5L * 1024 * 1024;
        FileSize fileSize = new FileSize(expectedSize);
        // when
        policy.setMaxFileSize(fileSize);
        // then
        assertSame(fileSize, policy.maxFileSize, "The maxFileSize field should reference the FileSize instance passed to setMaxFileSize");
    }

    @Test
    void setMaxFileSize_accepts_null_and_clears_previous_value() {
        // given
        FileSize first = new FileSize(1024);
        policy.setMaxFileSize(first);
        assertNotNull(policy.maxFileSize, "Pre‑condition: maxFileSize should be set");
        // when
        policy.setMaxFileSize(null);
        // then
        assertNull(policy.maxFileSize, "Setting null should clear the maxFileSize field");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("sizeArguments")
    void setMaxFileSize_variousValues(String description, FileSize input, FileSize expected, boolean expectSameReference) {
        // when
        policy.setMaxFileSize(input);
        // then
        if (expectSameReference) {
            assertSame(expected, policy.maxFileSize, description + " – expected the same FileSize instance to be stored");
        } else {
            assertEquals(expected, policy.maxFileSize, description + " – expected the stored FileSize to be equal to the parsed value");
        }
    }

    @Test
    void setMaxFileSize_multipleCalls_lastOneWins() {
        // first call
        FileSize first = FileSize.valueOf("5MB");
        policy.setMaxFileSize(first);
        assertSame(first, policy.maxFileSize, "After first call the field should contain the same instance representing 5MB");
        // second call – should overwrite the previous value
        FileSize second = FileSize.valueOf("6MB");
        policy.setMaxFileSize(second);
        assertSame(second, policy.maxFileSize, "After second call the field should contain the same instance representing 6MB (overwrites previous value)");
    }
}
