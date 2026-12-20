package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.InvocationGate;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SizeBasedTriggeringPolicy_isTriggeringEvent_Test {

    private SizeBasedTriggeringPolicy<Object> policy;

    @Mock
    private InvocationGate // used in one of the tests
    mockGate;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the policy before each test.
        // The default max size (10 MiB) is overridden here to keep the original
        // simple tests deterministic; individual tests will reset it as needed.
        policy = new SizeBasedTriggeringPolicy<>();
        // 100 bytes – convenient for tiny tests
        policy.setMaxFileSize(new FileSize(100L));
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock after each test (MockitoExtension does this automatically,
        // but we clear the reference to avoid accidental reuse)
        mockGate = null;
    }

    /**
     * Helper that creates a file of the requested size (filled with zero bytes).
     */
    private File createFileWithSize(Path dir, long size) throws IOException {
        File file = dir.resolve("testFile.log").toFile();
        try (FileOutputStream out = new FileOutputStream(file)) {
            // Write 'size' zero bytes
            byte[] buffer = new byte[1024];
            long remaining = size;
            while (remaining > 0) {
                int toWrite = (int) Math.min(buffer.length, remaining);
                out.write(buffer, 0, toWrite);
                remaining -= toWrite;
            }
        }
        return file;
    }

    /**
     * Sets a private (or package‑private) field via reflection.
     *
     * @param target    the object whose field should be changed
     * @param fieldName the name of the field
     * @param value     the new value
     */
    private static void setFieldReflectively(Object target, String fieldName, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static Stream<Arguments> provideGatePreventsCases() {
        // size in bytes, expected result (always false because gate blocks)
        return Stream.of(// 20 MiB > default 10 MiB
        Arguments.of(20L * 1024 * 1024, false), // 5 MiB  < default 10 MiB
        Arguments.of(5L * 1024 * 1024, false));
    }

    private static Stream<Arguments> provideGateAllowsSizeCases() {
        return Stream.of(// fileSize, expectedResult
        // 5 MiB < 10 MiB
        Arguments.of(5L * 1024 * 1024, false), // exactly 10 MiB
        Arguments.of(10L * 1024 * 1024, true), // 15 MiB > 10 MiB
        Arguments.of(15L * 1024 * 1024, true));
    }

    @Test
    void whenFileSizeLessThanMax_thenNotTriggering(@TempDir Path tempDir) throws IOException {
        // file size = 50 bytes, max = 100 bytes (as set in @BeforeEach)
        File file = createFileWithSize(tempDir, 50L);
        assertFalse(policy.isTriggeringEvent(file, new Object()), "Policy should NOT trigger when file size is below the configured max");
    }

    @Test
    void whenFileSizeEqualToMax_thenTriggering(@TempDir Path tempDir) throws IOException {
        // file size = 100 bytes, max = 100 bytes
        File file = createFileWithSize(tempDir, 100L);
        assertTrue(policy.isTriggeringEvent(file, new Object()), "Policy should trigger when file size is equal to the configured max");
    }

    @Test
    void whenFileSizeGreaterThanMax_thenTriggering(@TempDir Path tempDir) throws IOException {
        // file size = 150 bytes, max = 100 bytes
        File file = createFileWithSize(tempDir, 150L);
        assertTrue(policy.isTriggeringEvent(file, new Object()), "Policy should trigger when file size exceeds the configured max");
    }

    @Test
    void whenInvocationGateSaysTooSoon_thenNeverTrigger(@TempDir Path tempDir) throws IOException {
        // Restore the default max (10 MiB) for this group
        policy.setMaxFileSize(new FileSize(SizeBasedTriggeringPolicy.DEFAULT_MAX_FILE_SIZE));
        // Install a mock gate that always returns true (i.e. “too soon”)
        policy.invocationGate = mockGate;
        when(mockGate.isTooSoon(anyLong())).thenReturn(true);
        // use a concrete size
        File file = createFileWithSize(tempDir, 200L);
        assertFalse(policy.isTriggeringEvent(file, null), "Policy must short‑circuit and return false when the gate reports 'too soon'");
        verify(mockGate, times(1)).isTooSoon(anyLong());
    }

    @Test
    void whenInvocationGateAllows_thenSizeDecisionApplies(@TempDir Path tempDir) throws IOException {
        // Mock gate that allows the check to proceed
        policy.invocationGate = mockGate;
        when(mockGate.isTooSoon(anyLong())).thenReturn(false);
        // File larger than max – should trigger
        File largeFile = createFileWithSize(tempDir, 200L);
        assertTrue(policy.isTriggeringEvent(largeFile, new Object()), "Policy should trigger when gate permits and file size exceeds max");
        // File smaller than max – should not trigger
        File smallFile = createFileWithSize(tempDir, 20L);
        assertFalse(policy.isTriggeringEvent(smallFile, new Object()), "Policy should not trigger when gate permits but file size is below max");
        verify(mockGate, times(2)).isTooSoon(anyLong());
    }

    @Test
    void customMaxFileSizeLargerFileTriggers(@TempDir Path tempDir) throws IOException {
        // Set max to 1 MiB
        policy.setMaxFileSize(new FileSize(1L * 1024 * 1024));
        // File is 2 MiB → should trigger
        File file = createFileWithSize(tempDir, 2L * 1024 * 1024);
        assertTrue(policy.isTriggeringEvent(file, null), "With maxFileSize=1 MiB, a 2 MiB file must trigger");
    }

    @Test
    void customMaxFileSizeSmallerFileDoesNotTrigger(@TempDir Path tempDir) throws IOException {
        // 1 MiB
        policy.setMaxFileSize(new FileSize(1L * 1024 * 1024));
        // 500 KB < 1 MiB → no trigger
        File file = createFileWithSize(tempDir, 500L * 1024);
        assertFalse(policy.isTriggeringEvent(file, null), "With maxFileSize=1 MiB, a 500 KB file must NOT trigger");
    }

    @Test
    void whenActiveFileIsNull_thenNullPointerException() {
        // Use default max to avoid interference from the tiny 100‑byte setting
        policy.setMaxFileSize(new FileSize(SizeBasedTriggeringPolicy.DEFAULT_MAX_FILE_SIZE));
        // The gate is irrelevant because the null dereference happens after the gate check.
        policy.invocationGate = mockGate;
        when(mockGate.isTooSoon(anyLong())).thenReturn(false);
        assertThrows(NullPointerException.class, () -> policy.isTriggeringEvent(null, null), "Calling isTriggeringEvent with a null File must throw NPE");
    }

    @Test
    void whenMaxFileSizeIsNull_thenNullPointerException(@TempDir Path tempDir) throws IOException {
        // Directly set the internal field to null via reflection (field is package‑private,
        // but we use reflection to emphasise the “private‑member” rule).
        setFieldReflectively(policy, "maxFileSize", null);
        // Ensure the gate permits the check
        policy.invocationGate = mockGate;
        when(mockGate.isTooSoon(anyLong())).thenReturn(false);
        File file = createFileWithSize(tempDir, 5L * 1024 * 1024);
        assertThrows(NullPointerException.class, () -> policy.isTriggeringEvent(file, null), "If maxFileSize is null, dereferencing it must cause NPE");
    }

    @Test
    void whenInvocationGateIsNull_thenNullPointerException(@TempDir Path tempDir) throws IOException {
        // Set a valid max size first
        policy.setMaxFileSize(new FileSize(5L * 1024 * 1024));
        // Nullify the gate via reflection
        setFieldReflectively(policy, "invocationGate", null);
        File file = createFileWithSize(tempDir, 5L * 1024 * 1024);
        assertThrows(NullPointerException.class, () -> policy.isTriggeringEvent(file, null), "A null invocationGate should cause NPE when isTriggeringEvent is called");
    }

    @Test
    void whenFileLengthThrowsSecurityException_thenPropagates() {
        // Use a normal max size; the gate must allow the check
        policy.setMaxFileSize(new FileSize(1L * 1024 * 1024));
        policy.invocationGate = mockGate;
        when(mockGate.isTooSoon(anyLong())).thenReturn(false);
        // Mock a File that throws SecurityException on length()
        File restrictedFile = mock(File.class);
        when(restrictedFile.length()).thenThrow(new SecurityException("Access denied"));
        SecurityException ex = assertThrows(SecurityException.class, () -> policy.isTriggeringEvent(restrictedFile, null), "SecurityException from File.length() must propagate");
        assertEquals("Access denied", ex.getMessage());
        verify(mockGate, times(1)).isTooSoon(anyLong());
    }

    @Test
    void whenInvocationGateSaysTooSoon_thenNeverTriggerEvenIfLarge(@TempDir Path tempDir) throws IOException {
        // This test mirrors the original “whenInvocationGateSaysTooSoon_thenNeverTrigger”
        // but uses the tiny max (100 bytes) set in @BeforeEach.
        policy.invocationGate = mockGate;
        when(mockGate.isTooSoon(anyLong())).thenReturn(true);
        File file = createFileWithSize(tempDir, 200L);
        assertFalse(policy.isTriggeringEvent(file, new Object()));
        verify(mockGate, times(1)).isTooSoon(anyLong());
    }

    @Test
    void whenInvocationGateAllows_thenSizeDecisionAppliesWithTinyMax(@TempDir Path tempDir) throws IOException {
        // Mirrors the original “whenInvocationGateAllows_thenSizeDecisionApplies”
        policy.invocationGate = mockGate;
        when(mockGate.isTooSoon(anyLong())).thenReturn(false);
        File largeFile = createFileWithSize(tempDir, 200L);
        assertTrue(policy.isTriggeringEvent(largeFile, new Object()));
        File smallFile = createFileWithSize(tempDir, 20L);
        assertFalse(policy.isTriggeringEvent(smallFile, new Object()));
        verify(mockGate, times(2)).isTooSoon(anyLong());
    }
}
