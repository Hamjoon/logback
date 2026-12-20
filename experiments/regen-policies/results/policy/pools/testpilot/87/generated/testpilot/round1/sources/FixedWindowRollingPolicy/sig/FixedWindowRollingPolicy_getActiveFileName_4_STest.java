package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import static org.junit.Assert.*;

public class FixedWindowRollingPolicy_getActiveFileName_4_STest {

    @Test
    public void testGetActiveFileName() {
        // Arrange: create a FixedWindowRollingPolicy with a simple pattern containing %i
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();
        ContextBase context = new ContextBase();
        policy.setContext(context);
        // Use a pattern that resolves to a predictable file name when %i is replaced with 0
        String pattern = "target/test-logs/app-%i.log";
        policy.setFileNamePattern(new FileNamePattern(pattern, context));
        policy.setMaxIndex(5); // any positive max index is fine for this test
        policy.start();

        // Act: retrieve the active file name
        String activeFileName = policy.getActiveFileName();

        // Assert: the active file name should be the pattern with %i replaced by 0
        assertEquals("target/test-logs/app-0.log", activeFileName);
    }
}
