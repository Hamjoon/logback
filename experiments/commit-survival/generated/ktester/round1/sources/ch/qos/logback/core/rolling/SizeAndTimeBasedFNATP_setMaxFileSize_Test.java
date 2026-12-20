package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.jupiter.api.*;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class SizeAndTimeBasedFNATP_setMaxFileSize_Test {

    // the class under test
    private SizeAndTimeBasedFNATP<Object> fnatp;

    @BeforeEach
    void setupBeforeEach() {
        // Use the default constructor (which delegates to Usage.DIRECT)
        fnatp = new SizeAndTimeBasedFNATP<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly necessary
        fnatp = null;
    }

    /**
     * Supplies the arguments for {@link #setMaxFileSize_various(FileSize, Long, boolean)}.
     *
     * <p>Each {@link Arguments} entry consists of:</p>
     * <ul>
     *   <li>The {@link FileSize} argument to pass to {@code setMaxFileSize} (or {@code null}).</li>
     *   <li>The expected size in bytes (as {@link Long}) – {@code null} for the {@code null} case.</li>
     *   <li>A flag indicating whether the same {@link FileSize} instance should be stored.</li>
     * </ul>
     */
    static Stream<Arguments> provideMaxFileSizeCases() {
        return Stream.of(// Normal positive size
        arguments(FileSize.valueOf("10MB"), 10L * 1024L * 1024L, false), // Zero size expressed without a unit
        arguments(FileSize.valueOf("0B"), 0L, false), // Null value – should clear the field
        arguments(null, null, false), // Very large size (Long.MAX_VALUE bytes)
        arguments(FileSize.valueOf(Long.toString(Long.MAX_VALUE) + "B"), Long.MAX_VALUE, false), // Direct constructor usage – expect the same instance to be stored
        arguments(new FileSize(12345L), 12345L, true), // Minimum non‑zero size
        arguments(FileSize.valueOf("1B"), 1L, false), // Kilobyte unit
        arguments(FileSize.valueOf("1KB"), 1024L, false), // Gigabyte unit
        arguments(FileSize.valueOf("1GB"), 1_073_741_824L, false), // Negative size – setter does not validate sign
        arguments(FileSize.valueOf("-5KB"), -5L * 1024L, false), // Maximum 32‑bit integer size
        arguments(FileSize.valueOf(Integer.toString(Integer.MAX_VALUE) + "B"), (long) Integer.MAX_VALUE, false), // Zero size expressed with a unit
        arguments(FileSize.valueOf("0KB"), 0L, false));
    }

    /**
     * Verify that {@code setMaxFileSize} correctly stores a non‑null {@link FileSize}
     * instance inside the policy.
     */
    @Test
    void setMaxFileSize_assignsNonNullValue() throws Exception {
        // given
        // 10 KiB
        FileSize expected = new FileSize(10L * 1024L);
        // when
        fnatp.setMaxFileSize(expected);
        // then
        // The field {@code maxFileSize} is package‑private; we read it via reflection
        Field field = SizeAndTimeBasedFNATP.class.getDeclaredField("maxFileSize");
        field.setAccessible(true);
        Object actual = field.get(fnatp);
        assertSame(expected, actual, "The maxFileSize field should reference the FileSize instance passed to setMaxFileSize");
    }

    /**
     * Verify that {@code setMaxFileSize} accepts {@code null} and stores it.
     * This mirrors the behaviour of the surrounding code that checks for null
     * before invoking the method.
     */
    @Test
    void setMaxFileSize_assignsNullValue() throws Exception {
        // given
        FileSize nullSize = null;
        // when
        fnatp.setMaxFileSize(nullSize);
        // then
        Field field = SizeAndTimeBasedFNATP.class.getDeclaredField("maxFileSize");
        field.setAccessible(true);
        Object actual = field.get(fnatp);
        assertNull(actual, "The maxFileSize field should be null after setMaxFileSize(null)");
    }

    /**
     * Parameterized test that exercises {@code setMaxFileSize} with a variety of
     * {@link FileSize} values, including edge cases such as zero, negative,
     * extremely large numbers and {@code null}.
     *
     * <p>The expected behaviour for all cases is that the supplied value (or
     * {@code null}) is stored unchanged in the {@code maxFileSize} field.</p>
     */
    @ParameterizedTest(name = "{index}: setMaxFileSize({0})")
    @MethodSource("provideMaxFileSizeCases")
    void setMaxFileSize_various(FileSize input, Long expectedSize, boolean expectSameInstance) throws Exception {
        // when
        fnatp.setMaxFileSize(input);
        // then – read the private field via reflection
        Field field = SizeAndTimeBasedFNATP.class.getDeclaredField("maxFileSize");
        field.setAccessible(true);
        Object actual = field.get(fnatp);
        if (input == null) {
            assertNull(actual, "maxFileSize should be null when setMaxFileSize(null) is called");
            return;
        }
        assertNotNull(actual, "maxFileSize field must not be null after setting a non‑null value");
        assertTrue(actual instanceof FileSize, "maxFileSize field should be of type FileSize");
        FileSize actualFs = (FileSize) actual;
        // Verify the stored byte count matches the expectation
        assertEquals(expectedSize.longValue(), actualFs.getSize(), "Stored FileSize should represent the expected number of bytes");
        // For the case where we create the FileSize directly (new FileSize(...)),
        // the same instance must be stored.
        if (expectSameInstance) {
            assertSame(input, actualFs, "The exact same FileSize instance should be stored when it is passed directly");
        }
    }
}
