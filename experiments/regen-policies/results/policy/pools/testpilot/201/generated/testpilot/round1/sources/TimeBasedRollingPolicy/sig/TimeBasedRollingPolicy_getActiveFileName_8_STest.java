package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_getActiveFileName_8_STest {

    @Test
    public void testGetActiveFileName() {
        // Arrange: create a policy with a deterministic file name pattern
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        policy.setContext(new ContextBase());
        String pattern = "test-%d{yyyy-MM-dd}.log";
        policy.setFileNamePattern(pattern);

        // Act: obtain the active file name
        String activeFileName = policy.getActiveFileName();

        // Assert: the active file name should contain today's date formatted according to the pattern
        String expectedDate = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        String expectedFileName = "test-" + expectedDate + ".log";

        assertEquals("Active file name does not match the expected pattern", expectedFileName, activeFileName);
    }
}
