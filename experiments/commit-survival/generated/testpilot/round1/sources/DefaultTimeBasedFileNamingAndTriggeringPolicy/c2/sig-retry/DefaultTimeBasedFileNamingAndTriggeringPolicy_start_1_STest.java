package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests the {@link DefaultTimeBasedFileNamingAndTriggeringPolicy#start()} method.
 * The test verifies that when a valid {@code fileNamePatternStr} is supplied,
 * the policy starts successfully, creates a {@link TimeBasedArchiveRemover},
 * and starts that remover as well.
 */
public class DefaultTimeBasedFileNamingAndTriggeringPolicy_start_1_STest {

    @Test
    public void testStart() throws Exception {
        // Create the policy under test
        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy =
                new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();

        // Mock the Logback Context (required for LifeCycleBase)
        Context mockContext = Mockito.mock(Context.class);
        policy.setContext(mockContext);

        // Mock a RollingPolicy and inject it (the policy expects a parent)
        RollingPolicy mockParent = Mockito.mock(RollingPolicy.class);
        // The field name in the superclass is "parent"
        Field parentField = DefaultTimeBasedFileNamingAndTriggeringPolicy.class
                .getSuperclass()
                .getDeclaredField("parent");
        parentField.setAccessible(true);
        parentField.set(policy, mockParent);

        // Set a valid file name pattern via reflection (private field)
        String pattern = "test-%d{yyyy-MM-dd}.log";
        Field patternField = DefaultTimeBasedFileNamingAndTriggeringPolicy.class
                .getDeclaredField("fileNamePatternStr");
        patternField.setAccessible(true);
        patternField.set(policy, pattern);

        // Invoke start()
        policy.start();

        // Verify that the policy reports itself as started
        assertTrue("Policy should be started", policy.isStarted());

        // Verify that an archive remover was created and started
        Field removerField = DefaultTimeBasedFileNamingAndTriggeringPolicy.class
                .getDeclaredField("archiveRemover");
        removerField.setAccessible(true);
        Object removerObj = removerField.get(policy);
        assertNotNull("Archive remover should have been created", removerObj);
        assertTrue("Archive remover should be a TimeBasedArchiveRemover",
                removerObj instanceof TimeBasedArchiveRemover);
        TimeBasedArchiveRemover remover = (TimeBasedArchiveRemover) removerObj;

        // TimeBasedArchiveRemover does not expose isStarted() directly, but it implements LifeCycle.
        assertTrue("Archive remover should be started", ((LifeCycle) remover).isStarted());
    }
}
