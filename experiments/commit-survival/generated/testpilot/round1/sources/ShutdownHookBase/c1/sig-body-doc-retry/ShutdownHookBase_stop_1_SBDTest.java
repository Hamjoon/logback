package ch.qos.logback.core.hook;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.List;

/**
 * Tests the protected {@code stop()} method of {@link ShutdownHookBase}.
 * The test verifies that:
 * <ul>
 *   <li>An informational message is added to the status manager.</li>
 *   <li>If the associated context is a {@link ContextBase}, its {@code stop()} method is invoked.</li>
 * </ul>
 */
public class ShutdownHookBase_stop_1_SBDTest {

    @Test
    public void testStop() {
        // ----- arrange -------------------------------------------------------
        // Create a mock ContextBase so we can verify that its stop() method is called.
        ContextBase mockContext = Mockito.mock(ContextBase.class);

        // Instantiate a concrete instance of the (normally) abstract class.
        // The anonymous subclass provides a no‑op implementation of the required run() method.
        ShutdownHookBase hook = new ShutdownHookBase() {
            @Override
            public void run() {
                // no‑op for the purpose of this test
            }
        };

        // Attach the mocked context to the hook.
        hook.setContext(mockContext);

        // ----- act -----------------------------------------------------------
        // Call the protected stop() method (accessible because the test class
        // resides in the same package).
        hook.stop();

        // ----- assert ---------------------------------------------------------
        // Verify that the context's stop() method was invoked exactly once.
        Mockito.verify(mockContext, Mockito.times(1)).stop();

        // Verify that an informational message was recorded.
        List<Status> statusList = hook.getStatusManager().getCopyOfStatusList();
        assertFalse("Status list should not be empty", statusList.isEmpty());

        // The first status entry should contain the expected message.
        String msg = statusList.get(0).getMessage();
        assertThat(msg, Matchers.containsString("Logback context being closed via shutdown hook"));
    }
}
