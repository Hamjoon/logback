package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;

import static org.junit.Assert.*;

public class SizeAndTimeBasedFNATP_getCurrentPeriodsFileNameWithoutCompressionSuffix_7_STest {

    @Test
    public void testGetCurrentPeriodsFileNameWithoutCompressionSuffix() {
        // ----- scenario 1 : pattern with compression suffix (e.g., .gz) -----
        SizeAndTimeBasedFNATP<Object> fnatp = new SizeAndTimeBasedFNATP<>();
        fnatp.setContext(new ContextBase());

        // pattern that includes a compression suffix
        FileNamePattern patternWithComp = new FileNamePattern(
                "logs/app-%d{yyyy-MM-dd}.%i.log.gz",
                fnatp.getContext()
        );
        fnatp.setFileNamePattern(patternWithComp);
        fnatp.start();

        // simulate the file name that would have been generated for the current period
        String currentFileWithComp = "logs/app-2023-01-01.0.log.gz";
        fnatp.setCurrentFileName(currentFileWithComp);

        // the method under test should strip the ".gz" suffix
        String resultWithoutComp = fnatp.getCurrentPeriodsFileNameWithoutCompressionSuffix();
        assertEquals("logs/app-2023-01-01.0.log", resultWithoutComp);

        // ----- scenario 2 : pattern without any compression suffix -----
        // re‑configure the same instance with a pattern that has no compression suffix
        FileNamePattern patternNoComp = new FileNamePattern(
                "logs/app-%d{yyyy-MM-dd}.%i.log",
                fnatp.getContext()
        );
        fnatp.setFileNamePattern(patternNoComp);
        fnatp.start();

        String currentFileNoComp = "logs/app-2023-01-02.1.log";
        fnatp.setCurrentFileName(currentFileNoComp);

        // when there is no compression suffix the method should return the name unchanged
        String resultNoComp = fnatp.getCurrentPeriodsFileNameWithoutCompressionSuffix();
        assertEquals(currentFileNoComp, resultNoComp);
    }
}
