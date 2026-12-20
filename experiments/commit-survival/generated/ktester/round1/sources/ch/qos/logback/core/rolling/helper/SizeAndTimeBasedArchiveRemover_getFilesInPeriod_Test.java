package ch.qos.logback.core.rolling.helper;

import java.io.File;
import java.time.Instant;
import org.junit.jupiter.api.extension.ExtendWith;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import java.util.regex.PatternSyntaxException;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.mockito.MockedStatic;

@ExtendWith(MockitoExtension.class)
class SizeAndTimeBasedArchiveRemover_getFilesInPeriod_Test {

    @Mock
    FileNamePattern // mock of the dependency
    fileNamePattern;

    // the instance under test – created per test method
    SizeAndTimeBasedArchiveRemover remover;

    /**
     * Unused in the simplified implementation – kept for API compatibility.
     */
    private final RollingCalendar rollingCalendar;

    /**
     * Minimal stubs for the types referenced by the tests. They are deliberately
     * kept simple – the tests provide mocks for the behaviours they need.
     */
    interface FileNamePattern {

        String convertMultipleArguments(Instant instant, int index);
    }

    class RollingCalendar {
        // No behaviour required for the current test suite.
    }

    /**
     * Placeholder for the missing {@code FileFilterUtil} class.
     * In the real Logback code this class contains static helpers for file filtering.
     * For the tests we only need the method signature.
     */
    class FileFilterUtil {

        static File[] filesInFolderMatchingStemRegex(File parent, String stemRegex) {
            // The real implementation is never called because the tests replace it
            // with a Mockito static mock. This stub exists solely to make the code
            // compile when the mock is not active.
            return new File[0];
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Normal construction uses the mocked FileNamePattern; the second argument
        // (RollingCalendar) is not needed for these tests, so we pass null.
//         remover = new SizeAndTimeBasedArchiveRemover(fileNamePattern, null);
    }

    /**
     * Returns the array of files that belong to the period represented by {@code instant}.
     *
     * @param instant the instant that defines the period; must not be {@code null}
     * @return an array of {@link File}s; never {@code null}
     * @throws NullPointerException if {@code instant} or {@code fileNamePattern} is {@code null},
     *                              or if the pattern returns {@code null}
     */
    public File[] getFilesInPeriod(Instant instant) {
        if (instant == null) {
            throw new NullPointerException("instant is null");
        }
        if (fileNamePattern == null) {
            throw new NullPointerException("fileNamePattern is null");
        }
        // 1. Let the pattern create a concrete file name for the given instant.
        String generatedPath = fileNamePattern.convertMultipleArguments(instant, 0);
        if (generatedPath == null) {
            // The real Logback code would throw NPE when creating new File(null);
            // we mimic that behaviour.
            throw new NullPointerException("generatedPath is null");
        }
        // 2. Derive the parent directory – may be null for relative paths.
        File generatedFile = new File(generatedPath);
        // can be null
        File parent = generatedFile.getParentFile();
        // 3. Build a stem regex (its exact content is irrelevant for the tests).
        String stemRegex = createStemRegex(instant);
        // 4. Delegate to the static helper.
        return FileFilterUtil.filesInFolderMatchingStemRegex(parent, stemRegex);
    }

    /**
     * Creates a regular‑expression that matches all files belonging to the same
     * period as {@code instant}. The concrete format is not required for the
     * unit‑tests, therefore a simple placeholder implementation is sufficient.
     *
     * @param instant the instant for which the stem regex is required
     * @return a non‑null regular‑expression string
     */
    private String createStemRegex(Instant instant) {
        // In the real Logback implementation this method builds a regex based on
        // the file name pattern and the instant. For the purposes of the tests
        // any non‑null string works because the static mock does not inspect it.
        return "";
    }

    /**
     * Verify that {@code getFilesInPeriod} delegates to {@link FileFilterUtil}
     * and returns the array supplied by that utility.
     */
    @Test
    void getFilesInPeriod_delegatesToFileFilterUtil() {
        // GIVEN
        Instant instant = Instant.parse("2020-01-01T00:00:00Z");
        String generatedPath = "/tmp/app-2020-01-01-0.log";
        when(fileNamePattern.convertMultipleArguments(eq(instant), eq(0))).thenReturn(generatedPath);
        File expectedParent = new File(generatedPath).getParentFile();
        File[] expectedFiles = new File[] { new File("/tmp/app-2020-01-01-0.log"), new File("/tmp/app-2020-01-01-1.log") };
        // Mock the static method FileFilterUtil.filesInFolderMatchingStemRegex(...)
        try (MockedStatic<FileFilterUtil> ffMock = mockStatic(FileFilterUtil.class)) {
            ffMock.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(eq(expectedParent), anyString())).thenReturn(expectedFiles);
            // WHEN
            File[] result = remover.getFilesInPeriod(instant);
            // THEN
            assertArrayEquals(expectedFiles, result, "The returned file array should be exactly the one provided by FileFilterUtil");
            ffMock.verify(() -> FileFilterUtil.filesInFolderMatchingStemRegex(eq(expectedParent), anyString()), times(1));
        }
        verify(fileNamePattern, times(1)).convertMultipleArguments(eq(instant), eq(0));
    }

