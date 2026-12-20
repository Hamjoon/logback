package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.NoAutoStart;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests the {@code start()} method of {@link DefaultTimeBasedFileNamingAndTriggeringPolicy}.
 * The test covers both the successful start path (no integer token in the file name pattern)
 * and the error path (integer token present).
 */
public class DefaultTimeBasedFileNamingAndTriggeringPolicy_start_1_SBTest {

    @Test
    public void testStart() throws Exception {
        // -----------------------------------------------------------------
        // Common test fixtures
        // -----------------------------------------------------------------
        // Context required by the policy
        ContextBase context = new ContextBase();

        // Mocked FileNamePattern – we will control the return value of
        // hasIntegerTokenConverter() for the two scenarios.
        FileNamePattern fileNamePattern = Mockito.mock(FileNamePattern.class);

        // Mocked TimeBasedRollingPolicy – the policy accesses the
        // package‑private field "fileNamePattern". We inject the mock via reflection.
        @SuppressWarnings("unchecked")
        TimeBasedRollingPolicy<Object> tbrp = Mockito.mock(TimeBasedRollingPolicy.class);
        Field fPattern = TimeBasedRollingPolicy.class.getDeclaredField("fileNamePattern");
        fPattern.setAccessible(true);
        fPattern.set(tbrp, fileNamePattern);

        // Mocked RollingCalendar – required by the constructor of TimeBasedArchiveRemover.
        RollingCalendar rc = Mockito.mock(RollingCalendar.class);

        // -----------------------------------------------------------------
        // Scenario 1: file name pattern does NOT contain an integer token.
        // -----------------------------------------------------------------
        Mockito.when(fileNamePattern.hasIntegerTokenConverter()).thenReturn(false);

        // Create a spy of the policy so we can verify that no error is added.
        @SuppressWarnings("unchecked")
        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policySuccess =
                Mockito.spy(new DefaultTimeBasedFileNamingAndTriggeringPolicy<>());

        policySuccess.setContext(context);
        // Inject the mocked RollingCalendar.
        policySuccess.setRollingCalendar(rc);
        // Inject the mocked TimeBasedRollingPolicy via reflection (field name "tbrp").
        Field fTbrp = DefaultTimeBasedFileNamingAndTriggeringPolicy.class.getDeclaredField("tbrp");
        fTbrp.setAccessible(true);
        fTbrp.set(policySuccess, tbrp);

        // Invoke start()
        policySuccess.start();

        // Verify that the policy reports being started.
        assertTrue("Policy should be started when no integer token is present", policySuccess.isStarted());

        // Verify that archiveRemover has been created and its context set.
        Field fArchiveRemover = DefaultTimeBasedFileNamingAndTriggeringPolicy.class.getDeclaredField("archiveRemover");
        fArchiveRemover.setAccessible(true);
        Object archiveRemover = fArchiveRemover.get(policySuccess);
        assertNotNull("archiveRemover must be non‑null after successful start", archiveRemover);
        assertTrue("archiveRemover must be an instance of TimeBasedArchiveRemover",
                archiveRemover instanceof TimeBasedArchiveRemover);
        // No error should have been added.
        Mockito.verify(policySuccess, Mockito.never()).addError(Mockito.anyString());

        // -----------------------------------------------------------------
        // Scenario 2: file name pattern contains an integer token.
        // -----------------------------------------------------------------
        Mockito.when(fileNamePattern.hasIntegerTokenConverter()).thenReturn(true);

        @SuppressWarnings("unchecked")
        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policyFailure =
                Mockito.spy(new DefaultTimeBasedFileNamingAndTriggeringPolicy<>());

        policyFailure.setContext(context);
        policyFailure.setRollingCalendar(rc);
        // Re‑inject the same mocked tbrp (its fileNamePattern now reports true).
        fTbrp.set(policyFailure, tbrp);

        // Invoke start()
        policyFailure.start();

        // The policy must NOT be started.
        assertFalse("Policy must not be started when an integer token is present", policyFailure.isStarted());

        // archiveRemover must remain null.
        Object archiveRemoverFailure = fArchiveRemover.get(policyFailure);
        assertNull("archiveRemover must be null when start fails", archiveRemoverFailure);

        // Verify that an appropriate error message was added.
        Mockito.verify(policyFailure).addError(Mockito.argThat(
                msg -> msg != null && msg.contains("integer token")));
    }
}
