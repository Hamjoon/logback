package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.NoAutoStart;
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Test for {@link DefaultTimeBasedFileNamingAndTriggeringPolicy#start()}.
 */
public class DefaultTimeBasedFileNamingAndTriggeringPolicy_start_1_STest {

    @Test
    public void testStart() throws Exception {
        // Arrange: create a mock Context and configure the policy
        Context mockContext = Mockito.mock(Context.class);
        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy =
                new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();

        policy.setContext(mockContext);
        // a simple, valid file name pattern – the actual pattern syntax is not exercised here
        policy.setFileNamePattern("test-%d{yyyy-MM-dd}.log");

        // Act: start the policy
        policy.start();

        // Assert: the policy reports being started
        assertTrue("Policy should be started", policy.isStarted());

        // Use reflection to obtain the private archiveRemover field
        Field removerField = DefaultTimeBasedFileNamingAndTriggeringPolicy.class
                .getDeclaredField("archiveRemover");
        removerField.setAccessible(true);
        Object removerObj = removerField.get(policy);
        assertNotNull("ArchiveRemover should have been created", removerObj);
        assertTrue("ArchiveRemover should be a TimeBasedArchiveRemover",
                removerObj instanceof TimeBasedArchiveRemover);

        // Verify that the archive remover itself has been started
        Method isStartedMethod = removerObj.getClass().getMethod("isStarted");
        boolean removerStarted = (Boolean) isStartedMethod.invoke(removerObj);
        assertTrue("ArchiveRemover should be started", removerStarted);
    }
}
