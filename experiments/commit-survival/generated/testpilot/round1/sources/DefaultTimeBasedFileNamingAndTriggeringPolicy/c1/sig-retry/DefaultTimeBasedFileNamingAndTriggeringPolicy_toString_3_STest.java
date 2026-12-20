package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;

import static org.junit.Assert.*;

public class DefaultTimeBasedFileNamingAndTriggeringPolicy_toString_3_STest {

    @Test
    public void testToString() {
        // Create a policy instance for a generic type (Object)
        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy =
                new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();

        // Minimal configuration – a dummy context and a simple file name pattern
        Context dummyContext = new ContextBase();
        policy.setContext(dummyContext);

        // The API of DefaultTimeBasedFileNamingAndTriggeringPolicy expects a FileNamePattern
        FileNamePattern fnp = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", dummyContext);
        policy.setFileNamePattern(fnp);

        // Start the component so that internal state is initialized
        policy.start();

        // Invoke the method under test
        String description = policy.toString();

        // Basic sanity checks – the result should never be null and should contain the class name
        assertNotNull("toString() must not return null", description);
        assertTrue("toString() should contain the class name",
                description.contains("DefaultTimeBasedFileNamingAndTriggeringPolicy"));

        // The pattern we set should also appear in the description (implementation detail, but common)
        assertTrue("toString() should contain the configured file name pattern",
                description.contains("log-%d{yyyy-MM-dd}.txt"));
    }
}
