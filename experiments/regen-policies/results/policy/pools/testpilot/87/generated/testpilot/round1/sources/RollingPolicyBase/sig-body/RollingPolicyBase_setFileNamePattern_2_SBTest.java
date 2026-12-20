package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.RollingPolicyBase;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests the {@code setFileNamePattern(String)} method of {@link RollingPolicyBase}.
 * The method is expected to store the supplied pattern string in the private
 * {@code fileNamePatternStr} field without creating a {@link FileNamePattern}
 * instance until the policy is started.
 */
public class RollingPolicyBase_setFileNamePattern_2_SBTest {

    @Test
    public void testSetFileNamePattern() throws Exception {
        // Create a minimal concrete subclass of the abstract RollingPolicyBase.
        RollingPolicyBase<Object> policy = new RollingPolicyBase<Object>() {
            @Override
            public String getActiveFileName() {
                return null; // not needed for this test
            }

            @Override
            public void setParent(FileAppender<Object> parent) {
                // no‑op for this test
            }

            @Override
            public boolean isStarted() {
                return super.isStarted();
            }
        };

        // Define a sample file name pattern.
        String expectedPattern = "logs/app-%d{yyyy-MM-dd}.log";

        // Invoke the method under test.
        policy.setFileNamePattern(expectedPattern);

        // Verify that the private field 'fileNamePatternStr' now holds the supplied value.
        Field patternStrField = RollingPolicyBase.class.getDeclaredField("fileNamePatternStr");
        patternStrField.setAccessible(true);
        String actualPatternStr = (String) patternStrField.get(policy);
        assertEquals("The fileNamePatternStr field should contain the pattern passed to setFileNamePattern",
                     expectedPattern, actualPatternStr);

        // Verify that the parsed FileNamePattern has NOT been created yet (it is lazily built on start()).
        Field fileNamePatternField = RollingPolicyBase.class.getDeclaredField("fileNamePattern");
        fileNamePatternField.setAccessible(true);
        Object fileNamePatternObj = fileNamePatternField.get(policy);
        assertNull("The FileNamePattern instance should remain null until the policy is started",
                   fileNamePatternObj);
    }
}
