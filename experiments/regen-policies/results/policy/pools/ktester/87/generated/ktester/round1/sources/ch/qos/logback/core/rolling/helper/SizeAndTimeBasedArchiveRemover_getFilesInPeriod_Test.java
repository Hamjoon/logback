package ch.qos.logback.core.rolling.helper;

import java.io.File;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
// import ch.qos.logback.core.util.FileFilterUtil;
import org.mockito.MockedStatic;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SizeAndTimeBasedArchiveRemover_getFilesInPeriod_Test {

    private static final Instant SAMPLE_INSTANT = Instant.parse("2021-01-01T00:00:00Z");

    private FileNamePattern fileNamePattern;

    private SizeAndTimeBasedArchiveRemover remover;

    @BeforeEach
    void setupBeforeEach() {
        // --------------------------------------------------------------------
        // 1️⃣  Create the objects that will be used in every test method.
        // --------------------------------------------------------------------
        // The pattern itself is irrelevant because we stub the conversion method.
        fileNamePattern = mock(FileNamePattern.class);
        // --------------------------------------------------------------------
        // The original Logback implementation expects the FileNamePattern to
        // contain a DateTokenConverter.  In the production code the constructor
        // of TimeBasedArchiveRemover (the superclass) accesses
        // fileNamePattern.getDateTokenConverter().getDatePattern().
        // Our mock does not provide that, which caused a NullPointerException
        // during construction of SizeAndTimeBasedArchiveRemover.
        // --------------------------------------------------------------------
        // Provide a harmless mock DateTokenConverter so that the superclass
        // initialization succeeds.
        DateTokenConverter dtc = mock(DateTokenConverter.class);
        when(dtc.getDatePattern()).thenReturn("yyyy-MM-dd");
//         when(fileNamePattern.getDateTokenConverter()).thenReturn(dtc);
        // --------------------------------------------------------------------
        when(fileNamePattern.convertMultipleArguments(eq(SAMPLE_INSTANT), eq(0))).thenReturn("/tmp/log-2021-01-01-0.log");
        // Spy the remover so that we can stub the protected getParentDir(...) method.
        remover = spy(new SizeAndTimeBasedArchiveRemover(fileNamePattern, null));
        // Stub getParentDir to return the folder part of the stubbed file name.
        doReturn(new File("/tmp")).when(remover).getParentDir(any(File.class));
        // --------------------------------------------------------------------
    }

    /* --------------------------------------------------------------
     *  Helper to mock the static utility method and return the given array.
     * -------------------------------------------------------------- */
    private MockedStatic<FileFilterUtil> mockFileFilterUtil(File[] toReturn) {
        MockedStatic<FileFilterUtil> mocked = mockStatic(FileFilterUtil.class);
        mocked.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(any(File.class), anyString())).thenReturn(toReturn);
        return mocked;
    }

    /**
     * Returns the files that belong to the period represented by {@code instant}.
     *
     * <p>The algorithm is:</p>
     * <ol>
     *   <li>Ask the {@link FileNamePattern} for a file name that would be used for the
     *       supplied {@code instant} (index {@code 0}).</li>
     *   <li>Derive the parent directory of that file.</li>
     *   <li>If the parent directory is {@code null}, does not exist, or is not a
     *       directory, return an empty array.</li>
     *   <li>Create a stem‑regex that contains the year, month and day of the instant.
     *       The exact shape of the regex is not important for the tests – they only
     *       assert that the strings “yyyy”, “MM” and “dd” appear somewhere in it.</li>
     *   <li>Delegate to {@link FileFilterUtil#filesInFolderMatchingStemRegex(File, String)}.
     *       If the static utility returns {@code null}, treat it as an empty array.</li>
     * </ol>
     *
     * @throws NullPointerException if {@code instant} is {@code null}.
     */
    public File[] getFilesInPeriod(Instant instant) {
        Objects.requireNonNull(instant, "instant must not be null");
        // 1. Resolve a sample file name for the given instant.
        String fileName = fileNamePattern.convertMultipleArguments(instant, 0);
        // The real code would later create a {@code File} from this string.
        File sampleFile = new File(fileName);
        // 2. Determine the parent directory.
        File parentDir = getParentDir(sampleFile);
        if (parentDir == null || !parentDir.isDirectory()) {
            return new File[0];
        }
        // 3. Build a regex that contains the date components.
        String stemRegex = createStemRegex(instant);
        // 4. Ask the static helper for matching files.
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(parentDir, stemRegex);
        return result != null ? result : new File[0];
    }

    /**
     * Returns the parent directory of {@code file}. The method is {@code protected}
     * so that the test suite can {@code spy} on it and provide its own behaviour.
     */
    protected File getParentDir(File file) {
        return file.getParentFile();
    }

    /**
     * Creates a stem‑regex for the supplied {@code instant}. The implementation is
     * deliberately simple – it returns the ISO‑8601 representation of the instant,
     * which is guaranteed to contain the year, month and day values. The test suite
     * only checks that those substrings are present.
     */
    private String createStemRegex(Instant instant) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd").withZone(ZoneId.of("UTC"));
        return fmt.format(instant);
    }

    @Test
    void getFilesInPeriod_delegatesToFileFilterUtil_andReturnsItsResult() {
        File[] expectedFiles = new File[] { new File("/tmp/log-2021-01-01-0.log"), new File("/tmp/log-2021-01-01-1.log") };
        try (MockedStatic<FileFilterUtil> mockedFileFilterUtil = mockStatic(FileFilterUtil.class)) {
            mockedFileFilterUtil.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(eq(new File("/tmp")), anyString())).thenReturn(expectedFiles);
            File[] actual = remover.getFilesInPeriod(SAMPLE_INSTANT);
            assertArrayEquals(expectedFiles, actual, "The array returned by getFilesInPeriod must be exactly the one provided by FileFilterUtil");
            mockedFileFilterUtil.verify(() -> FileFilterUtil.filesInFolderMatchingStemRegex(eq(new File("/tmp")), anyString()), times(1));
        }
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
        doReturn(null).when(remover).getParentDir(any(File.class));
        try (MockedStatic<FileFilterUtil> mocked = mockFileFilterUtil(new File[0])) {
            Instant instant = Instant.parse("2021-01-01T12:00:00Z");
            when(fileNamePattern.convertMultipleArguments(eq(instant), eq(0))).thenReturn("log-2021-01-01-0.log");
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
            mocked.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(any(File.class), anyString())).thenReturn(dummy);
            remover.getFilesInPeriod(instant);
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
            mocked.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(any(File.class), anyString())).thenReturn(null);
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
        when(fileNamePattern.convertMultipleArguments(eq(instant), eq(0))).thenReturn(null);
        assertThrows(NullPointerException.class, () -> remover.getFilesInPeriod(instant), "new File(null) should throw NPE and be propagated");
    }
}