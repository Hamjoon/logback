package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Date;

import static org.junit.Assert.*;

public class SizeAndTimeBasedFNATP_getCurrentPeriodsFileNameWithoutCompressionSuffix_7_SBTest {

    /**
     * Utility that walks the class hierarchy to find a declared field.
     */
    private static Field findField(Class<?> startClass, String fieldName) throws NoSuchFieldException {
        Class<?> clazz = startClass;
        while (clazz != null) {
            try {
                Field f = clazz.getDeclaredField(fieldName);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException e) {
                clazz = clazz.getSuperclass();
            }
        }
        throw new NoSuchFieldException(fieldName);
    }

    @Test
    public void testGetCurrentPeriodsFileNameWithoutCompressionSuffix() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create the FNATP instance (type parameter is irrelevant for this test)
        // -----------------------------------------------------------------
        SizeAndTimeBasedFNATP<Object> fnatp = new SizeAndTimeBasedFNATP<>();

        // -----------------------------------------------------------------
        // 2. Mock the TimeBasedRollingPolicy and its FileNamePattern
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        TimeBasedRollingPolicy<Object> tbrpMock = Mockito.mock(TimeBasedRollingPolicy.class);
        FileNamePattern fileNamePatternMock = Mockito.mock(FileNamePattern.class);

        // -----------------------------------------------------------------
        // 3. Stub the conversion method to return a predictable file name
        // -----------------------------------------------------------------
        String expectedFileName = "mylog-2023-01-01.0.log";
        Mockito.when(fileNamePatternMock.convertMultipleArguments(Mockito.any(Date.class), Mockito.anyInt()))
                .thenReturn(expectedFileName);

        // -----------------------------------------------------------------
        // 4. Inject the mocked FileNamePattern into the mocked TimeBasedRollingPolicy
        // -----------------------------------------------------------------
        Field patternField = findField(TimeBasedRollingPolicy.class, "fileNamePatternWithoutCompSuffix");
        patternField.set(tbrpMock, fileNamePatternMock);

        // -----------------------------------------------------------------
        // 5. Inject the mocked TimeBasedRollingPolicy into the FNATP instance
        // -----------------------------------------------------------------
        Field tbrpField = findField(SizeAndTimeBasedFNATP.class, "tbrp");
        tbrpField.set(fnatp, tbrpMock);

        // -----------------------------------------------------------------
        // 6. Set the dateInCurrentPeriod and currentPeriodsCounter fields on the FNATP instance
        // -----------------------------------------------------------------
        Date testDate = new Date(0L); // epoch

        Field dateField = findField(SizeAndTimeBasedFNATP.class, "dateInCurrentPeriod");
        dateField.set(fnatp, testDate);

        Field counterField = findField(SizeAndTimeBasedFNATP.class, "currentPeriodsCounter");
        counterField.setInt(fnatp, 5);

        // -----------------------------------------------------------------
        // 7. Invoke the method under test
        // -----------------------------------------------------------------
        String actualFileName = fnatp.getCurrentPeriodsFileNameWithoutCompressionSuffix();

        // -----------------------------------------------------------------
        // 8. Verify that the result matches the stubbed value
        // -----------------------------------------------------------------
        assertEquals(
                "The file name returned by getCurrentPeriodsFileNameWithoutCompressionSuffix() " +
                "should be the one produced by the mocked FileNamePattern.",
                expectedFileName,
                actualFileName);
    }
}
