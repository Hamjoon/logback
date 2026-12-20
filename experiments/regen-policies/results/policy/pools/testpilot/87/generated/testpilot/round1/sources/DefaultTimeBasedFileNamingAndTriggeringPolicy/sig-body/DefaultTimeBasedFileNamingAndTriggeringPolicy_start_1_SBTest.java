package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.NoAutoStart;
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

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
        TimeBasedRollingPolicy<?> tbrp = Mockito.mock(TimeBasedRollingPolicy.class);
        // mock FileNamePattern – the field is package‑private in TimeBasedRollingPolicy
        Object fileNamePattern = Mockito.mock(Object.class); // we only need the method hasIntegerTokenCOnverter()
        // Use reflection to make the mock look like the real type (FileNamePattern)
        // The method name in the source is hasIntegerTokenCOnverter (note the typo in the source comment)
        Mockito.when(((ch.qos.logback.core.rolling.helper.FileNamePattern) fileNamePattern)
                .hasIntegerTokenCOnverter()).thenReturn(false);
        // Inject the mock pattern into the mocked tbrp
        Field patternField = TimeBasedRollingPolicy.class.getDeclaredField("fileNamePattern");
        patternField.setAccessible(true);
        patternField.set(tbrp, fileNamePattern);

        // Mock RollingCalendar (rc) – it is only passed to the remover constructor
        Object rc = Mockito.mock(Object.class);

        // Create the policy under test
        DefaultTimeBasedFileNamingAndTriggeringPolicy<?> policy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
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
        Field contextField = remover.getClass().getSuperclass().getDeclaredField("context");
        contextField.setAccessible(true);
        Object removerContext = contextField.get(remover);
        assertSame("Archive remover must receive the same context as the policy", context, removerContext);

        // -----------------------------------------------------------------
        // 2) Negative scenario – pattern contains an integer token
        // -----------------------------------------------------------------
        // New mocks for the second run
        Context context2 = Mockito.mock(Context.class);
        TimeBasedRollingPolicy<?> tbrp2 = Mockito.mock(TimeBasedRollingPolicy.class);
        Object fileNamePattern2 = Mockito.mock(Object.class);
        Mockito.when(((ch.qos.logback.core.rolling.helper.FileNamePattern) fileNamePattern2)
                .hasIntegerTokenCOnverter()).thenReturn(true);
        // inject pattern
        patternField.set(tbrp2, fileNamePattern2);

        // New policy instance
        DefaultTimeBasedFileNamingAndTriggeringPolicy<?> policy2 = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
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
