package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import static org.junit.Assert.*;

public class SizeAndTimeBasedFNATP_start_1_STest {

    @Test
    public void testStart() {
        // -------------------------------------------------
        // Positive case: all required properties are set
        // -------------------------------------------------
        Context ctx = new ContextBase();

        // SizeAndTimeBasedFNATP is generic; we use Object as the event type
        SizeAndTimeBasedFNATP<Object> policy = new SizeAndTimeBasedFNATP<>();
        policy.setContext(ctx);
        // a realistic file name pattern that includes date and index placeholders
        FileNamePattern fnp = new FileNamePattern("log-%d{yyyy-MM-dd}.%i.txt", ctx);
        policy.setFileNamePattern(fnp);
        // set a reasonable max file size
        policy.setMaxFileSize(FileSize.valueOf("10MB"));

        // start the policy
        policy.start();

        // the policy should be started (i.e., no configuration errors)
        assertTrue("Policy should be started when all required properties are set", policy.isStarted());

        // -------------------------------------------------
        // Negative case: required maxFileSize is missing
        // -------------------------------------------------
        SizeAndTimeBasedFNATP<Object> faultyPolicy = new SizeAndTimeBasedFNATP<>();
        faultyPolicy.setContext(ctx);
        FileNamePattern faultyFnp = new FileNamePattern("log-%d{yyyy-MM-dd}.%i.txt", ctx);
        faultyPolicy.setFileNamePattern(faultyFnp);
        // deliberately do NOT set maxFileSize

        faultyPolicy.start();

        // the policy must NOT be started because of missing maxFileSize
        assertFalse("Policy should NOT be started when maxFileSize is missing", faultyPolicy.isStarted());
    }
}
