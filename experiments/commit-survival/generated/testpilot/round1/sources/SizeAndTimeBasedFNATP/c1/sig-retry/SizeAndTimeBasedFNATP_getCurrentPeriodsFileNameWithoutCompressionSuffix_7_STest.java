package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextBase;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Test for {@link SizeAndTimeBasedFNATP#getCurrentPeriodsFileNameWithoutCompressionSuffix()}.
 */
public class SizeAndTimeBasedFNATP_getCurrentPeriodsFileNameWithoutCompressionSuffix_7_STest {

    @Test
    public void testGetCurrentPeriodsFileNameWithoutCompressionSuffix() throws Exception {
        // ------------------------------------------------------------
        // 1. Set up a Logback context (required by the policy)
        // ------------------------------------------------------------
        ContextBase context = new ContextBase();

        // ------------------------------------------------------------
        // 2. Create the SizeAndTimeBasedFNATP instance and configure it
        // ------------------------------------------------------------
        SizeAndTimeBasedFNATP<Object> fnatp = new SizeAndTimeBasedFNATP<>();

        // a) give it a (mock) parent appender – the policy expects a parent
        RollingFileAppender<Object> mockAppender = Mockito.mock(RollingFileAppender.class);
        fnatp.setParent(mockAppender);

        // b) set the context
        fnatp.setContext(context);

        // c) define a file name pattern that includes a date, an index (%i) and a compression suffix
        //    The expected result should have the date and index substituted, but the ".gz"
        //    compression suffix stripped.
        String pattern = "logs/app-%d{yyyy-MM-dd}.%i.log.gz";
        fnatp.setFileNamePattern(pattern);

        // d) a max file size is required for the policy to start
        fnatp.setMaxFileSize(FileSize.valueOf("10KB"));

        // e) start the policy – this parses the pattern and determines the compression mode
        fnatp.start();
        assertTrue("Policy should have started successfully", fnatp.isStarted());

        // ------------------------------------------------------------
        // 3. Fix the current time to a known instant (2020‑01‑02 03:04:05 UTC)
        // ------------------------------------------------------------
        long fixedEpochMillis = 1577922245000L; // 2020-01-02T03:04:05Z

        // SizeAndTimeBasedFNATP inherits the field `currentTimeInMillis` from
        // TimeBasedFileNamingAndTriggeringPolicyBase. The field is protected, so we set it via reflection.
        Field currentTimeField = SizeAndTimeBasedFNATP.class
                .getSuperclass()                     // TimeBasedFileNamingAndTriggeringPolicyBase
                .getDeclaredField("currentTimeInMillis");
        currentTimeField.setAccessible(true);
        currentTimeField.setLong(fnatp, fixedEpochMillis);

        // ------------------------------------------------------------
        // 4. Invoke the method under test
        // ------------------------------------------------------------
        String actualFileName = fnatp.getCurrentPeriodsFileNameWithoutCompressionSuffix();

        // ------------------------------------------------------------
        // 5. Verify the result
        // ------------------------------------------------------------
        // Expected: date part = 2020-01-02, index part = 0 (first file of the period),
        // compression suffix ".gz" removed.
        String expectedFileName = "logs/app-2020-01-02.0.log";

        assertNotNull("Returned file name must not be null", actualFileName);
        assertEquals("File name without compression suffix is incorrect", expectedFileName, actualFileName);
    }
}
