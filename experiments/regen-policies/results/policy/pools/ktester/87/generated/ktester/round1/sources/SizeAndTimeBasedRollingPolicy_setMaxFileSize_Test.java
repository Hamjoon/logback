package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SizeAndTimeBasedRollingPolicy_setMaxFileSize_Test {

    private SizeAndTimeBasedRollingPolicy<Object> policy;

    @BeforeEach
    void setupBeforeEach() {
        // The policy has a no‑arg constructor (inherited from TimeBasedRollingPolicy)
        policy = new SizeAndTimeBasedRollingPolicy<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference for GC – not strictly required
        policy = null;
    }

    /**
     * Provides a stream of {@link FileSize} instances representing the
     * different groups that only need a single call to {@code setMaxFileSize}.
     */
    private static Stream<Arguments> validFileSizeProvider() {
        return Stream.of(// Valid FileSize Input – 10 MB
        Arguments.of(new FileSize(10L * 1024L * 1024L), "10 MB"), // Zero Size Input – 0 bytes
        Arguments.of(new FileSize(0L), "0 bytes"), // Maximum Long Size Input – Long.MAX_VALUE bytes
        Arguments.of(new FileSize(Long.MAX_VALUE), "Long.MAX_VALUE bytes"), // Negative Size Input – -1 byte (boundary/invalid but allowed)
        Arguments.of(new FileSize(-1L), "-1 byte"), // String‑Based FileSize Input – "5KB"
        Arguments.of(FileSize.valueOf("5KB"), "\"5KB\""));
    }

    @Test
    void setMaxFileSize_assignsGivenFileSize() {
        // given
        // 5 MB
        FileSize expectedSize = new FileSize(5L * 1024L * 1024L);
        // when
        policy.setMaxFileSize(expectedSize);
        // then
        assertSame(expectedSize, policy.maxFileSize, "The maxFileSize field should reference the FileSize instance supplied to setMaxFileSize");
    }

    @Test
    void setMaxFileSize_allowsNull() {
        // given
        // set a non‑null first
        policy.setMaxFileSize(new FileSize(1024L));
        // when
        policy.setMaxFileSize(null);
        // then
        assertNull(policy.maxFileSize, "The maxFileSize field should be null after setting null");
    }

    @ParameterizedTest(name = "[{index}] setMaxFileSize stores {1}")
    @MethodSource("validFileSizeProvider")
    void setMaxFileSize_storesVariousValidFileSizes(FileSize input, String description) {
        // when
        policy.setMaxFileSize(input);
        // then – the field should reference the exact instance we passed
        assertSame(input, policy.maxFileSize, () -> "maxFileSize should be the same instance for input: " + description);
    }

    @Test
    void setMaxFileSize_overwritesPreviousValue() {
        // given – first value
        // 8 MB
        FileSize first = new FileSize(8L * 1024L * 1024L);
        policy.setMaxFileSize(first);
        assertSame(first, policy.maxFileSize, "Pre‑condition failed: first value not stored");
        // when – second value
        // 5 MB
        FileSize second = new FileSize(5L * 1024L * 1024L);
        policy.setMaxFileSize(second);
        // then – field should now reference the second instance
        assertSame(second, policy.maxFileSize, "The second call to setMaxFileSize should overwrite the first value");
    }

    @Test
    void setMaxFileSize_multipleCallsWithSameInstance() {
        // given – a shared FileSize instance
        // 2 MB
        FileSize sharedSize = new FileSize(2L * 1024L * 1024L);
        // when – call twice with the same reference
        policy.setMaxFileSize(sharedSize);
        policy.setMaxFileSize(sharedSize);
        // then – the field must still point to the exact same object
        assertSame(sharedSize, policy.maxFileSize, "Repeated calls with the same instance should leave maxFileSize pointing to that instance");
    }
}
