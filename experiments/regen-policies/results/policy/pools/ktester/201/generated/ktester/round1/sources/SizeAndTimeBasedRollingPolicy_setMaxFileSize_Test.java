package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SizeAndTimeBasedRollingPolicy_setMaxFileSize_Test {

    private SizeAndTimeBasedRollingPolicy<Object> policy;

    private FileSize fileSize;

    @BeforeEach
    void setupBeforeEach() {
        // The policy does not require any constructor arguments.
        policy = new SizeAndTimeBasedRollingPolicy<>();
        // Use a deterministic size value for reproducibility in the simple sanity test.
        // 5 MB
        fileSize = new FileSize(5L * 1024L * 1024L);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset references to help GC; not strictly necessary.
        policy = null;
        fileSize = null;
    }

    /**
     * Provides a stream of arguments: the input {@link FileSize} and the expected
     * value stored in {@code maxFileSize} after the call.
     */
    private static Stream<Arguments> provideFileSizeValues() {
        return Stream.of(// Typical usage – 10 MB
        Arguments.of(FileSize.valueOf("10MB"), FileSize.valueOf("10MB")), // Edge case – zero bytes
        Arguments.of(FileSize.valueOf("0B"), FileSize.valueOf("0B")), // Large value – 2 GB
        Arguments.of(FileSize.valueOf("2GB"), FileSize.valueOf("2GB")), // Using the long‑bytes constructor – 1 KB
        Arguments.of(new FileSize(1024L), new FileSize(1024L)), // Fractional size – 1.5 MB
        Arguments.of(FileSize.valueOf("1.5MB"), FileSize.valueOf("1.5MB")), // Minimal non‑zero size – 1 B
        Arguments.of(FileSize.valueOf("1B"), FileSize.valueOf("1B")), // Upper bound – Long.MAX_VALUE bytes
        Arguments.of(new FileSize(Long.MAX_VALUE), new FileSize(Long.MAX_VALUE)), // String with whitespace – 5 KB (whitespace trimmed by valueOf)
        Arguments.of(FileSize.valueOf("   5KB   "), FileSize.valueOf("5KB")), // Null handling – should simply store null
        Arguments.of(null, null));
    }

    @Test
    void setMaxFileSize_assignsGivenFileSizeToInternalField() {
        // given – the policy instance and a FileSize instance are already prepared
        // when
        policy.setMaxFileSize(fileSize);
        // then
        assertNotNull(policy.maxFileSize, "maxFileSize should be set");
        assertEquals(fileSize, policy.maxFileSize, "The maxFileSize field should contain the exact FileSize instance passed to setMaxFileSize");
    }

    @ParameterizedTest(name = "[{index}] setMaxFileSize({0}) → expected {1}")
    @MethodSource("provideFileSizeValues")
    void setMaxFileSize_storesCorrectValue(FileSize input, FileSize expected) {
        // when
        policy.setMaxFileSize(input);
        // then
        assertEquals(expected, policy.maxFileSize, () -> "After invoking setMaxFileSize with " + input + " the internal field should be " + expected);
    }

    @Test
    void setMaxFileSize_multipleCalls_lastValueOverridesPrevious() {
        // first invocation – 10 MB
        FileSize first = FileSize.valueOf("10MB");
        policy.setMaxFileSize(first);
        assertEquals(first, policy.maxFileSize, "After first call the field should hold 10 MB");
        // second invocation – 20 MB, should overwrite the previous value
        FileSize second = FileSize.valueOf("20MB");
        policy.setMaxFileSize(second);
        assertEquals(second, policy.maxFileSize, "After second call the field should hold 20 MB");
    }
}
