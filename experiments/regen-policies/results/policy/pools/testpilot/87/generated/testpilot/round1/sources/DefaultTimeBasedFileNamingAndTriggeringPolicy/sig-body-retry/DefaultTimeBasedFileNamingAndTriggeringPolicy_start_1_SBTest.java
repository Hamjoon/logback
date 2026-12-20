package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests the {@code start()} method of {@link DefaultTimeBasedFileNamingAndTriggeringPolicy}.
 * The test covers the two relevant branches:
 * <ul>
 *   <li>When the file name pattern does NOT contain an integer token converter – the policy should start
 *       and create a {@link TimeBasedArchiveRemover} whose context is set.</li>
 *   <li>When the file name pattern DOES contain an integer token converter – the policy must NOT start
 *       and must not create an archive remover.</li>
 * </ul>
 */
public class DefaultTimeBasedFileNamingAndTriggeringPolicy_start_1_SBTest {

    @Test
    public void testStart() throws Exception {
        // -----------------------------------------------------------------
        // 1) Positive scenario – no integer token in the pattern
        // -----------------------------------------------------------------
        // Mocks for the collaborators
        Context context = Mockito.mock(Context.class);
        @SuppressWarnings("unchecked")
        TimeBasedRollingPolicy<Object> tbrp = Mockito.mock(TimeBasedRollingPolicy.class);
        FileNamePattern fileNamePattern = Mockito.mock(FileNamePattern.class);
        Mockito.when(fileNamePattern.hasIntegerTokenCOnverter()).thenReturn(false);
        // make the rolling policy return the mocked pattern (some implementations call the getter)
        Mockito.when(tbrp.getFileNamePattern()).thenReturn(fileNamePattern);
        // also inject the mock directly into the private field (just in case)
        Field patternField = TimeBasedRollingPolicy.class.getDeclaredField("fileNamePattern");
        patternField.setAccessible(true);
        patternField.set(tbrp, fileNamePattern);

        // Mock RollingCalendar – it is only passed to the remover constructor
        RollingCalendar rc = Mockito.mock(RollingCalendar.class);

        // Create the policy under test
        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        policy.setContext(context);

        // Inject the mocked tbrp and rc via reflection (they are protected fields in the base class)
        Field tbrpField = DefaultTimeBasedFileNamingAndTriggeringPolicy.class.getDeclaredField("tbrp");
        tbrpField.setAccessible(true);
        tbrpField.set(policy, tbrp);

        Field rcField = DefaultTimeBasedFileNamingAndTriggeringPolicy.class.getDeclaredField("rc");
        rcField.setAccessible(true);
        rcField.set(policy, rc);

        // Call start()
        policy.start();

        // Verify that the policy reports itself as started
        assertTrue("Policy should be started when pattern has no integer token", policy.isStarted());

        // Verify that an archive remover was created and its context was set
        Field removerField = DefaultTimeBasedFileNamingAndTriggeringPolicy.class.getDeclaredField("archiveRemover");
        removerField.setAccessible(true);
        Object remover = removerField.get(policy);
        assertNotNull("Archive remover must be created", remover);
        // The remover extends ContextAwareBase, so we can retrieve its context
        Field removerContextField = remover.getClass().getSuperclass().getDeclaredField("context");
        removerContextField.setAccessible(true);
        Object removerContext = removerContextField.get(remover);
        assertSame("Archive remover must receive the same context as the policy", context, removerContext);

        // -----------------------------------------------------------------
        // 2) Negative scenario – pattern contains an integer token
        // -----------------------------------------------------------------
        Context context2 = Mockito.mock(Context.class);
        @SuppressWarnings("unchecked")
        TimeBasedRollingPolicy<Object> tbrp2 = Mockito.mock(TimeBasedRollingPolicy.class);
        FileNamePattern fileNamePattern2 = Mockito.mock(FileNamePattern.class);
        Mockito.when(fileNamePattern2.hasIntegerTokenCOnverter()).thenReturn(true);
        Mockito.when(tbrp2.getFileNamePattern()).thenReturn(fileNamePattern2);
        patternField.set(tbrp2, fileNamePattern2);

        // New policy instance
        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy2 = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        policy2.setContext(context2);
        tbrpField.set(policy2, tbrp2);
        rcField.set(policy2, rc); // rc can be reused

        // Call start()
        policy2.start();

        // Policy must NOT be started
        assertFalse("Policy must not start when pattern contains an integer token", policy2.isStarted());

        // No archive remover should have been created
        Object remover2 = removerField.get(policy2);
        assertNull("Archive remover must NOT be created when pattern has an integer token", remover2);
    }
}
