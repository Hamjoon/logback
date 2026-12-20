package ch.qos.logback.core.rolling;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.io.File;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.regex.PatternSyntaxException;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class SizeAndTimeBasedFNATP_computeCurrentPeriodsHighestCounterValue_Test {

    private TestableSizeAndTimeBasedFNATP<Object> fnatp;

    private TimeBasedRollingPolicy<Object> mockTbrp;

    private MockedStatic<FileFilterUtil> fileFilterUtilMock;

    /**
     * Concrete subclass that allows us to inject a mocked {@code tbrp} and to
     * override {@link #getCurrentPeriodsFileNameWithoutCompressionSuffix()} for
     * special test scenarios.
     */
    private static class TestableSizeAndTimeBasedFNATP<E> extends SizeAndTimeBasedFNATP<E> {

        /**
         * expose the protected {@code tbrp} field for the test
         */
        public void setTbrp(TimeBasedRollingPolicy<E> tbrp) {
            this.tbrp = tbrp;
        }

        /**
         * default implementation – tests can override via an anonymous subclass
         */
        @Override
        public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
            return "/tmp/logs/app.log";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        fnatp = new TestableSizeAndTimeBasedFNATP<>();
        mockTbrp = mock(TimeBasedRollingPolicy.class);
        fnatp.setTbrp(mockTbrp);
        fileFilterUtilMock = mockStatic(FileFilterUtil.class);
    }

    @AfterEach
    void teardownAfterEach() {
        fileFilterUtilMock.close();
    }

    /**
     * Uses reflection to set the {@code compressionMode} field on a
     * {@link TimeBasedRollingPolicy} mock. The field is package‑private in the
     * real Logback source, so reflection is required for the test.
     */
    private static void setCompressionMode(TimeBasedRollingPolicy<?> policy, CompressionMode mode) {
        Class<?> cls = policy.getClass();
        while (cls != null) {
            try {
                Field f = cls.getDeclaredField("compressionMode");
                f.setAccessible(true);
                f.set(policy, mode);
                // success
                return;
            } catch (NoSuchFieldException e) {
                // continue searching in the superclass
                cls = cls.getSuperclass();
            } catch (IllegalAccessException e) {
                throw new RuntimeException("Unable to set compressionMode via reflection", e);
            }
        }
        throw new RuntimeException("Unable to set compressionMode via reflection – field not found");
    }

    /**
     * Scenario 1 – no files match the stem regex.
     * The method should set {@code currentPeriodsCounter} to 0.
     */
    @Test
    void whenNoMatchingFiles_counterIsZero() {
        String stemRegex = "app\\.log\\.\\d+\\.gz";
        fileFilterUtilMock.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(any(File.class), eq(stemRegex))).thenReturn(null);
        fnatp.computeCurrentPeriodsHighestCounterValue(stemRegex);
        assertEquals(0, fnatp.currentPeriodsCounter, "Counter must be 0 when there are no matching files");
    }

    /**
     * Scenario 2 – matching files exist and no extra increment is required.
     * The counter should be set to the highest counter value returned by
     * {@link FileFilterUtil#findHighestCounter(File[], String)}.
     */
    @Test
    void whenMatchingFiles_counterIsHighestFound() {
        String stemRegex = "app\\.log\\.\\d+\\.gz";
        File[] dummyFiles = new File[] { new File("app.log.1.gz"), new File("app.log.3.gz"), new File("app.log.2.gz") };
        fileFilterUtilMock.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(any(File.class), eq(stemRegex))).thenReturn(dummyFiles);
        fileFilterUtilMock.when(() -> FileFilterUtil.findHighestCounter(eq(dummyFiles), eq(stemRegex))).thenReturn(3);
        when(mockTbrp.getParentsRawFileProperty()).thenReturn(null);
        setCompressionMode(mockTbrp, CompressionMode.NONE);
        fnatp.computeCurrentPeriodsHighestCounterValue(stemRegex);
        assertEquals(3, fnatp.currentPeriodsCounter, "Counter should equal the highest counter found when no extra increment applies");
    }

    /**
     * Scenario 3 – matching files exist and either a parent‑raw‑file property
     * is defined or compression is enabled. The counter must be incremented
     * by one after the highest value is found.
     */
    @Test
    void whenMatchingFilesAndParentOrCompression_counterIsIncremented() {
        String stemRegex = "app\\.log\\.\\d+\\.gz";
        File[] dummyFiles = new File[] { new File("app.log.4.gz"), new File("app.log.6.gz") };
        fileFilterUtilMock.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(any(File.class), eq(stemRegex))).thenReturn(dummyFiles);
        fileFilterUtilMock.when(() -> FileFilterUtil.findHighestCounter(eq(dummyFiles), eq(stemRegex))).thenReturn(6);
        when(mockTbrp.getParentsRawFileProperty()).thenReturn("someParent.raw");
        setCompressionMode(mockTbrp, CompressionMode.GZ);
        fnatp.computeCurrentPeriodsHighestCounterValue(stemRegex);
        assertEquals(7, fnatp.currentPeriodsCounter, "Counter must be incremented when a parent raw file property or compression is present");
    }

    /**
     * Group: No matching files (null array)
     * Expect the counter to be set to 0.
     */
    @Test
    void whenNoMatchingFiles_nullArray_counterIsZero() {
        String stemRegex = "log-.*";
        fileFilterUtilMock.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(any(File.class), eq(stemRegex))).thenReturn(null);
        fnatp.computeCurrentPeriodsHighestCounterValue(stemRegex);
        assertEquals(0, fnatp.currentPeriodsCounter, "Counter must be 0 when filesInFolderMatchingStemRegex returns null");
    }

    /**
     * Group: No matching files (empty array)
     * Expect the counter to be set to 0.
     */
    @Test
    void whenNoMatchingFiles_emptyArray_counterIsZero() {
        String stemRegex = "log-.*";
        fileFilterUtilMock.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(any(File.class), eq(stemRegex))).thenReturn(new File[0]);
        fnatp.computeCurrentPeriodsHighestCounterValue(stemRegex);
        assertEquals(0, fnatp.currentPeriodsCounter, "Counter must be 0 when filesInFolderMatchingStemRegex returns an empty array");
    }

    /**
     * Group: Matching files – no increment
     * Highest counter = 5, no parent‑raw‑file property, compression NONE.
     */
    @Test
    void whenMatchingFiles_noIncrement_counterIsHighest() {
        String stemRegex = "log-.*";
        File[] dummyFiles = { new File("log.1"), new File("log.5"), new File("log.3") };
        fileFilterUtilMock.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(any(File.class), eq(stemRegex))).thenReturn(dummyFiles);
        fileFilterUtilMock.when(() -> FileFilterUtil.findHighestCounter(eq(dummyFiles), eq(stemRegex))).thenReturn(5);
        when(mockTbrp.getParentsRawFileProperty()).thenReturn(null);
        setCompressionMode(mockTbrp, CompressionMode.NONE);
        fnatp.computeCurrentPeriodsHighestCounterValue(stemRegex);
        assertEquals(5, fnatp.currentPeriodsCounter, "Counter should equal highest value (5) when no increment conditions are met");
    }

    /**
     * Group: Increment because of parentsRawFileProperty
     */
    @Test
    void whenMatchingFiles_parentRawFileProperty_counterIsIncremented() {
        String stemRegex = "log-.*";
        File[] dummyFiles = { new File("log.5") };
        fileFilterUtilMock.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(any(File.class), eq(stemRegex))).thenReturn(dummyFiles);
        fileFilterUtilMock.when(() -> FileFilterUtil.findHighestCounter(eq(dummyFiles), eq(stemRegex))).thenReturn(5);
        when(mockTbrp.getParentsRawFileProperty()).thenReturn("parent.raw");
        setCompressionMode(mockTbrp, CompressionMode.NONE);
        fnatp.computeCurrentPeriodsHighestCounterValue(stemRegex);
        assertEquals(6, fnatp.currentPeriodsCounter, "Counter must be incremented because parentsRawFileProperty is non‑null");
    }

    /**
     * Group: Increment because of compression mode
     */
    @Test
    void whenMatchingFiles_compressionMode_counterIsIncremented() {
        String stemRegex = "log-.*";
        File[] dummyFiles = { new File("log.5") };
        fileFilterUtilMock.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(any(File.class), eq(stemRegex))).thenReturn(dummyFiles);
        fileFilterUtilMock.when(() -> FileFilterUtil.findHighestCounter(eq(dummyFiles), eq(stemRegex))).thenReturn(5);
        when(mockTbrp.getParentsRawFileProperty()).thenReturn(null);
        setCompressionMode(mockTbrp, CompressionMode.GZ);
        fnatp.computeCurrentPeriodsHighestCounterValue(stemRegex);
        assertEquals(6, fnatp.currentPeriodsCounter, "Counter must be incremented because compressionMode != NONE");
    }

    /**
     * Group: Increment when both conditions are true – still only one increment.
     */
    @Test
    void whenMatchingFiles_bothConditions_counterIncrementedOnlyOnce() {
        String stemRegex = "log-.*";
        File[] dummyFiles = { new File("log.5") };
        fileFilterUtilMock.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(any(File.class), eq(stemRegex))).thenReturn(dummyFiles);
        fileFilterUtilMock.when(() -> FileFilterUtil.findHighestCounter(eq(dummyFiles), eq(stemRegex))).thenReturn(5);
        when(mockTbrp.getParentsRawFileProperty()).thenReturn("parent.raw");
        setCompressionMode(mockTbrp, CompressionMode.GZ);
        fnatp.computeCurrentPeriodsHighestCounterValue(stemRegex);
        assertEquals(6, fnatp.currentPeriodsCounter, "Counter must be incremented only once even if both conditions are true");
    }

    /**
     * Group: Null stemRegex parameter – expect NullPointerException from the static utility.
     */
    @Test
    void whenStemRegexIsNull_NullPointerExceptionPropagates() {
        String stemRegex = null;
        fileFilterUtilMock.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(any(File.class), isNull())).thenThrow(new NullPointerException("stemRegex is null"));
        assertThrows(NullPointerException.class, () -> fnatp.computeCurrentPeriodsHighestCounterValue(stemRegex), "Method should propagate NullPointerException when stemRegex is null");
    }

    /**
     * Group: Empty stemRegex leads to no matches – counter should be 0.
     */
    @Test
    void whenStemRegexEmpty_counterIsZero() {
        String stemRegex = "";
        fileFilterUtilMock.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(any(File.class), eq(stemRegex))).thenReturn(new File[0]);
        fnatp.computeCurrentPeriodsHighestCounterValue(stemRegex);
        assertEquals(0, fnatp.currentPeriodsCounter, "Empty regex results in no matches, counter must be 0");
    }

    /**
     * Group: Highest counter zero – no increment.
     */
    @Test
    void whenHighestCounterZero_noIncrement_counterZero() {
        String stemRegex = "log-.*";
        File[] dummyFiles = { new File("log.0") };
        fileFilterUtilMock.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(any(File.class), eq(stemRegex))).thenReturn(dummyFiles);
        fileFilterUtilMock.when(() -> FileFilterUtil.findHighestCounter(eq(dummyFiles), eq(stemRegex))).thenReturn(0);
        when(mockTbrp.getParentsRawFileProperty()).thenReturn(null);
        setCompressionMode(mockTbrp, CompressionMode.NONE);
        fnatp.computeCurrentPeriodsHighestCounterValue(stemRegex);
        assertEquals(0, fnatp.currentPeriodsCounter, "Highest counter 0 with no extra conditions must stay 0");
    }

    /**
     * Group: Highest counter zero – increment due to parentsRawFileProperty.
     */
    @Test
    void whenHighestCounterZero_parentRawFileProperty_counterIsOne() {
        String stemRegex = "log-.*";
        File[] dummyFiles = { new File("log.0") };
        fileFilterUtilMock.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(any(File.class), eq(stemRegex))).thenReturn(dummyFiles);
        fileFilterUtilMock.when(() -> FileFilterUtil.findHighestCounter(eq(dummyFiles), eq(stemRegex))).thenReturn(0);
        when(mockTbrp.getParentsRawFileProperty()).thenReturn("parent.raw");
        setCompressionMode(mockTbrp, CompressionMode.NONE);
        fnatp.computeCurrentPeriodsHighestCounterValue(stemRegex);
        assertEquals(1, fnatp.currentPeriodsCounter, "Counter must become 1 because of non‑null parentsRawFileProperty");
    }

    /**
     * Group: Highest counter zero – increment due to compression mode.
     */
    @Test
    void whenHighestCounterZero_compressionMode_counterIsOne() {
        String stemRegex = "log-.*";
        File[] dummyFiles = { new File("log.0") };
        fileFilterUtilMock.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(any(File.class), eq(stemRegex))).thenReturn(dummyFiles);
        fileFilterUtilMock.when(() -> FileFilterUtil.findHighestCounter(eq(dummyFiles), eq(stemRegex))).thenReturn(0);
        when(mockTbrp.getParentsRawFileProperty()).thenReturn(null);
        setCompressionMode(mockTbrp, CompressionMode.GZ);
        fnatp.computeCurrentPeriodsHighestCounterValue(stemRegex);
        assertEquals(1, fnatp.currentPeriodsCounter, "Counter must become 1 because compressionMode != NONE");
    }

    /**
     * Group: Highest counter zero – both increment conditions (still only one increment).
     */
    @Test
    void whenHighestCounterZero_bothConditions_counterIsOne() {
        String stemRegex = "log-.*";
        File[] dummyFiles = { new File("log.0") };
        fileFilterUtilMock.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(any(File.class), eq(stemRegex))).thenReturn(dummyFiles);
        fileFilterUtilMock.when(() -> FileFilterUtil.findHighestCounter(eq(dummyFiles), eq(stemRegex))).thenReturn(0);
        when(mockTbrp.getParentsRawFileProperty()).thenReturn("parent.raw");
        setCompressionMode(mockTbrp, CompressionMode.GZ);
        fnatp.computeCurrentPeriodsHighestCounterValue(stemRegex);
        assertEquals(1, fnatp.currentPeriodsCounter, "Only a single increment should occur even when both conditions are true");
    }

    /**
     * Group: Counter overflow with increment.
     * Highest counter = Integer.MAX_VALUE, increment leads to Integer.MIN_VALUE.
     */
    @Test
    void whenCounterAtMaxValue_incrementCausesOverflow() {
        String stemRegex = "log-.*";
        File[] dummyFiles = { new File("log.max") };
        fileFilterUtilMock.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(any(File.class), eq(stemRegex))).thenReturn(dummyFiles);
        fileFilterUtilMock.when(() -> FileFilterUtil.findHighestCounter(eq(dummyFiles), eq(stemRegex))).thenReturn(Integer.MAX_VALUE);
        when(mockTbrp.getParentsRawFileProperty()).thenReturn("parent.raw");
        setCompressionMode(mockTbrp, CompressionMode.NONE);
        fnatp.computeCurrentPeriodsHighestCounterValue(stemRegex);
        assertEquals(Integer.MIN_VALUE, fnatp.currentPeriodsCounter, "Incrementing Integer.MAX_VALUE must wrap to Integer.MIN_VALUE");
    }

    /**
     * Group: Parent directory null leads to zero counter.
     * The overridden {@code getCurrentPeriodsFileNameWithoutCompressionSuffix()} returns a filename without a path.
     */
    @Test
    void whenParentDirIsNull_counterIsZero() {
        TestableSizeAndTimeBasedFNATP<Object> fnatpNoParent = new TestableSizeAndTimeBasedFNATP<>() {

            @Override
            public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
                // No directory component → parentDir == null
                return "app.log";
            }
        };
        fnatpNoParent.setTbrp(mockTbrp);
        String stemRegex = "log-.*";
        fileFilterUtilMock.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(isNull(), eq(stemRegex))).thenReturn(null);
        fnatpNoParent.computeCurrentPeriodsHighestCounterValue(stemRegex);
        assertEquals(0, fnatpNoParent.currentPeriodsCounter, "When parent directory is null the method should set counter to 0");
    }

    /**
     * Group: Null current period filename leads to NullPointerException.
     */
    @Test
    void whenCurrentPeriodFileNameIsNull_NullPointerExceptionPropagates() {
        TestableSizeAndTimeBasedFNATP<Object> fnatpNullFile = new TestableSizeAndTimeBasedFNATP<>() {

            @Override
            public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
                // forces NPE in new File(null)
                return null;
            }
        };
        fnatpNullFile.setTbrp(mockTbrp);
        assertThrows(NullPointerException.class, () -> fnatpNullFile.computeCurrentPeriodsHighestCounterValue("log-.*"), "A null filename should cause NullPointerException before any static calls");
    }

    /**
     * Group: Invalid stemRegex pattern throws {@link PatternSyntaxException}.
     */
    @Test
    void whenStemRegexInvalid_PatternSyntaxExceptionPropagates() {
        String stemRegex = "[unclosed";
        fileFilterUtilMock.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(any(File.class), eq(stemRegex))).thenThrow(new PatternSyntaxException("Unclosed character class", stemRegex, -1));
        assertThrows(PatternSyntaxException.class, () -> fnatp.computeCurrentPeriodsHighestCounterValue(stemRegex), "Invalid regex should propagate PatternSyntaxException");
    }

    /**
     * Group: Null {@code tbrp} leads to NullPointerException after the highest counter is found.
     */
    @Test
    void whenTbrpIsNull_NullPointerExceptionPropagates() {
        fnatp.setTbrp(null);
        String stemRegex = "log-.*";
        File[] dummyFiles = { new File("log.5") };
        fileFilterUtilMock.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(any(File.class), eq(stemRegex))).thenReturn(dummyFiles);
        fileFilterUtilMock.when(() -> FileFilterUtil.findHighestCounter(eq(dummyFiles), eq(stemRegex))).thenReturn(5);
        assertThrows(NullPointerException.class, () -> fnatp.computeCurrentPeriodsHighestCounterValue(stemRegex), "With a null tbrp the method should throw NullPointerException when accessing its fields");
    }

    /**
     * Group: Null {@code compressionMode} field leads to NullPointerException.
     */
    @Test
    void whenCompressionModeIsNull_NullPointerExceptionPropagates() throws Exception {
        // Set compressionMode to null via reflection.
        Field f = TimeBasedRollingPolicy.class.getDeclaredField("compressionMode");
        f.setAccessible(true);
        f.set(mockTbrp, null);
        when(mockTbrp.getParentsRawFileProperty()).thenReturn(null);
        String stemRegex = "log-.*";
        File[] dummyFiles = { new File("log.5") };
        fileFilterUtilMock.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(any(File.class), eq(stemRegex))).thenReturn(dummyFiles);
        fileFilterUtilMock.when(() -> FileFilterUtil.findHighestCounter(eq(dummyFiles), eq(stemRegex))).thenReturn(5);
        assertThrows(NullPointerException.class, () -> fnatp.computeCurrentPeriodsHighestCounterValue(stemRegex), "Null compressionMode should cause NullPointerException when evaluated");
    }

    /**
     * Group: Matching array contains a null element causing NPE in {@code findHighestCounter}.
     */
    @Test
    void whenMatchingArrayContainsNullElement_findHighestCounterThrowsNPE() {
        String stemRegex = "log-.*";
        File[] arrayWithNull = { new File("log.1"), null, new File("log.3") };
        fileFilterUtilMock.when(() -> FileFilterUtil.filesInFolderMatchingStemRegex(any(File.class), eq(stemRegex))).thenReturn(arrayWithNull);
        fileFilterUtilMock.when(() -> FileFilterUtil.findHighestCounter(eq(arrayWithNull), eq(stemRegex))).thenThrow(new NullPointerException("null element in array"));
        assertThrows(NullPointerException.class, () -> fnatp.computeCurrentPeriodsHighestCounterValue(stemRegex), "Null element inside the matching array should cause NullPointerException");
    }
}
