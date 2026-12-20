package ch.qos.logback.core;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;

/**
 * Test for {@link ContextBase#start()}.
 *
 * The original test accessed {@code getLock()}, {@code getSequenceNumberGenerator()}
 * and {@code getStatusManager()} which are not part of the public API of
 * {@link ContextBase} in the version used for the kata.  The test has been
 * rewritten to use reflection to inspect the internal fields while keeping
 * the original intent of the test unchanged.
 */
public class ContextBase_start_11_STest {

    /** Helper that returns the value of a (possibly private) field. */
    private static Object getField(Object target, String fieldName) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(target);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new AssertionError("Unable to access field '" + fieldName + "' on " + target, e);
        }
    }

    @Test
    public void testStart() {
        // Arrange: create a fresh context
        ContextBase context = new ContextBase();

        // Pre‑conditions: nothing should be initialised before start()
        assertFalse("Context should not be started initially", context.isStarted());

        // The internal fields are private – we inspect them via reflection.
        assertNull("Lock should be null before start()", getField(context, "lock"));
        assertNull("SequenceNumberGenerator should be null before start()", getField(context, "sequenceNumberGenerator"));
        assertNull("StatusManager should be null before start()", getField(context, "statusManager"));
        assertNull("HOSTNAME property should be null before start()", context.getProperty(CoreConstants.HOSTNAME_KEY));

        // Act: start the context
        context.start();

        // Assert: core components are created and the context is marked as started
        assertTrue("Context should be started after start()", context.isStarted());

        Object lockAfter = getField(context, "lock");
        Object seqAfter = getField(context, "sequenceNumberGenerator");
        Object statusAfter = getField(context, "statusManager");

        assertNotNull("Lock must be initialised after start()", lockAfter);
        assertNotNull("SequenceNumberGenerator must be initialised after start()", seqAfter);
        assertNotNull("StatusManager must be initialised after start()", statusAfter);

        // The HOSTNAME property should be populated (non‑null and non‑empty)
        String hostname = context.getProperty(CoreConstants.HOSTNAME_KEY);
        assertNotNull("HOSTNAME property should be set after start()", hostname);
        assertThat("HOSTNAME property should not be empty", hostname.trim().length(),
                Matchers.greaterThan(0));

        // Idempotence: a second call to start() must not replace existing components
        Object lockBefore = lockAfter;
        Object seqBefore = seqAfter;
        Object statusBefore = statusAfter;

        context.start(); // second invocation

        assertSame("Lock instance must remain the same after second start()", lockBefore, getField(context, "lock"));
        assertSame("SequenceNumberGenerator instance must remain the same after second start()", seqBefore,
                getField(context, "sequenceNumberGenerator"));
        assertSame("StatusManager instance must remain the same after second start()", statusBefore,
                getField(context, "statusManager"));
    }
}
