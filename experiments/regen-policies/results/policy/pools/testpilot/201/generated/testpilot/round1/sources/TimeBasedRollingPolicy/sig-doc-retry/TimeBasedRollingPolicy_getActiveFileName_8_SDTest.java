package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_getActiveFileName_8_SDTest {

    @Test
    @SuppressWarnings("unchecked")
    public void testGetActiveFileName() {
        // -----------------------------------------------------------------
        // Scenario 1 – user supplies an explicit active file name
        // -----------------------------------------------------------------
        ContextBase context = new ContextBase();

        // mock parent appender (the policy only needs a reference, no real I/O)
        RollingFileAppender<Object> parentMock = Mockito.mock(RollingFileAppender.class);
        parentMock.setContext(context); // give the mock a context (no‑op for mock)

        // the parent appender should report the explicit file name
        Mockito.when(parentMock.getFile()).thenReturn("myExplicitLog.log");

        TimeBasedRollingPolicy<Object> policyWithExplicitFile = new TimeBasedRollingPolicy<>();
        policyWithExplicitFile.setContext(context);
        policyWithExplicitFile.setParent(parentMock);
        // the API expects a String pattern, not a FileNamePattern instance
        policyWithExplicitFile.setFileNamePattern("test-%d{yyyy-MM-dd}.log");
        // no call to setFile() on the policy – the explicit file is supplied by the parent
        policyWithExplicitFile.start();

        // The policy must return exactly the user‑supplied name
        assertEquals("myExplicitLog.log", policyWithExplicitFile.getActiveFileName());

        policyWithExplicitFile.stop();

        // -----------------------------------------------------------------
        // Scenario 2 – no explicit file name, policy must generate one from pattern
        // -----------------------------------------------------------------
        TimeBasedRollingPolicy<Object> policyGenerated = new TimeBasedRollingPolicy<>();
        policyGenerated.setContext(context);
        policyGenerated.setParent(parentMock);
        policyGenerated.setFileNamePattern("generated-%d{yyyy-MM-dd}.log");
        // do NOT call setFile(...) – leave it null/empty so the policy generates a name
        policyGenerated.start();

        String activeFileName = policyGenerated.getActiveFileName();
        assertNotNull(activeFileName);

        // Expected suffix is the current date formatted as yyyy-MM-dd + ".log"
        String expectedDate = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        String expectedSuffix = "generated-" + expectedDate + ".log";

        // Verify that the generated name matches the pattern
        assertTrue("Active file name should end with the expected date suffix",
                activeFileName.endsWith(expectedSuffix));

        // Also verify the prefix part (before the date) is correct
        assertTrue("Active file name should start with the literal prefix 'generated-'",
                activeFileName.startsWith("generated-"));

        policyGenerated.stop();
    }
}
