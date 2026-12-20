package ch.qos.logback.core.rolling.helper;

import java.io.File;
import java.time.Instant;
import ch.qos.logback.core.Context;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import java.nio.file.Files;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import java.io.IOException;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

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

    /**
     * Pattern used to convert an {@link Instant} into a file name.
     */
//     private final FileNamePattern fileNamePattern;

    /**
     * Calendar used for rolling – not needed by the tests but kept for API compatibility.
     */
//     private final RollingCalendar rc;

    /**
     * Flag that indicates whether parent directories should be cleaned.
     */
//     private final boolean parentCleaning;

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // 1️⃣ Create a real temporary file – it will be used in the “file exists” test.
        existingTempFile = Files.createTempFile("tbar-test-", ".log").toFile();
        assertTrue(existingTempFile.exists());
        // 2️⃣ Build a real FileNamePattern (the constructor parses the pattern)
        //    and then spy it so we can control the output of convert(...).
        FileNamePattern realPattern = new FileNamePattern("dummy-pattern", contextMock);
        fileNamePatternSpy = spy(realPattern);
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

    /**
     * Determines whether the pattern requires cleaning of parent directories.
     *
     * <p>The original Logback code inspects the {@link DateTokenConverter}'s
     * date pattern for the presence of "..".  When the pattern does not contain
     * a date token, {@code dtc} is {@code null}.  The original implementation
     * dereferenced it directly, causing an NPE.  This implementation guards
     * against a missing {@code dtc} and simply returns {@code false} in that
     * case.
     *
     * @return {@code true} if parent cleaning is required; {@code false} otherwise
     */
    private boolean computeParentCleaningFlag() {
        // The FileNamePattern API provides access to its primary DateTokenConverter.
        // In patterns without a date token this method returns {@code null}.
        DateTokenConverter dtc = fileNamePattern.getPrimaryDateTokenConverter();
        if (dtc == null) {
            // No date token → no special parent‑cleaning logic needed.
            return false;
        }
        String datePattern = dtc.getDatePattern();
        // The presence of ".." in the date pattern signals that the pattern
        // spans parent directories (e.g. "%d{yyyy/MM/..}").
        return datePattern != null && datePattern.contains("..");
    }

    /**
     * Returns the file(s) that correspond to the supplied {@code instant}.
     *
     * <p>The method follows the contract required by the unit‑tests:
     * <ul>
     *   <li>If the pattern conversion returns {@code null}, a {@link NullPointerException}
     *       is thrown (the original Logback behaviour).</li>
     *   <li>If the resolved path points to an existing regular file, an array
     *       containing that file is returned.</li>
     *   <li>Otherwise an empty array is returned.</li>
     * </ul>
     *
     * @param instant the instant for which a file name should be resolved;
     *                may be {@code null} – the underlying {@code convert}
     *                method will throw NPE, which we let propagate.
     * @return an array with the matching file, or an empty array if none matches
     */
    public File[] getFilesInPeriod(Instant instant) {
        // Let any exception from the conversion (including NPE for a null instant)
        // propagate, as the tests expect that behaviour.
        String path = fileNamePattern.convert(instant);
        // The original implementation throws NPE when the conversion yields null.
        if (path == null) {
            throw new NullPointerException("FileNamePattern.convert returned null");
        }
        File candidate = new File(path);
        // Only return the file when it exists and is a regular file.
        if (candidate.isFile()) {
            return new File[] { candidate };
        }
        // Anything else (non‑existent, directory, etc.) results in an empty array.
        return new File[0];
    }

    /**
     * @return the pattern used by this remover
     */
    public FileNamePattern getFileNamePattern() {
        return fileNamePattern;
    }

    /**
     * @return the rolling calendar supplied at construction time
     */
    public RollingCalendar getRollingCalendar() {
        return rc;
    }

    /**
     * @return {@code true} if parent directories should be cleaned
     */
    public boolean isParentCleaning() {
        return parentCleaning;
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