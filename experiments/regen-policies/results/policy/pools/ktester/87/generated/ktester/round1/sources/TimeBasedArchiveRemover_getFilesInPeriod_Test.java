package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.Context;
import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;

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

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // create a mock Context required by FileNamePattern
        Context mockContext = mock(Context.class);
        // real FileNamePattern (pattern is irrelevant for the test)
        FileNamePattern realPattern = new FileNamePattern("irrelevant-pattern", mockContext);
        // spy it so we can stub the convert method
        fileNamePatternSpy = Mockito.spy(realPattern);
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
