package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SizeBasedTriggeringPolicy_getMaxFileSize_Test {

    // Instance under test
    private SizeBasedTriggeringPolicy<Object> policy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage
        policy = new SizeBasedTriggeringPolicy<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup needed
        policy = null;
    }

    /**
     * Supplies a stream of file sizes to be used in the parameterized test.
     *
     * @return a {@link Stream} of {@code long} values representing file sizes.
     */
    static Stream<Long> customSizeProvider() {
        return Stream.of(// 5 MiB
        5L * 1024 * 1024, // zero bytes
        0L, // extremely large size
        Long.MAX_VALUE);
    }

    @Test
    void getMaxFileSize_returnsDefaultWhenNotConfigured() {
        // given – the policy is freshly instantiated (handled in @BeforeEach)
        // when
        FileSize maxFileSize = policy.getMaxFileSize();
        // then
        assertNotNull(maxFileSize, "maxFileSize should never be null");
        assertEquals(SizeBasedTriggeringPolicy.DEFAULT_MAX_FILE_SIZE, maxFileSize.getSize(), "Default max file size should match the constant");
    }

    @Test
    void getMaxFileSize_reflectsValueSetViaSetter() {
        // given
        // 5 MB
        long customSize = 5L * 1024 * 1024;
        FileSize customFileSize = new FileSize(customSize);
        policy.setMaxFileSize(customFileSize);
        // when
        FileSize retrieved = policy.getMaxFileSize();
        // then
        assertNotNull(retrieved, "Retrieved maxFileSize should not be null");
        assertEquals(customSize, retrieved.getSize(), "maxFileSize should reflect the value set via setMaxFileSize");
        assertSame(customFileSize, retrieved, "The same FileSize instance set should be returned");
    }

    /**
     * Parameterized test that verifies {@code getMaxFileSize()} returns the exact
     * value that was previously configured via {@code setMaxFileSize()} for a
     * variety of edge‑case sizes (5 MiB, 0 bytes, {@code Long.MAX_VALUE}).
     *
     * @param size the size in bytes to be wrapped in a {@link FileSize}
     */
    @ParameterizedTest(name = "setMaxFileSize with {0} bytes should be reflected by getMaxFileSize()")
    @MethodSource("customSizeProvider")
    void getMaxFileSize_reflectsVariousCustomValues(long size) {
        // given
        FileSize customFileSize = new FileSize(size);
        policy.setMaxFileSize(customFileSize);
        // when
        FileSize retrieved = policy.getMaxFileSize();
        // then
        assertNotNull(retrieved, "Retrieved FileSize must not be null");
        assertEquals(size, retrieved.getSize(), "Retrieved size should match the size set via setMaxFileSize()");
        // For non‑reference‑equality cases we only need to verify the value,
        // but we also assert that the same instance is returned when possible.
        if (size != 0 && size != Long.MAX_VALUE) {
            // For typical values the policy keeps the reference we passed.
            assertSame(customFileSize, retrieved, "The same FileSize instance should be returned for typical values");
        }
    }
}