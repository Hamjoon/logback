package ch.qos.logback.core.rolling.helper;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.io.File;
import java.time.Instant;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import static org.mockito.ArgumentMatchers.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class SizeAndTimeBasedArchiveRemover_getFilesInPeriod_Test {

    private static final Instant SAMPLE_INSTANT = Instant.parse("2021-01-01T00:00:00Z");

    private Context context;

    private FileNamePattern fileNamePattern;

    private SizeAndTimeBasedArchiveRemover remover;

    @BeforeEach
    void setupBeforeEach() {
        // 1️⃣  Create the objects that will be used in every test method.
        // --------------------------------------------------------------------
        context = new ContextBase();
        // The pattern itself is irrelevant because we stub the conversion method.
        fileNamePattern = mock(FileNamePattern.class);
        when(fileNamePattern.convertMultipleArguments(eq(SAMPLE_INSTANT), eq(0))).thenReturn("/tmp/log-2021-01-01-0.log");
        // Spy the remover so that we can stub the protected getParentDir(...) method.
        remover = spy(new SizeAndTimeBasedArchiveRemover(fileNamePattern, null));
        // Stub getParentDir to return the folder part of the stubbed file name.
        doReturn(new File("/tmp")).when(remover).getParentDir(any(File.class));
        // --------------------------------------------------------------------
        context = new ContextBase();
        fileNamePattern = mock(FileNamePattern.class);
        // default behaviour – can be overridden inside a specific test.
        when(fileNamePattern.convertMultipleArguments(any(Instant.class), eq(0))).thenAnswer(inv -> "/tmp/log-" + inv.getArgument(0) + "-0.log");
        // --------------------------------------------------------------------
        remover = spy(new SizeAndTimeBasedArchiveRemover(fileNamePattern, null));
        // re‑stub this method to simulate null, non‑existent, or file‑type dirs.
        doReturn(new File("/tmp")).when(remover).getParentDir(any(File.class));
    }

    /* --------------------------------------------------------------
     *  Helper to mock the static utility method and return the given array.
     * -------------------------------------------------------------- */
    private MockedStatic<FileFilterUtil> mockFileFilterUtil(File[] toReturn) {
        MockedStatic<FileFilterUtil> mocked = mockStatic(FileFilterUtil.class);
        mocked.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(any(File.class), anyString())).thenReturn(toReturn);
        return mocked;
    }

    @Test
    void getFilesInPeriod_delegatesToFileFilterUtil_andReturnsItsResult() {
        // --------------------------------------------------------------------
        // 2️⃣  Prepare the expected result that the static utility method will
        //     return.
        // --------------------------------------------------------------------
        File[] expectedFiles = new File[] { new File("/tmp/log-2021-01-01-0.log"), new File("/tmp/log-2021-01-01-1.log") };
        // --------------------------------------------------------------------
        // 3️⃣  Mock the static method FileFilterUtil.filesInFolderMatchingStemRegex(...)
        // --------------------------------------------------------------------
        try (MockedStatic<FileFilterUtil> mockedFileFilterUtil = mockStatic(FileFilterUtil.class)) {
            // The remover will call the static method with the parent directory we
            // stubbed ("/tmp") and a stem‑regex that is derived from the instant.
            // We accept any String for the regex – the actual value is produced by
            // the private createStemRegex(...) method and is not part of the contract
            // we are testing.
            mockedFileFilterUtil.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(eq(new File("/tmp")), anyString())).thenReturn(expectedFiles);
            // ----------------------------------------------------------------
            // 4️⃣  Invoke the method under test.
            // ----------------------------------------------------------------
            File[] actual = remover.getFilesInPeriod(SAMPLE_INSTANT);
            // ----------------------------------------------------------------
            // 5️⃣  Verify the outcome.
            // ----------------------------------------------------------------
            assertArrayEquals(expectedFiles, actual, "The array returned by getFilesInPeriod must be exactly the one provided by FileFilterUtil");
            // Additionally verify that the static method was called once with the
            // expected parent directory.
            mockedFileFilterUtil.verify(() -> FileFilterUtil.filesInFolderMatchingStemRegex(eq(new File("/tmp")), anyString()), times(1));
        }
        // Verify interactions with the collaborators that are not static.
        verify(fileNamePattern, times(1)).convertMultipleArguments(eq(SAMPLE_INSTANT), eq(0));
        verify(remover, times(1)).getParentDir(any(File.class));
    }

    /* --------------------------------------------------------------
     *  1️⃣ Normal behavior – matching files found
     * -------------------------------------------------------------- */
    @Test
    void getFilesInPeriod_normalBehavior_returnsArrayFromFileFilterUtil() {
        File[] expected = { new File("/tmp/log-2023-05-15-0.log"), new File("/tmp/log-2023-05-15-1.log") };
        try (MockedStatic<FileFilterUtil> mocked = mockFileFilterUtil(expected)) {
            Instant instant = Instant.parse("2023-05-15T10:15:30Z");
            when(fileNamePattern.convertMultipleArguments(eq(instant), eq(0))).thenReturn("/tmp/log-2023-05-15-0.log");
            File[] actual = remover.getFilesInPeriod(instant);
            assertArrayEquals(expected, actual, "The method must return exactly the array supplied by FileFilterUtil");
        }
        verify(fileNamePattern, times(1)).convertMultipleArguments(any(Instant.class), eq(0));
        verify(remover, times(1)).getParentDir(any(File.class));
    }

    /* --------------------------------------------------------------
     *  2️⃣ No matching files – empty result
     * -------------------------------------------------------------- */
    @Test
    void getFilesInPeriod_noMatchingFiles_returnsEmptyArray() {
        File[] empty = new File[0];
        try (MockedStatic<FileFilterUtil> mocked = mockFileFilterUtil(empty)) {
            Instant instant = Instant.parse("2022-12-01T00:00:00Z");
            when(fileNamePattern.convertMultipleArguments(eq(instant), eq(0))).thenReturn("/tmp/log-2022-12-01-0.log");
            File[] actual = remover.getFilesInPeriod(instant);
            assertNotNull(actual);
            assertEquals(0, actual.length, "Empty result must be propagated unchanged");
        }
    }

    /* --------------------------------------------------------------
     *  3️⃣ Parent directory is null
     * -------------------------------------------------------------- */
    @Test
    void getFilesInPeriod_parentDirNull_returnsEmptyArray() {
        // Force getParentDir to return null.
        doReturn(null).when(remover).getParentDir(any(File.class));
        // Even if the static method would return something, the remover must
        // handle the null parent gracefully.
        try (MockedStatic<FileFilterUtil> mocked = mockFileFilterUtil(new File[0])) {
            Instant instant = Instant.parse("2021-01-01T12:00:00Z");
            when(fileNamePattern.convertMultipleArguments(eq(instant), eq(0))).thenReturn(// relative path → no parent
            "log-2021-01-01-0.log");
            File[] actual = remover.getFilesInPeriod(instant);
            assertNotNull(actual);
            assertEquals(0, actual.length);
        }
    }

    /* --------------------------------------------------------------
     *  4️⃣ fileNamePattern throws RuntimeException
     * -------------------------------------------------------------- */
    @Test
    void getFilesInPeriod_fileNamePatternThrows_exceptionPropagated() {
        Instant instant = Instant.parse("2024-03-10T08:00:00Z");
        when(fileNamePattern.convertMultipleArguments(eq(instant), eq(0))).thenThrow(new RuntimeException("conversion failed"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> remover.getFilesInPeriod(instant), "RuntimeException from FileNamePattern must propagate");
        assertEquals("conversion failed", ex.getMessage());
    }

    /* --------------------------------------------------------------
     *  5️⃣ Different instant produces different stem regex
     * -------------------------------------------------------------- */
    @Test
    void getFilesInPeriod_differentInstant_affectsStemRegex() {
        Instant instant = Instant.parse("2025-07-20T14:30:00Z");
        when(fileNamePattern.convertMultipleArguments(eq(instant), eq(0))).thenReturn("/tmp/log-2025-07-20-0.log");
        File[] dummy = { new File("/tmp/dummy") };
        try (MockedStatic<FileFilterUtil> mocked = mockStatic(FileFilterUtil.class)) {
            // Capture the regex argument.
            mocked.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(any(File.class), anyString())).thenReturn(dummy);
            remover.getFilesInPeriod(instant);
            // Verify that the regex contains the year, month and day derived from the instant.
            mocked.verify(() -> FileFilterUtil.filesInFolderMatchingStemRegex(eq(new File("/tmp")), argThat(regex -> regex.contains("2025") && regex.contains("07") && regex.contains("20"))), times(1));
        }
    }

    /* --------------------------------------------------------------
     *  6️⃣ Null instant input
     * -------------------------------------------------------------- */
    @Test
    void getFilesInPeriod_nullInstant_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> remover.getFilesInPeriod(null), "A null Instant should cause NPE before any interaction");
    }

    /* --------------------------------------------------------------
     *  7️⃣ Parent directory does not exist
     * -------------------------------------------------------------- */
    @Test
    void getFilesInPeriod_parentDirDoesNotExist_returnsEmptyArray() {
        File nonExistentDir = new File("/unlikely/path/does/not/exist");
        doReturn(nonExistentDir).when(remover).getParentDir(any(File.class));
        try (MockedStatic<FileFilterUtil> mocked = mockFileFilterUtil(new File[0])) {
            Instant instant = Instant.parse("2030-01-01T00:00:00Z");
            when(fileNamePattern.convertMultipleArguments(eq(instant), eq(0))).thenReturn("/unlikely/path/does/not/exist/log-2030-01-01-0.log");
            File[] actual = remover.getFilesInPeriod(instant);
            assertNotNull(actual);
            assertEquals(0, actual.length);
        }
    }

    /* --------------------------------------------------------------
     *  8️⃣ Parent directory is a regular file
     * -------------------------------------------------------------- */
    @Test
    void getFilesInPeriod_parentDirIsFile_returnsEmptyArray() {
        // Simulate a parent that is actually a file.
        File regularFile = new File("/tmp/someFile.txt");
        doReturn(regularFile).when(remover).getParentDir(any(File.class));
        try (MockedStatic<FileFilterUtil> mocked = mockFileFilterUtil(new File[0])) {
            Instant instant = Instant.parse("2022-06-15T12:30:45Z");
            when(fileNamePattern.convertMultipleArguments(eq(instant), eq(0))).thenReturn("/tmp/someFile.txt/log-2022-06-15-0.log");
            File[] actual = remover.getFilesInPeriod(instant);
            assertNotNull(actual);
            assertEquals(0, actual.length);
        }
    }

    /* --------------------------------------------------------------
     *  9️⃣ FileFilterUtil returns null – treat as empty array
     * -------------------------------------------------------------- */
    @Test
    void getFilesInPeriod_fileFilterUtilReturnsNull_returnsEmptyArray() {
        try (MockedStatic<FileFilterUtil> mocked = mockStatic(FileFilterUtil.class)) {
            mocked.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(any(File.class), anyString())).thenReturn(// simulate buggy implementation
            null);
            Instant instant = Instant.parse("2024-11-11T11:11:11Z");
            when(fileNamePattern.convertMultipleArguments(eq(instant), eq(0))).thenReturn("/tmp/log-2024-11-11-0.log");
            File[] actual = remover.getFilesInPeriod(instant);
            assertNotNull(actual, "Null from FileFilterUtil should be converted to empty array");
            assertEquals(0, actual.length);
        }
    }

    /* --------------------------------------------------------------
     *  🔟 Boundary instant – epoch start
     * -------------------------------------------------------------- */
    @Test
    void getFilesInPeriod_epochInstant_regexContainsYearMonthDay() {
        Instant epoch = Instant.parse("1970-01-01T00:00:00Z");
        when(fileNamePattern.convertMultipleArguments(eq(epoch), eq(0))).thenReturn("/tmp/log-1970-01-01-0.log");
        File[] dummy = { new File("/tmp/dummy") };
        try (MockedStatic<FileFilterUtil> mocked = mockStatic(FileFilterUtil.class)) {
            mocked.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(any(File.class), anyString())).thenReturn(dummy);
            remover.getFilesInPeriod(epoch);
            mocked.verify(() -> FileFilterUtil.filesInFolderMatchingStemRegex(eq(new File("/tmp")), argThat(regex -> regex.contains("1970") && regex.contains("01") && regex.contains("01"))), times(1));
        }
    }

    /* --------------------------------------------------------------
     *  1️⃣1️⃣ Boundary instant – far future year
     * -------------------------------------------------------------- */
    @Test
    void getFilesInPeriod_farFutureInstant_regexContainsFutureYear() {
        Instant future = Instant.parse("3000-12-31T23:59:59Z");
        when(fileNamePattern.convertMultipleArguments(eq(future), eq(0))).thenReturn("/tmp/log-3000-12-31-0.log");
        File[] dummy = { new File("/tmp/dummy") };
        try (MockedStatic<FileFilterUtil> mocked = mockStatic(FileFilterUtil.class)) {
            mocked.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(any(File.class), anyString())).thenReturn(dummy);
            remover.getFilesInPeriod(future);
            mocked.verify(() -> FileFilterUtil.filesInFolderMatchingStemRegex(eq(new File("/tmp")), argThat(regex -> regex.contains("3000") && regex.contains("12") && regex.contains("31"))), times(1));
        }
    }

    /* --------------------------------------------------------------
     *  1️⃣2️⃣ fileNamePattern returns null – NullPointerException
     * -------------------------------------------------------------- */
    @Test
    void getFilesInPeriod_fileNamePatternReturnsNull_throwsNullPointerException() {
        Instant instant = Instant.parse("2023-08-01T12:00:00Z");
        when(fileNamePattern.convertMultipleArguments(eq(instant), eq(0))).thenReturn(// simulate bad pattern
        null);
        assertThrows(NullPointerException.class, () -> remover.getFilesInPeriod(instant), "new File(null) should throw NPE and be propagated");
    }
}
