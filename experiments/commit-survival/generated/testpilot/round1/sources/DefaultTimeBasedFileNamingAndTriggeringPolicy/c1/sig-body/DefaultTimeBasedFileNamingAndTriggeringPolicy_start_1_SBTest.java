package ch.qos.logback.core.rolling;

import ch.qos.logback.core.joran.spi.NoAutoStart;
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests the {@code start()} method of {@link DefaultTimeBasedFileNamingAndTriggeringPolicy}.
 * The test verifies that when the file name pattern does **not** contain an integer token
 * converter, the policy starts successfully, creates a {@link TimeBasedArchiveRemover}
 * and marks itself as started.
 */
public class DefaultTimeBasedFileNamingAndTriggeringPolicy_start_1_SBTest {

    @Test
    public void testStart() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create the policy and its collaborators
        // -----------------------------------------------------------------
        // The policy under test (use Object as the generic type)
        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy =
                new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();

        // Mock the Context – required by the LifeCycle base class
        Context mockContext = Mockito.mock(Context.class);
        policy.setContext(mockContext);

        // Mock the RollingCalendar – it is only stored, no behaviour needed
        RollingCalendar mockRc = Mockito.mock(RollingCalendar.class);

        // Create a mock FileNamePattern that reports NO integer token converter
        FileNamePattern mockFnp = Mockito.mock(FileNamePattern.class);
        Mockito.when(mockFnp.hasIntegerTokenConverter()).thenReturn(false);

        // Use a real TimeBasedRollingPolicy instance so we can set its public field
        TimeBasedRollingPolicy<Object> tbrp = new TimeBasedRollingPolicy<>();
        // The field is public in Logback, so we can assign directly
        tbrp.fileNamePattern = mockFnp;

        // -----------------------------------------------------------------
        // Inject the collaborators into the policy via reflection
        // -----------------------------------------------------------------
        // tbrp field
        Field tbrpField = DefaultTimeBasedFileNamingAndTriggeringPolicy.class
                .getDeclaredField("tbrp");
        tbrpField.setAccessible(true);
        tbrpField.set(policy, tbrp);

        // rc field
        Field rcField = DefaultTimeBasedFileNamingAndTriggeringPolicy.class
                .getDeclaredField("rc");
        rcField.setAccessible(true);
        rcField.set(policy, mockRc);

        // -----------------------------------------------------------------
        // Act – start the policy
        // -----------------------------------------------------------------
        policy.start();

        // -----------------------------------------------------------------
        // Assert – the policy should be started and have a non‑null remover
        // -----------------------------------------------------------------
        assertTrue("Policy should be marked as started", policy.isStarted());

        // Retrieve the private archiveRemover field
        Field removerField = DefaultTimeBasedFileNamingAndTriggeringPolicy.class
                .getDeclaredField("archiveRemover");
        removerField.setAccessible(true);
        Object remover = removerField.get(policy);

        assertNotNull("archiveRemover must be created", remover);
        assertThat(remover, instanceOf(TimeBasedArchiveRemover.class));

        // Verify that the remover received the same context we supplied
        Field removerContextField = TimeBasedArchiveRemover.class
                .getDeclaredField("context");
        removerContextField.setAccessible(true);
        Context removerContext = (Context) removerContextField.get(remover);
        assertSame("Archive remover must use the policy's context", mockContext, removerContext);
    }
}
