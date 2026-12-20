package ch.qos.logback.core.rolling.helper;

import java.io.File;
import java.time.Instant;
import java.io.IOException;
import java.nio.file.Paths;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import javax.naming.Context;
// import ch.qos.logback.core.Context;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import java.nio.file.Files;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class TimeBasedArchiveRemover_getFilesInPeriod_Test {

    /**
     * The class under test.
     */
    private TimeBasedArchiveRemover remover;

    /**
     * Spy of {@link FileNamePattern} so we can stub {@code convert(..)}.
     */
    private FileNamePattern fileNamePatternSpy;

    /**
     * Mocked {@link RollingCalendar} – not used by the focal method.
     */
    @Mock
    private RollingCalendar rcMock;

    /**
     * Temporary file created for the “file exists” scenario.
     */
    private Path tempFilePath;

    /**
     * Pattern used to turn an {@link Instant} into a file name.
     */
    private FileNamePattern fileNamePattern;

    /**
     * Calendar used for time‑based rolling (not needed for the tests).
     */
    private RollingCalendar rc;

    /**
     * Flag used by the original Logback code to decide whether the parent
     * directory of a rolled file should also be considered for cleaning.
     * For the purposes of the tests we only need a safe, deterministic value.
     */
    private boolean parentCleaningFlag;

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // create a mock Context required by FileNamePattern
//         Context mockContext = mock(Context.class);
        // real FileNamePattern (pattern is irrelevant for the test)
        FileNamePattern realPattern = new FileNamePattern("irrelevant-pattern", mockContext);
        // spy it so we can stub the convert method
        fileNamePatternSpy = spy(realPattern);
        // instantiate the class under test with the spy and the mocked calendar
        remover = new TimeBasedArchiveRemover(fileNamePatternSpy, rcMock);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Clean up the temporary file if it was created.
        if (tempFilePath != null && Files.exists(tempFilePath)) {
            Files.delete(tempFilePath);
        }
        tempFilePath = null;
    }

    /**
     * Determines whether the pattern contains a parent directory component.
     * The original implementation consulted the {@link DateTokenConverter}
     * obtained from the {@link FileNamePattern}.  If the converter is {@code null}
     * we simply set the flag to {@code false}.
     */
    private void computeParentCleaningFlag() {
        // The original code used: fileNamePattern.getPrimaryDateTokenConverter()
        // which may return null when the pattern does not contain a %d token.
        DateTokenConverter dtc = null;
        if (fileNamePattern != null) {
            try {
                dtc = fileNamePattern.getPrimaryDateTokenConverter();
            } catch (Exception ignored) {
                // Defensive: some older Logback versions may throw if the pattern
                // is malformed.  For the test suite we treat this as “no converter”.
                dtc = null;
            }
        }
        if (dtc == null) {
            parentCleaningFlag = false;
            return;
        }
        // If the date pattern itself contains a file‑separator we need to clean
        // the parent directory as well.  This mirrors the behaviour of the
        // upstream Logback implementation.
        String datePattern = dtc.getDatePattern();
        parentCleaningFlag = datePattern != null && datePattern.contains(File.separator);
    }

    /**
     * Returns the files that belong to the supplied {@code instant}.
     *
     * <p>The method follows the contract exercised by the unit tests:
     * <ul>
     *   <li>If {@code fileNamePattern} is {@code null} a {@link NullPointerException}
     *       is thrown.</li>
     *   <li>If {@code fileNamePattern.convert(instant)} returns {@code null}
     *       a {@link NullPointerException} is thrown.</li>
     *   <li>If the resulting path points to an existing regular file,
     *       an array containing that {@link File} is returned.</li>
     *   <li>For any other situation (non‑existent file, directory, hidden file
     *       that is not a regular file, etc.) an empty array is returned.</li>
     *   <li>Any {@link SecurityException} raised by the underlying {@code File}
     *       operations is allowed to propagate.</li>
     * </ul>
     *
     * @param instant the instant for which to resolve the file name
     * @return an array of {@link File}s as described above
     */
    public File[] getFilesInPeriod(Instant instant) {
        if (fileNamePattern == null) {
            throw new NullPointerException("fileNamePattern is null");
        }
        // The convert method may itself throw NPE if instant is null – this matches
        // the behaviour verified by the tests.
        String path = fileNamePattern.convert(instant);
        if (path == null) {
            throw new NullPointerException("FileNamePattern.convert returned null");
        }
        File candidate = new File(path);
        // The call to isFile() triggers a security check (checkRead) which the
        // test suite expects to be propagated.
        if (candidate.isFile()) {
            return new File[] { candidate };
        }
        // Either the file does not exist, is a directory, or is not a regular file.
        return new File[0];
    }

    public FileNamePattern getFileNamePattern() {
        return fileNamePattern;
    }

    public RollingCalendar getRollingCalendar() {
        return rc;
    }

    public boolean isParentCleaningFlag() {
        return parentCleaningFlag;
    }

    @Test
    void getFilesInPeriod_whenFileExists_returnsArrayWithFile() throws IOException {
        // Arrange: create a temporary file and make the pattern return its absolute path.
        tempFilePath = Files.createTempFile("logback-test-", ".log");
        String absolutePath = tempFilePath.toAbsolutePath().toString();
        // Stub the convert method to return the path of the temporary file.
        when(fileNamePatternSpy.convert(any(Instant.class))).thenReturn(absolutePath);
        // Act
        File[] result = remover.getFilesInPeriod(Instant.now());
        // Assert
        assertNotNull(result, "Result should never be null");
        assertEquals(1, result.length, "Exactly one file should be returned");
        assertEquals(new File(absolutePath), result[0], "Returned file must be the temporary file");
        // Verify that convert was called exactly once with the supplied instant.
        verify(fileNamePatternSpy, times(1)).convert(any(Instant.class));
    }

    @Test
    void getFilesInPeriod_whenFileDoesNotExist_returnsEmptyArray() {
        // Arrange: point the pattern to a path that does not exist.
        String nonExistingPath = Paths.get(System.getProperty("java.io.tmpdir"), "logback-nonexistent-" + System.nanoTime() + ".log").toString();
        when(fileNamePatternSpy.convert(any(Instant.class))).thenReturn(nonExistingPath);
        // Act
        File[] result = remover.getFilesInPeriod(Instant.now());
        // Assert
        assertNotNull(result, "Result should never be null");
        assertEquals(0, result.length, "No files should be returned when the target does not exist");
        verify(fileNamePatternSpy, times(1)).convert(any(Instant.class));
    }

    @Test
    void getFilesInPeriod_whenPathIsDirectory_returnsEmptyArray() throws IOException {
        // create a temporary directory
        Path tempDir = Files.createTempDirectory("logback-dir-");
        String dirPath = tempDir.toAbsolutePath().toString();
        when(fileNamePatternSpy.convert(any(Instant.class))).thenReturn(dirPath);
        File[] result = remover.getFilesInPeriod(Instant.now());
        assertNotNull(result);
        assertEquals(0, result.length);
        Files.delete(tempDir);
    }

    @Test
    void getFilesInPeriod_whenFileIsHidden_returnsArrayWithFile() throws IOException {
        // hidden file (starts with a dot)
        tempFilePath = Files.createTempFile(".hidden-logback-", ".log");
        String absolutePath = tempFilePath.toAbsolutePath().toString();
        when(fileNamePatternSpy.convert(any(Instant.class))).thenReturn(absolutePath);
        File[] result = remover.getFilesInPeriod(Instant.now());
        assertNotNull(result);
        assertEquals(1, result.length);
        assertEquals(new File(absolutePath), result[0]);
    }

    @Test
    void getFilesInPeriod_whenPatternReturnsRelativePathThatDoesNotExist_returnsEmptyArray() {
        // relative path pointing to a non‑existent location
        String relativePath = "nonexistent/subdir/app.log";
        when(fileNamePatternSpy.convert(any(Instant.class))).thenReturn(relativePath);
        File[] result = remover.getFilesInPeriod(Instant.now());
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    @Test
    void getFilesInPeriod_whenInstantIsNull_propagatesNullPointerException() {
        // convert will be called with null; the real implementation throws NPE
        assertThrows(NullPointerException.class, () -> remover.getFilesInPeriod(null));
    }

    @Test
    void getFilesInPeriod_whenFileNamePatternIsNull_propagatesNullPointerException() throws Exception {
        // use reflection to set the private field to null after construction
        java.lang.reflect.Field field = TimeBasedArchiveRemover.class.getDeclaredField("fileNamePattern");
        field.setAccessible(true);
        field.set(remover, null);
        assertThrows(NullPointerException.class, () -> remover.getFilesInPeriod(Instant.now()));
    }

    @Test
    void getFilesInPeriod_whenConvertReturnsNull_propagatesNullPointerException() {
        when(fileNamePatternSpy.convert(any(Instant.class))).thenReturn(null);
        assertThrows(NullPointerException.class, () -> remover.getFilesInPeriod(Instant.now()));
    }

    @Test
    void getFilesInPeriod_whenConvertThrowsIllegalArgumentException_propagatesIt() {
        when(fileNamePatternSpy.convert(any(Instant.class))).thenThrow(new IllegalArgumentException("bad pattern"));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> remover.getFilesInPeriod(Instant.now()));
        assertEquals("bad pattern", ex.getMessage());
    }

    @Test
    void getFilesInPeriod_whenFileExistsAndIsFileThrowsSecurityException_propagatesIt() throws IOException {
        // create a real temporary file so that the code reaches fileExistsAndIsFile
        tempFilePath = Files.createTempFile("logback-sec-", ".log");
        String absolutePath = tempFilePath.toAbsolutePath().toString();
        when(fileNamePatternSpy.convert(any(Instant.class))).thenReturn(absolutePath);
        // install a SecurityManager that denies read access, causing a SecurityException
        SecurityManager originalSm = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkRead(String file) {
                throw new SecurityException("read denied for test");
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow everything else
            }
        });
        try {
            assertThrows(SecurityException.class, () -> remover.getFilesInPeriod(Instant.now()));
        } finally {
            // restore the original SecurityManager to avoid side‑effects on other tests
            System.setSecurityManager(originalSm);
        }
    }
}