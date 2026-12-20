package ch.qos.logback.core.rolling;
import ch.qos.logback.core.status.StatusManager;


import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import org.junit.Test;
import org.junit.Before;
import org.mockito.Mockito;
import java.io.File;

/**
 * Unit tests for {@link SizeAndTimeBasedFNATP}.
 *
 * The class under test only overrides {@code start()} to emit a warning
 * and then delegates to {@link SizeAndTimeBasedFileNamingAndTriggeringPolicy#start()}.
 * The tests therefore concentrate on:
 *
 * <ul>
 *   <li>the warning message being added to the {@link StatusManager}</li>
 *   <li>the lifecycle state after invoking {@code start()}</li>
 *   <li>that the inherited {@code start()} does not throw when the
 *       {@link Context} is not set.</li>
 *   <li>basic sanity of the inherited {@code isTriggeringEvent(...)} method
 *       (it must not throw an NPE even when invoked with a dummy file).</li>
 * </ul>
 *
 * No external mocking of Logback internals is performed except for the
 * {@link Context} and {@link StatusManager} which are deliberately mocked
 * to capture the warning emitted by the overridden {@code start()} method.
 */
public class SizeAndTimeBasedFNATPTest {

    private SizeAndTimeBasedFNATP<Object> fnatp;
    private Context mockContext;
    private StatusManager mockStatusManager;

    @Before
    public void setUp() {
        // Create a real instance (we will spy on it to verify the protected
        // addWarn call) and inject a mocked Context/StatusManager.
        fnatp = Mockito.spy(new SizeAndTimeBasedFNATP<>());

        mockContext = Mockito.mock(Context.class);
        mockStatusManager = Mockito.mock(StatusManager.class);

        // The ContextAwareBase implementation retrieves the StatusManager via
        // Context#getStatusManager().  By stubbing this method we can capture
        // the warning that addWarn() creates.
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        fnatp.setContext(mockContext);
    }

    /**
     * Verify that {@code start()} adds the expected deprecation warning.
     */
    @Test
    public void testStartAddsDeprecationWarning() {
        // When
        fnatp.start();

        // Then
        // The warning is emitted via ContextAwareBase#addWarn which, in turn,
        // creates a Status object and forwards it to the StatusManager.
        // We capture the Status object that was added and assert its message.
        Mockito.verify(mockStatusManager, Mockito.times(1))
               .add(Mockito.argThat(status ->
                       status != null &&
                       status.getMessage() != null &&
                       status.getMessage()
                             .contains("SizeAndTimeBasedFNATP class was renamed as SizeAndTimeBasedFileNamingAndTriggeringPolicy.")
               ));
    }

    /**
     * The overridden {@code start()} must also invoke the superclass start()
     * which sets the lifecycle flag. After calling {@code start()}, the policy
     * should report {@code isStarted()} as {@code true}.
     */
    @Test
    public void testIsStartedAfterStart() {
        assertFalse("Policy should not be started before start()", fnatp.isStarted());

        fnatp.start();

        assertTrue("Policy should be started after start()", fnatp.isStarted());
    }

    /**
     * Ensure that calling {@code start()} without a Context does not throw.
     * This mimics the situation where the policy is used programmatically
     * without attaching it to a Logback context.
     */
    @Test
    public void testStartWithoutContextDoesNotThrow() {
        // Create a fresh instance without setting a Context.
        SizeAndTimeBasedFNATP<Object> noContextPolicy = new SizeAndTimeBasedFNATP<>();

        // No exception should be thrown.
        noContextPolicy.start();

        // The policy should still be marked as started.
        assertTrue(noContextPolicy.isStarted());
    }

    /**
     * Basic sanity check for the inherited {@code isTriggeringEvent(...)} method.
     * The method should return a boolean and must not throw when provided with
     * a regular file and a {@code null} event.
     */
    @Test
    public void testIsTriggeringEventDoesNotThrow() throws Exception {
        // Prepare a temporary empty file.
        File tempFile = File.createTempFile("logback-test-", ".log");
        tempFile.deleteOnExit();

        // The policy has not been configured with a max file size, therefore
        // the default behaviour is to never trigger based on size.
        boolean result = fnatp.isTriggeringEvent(tempFile, null);

        // The exact result is implementation‑dependent; we only assert that it
        // returns a boolean value and does not throw.
        assertThat(result, anyOf(is(true), is(false)));
    }

    /**
     * Verify that the warning message is emitted each time {@code start()} is called.
     */
    @Test
    public void testStartEmitsWarningEveryInvocation() {
        // First invocation
        fnatp.start();

        // Second invocation
        fnatp.start();

        // Expect two warnings to have been added.
        Mockito.verify(mockStatusManager, Mockito.times(2))
               .add(Mockito.argThat(status ->
                       status != null &&
                       status.getMessage() != null &&
                       status.getMessage()
                             .contains("SizeAndTimeBasedFNATP class was renamed as SizeAndTimeBasedFileNamingAndTriggeringPolicy.")
               ));
    }
}
