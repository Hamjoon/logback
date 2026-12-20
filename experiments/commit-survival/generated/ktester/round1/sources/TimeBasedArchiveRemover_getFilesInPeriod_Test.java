package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import java.security.Permission;

@ExtendWith(MockitoExtension.class)
class TimeBasedArchiveRemover_getFilesInPeriod_Test {

    /**
     * Mocked collaborators required by the constructor.
     */
    @Mock
    FileNamePattern mockPattern;

    @Mock
    RollingCalendar mockRc;

    /**
     * Instance under test (a test‑specific subclass).
     */
    TimeBasedArchiveRemover remover;

    /**
     * Temporary file created for the positive test case.
     */
    Path tempFilePath;

    /* --------------------------------------------------------------------- */
    static class TestableTimeBasedArchiveRemover extends TimeBasedArchiveRemover {

        TestableTimeBasedArchiveRemover(FileNamePattern fileNamePattern, RollingCalendar rc) {
            super(fileNamePattern, rc);
        }

        @Override
        boolean computeParentCleaningFlag(FileNamePattern fileNamePattern) {
            // For the purpose of these tests the flag value is irrelevant.
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create the testable instance with the mocked collaborators.
        remover = new TestableTimeBasedArchiveRemover(mockPattern, mockRc);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Clean up the temporary file if it was created.
        if (tempFilePath != null && Files.exists(tempFilePath)) {
            Files.delete(tempFilePath);
            tempFilePath = null;
        }
    }

    @Test
    void getFilesInPeriod_whenFileExists_returnsArrayWithFile() throws Exception {
        // Arrange ------------------------------------------------------------
        // Create a real temporary file on the filesystem.
        tempFilePath = Files.createTempFile("logback-test-", ".log");
        File expectedFile = tempFilePath.toFile();
        // Stub the pattern to return the absolute path of the temporary file.
        when(mockPattern.convert(any(Instant.class))).thenReturn(expectedFile.getAbsolutePath());
        Instant anyInstant = Instant.now();
        // Act ----------------------------------------------------------------
        File[] result = remover.getFilesInPeriod(anyInstant);
        // Assert -------------------------------------------------------------
        assertNotNull(result, "Result must not be null");
        assertEquals(1, result.length, "Exactly one file should be returned");
        assertEquals(expectedFile, result[0], "Returned file should be the temporary file");
    }

    @Test
    void getFilesInPeriod_whenFileDoesNotExist_returnsEmptyArray() {
        // Arrange ------------------------------------------------------------
        // Choose a path that does not exist (no file is created).
        Path nonExistingPath = Path.of(System.getProperty("java.io.tmpdir"), "logback-nonexistent-" + System.nanoTime() + ".log");
        File nonExistingFile = nonExistingPath.toFile();
        // Ensure the file truly does not exist.
        assertFalse(nonExistingFile.exists(), "Pre‑condition: file must not exist");
        // Stub the pattern to return this non‑existent path.
        when(mockPattern.convert(any(Instant.class))).thenReturn(nonExistingFile.getAbsolutePath());
        Instant anyInstant = Instant.now();
        // Act ----------------------------------------------------------------
        File[] result = remover.getFilesInPeriod(anyInstant);
        // Assert -------------------------------------------------------------
        assertNotNull(result, "Result must not be null");
        assertEquals(0, result.length, "Result should be an empty array when the file does not exist");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getFilesInPeriod_whenPathIsDirectory_returnsEmptyArray() throws Exception {
        // Arrange ------------------------------------------------------------
        Path tempDir = Files.createTempDirectory("logback-dir-");
        File dirFile = tempDir.toFile();
        when(mockPattern.convert(any(Instant.class))).thenReturn(dirFile.getAbsolutePath());
        Instant anyInstant = Instant.now();
        // Act ----------------------------------------------------------------
        File[] result = remover.getFilesInPeriod(anyInstant);
        // Assert -------------------------------------------------------------
        assertNotNull(result, "Result must not be null");
        assertEquals(0, result.length, "Directory is not a regular file, so array must be empty");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getFilesInPeriod_whenInstantIsNull_throwsNullPointerException() {
        // Arrange ------------------------------------------------------------
        when(mockPattern.convert(null)).thenThrow(new NullPointerException("instant is null"));
        // Act & Assert -------------------------------------------------------
        assertThrows(NullPointerException.class, () -> remover.getFilesInPeriod(null), "Passing null Instant should result in NullPointerException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getFilesInPeriod_whenFileNamePatternIsNull_throwsNullPointerException() {
        // Arrange ------------------------------------------------------------
        // Create a remover whose fileNamePattern field is null.
        remover = new TestableTimeBasedArchiveRemover(null, mockRc);
        Instant anyInstant = Instant.now();
        // Act & Assert -------------------------------------------------------
        assertThrows(NullPointerException.class, () -> remover.getFilesInPeriod(anyInstant), "If fileNamePattern is null, a NullPointerException should be thrown");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getFilesInPeriod_whenConvertReturnsNull_throwsNullPointerException() {
        // Arrange ------------------------------------------------------------
        when(mockPattern.convert(any(Instant.class))).thenReturn(null);
        Instant anyInstant = Instant.now();
        // Act & Assert -------------------------------------------------------
        assertThrows(NullPointerException.class, () -> remover.getFilesInPeriod(anyInstant), "convert() returning null should cause NullPointerException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getFilesInPeriod_whenConvertThrowsIllegalArgumentException_propagates() {
        // Arrange ------------------------------------------------------------
        when(mockPattern.convert(any(Instant.class))).thenThrow(new IllegalArgumentException("bad instant"));
        Instant anyInstant = Instant.now();
        // Act & Assert -------------------------------------------------------
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> remover.getFilesInPeriod(anyInstant), "Exception from convert() should propagate");
        assertEquals("bad instant", ex.getMessage());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getFilesInPeriod_whenSecurityManagerDeniesRead_throwsSecurityException() throws Exception {
        // Arrange ------------------------------------------------------------
        // Create a temporary file – the existence check will be blocked.
        tempFilePath = Files.createTempFile("logback-sec-", ".log");
        File file = tempFilePath.toFile();
        when(mockPattern.convert(any(Instant.class))).thenReturn(file.getAbsolutePath());
        // Install a restrictive SecurityManager that denies read access.
        SecurityManager originalSm = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkRead(String file) {
                throw new SecurityException("Read access denied for testing");
            }

            @Override
            public void checkPermission(Permission perm) {
                // Allow everything else.
            }
        });
        try {
            // Act & Assert ---------------------------------------------------
            assertThrows(SecurityException.class, () -> remover.getFilesInPeriod(Instant.now()), "SecurityException should propagate when file existence check is denied");
        } finally {
            // Restore the original SecurityManager to avoid side effects.
            System.setSecurityManager(originalSm);
        }
    }
}
