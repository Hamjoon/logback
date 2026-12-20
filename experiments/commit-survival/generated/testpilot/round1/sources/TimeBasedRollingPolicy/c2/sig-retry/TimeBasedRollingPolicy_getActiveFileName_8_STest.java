package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.FileAppender;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.text.SimpleDateFormat;
import java.util.Date;

import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_getActiveFileName_8_STest {

    private TimeBasedRollingPolicy<Object> policy;
    private FileAppender<Object> parentAppender;

    @Before
    public void setUp() {
        // create a dummy parent appender – TimeBasedRollingPolicy expects a non‑null parent
        parentAppender = new FileAppender<>();
        parentAppender.setContext(new ContextBase());
        // the actual file name is irrelevant for the test, but it must be set
        parentAppender.setFile("target/dummy.log");
        parentAppender.start();

        // create the rolling policy and wire it to the parent
        policy = new TimeBasedRollingPolicy<>();
        policy.setContext(new ContextBase());
        policy.setParent(parentAppender);

        // pattern uses the same date format that TimeBasedRollingPolicy expects
        String pattern = "target/test-%d{yyyy-MM-dd}.log";
        policy.setFileNamePattern(pattern);
    }

    @After
    public void tearDown() {
        if (policy != null) {
            policy.stop();
        }
        if (parentAppender != null) {
            parentAppender.stop();
        }
    }

    @Test
    public void testGetActiveFileName() {
        // Act: start the policy (initialises internal date handling)
        policy.start();

        // Compute the expected active file name using the same date format
        String today = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        String expectedActiveFileName = "target/test-" + today + ".log";

        // Assert: the policy returns the correct active file name
        assertEquals("Active file name should match the pattern for today",
                expectedActiveFileName, policy.getActiveFileName());
    }
}
