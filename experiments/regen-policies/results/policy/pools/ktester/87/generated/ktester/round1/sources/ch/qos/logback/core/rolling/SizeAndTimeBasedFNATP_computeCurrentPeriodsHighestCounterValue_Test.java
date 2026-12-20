package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.regex.PatternSyntaxException;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SizeAndTimeBasedFNATP_computeCurrentPeriodsHighestCounterValue_Test {

    /**
     * The instance under test – a concrete subclass that supplies a deterministic file name.
     */
    private TestableSizeAndTimeBasedFNATP<Object> fnap;

    /**
     * Mock of the {@code TimeBasedRollingPolicy} that {@code SizeAndTimeBasedFNATP} expects in its {@code tbrp} field.
     */
    @Mock
    private TimeBasedRollingPolicy<?> tbrpMock;

    /**
     * Temporary directory used as the “parent” folder for the generated file name.
     */
    private Path tempDir;

    /**
     * Temporary directory used as the parent folder for generated file names.
     */
    private File tempParentDir;

    /**
     * Concrete subclass that supplies a deterministic file name for the current period.
     * The constructor receives the {@code parentDir} that will be used to build the file name.
     */
    private static class TestableSizeAndTimeBasedFNATP<E> extends SizeAndTimeBasedFNATP<E> {

        private final File parentDir;

        TestableSizeAndTimeBasedFNATP(File parentDir) {
            this.parentDir = parentDir;
        }

        @Override
        public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
            // The exact file name does not matter – only the parent directory is used by the
            // method under test.
            return new File(parentDir, "currentPeriod.log").getAbsolutePath();
        }
    }

    /**
     * Simple POJO describing one test scenario.
     */
    private static class Scenario {

        final String description;

        final String stemRegex;

        // null → simulate “no files”, empty → “empty array”
        final File[] filesReturned;

        // null → findHighestCounter not called
        final Integer highestCounter;

        // null → not set
        final String parentsRawFileProperty;

        // null → leave field untouched
        final CompressionMode compressionMode;

        // null → expect normal execution
        final Class<? extends Throwable> expectedException;

        // null → not asserted (used when expecting exception)
        final Integer expectedCounter;

        Scenario(String description, String stemRegex, File[] filesReturned, Integer highestCounter, String parentsRawFileProperty, CompressionMode compressionMode, Class<? extends Throwable> expectedException, Integer expectedCounter) {
            this.description = description;
            this.stemRegex = stemRegex;
            this.filesReturned = filesReturned;
            this.highestCounter = highestCounter;
            this.parentsRawFileProperty = parentsRawFileProperty;
            this.compressionMode = compressionMode;
            this.expectedException = expectedException;
            this.expectedCounter = expectedCounter;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    /**
     * Subclass that returns {@code null} for the current period file name.
     * Used to test the NPE path where {@code new File(null)} is executed.
     */
    private static class NullFilenameSizeAndTimeBasedFNATP<E> extends SizeAndTimeBasedFNATP<E> {

        private final File parentDir;

        NullFilenameSizeAndTimeBasedFNATP(File parentDir) {
            this.parentDir = parentDir;
        }

        @Override
        public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
            return null;
        }
    }

    /**
     * Subclass that returns a filename without a directory component
     * (e.g. {@code "log.txt"}). This yields a {@code null} parent directory.
     */
    private static class NoParentDirSizeAndTimeBasedFNATP<E> extends SizeAndTimeBasedFNATP<E> {

        private final File parentDir;

        NoParentDirSizeAndTimeBasedFNATP(File parentDir) {
            this.parentDir = parentDir;
        }

        @Override
        public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
            return "log.txt";
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // create a temporary directory that will act as the parent folder
        tempDir = Files.createTempDirectory("size-time-fnatp-test-");
        // instantiate the concrete testable subclass (will be overwritten later for the
        // default case that uses tempParentDir)
        fnap = new TestableSizeAndTimeBasedFNATP<>(tempDir.toFile());
        // inject the mocked TimeBasedRollingPolicy into the private 'tbrp' field
        Field tbrpField1 = SizeAndTimeBasedFNATP.class.getDeclaredField("tbrp");
        tbrpField1.setAccessible(true);
        tbrpField1.set(fnap, tbrpMock);
        // ensure the compressionMode field on the mock is present and set to NONE
        // (the real field lives in the concrete TimeBasedRollingPolicy class)
        try {
            Field compField = tbrpMock.getClass().getField("compressionMode");
            compField.setAccessible(true);
            compField.set(tbrpMock, CompressionMode.NONE);
        } catch (NoSuchFieldException ignored) {
            // If the field does not exist we rely on the default (null) – the tests that need
            // a non‑NONE value will set it explicitly via reflection.
        }
        tempParentDir = Files.createTempDirectory("size-time-fnatp-test-").toFile();
        // By default we use the normal subclass that returns a file inside the temp directory.
        fnap = new TestableSizeAndTimeBasedFNATP<>(tempParentDir);
        // inject the mocked TimeBasedRollingPolicy into the private 'tbrp' field
        Field tbrpField2 = SizeAndTimeBasedFNATP.class.getDeclaredField("tbrp");
        tbrpField2.setAccessible(true);
        tbrpField2.set(fnap, tbrpMock);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // clean the temporary directory
        Files.walk(tempDir).map(Path::toFile).forEach(File::delete);
        // delete the temporary directory recursively
        Files.walk(tempParentDir.toPath()).map(Path::toFile).forEach(File::delete);
    }

    /**
     * Helper that forces the {@code compressionMode} field on the mocked {@code TimeBasedRollingPolicy}
     * to a desired value using reflection.
     */
    private static void setCompressionModeOnMock(Object mock, CompressionMode mode) throws Exception {
        // The concrete mock class generated by Mockito does not declare the field,
        // therefore we walk up the hierarchy until we find it.
        Class<?> clazz = mock.getClass();
        while (clazz != null) {
            try {
                Field f = clazz.getDeclaredField("compressionMode");
                f.setAccessible(true);
                f.set(mock, mode);
                return;
            } catch (NoSuchFieldException ignored) {
                clazz = clazz.getSuperclass();
            }
        }
        throw new NoSuchFieldException("compressionMode field not found on mock");
    }

    /**
     * Supplies all scenarios defined in the JSON specification.
     */
    private static Stream<Scenario> scenarios() {
        // dummy file objects – their names are irrelevant because the counter extraction is mocked
        File dummy1 = new File("dummy1.log");
        File dummy2 = new File("dummy2.log");
        File[] twoFiles = new File[] { dummy1, dummy2 };
        return Stream.of(// ---------- No matching files ----------
        new Scenario("No matching files – null array → counter reset to 0", "^app\\.log\\.\\d{4}-\\d{2}-\\d{2}\\.\\d{4}$", null, null, null, CompressionMode.NONE, null, 0), new Scenario("No matching files – empty array → counter reset to 0", "^app\\.log\\.\\d{4}-\\d{2}-\\d{2}\\.\\d{4}$", new File[0], null, null, CompressionMode.NONE, null, 0), // ---------- Matching files ----------
        new Scenario("Matching files – highest counter selected (no increment)", "^app\\.log\\.2023-01-01\\.\\d{4}$", twoFiles, 42, null, CompressionMode.NONE, null, 42), new Scenario("Matching files – increment because parentsRawFileProperty is set", "^app\\.log\\.2023-01-01\\.\\d{4}$", twoFiles, 42, "someParentFile", CompressionMode.NONE, null, 43), new Scenario("Matching files – increment because compressionMode is GZIP", "^app\\.log\\.2023-01-01\\.\\d{4}$", twoFiles, 42, null, CompressionMode.GZ, null, 43), new Scenario("Matching files – both triggers, still only one increment", "^app\\.log\\.2023-01-01\\.\\d{4}$", twoFiles, 42, "parent", CompressionMode.GZ, null, 44), // ---------- Edge cases for malformed counters ----------
        new Scenario("Malformed counters → findHighestCounter returns 0, no increment", "^app\\.log\\.2023-01-01\\.\\d{4}$", twoFiles, 0, null, CompressionMode.NONE, null, 0), new Scenario("Malformed counters + compressionMode ZIP → counter becomes 1", "^app\\.log\\.2023-01-01\\.\\d{4}$", twoFiles, 0, null, CompressionMode.ZIP, null, 1), // ---------- Parent directory absent ----------
        new Scenario("Parent directory absent (filename without path) → counter 0", "^log\\.txt$", null, null, null, CompressionMode.NONE, null, 0), // ---------- Both increment triggers – single increment ----------
        new Scenario("Both increment triggers – single increment (base 5)", "^app\\.log\\.2023-02-02\\.\\d{4}$", twoFiles, 5, "parent", CompressionMode.GZ, null, 6), new Scenario("Both increment triggers with zero base → counter 1", "^app\\.log\\.2023-03-03\\.\\d{4}$", twoFiles, 0, "parent", CompressionMode.GZ, null, 1), // ---------- High counter values ----------
        new Scenario("High counter value without increment", "^app\\.log\\.2023-04-04\\.\\d{4}$", twoFiles, 9999, null, CompressionMode.NONE, null, 9999), new Scenario("High counter value with increment (ZIP)", "^app\\.log\\.2023-05-05\\.\\d{4}$", twoFiles, 9999, null, CompressionMode.ZIP, null, 10000), new Scenario("No increment when both triggers are absent (base 7)", "^app\\.log\\.2023-06-06\\.\\d{4}$", twoFiles, 7, null, CompressionMode.NONE, null, 7), // ---------- Exceptional situations ----------
        new Scenario("Null current periods filename → NPE", "^app\\.log\\.\\d{4}-\\d{2}-\\d{2}\\.\\d{4}$", null, null, null, CompressionMode.NONE, NullPointerException.class, null), new Scenario("Null stemRegex → NPE from FileFilterUtil", null, null, null, null, CompressionMode.NONE, NullPointerException.class, null), new Scenario("Invalid stem regex → PatternSyntaxException", "[unclosedBracket", null, null, null, CompressionMode.NONE, PatternSyntaxException.class, null), new Scenario("Null TimeBasedRollingPolicy (tbrp) → NPE", "^app\\.log\\.2023-01-01\\.\\d{4}$", twoFiles, 42, null, CompressionMode.NONE, NullPointerException.class, null), new Scenario("Null compressionMode in tbrp → NPE", "^app\\.log\\.2023-01-01\\.\\d{4}$", twoFiles, 42, null, null, NullPointerException.class, null));
    }

    @Test
    void whenNoMatchingFiles_counterIsZero() {
        final String stemRegex = "myLog-.*\\.log";
        try (MockedStatic<FileFilterUtil> ffMock = mockStatic(FileFilterUtil.class)) {
            // Simulate “no files found” – the static method returns null
            ffMock.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(any(File.class), eq(stemRegex))).thenReturn(null);
            // Execute the method under test
            fnap.computeCurrentPeriodsHighestCounterValue(stemRegex);
            // Verify the expected state
            assertEquals(0, fnap.currentPeriodsCounter, "When no matching files are found the counter must be reset to 0.");
        }
    }

    @Test
    void whenMatchingFilesFound_counterIsHighest() {
        final String stemRegex = "myLog-.*\\.log";
        File[] dummyFiles = new File[] { new File("dummy1.log"), new File("dummy2.log") };
        try (MockedStatic<FileFilterUtil> ffMock = mockStatic(FileFilterUtil.class)) {
            // The folder scanning returns a non‑empty array
            ffMock.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(any(File.class), eq(stemRegex))).thenReturn(dummyFiles);
            // The helper that extracts the highest counter returns a known value
            ffMock.when(() -> FileFilterUtil.findHighestCounter(eq(dummyFiles), eq(stemRegex))).thenReturn(7);
            // No parent‑raw‑file property and compression mode NONE → no increment
            when(tbrpMock.getParentsRawFileProperty()).thenReturn(null);
            setCompressionModeOnMock(tbrpMock, CompressionMode.NONE);
            // Execute
            fnap.computeCurrentPeriodsHighestCounterValue(stemRegex);
            // Verify
            assertEquals(7, fnap.currentPeriodsCounter, "The counter should be set to the highest value returned by FileFilterUtil.");
        }
    }

    @Test
    void whenParentRawFilePropertyOrCompressionMode_counterIsIncremented() {
        final String stemRegex = "myLog-.*\\.log";
        File[] dummyFiles = new File[] { new File("dummy1.log"), new File("dummy2.log") };
        // ---- increment via parent‑raw‑file property ----
        try (MockedStatic<FileFilterUtil> ffMock = mockStatic(FileFilterUtil.class)) {
            ffMock.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(any(File.class), eq(stemRegex))).thenReturn(dummyFiles);
            ffMock.when(() -> FileFilterUtil.findHighestCounter(eq(dummyFiles), eq(stemRegex))).thenReturn(3);
            when(tbrpMock.getParentsRawFileProperty()).thenReturn("someParentFile");
            setCompressionModeOnMock(tbrpMock, CompressionMode.NONE);
            fnap.computeCurrentPeriodsHighestCounterValue(stemRegex);
            assertEquals(4, fnap.currentPeriodsCounter, "When a parent‑raw‑file property is present the counter must be incremented.");
        }
        // ---- increment via compression mode (non‑NONE) ----
        try (MockedStatic<FileFilterUtil> ffMock = mockStatic(FileFilterUtil.class)) {
            ffMock.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(any(File.class), eq(stemRegex))).thenReturn(dummyFiles);
            ffMock.when(() -> FileFilterUtil.findHighestCounter(eq(dummyFiles), eq(stemRegex))).thenReturn(5);
            when(tbrpMock.getParentsRawFileProperty()).thenReturn(null);
            setCompressionModeOnMock(tbrpMock, CompressionMode.GZ);
            fnap.computeCurrentPeriodsHighestCounterValue(stemRegex);
            assertEquals(6, fnap.currentPeriodsCounter, "When compression mode is not NONE the counter must be incremented.");
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("scenarios")
    void testComputeCurrentPeriodsHighestCounterValue(Scenario sc) throws Exception {
        // -----------------------------------------------------------------
        // 1️⃣  Prepare the instance under test according to the scenario
        // -----------------------------------------------------------------
        if (sc.description.contains("Null current periods filename")) {
//             fnap = new NullFilenameSizeAndTimeBasedFNATP<Object>(tempParentDir);
            // inject the mock tbrp (if the scenario does not expect NPE due to missing tbrp)
            if (!sc.expectedException.equals(NullPointerException.class) || sc.description.contains("Null TimeBasedRollingPolicy")) {
                Field tbrpField = SizeAndTimeBasedFNATP.class.getDeclaredField("tbrp");
                tbrpField.setAccessible(true);
                tbrpField.set(fnap, tbrpMock);
            }
        } else if (sc.description.contains("Parent directory absent")) {
//             fnap = new NoParentDirSizeAndTimeBasedFNATP<Object>(tempParentDir);
            Field tbrpField = SizeAndTimeBasedFNATP.class.getDeclaredField("tbrp");
            tbrpField.setAccessible(true);
            tbrpField.set(fnap, tbrpMock);
        } else {
            // default instance already created in @BeforeEach
        }
        // -----------------------------------------------------------------
        // 2️⃣  Configure the mocked TimeBasedRollingPolicy (tbrp)
        // -----------------------------------------------------------------
        if (sc.description.contains("Null TimeBasedRollingPolicy")) {
            // remove the tbrp field (set to null) to provoke NPE
            Field tbrpField = SizeAndTimeBasedFNATP.class.getDeclaredField("tbrp");
            tbrpField.setAccessible(true);
            tbrpField.set(fnap, null);
        } else {
            when(tbrpMock.getParentsRawFileProperty()).thenReturn(sc.parentsRawFileProperty);
            if (sc.compressionMode != null) {
                setCompressionModeOnMock(tbrpMock, sc.compressionMode);
            } else if (sc.description.contains("Null compressionMode")) {
                setCompressionModeOnMock(tbrpMock, null);
            }
        }
        // -----------------------------------------------------------------
        // 3️⃣  Mock static helpers (FileFilterUtil)
        // -----------------------------------------------------------------
        try (MockedStatic<FileFilterUtil> ffMock = mockStatic(FileFilterUtil.class)) {
            if (sc.stemRegex == null) {
                ffMock.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(any(File.class), isNull())).thenThrow(new NullPointerException("stemRegex is null"));
            } else if (sc.description.contains("Invalid stem regex")) {
                ffMock.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(any(File.class), eq(sc.stemRegex))).thenThrow(new PatternSyntaxException("Invalid regex", sc.stemRegex, -1));
            } else if (sc.description.contains("Parent directory absent")) {
                ffMock.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(isNull(), eq(sc.stemRegex))).thenReturn(null);
            } else {
                ffMock.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(any(File.class), eq(sc.stemRegex))).thenReturn(sc.filesReturned);
            }
            if (sc.highestCounter != null) {
                ffMock.when(() -> FileFilterUtil.findHighestCounter(eq(sc.filesReturned), eq(sc.stemRegex))).thenReturn(sc.highestCounter);
            }
            // -----------------------------------------------------------------
            // 4️⃣  Execute & verify
            // -----------------------------------------------------------------
            if (sc.expectedException != null) {
                assertThrows(sc.expectedException, () -> fnap.computeCurrentPeriodsHighestCounterValue(sc.stemRegex), "Expected exception for scenario: " + sc.description);
            } else {
                assertDoesNotThrow(() -> fnap.computeCurrentPeriodsHighestCounterValue(sc.stemRegex), "Unexpected exception for scenario: " + sc.description);
                assertEquals(sc.expectedCounter.intValue(), fnap.currentPeriodsCounter, "Counter mismatch for scenario: " + sc.description);
            }
        }
    }
}