package ch.qos.logback.core.status;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Tests for {@link StatusUtil#containsException(Class, String)} and
 * {@link StatusUtil#containsException(Class)}.
 *
 * The {@code StatusUtil} version available in the test classpath only provides
 * overloads that operate on the {@link ContextBase}'s {@link StatusManager}
 * rather than on a single {@link Status} instance.  Therefore the test adds the
 * created {@link ErrorStatus} to a real {@link ContextBase} and verifies the
 * utility methods against that context.
 */
public class StatusUtil_containsException_18_STest {

    @Test
    public void testContainsException() {
        // Use a real ContextBase (instead of a mock) so that it has a functional
        // StatusManager to which we can add our status.
        ContextBase ctx = new ContextBase();

        // Create an exception with a known message.
        RuntimeException exception = new RuntimeException("boom");

        // Build a Status that carries the exception and register it with the context.
        ErrorStatus status = new ErrorStatus("error occurred", ctx, exception);
        ctx.getStatusManager().add(status);

        // --------------------------------------------------------------------
        // 1. Matching type and regex should be found.
        // --------------------------------------------------------------------
        assertTrue(
                "Should detect matching exception type and message regex",
                StatusUtil.containsException(RuntimeException.class, "b.*")
        );

        // --------------------------------------------------------------------
        // 2. Different exception type must not be reported.
        // --------------------------------------------------------------------
        assertFalse(
                "Should not match a different exception type",
                StatusUtil.containsException(IllegalArgumentException.class, "b.*")
        );

        // --------------------------------------------------------------------
        // 3. Same type but non‑matching regex must fail.
        // --------------------------------------------------------------------
        assertFalse(
                "Should not match when the message regex does not fit",
                StatusUtil.containsException(RuntimeException.class, "nope")
        );

        // --------------------------------------------------------------------
        // 4. A null regex means “any message” for the correct type.
        // --------------------------------------------------------------------
        assertTrue(
                "Null regex should match any message for the correct exception type",
                StatusUtil.containsException(RuntimeException.class, null)
        );

        // --------------------------------------------------------------------
        // 5. The overload that only checks the type (no regex) should also work.
        // --------------------------------------------------------------------
        assertTrue(
                "ContainsException without regex should succeed for the correct type",
                StatusUtil.containsException(RuntimeException.class)
        );
    }
}
