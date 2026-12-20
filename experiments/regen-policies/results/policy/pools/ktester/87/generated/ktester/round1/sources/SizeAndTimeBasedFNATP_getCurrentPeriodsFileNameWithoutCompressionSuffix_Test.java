package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import static org.mockito.ArgumentMatchers.*;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;

@ExtendWith(MockitoExtension.class)
class SizeAndTimeBasedFNATP_getCurrentPeriodsFileNameWithoutCompressionSuffix_Test {

    private TestableSizeAndTimeBasedFNATP<Object> policy;

    private TimeBasedRollingPolicy<Object> tbrp;

    private FileNamePattern fileNamePatternWithoutCompSuffix;

    /**
     * Concrete subclass that gives us package‑private setters for the protected state.
     */
    private static class TestableSizeAndTimeBasedFNATP<E> extends SizeAndTimeBasedFNATP<E> {

        void setTbrp(TimeBasedRollingPolicy<E> tbrp) {
            this.tbrp = tbrp;
        }

        /**
         * Set using an {@link Instant}.
         */
        void setDateInCurrentPeriod(Instant i) {
            this.dateInCurrentPeriod = i;
        }

        /**
         * Convenience overload that accepts a {@link Date}.
         */
        void setDateInCurrentPeriod(Date d) {
            this.dateInCurrentPeriod = (d == null ? null : d.toInstant());
        }

        void setCurrentPeriodsCounter(int c) {
            this.currentPeriodsCounter = c;
        }
    }

    /**
     * Simple user‑defined unchecked exception used in one of the test cases.
     */
    private static class MyUncheckedException extends RuntimeException {

        MyUncheckedException(String msg) {
            super(msg);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create the mock that will be used for the file‑name pattern.
        fileNamePatternWithoutCompSuffix = mock(FileNamePattern.class);
        // Create a real TimeBasedRollingPolicy instance – only the field we need is
        // {@code fileNamePatternWithoutCompSuffix}, which is package‑private in Logback
        // and therefore directly assignable from the test package.
        tbrp = new TimeBasedRollingPolicy<>();
        // Inject the mocked pattern.
        tbrp.fileNamePatternWithoutCompSuffix = fileNamePatternWithoutCompSuffix;
        // Build the concrete policy under test.
        policy = new TestableSizeAndTimeBasedFNATP<>();
        policy.setTbrp(tbrp);
        // epoch start – deterministic
        policy.setDateInCurrentPeriod(new Date(0L));
        policy.setCurrentPeriodsCounter(7);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test contamination.
        reset(fileNamePatternWithoutCompSuffix);
    }

    private static Stream<Arguments> normalAndBoundaryProvider() {
        return Stream.of(// Normal behaviour
        Arguments.of(instant(2023, Calendar.JANUARY, 1), 0, "log-2023-01-01.0"), Arguments.of(instant(2023, Calendar.DECEMBER, 31), 5, "log-2023-12-31.5"), Arguments.of(instant(2024, Calendar.FEBRUARY, 29), 123, "log-2024-02-29.123"), // Boundary conditions
        Arguments.of(instant(1970, Calendar.JANUARY, 1), 0, "log-1970-01-01.0"), Arguments.of(instant(9999, Calendar.DECEMBER, 31), 1, "log-9999-12-31.1"), Arguments.of(instant(2023, Calendar.MARCH, 15), Integer.MAX_VALUE, "log-2023-03-15." + Integer.MAX_VALUE));
    }

    /**
     * Utility to create a {@link Date} representing midnight UTC of the given
     * year/month/day. The month parameter follows {@link Calendar} conventions
     * (0‑based).
     */
    private static Date date(int year, int month, int day) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.clear();
        cal.set(year, month, day, 0, 0, 0);
        return cal.getTime();
    }