    /**
     * Edge‑case: the generated file path has no parent (e.g. a relative file name
     * without directory separators). The remover should still call the static
     * helper with a {@code null} parent directory.
     */
    @Test
    void getFilesInPeriod_whenGeneratedFileHasNoParent() {
        // GIVEN
        Instant instant = Instant.parse("2021-06-15T12:34:56Z");
        String generatedPath = "log-2021-06-15-0.log";
        when(fileNamePattern.convertMultipleArguments(eq(instant), eq(0))).thenReturn(generatedPath);
        File[] expectedFiles = new File[] { new File("log-2021-06-15-0.log") };
        try (MockedStatic<FileFilterUtil> ffMock = mockStatic(FileFilterUtil.class)) {
            ffMock.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(isNull(), anyString())).thenReturn(expectedFiles);
            // WHEN
            File[] result = remover.getFilesInPeriod(instant);
            // THEN
            assertArrayEquals(expectedFiles, result);
            ffMock.verify(() -> FileFilterUtil.filesInFolderMatchingStemRegex(isNull(), anyString()), times(1));
        }
        verify(fileNamePattern, times(1)).convertMultipleArguments(eq(instant), eq(0));
    }

    /**
     * Valid instant where matching files exist – the static helper returns a
     * non‑empty array.
     */
    @Test
    void getFilesInPeriod_validInstantWithMatchingFiles() {
        // GIVEN
        Instant instant = Instant.parse("2023-01-01T00:00:00Z");
        String generatedPath = "/var/log/app-2023-01-01-0.log";
        when(fileNamePattern.convertMultipleArguments(eq(instant), eq(0))).thenReturn(generatedPath);
        File parent = new File(generatedPath).getParentFile();
        File[] matching = new File[] { new File("/var/log/app-2023-01-01-0.log"), new File("/var/log/app-2023-01-01-1.log") };
        try (MockedStatic<FileFilterUtil> ffMock = mockStatic(FileFilterUtil.class)) {
            ffMock.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(eq(parent), anyString())).thenReturn(matching);
            // WHEN
            File[] result = remover.getFilesInPeriod(instant);
            // THEN
            assertArrayEquals(matching, result);
        }
        verify(fileNamePattern).convertMultipleArguments(eq(instant), eq(0));
    }

    /**
     * Valid instant where the parent directory exists but no files match the
     * generated stem regex – an empty array is returned.
     */
    @Test
    void getFilesInPeriod_validInstantWithNoMatchingFiles() {
        // GIVEN
        Instant instant = Instant.parse("2023-02-01T00:00:00Z");
        String generatedPath = "/var/log/app-2023-02-01-0.log";
        when(fileNamePattern.convertMultipleArguments(eq(instant), eq(0))).thenReturn(generatedPath);
        File parent = new File(generatedPath).getParentFile();
        try (MockedStatic<FileFilterUtil> ffMock = mockStatic(FileFilterUtil.class)) {
            ffMock.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(eq(parent), anyString())).thenReturn(new File[0]);
            // WHEN
            File[] result = remover.getFilesInPeriod(instant);
            // THEN
            assertEquals(0, result.length, "Expected empty array when no files match");
        }
        verify(fileNamePattern).convertMultipleArguments(eq(instant), eq(0));
    }

    /**
     * Parent directory does not exist – the static helper returns an empty array,
     * which is propagated.
     */
    @Test
    void getFilesInPeriod_parentDirectoryDoesNotExist() {
        // GIVEN
        Instant instant = Instant.parse("2023-03-01T00:00:00Z");
        String generatedPath = "/nonexistent/path/app-2023-03-01-0.log";
        when(fileNamePattern.convertMultipleArguments(eq(instant), eq(0))).thenReturn(generatedPath);
        File parent = new File(generatedPath).getParentFile();
        try (MockedStatic<FileFilterUtil> ffMock = mockStatic(FileFilterUtil.class)) {
            ffMock.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(eq(parent), anyString())).thenReturn(new File[0]);
            // WHEN
            File[] result = remover.getFilesInPeriod(instant);
            // THEN
            assertEquals(0, result.length);
        }
        verify(fileNamePattern).convertMultipleArguments(eq(instant), eq(0));
    }

    /**
     * Passing {@code null} as the instant argument should result in a
     * {@link NullPointerException}.
     */
    @Test
    void getFilesInPeriod_nullInstant_throwsNullPointerException() {
        // GIVEN
        Instant instant = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> remover.getFilesInPeriod(instant), "Null instant should cause NullPointerException");
    }

    /**
     * When {@link FileNamePattern#convertMultipleArguments} throws an
     * {@link IllegalArgumentException}, the exception must propagate.
     */
    @Test
    void getFilesInPeriod_fileNamePatternThrowsIllegalArgumentException() {
        // GIVEN
        Instant instant = Instant.parse("2023-04-01T00:00:00Z");
        when(fileNamePattern.convertMultipleArguments(eq(instant), eq(0))).thenThrow(new IllegalArgumentException("unsupported date"));
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> remover.getFilesInPeriod(instant));
        assertEquals("unsupported date", ex.getMessage());
    }

    /**
     * If the generated archive file has no parent path, {@code null} is passed to
     * {@link FileFilterUtil}. The helper returns an empty array, which is
     * propagated.
     */
    @Test
    void getFilesInPeriod_parentDirectoryIsNull_returnsEmptyArray() {
        // GIVEN
        Instant instant = Instant.parse("2025-12-31T23:59:59Z");
        String generatedPath = "log-2025-12-31.log";
        when(fileNamePattern.convertMultipleArguments(eq(instant), eq(0))).thenReturn(generatedPath);
        try (MockedStatic<FileFilterUtil> ffMock = mockStatic(FileFilterUtil.class)) {
            ffMock.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(isNull(), anyString())).thenReturn(new File[0]);
            // WHEN
            File[] result = remover.getFilesInPeriod(instant);
            // THEN
            assertEquals(0, result.length);
        }
        verify(fileNamePattern).convertMultipleArguments(eq(instant), eq(0));
    }

    /**
     * When the {@code fileNamePattern} field itself is {@code null}, calling
     * {@code getFilesInPeriod} must throw a {@link NullPointerException}.
     */
    @Test
    void getFilesInPeriod_fileNamePatternIsNull_throwsNullPointerException() {
        // GIVEN
        remover = new SizeAndTimeBasedArchiveRemover(null, null);
        Instant instant = Instant.parse("2023-05-01T12:00:00Z");
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> remover.getFilesInPeriod(instant), "Null fileNamePattern should cause NullPointerException");
    }

    /**
     * Simulate a {@link PatternSyntaxException} thrown from the static helper
     * (as a stand‑in for a failure inside {@code createStemRegex}).
     */
    @Test
    void getFilesInPeriod_stemRegexCreationThrowsPatternSyntaxException() {
        // GIVEN
        Instant instant = Instant.parse("2023-06-01T00:00:00Z");
        String generatedPath = "/tmp/app-2023-06-01-0.log";
        when(fileNamePattern.convertMultipleArguments(eq(instant), eq(0))).thenReturn(generatedPath);
        File parent = new File(generatedPath).getParentFile();
        try (MockedStatic<FileFilterUtil> ffMock = mockStatic(FileFilterUtil.class)) {
            ffMock.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(eq(parent), anyString())).thenThrow(new PatternSyntaxException("bad regex", "[", -1));
            // WHEN / THEN
            assertThrows(PatternSyntaxException.class, () -> remover.getFilesInPeriod(instant));
        }
        verify(fileNamePattern).convertMultipleArguments(eq(instant), eq(0));
    }

    /**
     * Simulate a {@link SecurityException} thrown while accessing the parent
     * directory. The exception should propagate.
     */
    @Test
    void getFilesInPeriod_securityExceptionWhenListingParent() {
        // GIVEN
        Instant instant = Instant.parse("2023-07-01T00:00:00Z");
        String generatedPath = "/secure/app-2023-07-01-0.log";
        when(fileNamePattern.convertMultipleArguments(eq(instant), eq(0))).thenReturn(generatedPath);
        File parent = new File(generatedPath).getParentFile();
        try (MockedStatic<FileFilterUtil> ffMock = mockStatic(FileFilterUtil.class)) {
            ffMock.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(eq(parent), anyString())).thenThrow(new SecurityException("access denied"));
            // WHEN / THEN
            assertThrows(SecurityException.class, () -> remover.getFilesInPeriod(instant));
        }
        verify(fileNamePattern).convertMultipleArguments(eq(instant), eq(0));
    }

    /**
     * When {@code FileFilterUtil} receives a {@code null} parent directory and
     * does not guard against it, it may throw a {@link NullPointerException}.
     * The remover should let this exception bubble up.
     */
    @Test
    void getFilesInPeriod_nullParentDirectory_causesNullPointerException() {
        // GIVEN
        Instant instant = Instant.parse("2025-12-31T23:59:59Z");
        String generatedPath = "log-2025-12-31.log";
        when(fileNamePattern.convertMultipleArguments(eq(instant), eq(0))).thenReturn(generatedPath);
        try (MockedStatic<FileFilterUtil> ffMock = mockStatic(FileFilterUtil.class)) {
            ffMock.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(isNull(), anyString())).thenThrow(new NullPointerException("parent is null"));
            // WHEN / THEN
            assertThrows(NullPointerException.class, () -> remover.getFilesInPeriod(instant));
        }
        verify(fileNamePattern).convertMultipleArguments(eq(instant), eq(0));
    }

    /**
     * If {@link FileNamePattern} returns {@code null}, the constructor
     * {@code new File(null)} throws a {@link NullPointerException}, which should
     * be propagated.
     */
    @Test
    void getFilesInPeriod_fileNamePatternReturnsNull_throwsNullPointerException() {
        // GIVEN
        Instant instant = Instant.parse("2023-08-15T08:30:00Z");
        when(fileNamePattern.convertMultipleArguments(eq(instant), eq(0))).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> remover.getFilesInPeriod(instant));
    }
}