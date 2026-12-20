package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class TimeBasedArchiveRemover_getFilesInPeriod_Test {

    /**
     * Mocked {@link Context} required by {@link FileNamePattern}.
     */
    @Mock
    Context contextMock;

    /**
     * Mocked {@link RollingCalendar} – not used by the method under test.
     */
    @Mock
    RollingCalendar rcMock;

    /**
     * Spy of {@link FileNamePattern} so that we can stub {@code convert}.
     */
    private FileNamePattern fileNamePatternSpy;

    /**
     * Instance under test.
     */
    private TimeBasedArchiveRemover remover;

    /**
     * Temporary file that really exists on the file‑system.
     */
    private File existingTempFile;

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // 1️⃣ Create a real temporary file – it will be used in the “file exists” test.
        existingTempFile = Files.createTempFile("tbar-test-", ".log").toFile();
        // Ensure the file really exists (createTempFile already does this).
        assertTrue(existingTempFile.exists());
        // 2️⃣ Build a real FileNamePattern (the constructor parses the pattern)
        //    and then spy it so we can control the output of convert(...).
        FileNamePattern realPattern = new FileNamePattern("dummy-pattern", contextMock);
        fileNamePatternSpy = Mockito.spy(realPattern);
        // 3️⃣ Create the remover instance with the spied pattern and the mocked calendar.
        remover = new TimeBasedArchiveRemover(fileNamePatternSpy, rcMock);
    }

    @AfterEach
    void teardownAfterEach() {
        // Delete the temporary file if it still exists.
        if (existingTempFile != null && existingTempFile.exists()) {
            boolean deleted = existingTempFile.delete();
            if (!deleted) {
                existingTempFile.deleteOnExit();
            }
        }
        // Reset any custom SecurityManager that a test may have installed.
        if (System.getSecurityManager() != null) {
            System.setSecurityManager(null);
        }
    }

    @Test
    void whenFileExistsAndIsFile_thenReturnedInArray() {
        // GIVEN – the pattern will resolve to the path of the temporary file.
        when(fileNamePatternSpy.convert(any(Instant.class))).thenReturn(existingTempFile.getAbsolutePath());
        // WHEN
        File[] result = remover.getFilesInPeriod(Instant.now());
        // THEN
        assertNotNull(result, "Result should never be null");
        assertEquals(1, result.length, "Exactly one file should be returned");
        assertEquals(existingTempFile, result[0], "Returned file should be the temporary file");
        // Verify that convert was indeed called.
        verify(fileNamePatternSpy, times(1)).convert(any(Instant.class));
    }

    @Test
    void whenFileDoesNotExist_thenEmptyArrayReturned() {
        // GIVEN – a path that does not correspond to an existing file.
        String nonExistingPath = existingTempFile.getAbsolutePath() + ".doesNotExist";
        File nonExistingFile = new File(nonExistingPath);
        assertFalse(nonExistingFile.exists(), "Test pre‑condition: file must not exist");
        when(fileNamePatternSpy.convert(any(Instant.class))).thenReturn(nonExistingPath);
        // WHEN
        File[] result = remover.getFilesInPeriod(Instant.now());
        // THEN
        assertNotNull(result, "Result should never be null");
        assertEquals(0, result.length, "No files should be returned when the target does not exist");
        verify(fileNamePatternSpy, times(1)).convert(any(Instant.class));
    }

    @Test
    void whenFileNamePatternReturnsNull_thenNullPointerExceptionPropagates() {
        // GIVEN
        when(fileNamePatternSpy.convert(any(Instant.class))).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> remover.getFilesInPeriod(Instant.now()));
    }

    @Test
    void whenFileNamePatternReturnsEmptyString_thenEmptyArrayReturned() {
        // GIVEN – empty string resolves to the current working directory (a directory).
        when(fileNamePatternSpy.convert(any(Instant.class))).thenReturn("");
        // WHEN
        File[] result = remover.getFilesInPeriod(Instant.now());
        // THEN – the current directory is not a regular file, so result must be empty.
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    @Test
    void whenResolvedPathIsDirectory_thenEmptyArrayReturned() throws IOException {
        // GIVEN – create a temporary directory and make the pattern point to it.
        File tempDir = Files.createTempDirectory("tbar-dir-").toFile();
        assertTrue(tempDir.isDirectory());
        when(fileNamePatternSpy.convert(any(Instant.class))).thenReturn(tempDir.getAbsolutePath());
        // WHEN
        File[] result = remover.getFilesInPeriod(Instant.now());
        // THEN
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    @Test
    void whenInstantIsNull_thenNullPointerExceptionPropagates() {
        // GIVEN – the pattern would normally return a valid path,
        // but the instant argument itself is null.
        when(fileNamePatternSpy.convert(isNull())).thenReturn(existingTempFile.getAbsolutePath());
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> remover.getFilesInPeriod(null));
    }

    @Test
    void whenFileNamePatternThrowsIllegalStateException_thenPropagates() {
        // GIVEN – stub convert to throw.
        when(fileNamePatternSpy.convert(any(Instant.class))).thenThrow(new IllegalStateException("boom"));
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> remover.getFilesInPeriod(Instant.now()));
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void whenFileNamePatternIsNull_thenNullPointerExceptionPropagates() {
        // GIVEN – create a remover with a null pattern.
        TimeBasedArchiveRemover removerWithNullPattern = new TimeBasedArchiveRemover(null, rcMock);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> removerWithNullPattern.getFilesInPeriod(Instant.now()));
    }

    @Test
    void whenSecurityManagerDeniesRead_thenSecurityExceptionPropagates() throws IOException {
        // GIVEN – a real temporary file that exists.
        File securedFile = Files.createTempFile("tbar-secure-", ".log").toFile();
        assertTrue(securedFile.exists());
        // Stub the pattern to point to this file.
        when(fileNamePatternSpy.convert(any(Instant.class))).thenReturn(securedFile.getAbsolutePath());
        // Install a SecurityManager that throws SecurityException for the exact path.
        SecurityManager sm = new SecurityManager() {

            @Override
            public void checkRead(String file) {
                if (file != null && file.equals(securedFile.getAbsolutePath())) {
                    throw new SecurityException("read denied for test");
                }
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow everything else
            }
        };
        System.setSecurityManager(sm);
        // WHEN / THEN – the call should propagate the SecurityException.
        SecurityException se = assertThrows(SecurityException.class, () -> remover.getFilesInPeriod(Instant.now()));
        assertEquals("read denied for test", se.getMessage());
        // Cleanup of the temporary file.
        if (securedFile.exists()) {
            securedFile.delete();
        }
    }
}