    /**
     * Utility to create an {@link Instant} representing midnight UTC of the given
     * year/month/day. The month parameter follows {@link Calendar} conventions
     * (0‑based).
     */
    private static Instant instant(int year, int month, int day) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.clear();
        cal.set(year, month, day, 0, 0, 0);
        return Instant.ofEpochMilli(cal.getTimeInMillis());
    }

    @Test
    void getCurrentPeriodsFileNameWithoutCompressionSuffix_returnsConvertedFileName() {
        // GIVEN
        String expected = "app-log-1970-01-01.7";
        when(fileNamePatternWithoutCompSuffix.convertMultipleArguments(policy.dateInCurrentPeriod, policy.currentPeriodsCounter)).thenReturn(expected);
        // WHEN
        String actual = policy.getCurrentPeriodsFileNameWithoutCompressionSuffix();
        // THEN
        assertEquals(expected, actual, "The method should delegate to the FileNamePattern and return its result.");
        verify(fileNamePatternWithoutCompSuffix, times(1)).convertMultipleArguments(policy.dateInCurrentPeriod, policy.currentPeriodsCounter);
    }

//     @ParameterizedTest(name = "[{index}] date={0}, counter={1} ⇒ expected=''{2}''")
//     @MethodSource("normalAndBoundaryProvider")
//     void getCurrentPeriodsFileNameWithoutCompressionSuffix_variousInputs(Date date, int counter, String expected) {
//         // GIVEN – configure the policy state and stub the pattern
//         policy.setDateInCurrentPeriod(instant);
//         policy.setCurrentPeriodsCounter(counter);
//         when(fileNamePatternWithoutCompSuffix.convertMultipleArguments(instant, counter)).thenReturn(expected);
//         // WHEN
//         String actual = policy.getCurrentPeriodsFileNameWithoutCompressionSuffix();
//         // THEN
//         assertEquals(expected, actual, "Method should forward date and counter to the pattern and return its result.");
//         verify(fileNamePatternWithoutCompSuffix, times(1)).convertMultipleArguments(instant, counter);
//     }

    @Test
    void getCurrentPeriodsFileNameWithoutCompressionSuffix_patternReturnsEmptyString() {
        // GIVEN
        policy.setDateInCurrentPeriod(instant(2023, Calendar.APRIL, 1));
        policy.setCurrentPeriodsCounter(0);
        when(fileNamePatternWithoutCompSuffix.convertMultipleArguments(any(), anyInt())).thenReturn("");
        // WHEN
        String actual = policy.getCurrentPeriodsFileNameWithoutCompressionSuffix();
        // THEN
        assertEquals("", actual, "Empty string from pattern must be returned unchanged.");
    }

    @Test
    void getCurrentPeriodsFileNameWithoutCompressionSuffix_patternReturnsNull() {
        // GIVEN
        policy.setDateInCurrentPeriod(instant(2023, Calendar.APRIL, 1));
        policy.setCurrentPeriodsCounter(0);
        when(fileNamePatternWithoutCompSuffix.convertMultipleArguments(any(), anyInt())).thenReturn(null);
        // WHEN
        String actual = policy.getCurrentPeriodsFileNameWithoutCompressionSuffix();
        // THEN
        assertNull(actual, "Null result from pattern must be propagated unchanged.");
    }

    @Test
    void getCurrentPeriodsFileNameWithoutCompressionSuffix_patternReturnsCompressedName() {
        // GIVEN
        String compressed = "log-2023-04-01.0.gz";
        policy.setDateInCurrentPeriod(instant(2023, Calendar.APRIL, 1));
        policy.setCurrentPeriodsCounter(0);
        when(fileNamePatternWithoutCompSuffix.convertMultipleArguments(any(), anyInt())).thenReturn(compressed);
        // WHEN
        String actual = policy.getCurrentPeriodsFileNameWithoutCompressionSuffix();
        // THEN
        assertEquals(compressed, actual, "Method must not strip or modify a suffix that the pattern already provides.");
    }

    @Test
    void getCurrentPeriodsFileNameWithoutCompressionSuffix_nullTbrp_throwsNPE() {
        // GIVEN
        // directly set inherited field (same package)
        policy.setTbrp(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> policy.getCurrentPeriodsFileNameWithoutCompressionSuffix(), "Accessing a null tbrp should result in NPE.");
    }

    @Test
    void getCurrentPeriodsFileNameWithoutCompressionSuffix_nullPatternField_throwsNPE() {
        // GIVEN
        // pattern field is null
        tbrp.fileNamePatternWithoutCompSuffix = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> policy.getCurrentPeriodsFileNameWithoutCompressionSuffix(), "Null fileNamePatternWithoutCompSuffix field must cause NPE.");
    }

    @Test
    void getCurrentPeriodsFileNameWithoutCompressionSuffix_nullDateInCurrentPeriod_throwsNPE() {
        // GIVEN
        policy.setDateInCurrentPeriod((Instant) null);
        // The mock will be called with a null date; we let it throw NPE to simulate
        // the real implementation's behaviour.
        when(fileNamePatternWithoutCompSuffix.convertMultipleArguments(isNull(), anyInt())).thenThrow(new NullPointerException("date is null"));
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> policy.getCurrentPeriodsFileNameWithoutCompressionSuffix(), "Passing a null date to the pattern should propagate NPE.");
    }

    @Test
    void getCurrentPeriodsFileNameWithoutCompressionSuffix_patternThrowsRuntimeException() {
        // GIVEN
        RuntimeException runtimeEx = new RuntimeException("pattern error");
        when(fileNamePatternWithoutCompSuffix.convertMultipleArguments(any(), anyInt())).thenThrow(runtimeEx);
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> policy.getCurrentPeriodsFileNameWithoutCompressionSuffix(), "RuntimeException from pattern must propagate unchanged.");
        assertSame(runtimeEx, thrown);
    }

    @Test
    void getCurrentPeriodsFileNameWithoutCompressionSuffix_patternThrowsIllegalArgumentException() {
        // GIVEN
        IllegalArgumentException iae = new IllegalArgumentException("invalid argument");
        when(fileNamePatternWithoutCompSuffix.convertMultipleArguments(any(), anyInt())).thenThrow(iae);
        // WHEN / THEN
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> policy.getCurrentPeriodsFileNameWithoutCompressionSuffix(), "IllegalArgumentException must bubble up.");
        assertSame(iae, thrown);
    }

    @Test
    void getCurrentPeriodsFileNameWithoutCompressionSuffix_patternThrowsError() {
        // GIVEN
        AssertionError error = new AssertionError("serious error");
        when(fileNamePatternWithoutCompSuffix.convertMultipleArguments(any(), anyInt())).thenThrow(error);
        // WHEN / THEN
        AssertionError thrown = assertThrows(AssertionError.class, () -> policy.getCurrentPeriodsFileNameWithoutCompressionSuffix(), "Error must not be caught; it should propagate.");
        assertSame(error, thrown);
    }

    @Test
    void getCurrentPeriodsFileNameWithoutCompressionSuffix_patternThrowsIllegalStateException() {
        // GIVEN
        IllegalStateException ise = new IllegalStateException("illegal state in pattern");
        when(fileNamePatternWithoutCompSuffix.convertMultipleArguments(any(), anyInt())).thenThrow(ise);
        // WHEN / THEN
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> policy.getCurrentPeriodsFileNameWithoutCompressionSuffix(), "IllegalStateException must propagate.");
        assertSame(ise, thrown);
    }

    @Test
    void getCurrentPeriodsFileNameWithoutCompressionSuffix_patternThrowsCustomUncheckedException() {
        // GIVEN
        MyUncheckedException customEx = new MyUncheckedException("custom unchecked");
        when(fileNamePatternWithoutCompSuffix.convertMultipleArguments(any(), anyInt())).thenThrow(customEx);
        // WHEN / THEN
        MyUncheckedException thrown = assertThrows(MyUncheckedException.class, () -> policy.getCurrentPeriodsFileNameWithoutCompressionSuffix(), "Custom unchecked exception must propagate unchanged.");
        assertSame(customEx, thrown);
    }

    @Test
    void getCurrentPeriodsFileNameWithoutCompressionSuffix_negativeCounter_throwsIAE() {
        // GIVEN
        int negativeCounter = -1;
        policy.setCurrentPeriodsCounter(negativeCounter);
        IllegalArgumentException iae = new IllegalArgumentException("counter must be non-negative");
        when(fileNamePatternWithoutCompSuffix.convertMultipleArguments(any(), eq(negativeCounter))).thenThrow(iae);
        // WHEN / THEN
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> policy.getCurrentPeriodsFileNameWithoutCompressionSuffix(), "Negative counter should cause the pattern to throw IAE which propagates.");
        assertSame(iae, thrown);
    }
}