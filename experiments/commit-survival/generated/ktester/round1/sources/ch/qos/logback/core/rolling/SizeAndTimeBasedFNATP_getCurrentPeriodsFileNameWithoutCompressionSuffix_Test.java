package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.FileNamePattern;
import java.time.Instant;
import java.util.Date;
import java.util.stream.Stream;
import java.lang.reflect.Field;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link SizeAndTimeBasedFNATP#getCurrentPeriodsFileNameWithoutCompressionSuffix()}.
 */
@ExtendWith(MockitoExtension.class)
// class SizeAndTimeBasedFNATP_getCurrentPeriodsFileNameWithoutCompressionSuffix_Test
        extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

    /**
     * Helper to set (possibly protected) fields via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (NoSuchFieldException nsfe) {
            // The field might be declared in a superclass
            Class<?> cls = target.getClass().getSuperclass();
            while (cls != null) {
                try {
                    Field f = cls.getDeclaredField(fieldName);
                    f.setAccessible(true);
                    f.set(target, value);
                    return;
                } catch (NoSuchFieldException ignored) {
                    cls = cls.getSuperclass();
                }
            }
            throw new RuntimeException("Field '" + fieldName + "' not found in class hierarchy.", nsfe);
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    private static Stream<Arguments> provideNormalOperationCases() {
        return Stream.of(
                arguments("Default counter 0 on 2023‑01‑01", 0, "2023-01-01T00:00:00Z", "log-2023-01-01-0.log"),
                arguments("Counter 5 on 2023‑01‑01", 5, "2023-01-01T00:00:00Z", "log-2023-01-01-5.log"),
                arguments("Large counter 12345 on 2023‑12‑31", 12345, "2023-12-31T00:00:00Z", "log-2023-12-31-12345.log"),
                arguments("Historic date 1999‑12‑31, counter 0", 0, "1999-12-31T00:00:00Z", "log-1999-12-31-0.log"),
                arguments("Future date 2099‑01‑01, counter 0", 0, "2099-01-01T00:00:00Z", "log-2099-01-01-0.log"),
                arguments("Negative counter -1 on 2023‑03‑15", -1, "2023-03-15T00:00:00Z", "log-2023-03-15--1.log"),
                arguments("Epoch date 1970‑01‑01, counter 0", 0, "1970-01-01T00:00:00Z", "log-1970-01-01-0.log")
        );
    }

    @Test
    void getCurrentPeriodsFileNameWithoutCompressionSuffix_delegatesToPattern_andReturnsResult() throws Exception {
        // --------- GIVEN ----------
        SizeAndTimeBasedFNATP<Object> fnatp = new SizeAndTimeBasedFNATP<>();
        @SuppressWarnings("unchecked")
        TimeBasedRollingPolicy<Object> mockTbrp = mock(TimeBasedRollingPolicy.class);
        FileNamePattern mockPattern = mock(FileNamePattern.class);
        setField(mockTbrp, "fileNamePatternWithoutCompSuffix", mockPattern);

        Date dateInCurrentPeriod = new Date(0L);
        int currentCounter = 7;
        String expectedFileName = "myLog-1970-01-01.7";

        when(mockPattern.convertMultipleArguments(dateInCurrentPeriod, currentCounter)).thenReturn(expectedFileName);

        setField(fnatp, "tbrp", mockTbrp);
        setField(fnatp, "dateInCurrentPeriod", dateInCurrentPeriod);
        setField(fnatp, "currentPeriodsCounter", currentCounter);

        // --------- WHEN ----------
        String actualFileName = fnatp.getCurrentPeriodsFileNameWithoutCompressionSuffix();

        // --------- THEN ----------
        assertEquals(expectedFileName, actualFileName,
                "The method should return the value produced by the FileNamePattern conversion.");
        verify(mockPattern, times(1)).convertMultipleArguments(dateInCurrentPeriod, currentCounter);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideNormalOperationCases")
    void getCurrentPeriodsFileNameWithoutCompressionSuffix_normalOperation(String description, int counter,
                                                                            String isoDate, String expectedFileName) throws Exception {
        // ----- GIVEN -------------------------------------------------------
        SizeAndTimeBasedFNATP<Object> fnatp = new SizeAndTimeBasedFNATP<>();
        TimeBasedRollingPolicy<Object> realTbrp = new TimeBasedRollingPolicy<>();
        FileNamePattern mockPattern = mock(FileNamePattern.class);
        when(mockPattern.convertMultipleArguments(Instant.parse(isoDate), counter)).thenReturn(expectedFileName);
        setField(realTbrp, "fileNamePatternWithoutCompSuffix", mockPattern);

        setField(fnatp, "tbrp", realTbrp);
        setField(fnatp, "dateInCurrentPeriod", Instant.parse(isoDate));
        setField(fnatp, "currentPeriodsCounter", counter);

        // ----- WHEN --------------------------------------------------------
        String actual = fnatp.getCurrentPeriodsFileNameWithoutCompressionSuffix();

        // ----- THEN --------------------------------------------------------
        assertEquals(expectedFileName, actual, "The method must return exactly the value produced by the pattern.");
        verify(mockPattern, times(1)).convertMultipleArguments(Instant.parse(isoDate), counter);
    }

    @Test
    void getCurrentPeriodsFileNameWithoutCompressionSuffix_nullTbrp_throwsNPE() throws Exception {
        SizeAndTimeBasedFNATP<Object> fnatp = new SizeAndTimeBasedFNATP<>();
        setField(fnatp, "tbrp", null);
        setField(fnatp, "dateInCurrentPeriod", Instant.now());
        setField(fnatp, "currentPeriodsCounter", 0);
        assertThrows(NullPointerException.class,
                fnatp::getCurrentPeriodsFileNameWithoutCompressionSuffix,
                "Calling the method with a null tbrp should throw NPE");
    }

    @Test
    void getCurrentPeriodsFileNameWithoutCompressionSuffix_nullPattern_throwsNPE() throws Exception {
        SizeAndTimeBasedFNATP<Object> fnatp = new SizeAndTimeBasedFNATP<>();
        TimeBasedRollingPolicy<Object> realTbrp = new TimeBasedRollingPolicy<>();
        setField(realTbrp, "fileNamePatternWithoutCompSuffix", null);
        setField(fnatp, "tbrp", realTbrp);
        setField(fnatp, "dateInCurrentPeriod", Instant.now());
        setField(fnatp, "currentPeriodsCounter", 0);
        assertThrows(NullPointerException.class,
                fnatp::getCurrentPeriodsFileNameWithoutCompressionSuffix,
                "If the pattern inside tbrp is null, a NPE should be thrown");
    }

    @Test
    void getCurrentPeriodsFileNameWithoutCompressionSuffix_nullDate_throwsNPE() throws Exception {
        SizeAndTimeBasedFNATP<Object> fnatp = new SizeAndTimeBasedFNATP<>();
        TimeBasedRollingPolicy<Object> realTbrp = new TimeBasedRollingPolicy<>();
        FileNamePattern mockPattern = mock(FileNamePattern.class);
        setField(realTbrp, "fileNamePatternWithoutCompSuffix", mockPattern);
        setField(fnatp, "tbrp", realTbrp);
        setField(fnatp, "dateInCurrentPeriod", null);
        setField(fnatp, "currentPeriodsCounter", 0);
        assertThrows(NullPointerException.class,
                fnatp::getCurrentPeriodsFileNameWithoutCompressionSuffix,
                "A null dateInCurrentPeriod should cause a NPE when the pattern is invoked");
    }

    @Test
    void getCurrentPeriodsFileNameWithoutCompressionSuffix_patternThrowsIllegalArgumentException() throws Exception {
        SizeAndTimeBasedFNATP<Object> fnatp = new SizeAndTimeBasedFNATP<>();
        TimeBasedRollingPolicy<Object> realTbrp = new TimeBasedRollingPolicy<>();
        FileNamePattern mockPattern = mock(FileNamePattern.class);
        when(mockPattern.convertMultipleArguments(any(), anyInt()))
                .thenThrow(new IllegalArgumentException("invalid pattern"));
        setField(realTbrp, "fileNamePatternWithoutCompSuffix", mockPattern);
        setField(fnatp, "tbrp", realTbrp);
        setField(fnatp, "dateInCurrentPeriod", Instant.now());
        setField(fnatp, "currentPeriodsCounter", 0);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                fnatp::getCurrentPeriodsFileNameWithoutCompressionSuffix,
                "The IllegalArgumentException from the pattern must propagate");
        assertEquals("invalid pattern", ex.getMessage());
    }

    @Test
    void getCurrentPeriodsFileNameWithoutCompressionSuffix_patternThrowsNullPointerException() throws Exception {
        SizeAndTimeBasedFNATP<Object> fnatp = new SizeAndTimeBasedFNATP<>();
        TimeBasedRollingPolicy<Object> realTbrp = new TimeBasedRollingPolicy<>();
        FileNamePattern mockPattern = mock(FileNamePattern.class);
        when(mockPattern.convertMultipleArguments(any(), anyInt()))
                .thenThrow(new NullPointerException("missing token"));
        setField(realTbrp, "fileNamePatternWithoutCompSuffix", mockPattern);
        setField(fnatp, "tbrp", realTbrp);
        setField(fnatp, "dateInCurrentPeriod", Instant.now());
        setField(fnatp, "currentPeriodsCounter", 3);
        NullPointerException ex = assertThrows(NullPointerException.class,
                fnatp::getCurrentPeriodsFileNameWithoutCompressionSuffix,
                "The NullPointerException from the pattern must propagate");
        assertEquals("missing token", ex.getMessage());
    }

    @Test
    void getCurrentPeriodsFileNameWithoutCompressionSuffix_patternReturnsEmptyString() throws Exception {
        SizeAndTimeBasedFNATP<Object> fnatp = new SizeAndTimeBasedFNATP<>();
        TimeBasedRollingPolicy<Object> realTbrp = new TimeBasedRollingPolicy<>();
        FileNamePattern mockPattern = mock(FileNamePattern.class);
        when(mockPattern.convertMultipleArguments(any(), anyInt())).thenReturn("");
        setField(realTbrp, "fileNamePatternWithoutCompSuffix", mockPattern);
        setField(fnatp, "tbrp", realTbrp);
        setField(fnatp, "dateInCurrentPeriod", Instant.parse("2023-01-01T00:00:00Z"));
        setField(fnatp, "currentPeriodsCounter", 0);
        String result = fnatp.getCurrentPeriodsFileNameWithoutCompressionSuffix();
        assertEquals("", result, "An empty string returned by the pattern must be propagated unchanged");
    }

    @Test
    void getCurrentPeriodsFileNameWithoutCompressionSuffix_patternReturnsSpecialChars() throws Exception {
        SizeAndTimeBasedFNATP<Object> fnatp = new SizeAndTimeBasedFNATP<>();
        TimeBasedRollingPolicy<Object> realTbrp = new TimeBasedRollingPolicy<>();
        FileNamePattern mockPattern = mock(FileNamePattern.class);
        String special = "log_2023-12-31_42_!@#.log";
        when(mockPattern.convertMultipleArguments(Instant.parse("2023-12-31T23:59:59Z"), 42)).thenReturn(special);
        setField(realTbrp, "fileNamePatternWithoutCompSuffix", mockPattern);
        setField(fnatp, "tbrp", realTbrp);
        setField(fnatp, "dateInCurrentPeriod", Instant.parse("2023-12-31T23:59:59Z"));
        setField(fnatp, "currentPeriodsCounter", 42);
        String result = fnatp.getCurrentPeriodsFileNameWithoutCompressionSuffix();
        assertEquals(special, result, "The exact string (including special characters) must be returned unchanged");
    }

    /**
     * Returns the file name for the current period without any compression suffix.
     *
     * @return the file name generated by the {@link FileNamePattern} associated with
     *         the {@link TimeBasedRollingPolicy}.
     * @throws NullPointerException if {@code tbrp}, the pattern inside {@code tbrp},
     *         or {@code dateInCurrentPeriod} is {@code null}.
     */
//     @Override
//     public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
//         if (tbrp == null) {
//             throw new NullPointerException("TimeBasedRollingPolicy (tbrp) is null");
//         }
//         FileNamePattern fnp = tbrp.fileNamePatternWithoutCompSuffix;
//         if (fnp == null) {
//             throw new NullPointerException("FileNamePattern (fileNamePatternWithoutCompSuffix) is null");
//         }
//         if (dateInCurrentPeriod == null) {
//             throw new NullPointerException("dateInCurrentPeriod is null");
//         }
//         // The base class stores the date as an Object; we know it is an Instant.
//         return fnp.convertMultipleArguments((Instant) dateInCurrentPeriod, currentPeriodsCounter);
//     }
}