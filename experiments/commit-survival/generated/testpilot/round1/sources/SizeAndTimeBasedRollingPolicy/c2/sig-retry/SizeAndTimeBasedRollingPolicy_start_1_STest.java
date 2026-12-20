package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SizeAndTimeBasedRollingPolicy_start_1_STest {

    @Test
    public void testStart() {
        // Create a minimal context required by the policy
        ContextBase context = new ContextBase();

        // Create a dummy FileAppender to act as the parent of the rolling policy
        @SuppressWarnings("rawtypes")
        FileAppender dummyAppender = new FileAppender() {
            @Override
            protected void append(Object eventObject) {
                // no‑op
            }
        };
        dummyAppender.setContext(context);
        // a file name is required for FileAppender.start()
        dummyAppender.setFile("dummy.log");
        dummyAppender.start();

        // Instantiate the policy under test
        SizeAndTimeBasedRollingPolicy<Object> policy = new SizeAndTimeBasedRollingPolicy<>();
        policy.setContext(context);
        policy.setParent(dummyAppender);

        // Required configuration: file name pattern and max file size
        policy.setFileNamePattern("test-%d{yyyy-MM-dd}.%i.log");
        policy.setMaxFileSize(FileSize.valueOf("10MB"));

        // Start the policy
        policy.start();

        // Verify that the policy reports itself as started
        assertTrue("Policy should be started when required properties are set", policy.isStarted());

        // Verify that the internal SizeAndTimeBasedFNATP received the max file size
        @SuppressWarnings("unchecked")
        SizeAndTimeBasedFNATP<Object> fnatp =
                (SizeAndTimeBasedFNATP<Object>) policy.getTimeBasedFileNamingAndTriggeringPolicy();
        assertNotNull("Triggering policy should have been created", fnatp);
        assertThat("Max file size should be propagated to the FNATP",
                fnatp.getMaxFileSize(), equalTo(FileSize.valueOf("10MB")));
    }
}
