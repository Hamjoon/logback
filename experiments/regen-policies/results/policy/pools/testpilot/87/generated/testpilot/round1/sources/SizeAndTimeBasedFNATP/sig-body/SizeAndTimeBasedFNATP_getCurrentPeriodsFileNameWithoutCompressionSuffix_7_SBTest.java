package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Date;

import static org.junit.Assert.*;

public class SizeAndTimeBasedFNATP_getCurrentPeriodsFileNameWithoutCompressionSuffix_7_SBTest {

    @Test
    public void testGetCurrentPeriodsFileNameWithoutCompressionSuffix() throws Exception {
        // Create the FNATP instance (type parameter is irrelevant for this test)
        SizeAndTimeBasedFNATP<Object> fnatp = new SizeAndTimeBasedFNATP<>();

        // Mock the TimeBasedRollingPolicy and its FileNamePattern
        @SuppressWarnings("unchecked")
        TimeBasedRollingPolicy<Object> tbrpMock = Mockito.mock(TimeBasedRollingPolicy.class);
        FileNamePattern fileNamePatternMock = Mockito.mock(FileNamePattern.class);

        // Define the values we expect to be returned
        String expectedFileName = "mylog-2023-01-01.0.log";

        // Stub the conversion method
        Mockito.when(fileNamePatternMock.convertMultipleArguments(Mockito.any(Date.class), Mockito.anyInt()))
                .thenReturn(expectedFileName);

        // Inject the mocked FileNamePattern into the mocked TimeBasedRollingPolicy
        Field patternField = TimeBasedRollingPolicy.class.getDeclaredField("fileNamePatternWithoutCompSuffix");
        patternField.setAccessible(true);
        patternField.set(tbrpMock, fileNamePatternMock);

        // Inject the mocked TimeBasedRollingPolicy into the FNATP instance
        Field tbrpField = SizeAndTimeBasedFNATP.class.getDeclaredField("tbrp");
        tbrpField.setAccessible(true);
        tbrpField.set(fnatp, tbrpMock);

        // Set the dateInCurrentPeriod and currentPeriodsCounter fields on the FNATP instance
        Date testDate = new Date(0L); // epoch
        Field dateField = SizeAndTimeBasedFNATP.class.getDeclaredField("dateInCurrentPeriod");
        dateField.setAccessible(true);
        dateField.set(fnatp, testDate);

        Field counterField = SizeAndTimeBasedFNATP.class.getDeclaredField("currentPeriodsCounter");
        counterField.setAccessible(true);
        counterField.setInt(fnatp, 5);

        // Invoke the method under test
        String actualFileName = fnatp.getCurrentPeriodsFileNameWithoutCompressionSuffix();

        // Verify that the result matches the stubbed value
        assertEquals("The file name returned by getCurrentPeriodsFileNameWithoutCompressionSuffix() " +
                     "should be the one produced by the mocked FileNamePattern.", expectedFileName, actualFileName);
    }
}
