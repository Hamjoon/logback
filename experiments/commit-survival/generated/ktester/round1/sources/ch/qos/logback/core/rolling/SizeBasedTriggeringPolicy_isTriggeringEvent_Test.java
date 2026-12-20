package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.InvocationGate;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.util.Duration;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class SizeBasedTriggeringPolicy_isTriggeringEvent_Test {

    private SizeBasedTriggeringPolicy<Object> policy;

    @Mock
    private InvocationGate mockGate;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the policy and inject the mocked InvocationGate.
        policy = new SizeBasedTriggeringPolicy<>();
        // The field `invocationGate` has package‑private visibility, therefore we can set it directly.
        policy.invocationGate = mockGate;
        // By default the gate should allow the check to proceed.
        when(mockGate.isTooSoon(anyLong())).thenReturn(false);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid interference between tests.
        reset(mockGate);
    }

    @Test
    void whenFileSizeBelowMax_thenNotTriggering(@TempDir Path tempDir) throws IOException {
        // Arrange: create a file smaller than the default max size (10 MB)
        Path filePath = tempDir.resolve("small.log");
        // 1 KiB
        byte[] data = new byte[1024];
        Files.write(filePath, data);
        File file = filePath.toFile();
        // Act
        boolean result = policy.isTriggeringEvent(file, new Object());
        // Assert
        assertFalse(result, "Policy should not trigger when file size is below maxFileSize");
    }

    @Test
    void whenFileSizeEqualsOrExceedsMax_thenTriggering(@TempDir Path tempDir) throws IOException {
        // Arrange: set a custom max size of 1 KiB
        policy.setMaxFileSize(new FileSize(1024L));
        // Create a file exactly 1 KiB
        Path filePath = tempDir.resolve("exact.log");
        byte[] data = new byte[1024];
        Files.write(filePath, data);
        File file = filePath.toFile();
        // Act
        boolean result = policy.isTriggeringEvent(file, new Object());
        // Assert
        assertTrue(result, "Policy should trigger when file size meets or exceeds maxFileSize");
    }

    @Test
    void whenInvocationGateTooSoon_thenNeverTrigger(@TempDir Path tempDir) throws IOException {
        // Arrange: make the gate report that it is too soon
        when(mockGate.isTooSoon(anyLong())).thenReturn(true);
        // Create a file larger than the default max size to ensure size is not the reason
        Path filePath = tempDir.resolve("large.log");
        byte[] data = new byte[(int) (SizeBasedTriggeringPolicy.DEFAULT_MAX_FILE_SIZE + 1024)];
        Files.write(filePath, data);
        File file = filePath.toFile();
        // Act
        boolean result = policy.isTriggeringEvent(file, new Object());
        // Assert
        assertFalse(result, "Policy should not trigger when InvocationGate reports too soon");
    }

    @Test
    void whenFileSizeExactlyDefaultMax_thenTriggering(@TempDir Path tempDir) throws IOException {
        // 10 MB file (default max)
        Path filePath = tempDir.resolve("exactDefault.log");
        byte[] data = new byte[(int) SizeBasedTriggeringPolicy.DEFAULT_MAX_FILE_SIZE];
        Files.write(filePath, data);
        File file = filePath.toFile();
        boolean result = policy.isTriggeringEvent(file, null);
        assertTrue(result, "File size equal to default max should trigger");
    }

    @Test
    void whenFileSizeAboveDefaultMax_thenTriggering(@TempDir Path tempDir) throws IOException {
        // 15 MB file (> default 10 MB)
        Path filePath = tempDir.resolve("aboveDefault.log");
        byte[] data = new byte[(int) (15L * 1024 * 1024)];
        Files.write(filePath, data);
        File file = filePath.toFile();
        boolean result = policy.isTriggeringEvent(file, null);
        assertTrue(result, "File size above default max should trigger");
    }

    @Test
    void whenCustomMaxFileSizeSmallerThanFile_thenTriggering(@TempDir Path tempDir) throws IOException {
        // Set max to 5 MB, file is 8 MB
        policy.setMaxFileSize(new FileSize(5L * 1024 * 1024));
        Path filePath = tempDir.resolve("8mb.log");
        byte[] data = new byte[(int) (8L * 1024 * 1024)];
        Files.write(filePath, data);
        File file = filePath.toFile();
        boolean result = policy.isTriggeringEvent(file, null);
        assertTrue(result, "File larger than custom max should trigger");
    }

    @Test
    void whenCustomMaxFileSizeLargerThanFile_thenNotTriggering(@TempDir Path tempDir) throws IOException {
        // Set max to 10 MB, file is 3 MB
        policy.setMaxFileSize(new FileSize(10L * 1024 * 1024));
        Path filePath = tempDir.resolve("3mb.log");
        byte[] data = new byte[(int) (3L * 1024 * 1024)];
        Files.write(filePath, data);
        File file = filePath.toFile();
        boolean result = policy.isTriggeringEvent(file, null);
        assertFalse(result, "File smaller than custom max should not trigger");
    }

    @Test
    void whenZeroMaxFileSize_thenAlwaysTrigger(@TempDir Path tempDir) throws IOException {
        // maxFileSize = 0, any file (including empty) should trigger
        policy.setMaxFileSize(new FileSize(0L));
        Path filePath = tempDir.resolve("empty.log");
        // zero‑byte file
        Files.createFile(filePath);
        File file = filePath.toFile();
        boolean result = policy.isTriggeringEvent(file, null);
        assertTrue(result, "Zero maxFileSize should cause trigger regardless of file size");
    }

    @Test
    void whenActiveFileIsNull_thenThrowNullPointerException() {
        // No file object – expect NPE from activeFile.length()
        assertThrows(NullPointerException.class, () -> policy.isTriggeringEvent(null, null), "Calling with a null activeFile should throw NullPointerException");
    }

    @Test
    void whenEventIsNonNull_itDoesNotAffectResult(@TempDir Path tempDir) throws IOException {
        // File > default max, event non‑null
        Path filePath = tempDir.resolve("12mb.log");
        byte[] data = new byte[(int) (12L * 1024 * 1024)];
        Files.write(filePath, data);
        File file = filePath.toFile();
        boolean result = policy.isTriggeringEvent(file, new Object());
        assertTrue(result, "Non‑null event should not change triggering outcome");
    }

    @Test
    void whenCheckIncrementIsSet_itDoesNotChangeBehavior(@TempDir Path tempDir) throws IOException {
        // Set an arbitrary checkIncrement; method does not use it.
        // Use a Duration constructed directly to avoid reliance on a missing static factory.
        // 5 minutes in milliseconds
        policy.setCheckIncrement(new Duration(5 * 60 * 1000L));
        // 9 MB file (< default 10 MB)
        Path filePath = tempDir.resolve("9mb.log");
        byte[] data = new byte[(int) (9L * 1024 * 1024)];
        Files.write(filePath, data);
        File file = filePath.toFile();
        boolean result = policy.isTriggeringEvent(file, null);
        assertFalse(result, "checkIncrement should have no effect on triggering decision");
    }

