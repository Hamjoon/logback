package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.InvocationGate;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.nio.ByteBuffer;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SizeBasedTriggeringPolicy_isTriggeringEvent_Test {

    private SizeBasedTriggeringPolicy<Object> policy;

    private File tempFile;

    @Mock
    private InvocationGate mockGate;

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Create a fresh policy instance for each test
        policy = new SizeBasedTriggeringPolicy<>();
        // Replace the default InvocationGate with a mock so we can control its behaviour
        policy.invocationGate = mockGate;
        // Create a temporary file that we can resize as needed
        Path tempPath = Files.createTempFile("sizeBasedPolicyTest", ".log");
        tempFile = tempPath.toFile();
        // Ensure the file is deleted on JVM exit (as a safety net)
        tempFile.deleteOnExit();
    }

    @AfterEach
    void teardownAfterEach() {
        if (tempFile != null && tempFile.exists()) {
            //noinspection ResultOfMethodCallIgnored
            tempFile.delete();
        }
    }

    /**
     * Helper that truncates or expands the given file to the requested length.
     */
    private void setFileSize(File file, long size) throws IOException {
        // Using java.nio.file to set the file length reliably
        Path path = file.toPath();
        // Ensure the file exists
        if (!Files.exists(path)) {
            Files.createFile(path);
        }
        // Set the length
        try (var channel = Files.newByteChannel(path, java.nio.file.StandardOpenOption.WRITE, java.nio.file.StandardOpenOption.CREATE)) {
            channel.truncate(size);
            // If we need to grow the file, write a single zero byte at the last position
            if (size > 0) {
                channel.position(size - 1);
                channel.write(java.nio.ByteBuffer.wrap(new byte[] { 0 }));
            }
        }
    }

    private static Stream<Arguments> customMaxSizeProvider() {
        // 1 MB = 1_048_576 bytes
        long oneMB = 1L * 1024 * 1024;
        return Stream.of(// file 2 MB > 1 MB → true
        Arguments.of(2L * oneMB, oneMB, true), // file 512 KB < 1 MB → false
        Arguments.of(512L * 1024, oneMB, false));
    }

    private static Stream<Arguments> defaultMaxBoundaryProvider() {
        long tenMB = SizeBasedTriggeringPolicy.DEFAULT_MAX_FILE_SIZE;
        return Stream.of(// 9 MB < 10 MB → false
        Arguments.of(9L * 1024 * 1024, false), // exactly 10 MB → true
        Arguments.of(tenMB, true), // 12 MB > 10 MB → true
        Arguments.of(12L * 1024 * 1024, true));
    }

    private static Stream<Arguments> customEdgeCaseProvider() {
        return Stream.of(// max = 0 B, file = 0 B → true
        Arguments.of(0L, 0L, true), // max = 0 B, file = 1 B → true
        Arguments.of(0L, 1L, true), // max = 1 B, file = 0 B → false
        Arguments.of(1L, 0L, false), // max = 5 KB, file = 5 KB → true
        Arguments.of(5L * 1024, 5L * 1024, true));
    }

    private static Stream<Arguments> eventIndependenceProvider() {
        long oneMB = 1L * 1024 * 1024;
        return Stream.of(// file 2 MB > 1 MB, non‑null event → true
        Arguments.of(2L * oneMB, "some string event", true), // file 512 KB < 1 MB, non‑null event → false
        Arguments.of(512L * 1024, new Object(), false));
    }

    /**
     * When the InvocationGate reports that the call is "too soon", the method must
     * return {@code false} regardless of the file size.
     */
    @Test
    void shouldReturnFalseWhenInvocationGateIsTooSoon() throws IOException {
        // Arrange
        when(mockGate.isTooSoon(anyLong())).thenReturn(true);
        // make the file larger than the default max (10 MB) to ensure size is not the reason
        setFileSize(tempFile, SizeBasedTriggeringPolicy.DEFAULT_MAX_FILE_SIZE + 1L);
        // Act
        boolean result = policy.isTriggeringEvent(tempFile, new Object());
        // Assert
        assertFalse(result, "Expected false when InvocationGate isTooSoon returns true");
        verify(mockGate, times(1)).isTooSoon(anyLong());
    }

    /**
     * When the InvocationGate allows the check and the file size is below the
     * configured max, the method must return {@code false}.
     */
    @Test
    void shouldReturnFalseWhenFileSizeBelowMax() throws IOException {
        // Arrange
        when(mockGate.isTooSoon(anyLong())).thenReturn(false);
        // file size = half of default max
        setFileSize(tempFile, SizeBasedTriggeringPolicy.DEFAULT_MAX_FILE_SIZE / 2L);
        // Act
        boolean result = policy.isTriggeringEvent(tempFile, new Object());
        // Assert
        assertFalse(result, "Expected false when file size is below the max threshold");
        verify(mockGate, times(1)).isTooSoon(anyLong());
    }

    /**
     * When the InvocationGate allows the check and the file size meets or exceeds
     * the configured max, the method must return {@code true}.
     */
    @Test
    void shouldReturnTrueWhenFileSizeMeetsOrExceedsMax() throws IOException {
        // Arrange
        when(mockGate.isTooSoon(anyLong())).thenReturn(false);
        // file size exactly equal to default max
        setFileSize(tempFile, SizeBasedTriggeringPolicy.DEFAULT_MAX_FILE_SIZE);
        // Act
        boolean result = policy.isTriggeringEvent(tempFile, new Object());
        // Assert
        assertTrue(result, "Expected true when file size equals the max threshold");
        verify(mockGate, times(1)).isTooSoon(anyLong());
    }

    /**
     * Verify that a custom maxFileSize set via the public setter is respected.
     */
    @Test
    void shouldRespectCustomMaxFileSize() throws IOException {
        // Arrange
        when(mockGate.isTooSoon(anyLong())).thenReturn(false);
        // set a custom max of 1 KB
        FileSize customSize = new FileSize(1024L);
        policy.setMaxFileSize(customSize);
        // make the file slightly larger than 1 KB
        setFileSize(tempFile, 1500L);
        // Act
        boolean result = policy.isTriggeringEvent(tempFile, new Object());
        // Assert
        assertTrue(result, "Expected true when file size exceeds the custom maxFileSize");
        verify(mockGate, times(1)).isTooSoon(anyLong());
    }

    /**
     * Group: File size comparison with custom max size.
     */
    @ParameterizedTest(name = "[{index}] fileSize={0} bytes → expected={2}")
    @MethodSource("customMaxSizeProvider")
    void customMaxSizeComparison(long fileSize, long customMax, boolean expected) throws IOException {
        when(mockGate.isTooSoon(anyLong())).thenReturn(false);
        policy.setMaxFileSize(new FileSize(customMax));
        setFileSize(tempFile, fileSize);
        boolean result = policy.isTriggeringEvent(tempFile, null);
        assertEquals(expected, result);
    }

    /**
     * Group: Default max size boundary conditions.
     */
    @ParameterizedTest(name = "[{index}] fileSize={0} bytes → expected={2}")
    @MethodSource("defaultMaxBoundaryProvider")
    void defaultMaxBoundaryConditions(long fileSize, boolean expected) throws IOException {
        when(mockGate.isTooSoon(anyLong())).thenReturn(false);
        setFileSize(tempFile, fileSize);
        boolean result = policy.isTriggeringEvent(tempFile, null);
        assertEquals(expected, result);
    }

    /**
     * Group: Custom max size edge cases (zero and one‑byte limits).
     */
    @ParameterizedTest(name = "[{index}] max={0} bytes, file={1} bytes → expected={2}")
    @MethodSource("customEdgeCaseProvider")
    void customMaxSizeEdgeCases(Long maxSize, long fileSize, boolean expected) throws IOException {
        when(mockGate.isTooSoon(anyLong())).thenReturn(false);
        // maxSize may be null to test NPE later – handled in a separate test.
        policy.setMaxFileSize(new FileSize(maxSize));
        setFileSize(tempFile, fileSize);
        boolean result = policy.isTriggeringEvent(tempFile, null);
        assertEquals(expected, result);
    }

    /**
     * Group: Event argument independence.
     */
    @ParameterizedTest(name = "[{index}] event={1}, fileSize={0} → expected={2}")
    @MethodSource("eventIndependenceProvider")
    void eventArgumentIsIgnored(long fileSize, Object event, boolean expected) throws IOException {
        when(mockGate.isTooSoon(anyLong())).thenReturn(false);
        // set a known max (1 MB) to keep the expectation clear
        policy.setMaxFileSize(new FileSize(1L * 1024 * 1024));
        setFileSize(tempFile, fileSize);
        boolean result = policy.isTriggeringEvent(tempFile, event);
        assertEquals(expected, result);
    }

    /**
     * Group: InvocationGate throttling (gate returns true → always false).
     */
    @Test
    void invocationGateAlwaysThrottles() throws IOException {
        // gate says "too soon"
        when(mockGate.isTooSoon(anyLong())).thenReturn(true);
        // even a huge file must not trigger
        setFileSize(tempFile, 20L * 1024 * 1024);
        boolean result = policy.isTriggeringEvent(tempFile, null);
        assertFalse(result, "When InvocationGate isTooSoon returns true, result must be false");
    }

    /**
     * Group: Null activeFile handling – expect NPE.
     */
    @Test
    void nullActiveFileThrowsNPE() {
        when(mockGate.isTooSoon(anyLong())).thenReturn(false);
        assertThrows(NullPointerException.class, () -> policy.isTriggeringEvent(null, null), "Passing a null File should raise NullPointerException");
    }

    /**
     * Group: Null maxFileSize handling – expect NPE when the internal field is null.
     */
    @Test
    void nullMaxFileSizeThrowsNPE() throws IOException {
        when(mockGate.isTooSoon(anyLong())).thenReturn(false);
        // deliberately set the internal field to null via the public setter
        policy.setMaxFileSize(null);
        setFileSize(tempFile, 1L * 1024 * 1024);
        assertThrows(NullPointerException.class, () -> policy.isTriggeringEvent(tempFile, null), "When maxFileSize is null, isTriggeringEvent should throw NullPointerException");
    }
}
