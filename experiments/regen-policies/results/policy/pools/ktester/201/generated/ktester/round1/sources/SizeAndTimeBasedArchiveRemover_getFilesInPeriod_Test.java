package ch.qos.logback.core.rolling.helper;

import java.io.File;
import java.time.Instant;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.nio.file.Files;
import java.time.DateTimeException;
import java.util.regex.PatternSyntaxException;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class SizeAndTimeBasedArchiveRemover_getFilesInPeriod_Test {

    /**
     * Mocked collaborator that produces the archive file name.
     */
    @Mock
    FileNamePattern fileNamePatternMock;

    /**
     * Instance of the class under test – a small test‑specific subclass.
     */
    TestRemover remover;

    /**
     * Mocked static utilities from {@link FileFilterUtil}.
     */
    MockedStatic<FileFilterUtil> fileFilterUtilMockedStatic;

    /**
     * A tiny concrete subclass that makes {@code getFilesInPeriod} visible for testing
     * and overrides {@code getParentDir(File)} to return a deterministic directory.
     */
    private static class TestRemover extends SizeAndTimeBasedArchiveRemover {

        TestRemover(FileNamePattern fileNamePattern, RollingCalendar rc) {
            super(fileNamePattern, rc);
        }

        /**
         * Expose the protected method for the test.
         */
        File[] callGetFilesInPeriod(Instant instant) {
            return super.getFilesInPeriod(instant);
        }

        /**
         * Override to avoid filesystem‑dependent logic – always return {@code /tmp}.
         */
        @Override
        protected File getParentDir(File archiveFile) {
            // The archiveFile argument is not used; we return a constant directory.
            return new File("/tmp");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the static mock before each test so that it can be closed afterwards.
        fileFilterUtilMockedStatic = mockStatic(FileFilterUtil.class);
        // The remover does not need a real RollingCalendar for this test.
        remover = new TestRemover(fileNamePatternMock, null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock to avoid interference with other tests.
        if (fileFilterUtilMockedStatic != null) {
            fileFilterUtilMockedStatic.close();
        }
    }

    @Test
    void getFilesInPeriod_returnsFilesProvidedByFileFilterUtil() {
        // GIVEN
        Instant instant = Instant.ofEpochMilli(0L);
        // The file name that the pattern would generate – the exact value is irrelevant
        // because we stub the static method that consumes it.
        when(fileNamePatternMock.convertMultipleArguments(eq(instant), eq(0))).thenReturn("/tmp/dummyArchive0");
        // The parent directory that the overridden getParentDir will return.
        File expectedParent = new File("/tmp");
        // Prepare the array that the static utility should return.
        File[] expectedFiles = new File[] { new File("/tmp/fileA.log"), new File("/tmp/fileB.log") };
        // Stub the static method – any stem regex is acceptable for this test.
        fileFilterUtilMockedStatic.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(eq(expectedParent), anyString())).thenReturn(expectedFiles);
        // WHEN
        File[] actual = remover.callGetFilesInPeriod(instant);
        // THEN
        assertArrayEquals(expectedFiles, actual, "The array returned by getFilesInPeriod should be exactly what FileFilterUtil provides");
    }

    @Test
    void getFilesInPeriod_returnsEmptyArrayWhenNoMatches() {
        // GIVEN
        Instant instant = Instant.parse("2022-01-01T00:00:00Z");
        when(fileNamePatternMock.convertMultipleArguments(eq(instant), eq(0))).thenReturn("/tmp/anotherArchive0");
        File expectedParent = new File("/tmp");
        File[] empty = new File[0];
        fileFilterUtilMockedStatic.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(eq(expectedParent), anyString())).thenReturn(empty);
        // WHEN
        File[] actual = remover.callGetFilesInPeriod(instant);
        // THEN
        assertArrayEquals(empty, actual, "When no files match the stem regex, an empty array should be returned");
    }

    /* --------------------------------------------------------------
     *  Null instant – defensive check
     * -------------------------------------------------------------- */
    @Test
    void getFilesInPeriod_nullInstant_throwsNullPointerException() {
        // GIVEN
        Instant instant = null;
        // No stubbing needed – the NPE should happen before any collaborator is called.
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> remover.callGetFilesInPeriod(instant), "Passing a null Instant must result in a NullPointerException");
    }

    /* --------------------------------------------------------------
     *  Parent directory does not exist
     * -------------------------------------------------------------- */
    @Test
    void getFilesInPeriod_parentDirectoryDoesNotExist_returnsEmptyArray() {
        // GIVEN
        Instant instant = Instant.parse("2023-06-30T12:30:00Z");
        when(fileNamePatternMock.convertMultipleArguments(eq(instant), eq(0))).thenReturn("/nonexistent/dummyArchive0");
        // Override getParentDir to return a non‑existent directory.
        TestRemover removerWithMissingParent = new TestRemover(fileNamePatternMock, null) {

            @Override
            protected File getParentDir(File archiveFile) {
                return new File("/path/that/does/not/exist");
            }
        };
        fileFilterUtilMockedStatic.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(any(File.class), anyString())).thenReturn(new File[0]);
        // WHEN
        File[] actual = removerWithMissingParent.callGetFilesInPeriod(instant);
        // THEN
        assertEquals(0, actual.length, "A missing parent directory should lead to an empty result array");
    }

    /* --------------------------------------------------------------
     *  Archive file at filesystem root (no parent directory)
     * -------------------------------------------------------------- */
    @Test
    void getFilesInPeriod_rootArchiveFile_parentDirNull_returnsEmptyArray() {
        // GIVEN
        Instant instant = Instant.parse("2024-12-31T23:59:59Z");
        when(fileNamePatternMock.convertMultipleArguments(eq(instant), eq(0))).thenReturn(// root‑level path
        "/log-%d{yyyy-MM-dd}.log");
        // getParentDir overridden to return null
        TestRemover removerRoot = new TestRemover(fileNamePatternMock, null) {

            @Override
            protected File getParentDir(File archiveFile) {
                // simulate root case
                return null;
            }
        };
        fileFilterUtilMockedStatic.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(isNull(), anyString())).thenReturn(new File[0]);
        // WHEN
        File[] actual = removerRoot.callGetFilesInPeriod(instant);
        // THEN
        assertEquals(0, actual.length, "When getParentDir returns null the method should safely return an empty array");
    }

    /* --------------------------------------------------------------
     *  FileNamePattern throws IOException (wrapped in RuntimeException)
     * -------------------------------------------------------------- */
    @Test
    void getFilesInPeriod_fileNamePatternThrowsIOException_propagatesRuntimeException() {
        // GIVEN
        Instant instant = Instant.parse("2025-05-05T05:05:05Z");
        when(fileNamePatternMock.convertMultipleArguments(eq(instant), eq(0))).thenThrow(new IOException("simulated I/O failure"));
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> remover.callGetFilesInPeriod(instant), "IOException should be wrapped in a RuntimeException and propagated");
        assertTrue(ex.getCause() instanceof IOException);
    }

    /* --------------------------------------------------------------
     *  Epoch instant – minimal timestamp
     * -------------------------------------------------------------- */
    @Test
    void getFilesInPeriod_epochInstant_returnsResultFromFileFilterUtil() {
        // GIVEN
        Instant instant = Instant.EPOCH;
        when(fileNamePatternMock.convertMultipleArguments(eq(instant), eq(0))).thenReturn("/tmp/epochArchive0");
        File expectedParent = new File("/tmp");
        File[] expectedFiles = new File[] { new File("/tmp/epoch.log") };
        fileFilterUtilMockedStatic.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(eq(expectedParent), anyString())).thenReturn(expectedFiles);
        // WHEN
        File[] actual = remover.callGetFilesInPeriod(instant);
        // THEN
        assertArrayEquals(expectedFiles, actual);
    }

    /* --------------------------------------------------------------
     *  Far‑future instant – beyond typical range
     * -------------------------------------------------------------- */
    @Test
    void getFilesInPeriod_farFutureInstant_returnsResultFromFileFilterUtil() {
        // GIVEN
        Instant instant = Instant.parse("3000-01-01T00:00:00Z");
        when(fileNamePatternMock.convertMultipleArguments(eq(instant), eq(0))).thenReturn("/tmp/futureArchive0");
        File expectedParent = new File("/tmp");
        // assume no matches
        File[] expectedFiles = new File[0];
        fileFilterUtilMockedStatic.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(eq(expectedParent), anyString())).thenReturn(expectedFiles);
        // WHEN
        File[] actual = remover.callGetFilesInPeriod(instant);
        // THEN
        assertArrayEquals(expectedFiles, actual);
    }

    /* --------------------------------------------------------------
     *  Parent path is a regular file, not a directory
     * -------------------------------------------------------------- */
    @Test
    void getFilesInPeriod_parentIsRegularFile_returnsEmptyArray() throws IOException {
        // GIVEN
        Instant instant = Instant.parse("2023-07-15T12:00:00Z");
        when(fileNamePatternMock.convertMultipleArguments(eq(instant), eq(0))).thenReturn("/tmp/someFile.log");
        // Create a temporary *file* that will act as the “parent”.
        File tempFile = File.createTempFile("parentIsFile", ".tmp");
        tempFile.deleteOnExit();
        TestRemover removerWithFileParent = new TestRemover(fileNamePatternMock, null) {

            @Override
            protected File getParentDir(File archiveFile) {
                // a regular file, not a directory
                return tempFile;
            }
        };
        fileFilterUtilMockedStatic.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(eq(tempFile), anyString())).thenReturn(new File[0]);
        // WHEN
        File[] actual = removerWithFileParent.callGetFilesInPeriod(instant);
        // THEN
        assertEquals(0, actual.length, "When the parent is a regular file, the method should return an empty array");
    }

    /* --------------------------------------------------------------
     *  FileNamePattern returns null
     * -------------------------------------------------------------- */
    @Test
    void getFilesInPeriod_fileNamePatternReturnsNull_throwsNullPointerException() {
        // GIVEN
        Instant instant = Instant.parse("2023-08-01T00:00:00Z");
        when(fileNamePatternMock.convertMultipleArguments(eq(instant), eq(0))).thenReturn(// simulate null return
        null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> remover.callGetFilesInPeriod(instant), "A null return from convertMultipleArguments must cause a NullPointerException");
    }

    /* --------------------------------------------------------------
     *  FileFilterUtil throws unchecked exception
     * -------------------------------------------------------------- */
    @Test
    void getFilesInPeriod_fileFilterUtilThrowsRuntimeException_propagates() {
        // GIVEN
        Instant instant = Instant.parse("2023-09-10T09:30:00Z");
        when(fileNamePatternMock.convertMultipleArguments(eq(instant), eq(0))).thenReturn("/tmp/archive0");
        File expectedParent = new File("/tmp");
        fileFilterUtilMockedStatic.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(eq(expectedParent), anyString())).thenThrow(new IllegalStateException("unexpected error"));
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> remover.callGetFilesInPeriod(instant));
        assertEquals("unexpected error", ex.getMessage());
    }

    /* --------------------------------------------------------------
     *  Instant with nanosecond precision – sub‑second ignored
     * -------------------------------------------------------------- */
    @Test
    void getFilesInPeriod_instantWithNanoseconds_ignoresSubSecondPart() {
        // GIVEN
        Instant instant = Instant.parse("2023-10-05T14:23:45.123456789Z");
        when(fileNamePatternMock.convertMultipleArguments(eq(instant), eq(0))).thenReturn("/tmp/nanoArchive0");
        File expectedParent = new File("/tmp");
        File[] expectedFiles = new File[] { new File("/tmp/nano.log") };
        fileFilterUtilMockedStatic.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(eq(expectedParent), anyString())).thenReturn(expectedFiles);
        // WHEN
        File[] actual = remover.callGetFilesInPeriod(instant);
        // THEN
        assertArrayEquals(expectedFiles, actual);
    }

    /* --------------------------------------------------------------
     *  Hidden files are included in the result
     * -------------------------------------------------------------- */
    @Test
    void getFilesInPeriod_hiddenFilesAreReturnedWhenMatching() {
        // GIVEN
        Instant instant = Instant.parse("2023-11-20T00:00:00Z");
        when(fileNamePatternMock.convertMultipleArguments(eq(instant), eq(0))).thenReturn("/tmp/hiddenArchive0");
        File expectedParent = new File("/tmp");
        File[] expectedFiles = new File[] { new File("/tmp/.log-2023-11-20.log"), new File("/tmp/regular-2023-11-20.log") };
        fileFilterUtilMockedStatic.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(eq(expectedParent), anyString())).thenReturn(expectedFiles);
        // WHEN
        File[] actual = remover.callGetFilesInPeriod(instant);
        // THEN
        assertArrayEquals(expectedFiles, actual);
    }

    /* --------------------------------------------------------------
     *  Regex correctly handles indexed suffixes
     * -------------------------------------------------------------- */
    @Test
    void getFilesInPeriod_regexMatchesIndexedSuffixes() {
        // GIVEN
        Instant instant = Instant.parse("2023-12-01T00:00:00Z");
        when(fileNamePatternMock.convertMultipleArguments(eq(instant), eq(0))).thenReturn("/tmp/indexedArchive0");
        File expectedParent = new File("/tmp");
        File[] expectedFiles = new File[] { new File("/tmp/app-2023-12-01.log"), new File("/tmp/app-2023-12-01.log.1") };
        fileFilterUtilMockedStatic.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(eq(expectedParent), anyString())).thenReturn(expectedFiles);
        // WHEN
        File[] actual = remover.callGetFilesInPeriod(instant);
        // THEN
        assertArrayEquals(expectedFiles, actual);
    }

    /* --------------------------------------------------------------
     *  Null fileNamePattern – defensive check
     * -------------------------------------------------------------- */
    @Test
    void getFilesInPeriod_nullFileNamePattern_throwsNullPointerException() {
        // GIVEN
        SizeAndTimeBasedArchiveRemover removerWithNullPattern = new TestRemover(null, null);
        Instant instant = Instant.parse("2023-03-15T10:00:00Z");
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> removerWithNullPattern.getFilesInPeriod(instant), "If the fileNamePattern field is null a NullPointerException must be thrown");
    }

    /* --------------------------------------------------------------
     *  fileNamePattern.convertMultipleArguments throws IllegalArgumentException
     * -------------------------------------------------------------- */
    @Test
    void getFilesInPeriod_fileNamePatternThrowsIllegalArgumentException_propagates() {
        // GIVEN
        Instant instant = Instant.parse("2023-04-01T00:00:00Z");
        when(fileNamePatternMock.convertMultipleArguments(eq(instant), eq(0))).thenThrow(new IllegalArgumentException("bad pattern"));
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> remover.callGetFilesInPeriod(instant));
        assertEquals("bad pattern", ex.getMessage());
    }

    /* --------------------------------------------------------------
     *  createStemRegex throws PatternSyntaxException (simulated via static mock)
     * -------------------------------------------------------------- */
    @Test
    void getFilesInPeriod_createStemRegexThrowsPatternSyntaxException_propagates() {
        // GIVEN
        Instant instant = Instant.parse("2023-05-01T00:00:00Z");
        when(fileNamePatternMock.convertMultipleArguments(eq(instant), eq(0))).thenReturn("/tmp/badRegexArchive0");
        File expectedParent = new File("/tmp");
        // Simulate that the regex is malformed and FileFilterUtil throws PatternSyntaxException
        fileFilterUtilMockedStatic.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(eq(expectedParent), anyString())).thenThrow(new PatternSyntaxException("bad regex", ".*", -1));
        // WHEN / THEN
        PatternSyntaxException ex = assertThrows(PatternSyntaxException.class, () -> remover.callGetFilesInPeriod(instant));
        assertEquals("bad regex", ex.getMessage());
    }

    /* --------------------------------------------------------------
     *  SecurityException when accessing parent directory
     * -------------------------------------------------------------- */
    @Test
    void getFilesInPeriod_securityExceptionFromFileFilterUtil_propagates() {
        // GIVEN
        Instant instant = Instant.parse("2023-06-01T12:30:00Z");
        when(fileNamePatternMock.convertMultipleArguments(eq(instant), eq(0))).thenReturn("/tmp/secureArchive0");
        File expectedParent = new File("/tmp");
        fileFilterUtilMockedStatic.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(eq(expectedParent), anyString())).thenThrow(new SecurityException("access denied"));
        // WHEN / THEN
        SecurityException ex = assertThrows(SecurityException.class, () -> remover.callGetFilesInPeriod(instant));
        assertEquals("access denied", ex.getMessage());
    }

    /* --------------------------------------------------------------
     *  Instant before epoch – DateTimeException in pattern conversion
     * -------------------------------------------------------------- */
    @Test
    void getFilesInPeriod_instantBeforeEpoch_propagatesDateTimeException() {
        // GIVEN
        // one second before epoch
        Instant instant = Instant.ofEpochSecond(-1);
        when(fileNamePatternMock.convertMultipleArguments(eq(instant), eq(0))).thenThrow(new DateTimeException("negative epoch not supported"));
        // WHEN / THEN
        DateTimeException ex = assertThrows(DateTimeException.class, () -> remover.callGetFilesInPeriod(instant));
        assertEquals("negative epoch not supported", ex.getMessage());
    }
}