//     @Test
//     void whenInvocationGateIsNull_thenThrowNullPointerException(@TempDir Path tempDir) throws IOException {
//         // Use reflection to set the private (package‑private) field to null
//         Field gateField = SizeBasedTriggeringPolicy.class.getDeclaredField("invocationGate");
//         gateField.setAccessible(true);
//         gateField.set(policy, null);
//         Path filePath = tempDir.resolve("1mb.log");
//         byte[] data = new byte[(int) (1L * 1024 * 1024)];
//         Files.write(filePath, data);
//         File file = filePath.toFile();
//         assertThrows(NullPointerException.class, () -> policy.isTriggeringEvent(file, null), "Null invocationGate should cause NullPointerException");
//     }

    @Test
    void whenMaxFileSizeIsNull_thenThrowNullPointerException(@TempDir Path tempDir) throws IOException, NoSuchFieldException, IllegalAccessException {
        // Set maxFileSize to null via reflection (field is package‑private)
        Field maxField = SizeBasedTriggeringPolicy.class.getDeclaredField("maxFileSize");
        maxField.setAccessible(true);
        maxField.set(policy, null);
        Path filePath = tempDir.resolve("5mb.log");
        byte[] data = new byte[(int) (5L * 1024 * 1024)];
        Files.write(filePath, data);
        File file = filePath.toFile();
        assertThrows(NullPointerException.class, () -> policy.isTriggeringEvent(file, null), "Null maxFileSize should cause NullPointerException");
    }

    @Test
    void whenInvocationGateThrowsUncheckedException_itPropagates() throws IOException {
        // Configure mock to throw IllegalStateException
        when(mockGate.isTooSoon(anyLong())).thenThrow(new IllegalStateException("gate failure"));
        // Create any file (size irrelevant)
        File dummyFile = mock(File.class);
        when(dummyFile.length()).thenReturn(1L);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> policy.isTriggeringEvent(dummyFile, null), "Unchecked exception from InvocationGate should propagate");
        assertEquals("gate failure", ex.getMessage());
    }

    @Test
    void whenFileLengthThrowsSecurityException_itPropagates() {
        // Mock File to throw SecurityException on length()
        File mockFile = mock(File.class);
        when(mockFile.length()).thenThrow(new SecurityException("access denied"));
        // Gate allows the check
        when(mockGate.isTooSoon(anyLong())).thenReturn(false);
        SecurityException ex = assertThrows(SecurityException.class, () -> policy.isTriggeringEvent(mockFile, null), "SecurityException from File.length() should propagate");
        assertEquals("access denied", ex.getMessage());
    }
}