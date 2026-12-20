package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ContextAwareBase#getContext()}.
 *
 * <p>
 * {@link ContextAwareBase#setContext(Context)} may only be called once.
 * Attempting to set the context a second time (even to {@code null})
 * results in an {@link IllegalStateException}. This test verifies the
 * correct behaviour.
 * </p>
 */
public class ContextAwareBase_getContext_2_STest {

    @Test
    public void testGetContextAndSingleAssignment() {
        // Create the object under test
        ContextAwareBase base = new ContextAwareBase();

        // Initially the context should be null
        assertNull("Context should be null before it is set", base.getContext());

        // Set a mock Context and verify that getContext returns the same instance
        Context mockContext = Mockito.mock(Context.class);
        base.setContext(mockContext);
        assertSame("getContext should return the Context that was set", mockContext, base.getContext());

        // Trying to set the context a second time (even to null) must fail
        try {
            base.setContext(null);
            fail("Expected IllegalStateException when setting context a second time");
        } catch (IllegalStateException e) {
            // expected exception
        }
    }

    @Test
    public void testContextRemainsUnchangedAfterFailedSecondSet() {
        ContextAwareBase base = new ContextAwareBase();
        Context mockContext = Mockito.mock(Context.class);
        base.setContext(mockContext);

        // Second attempt to set a different context should also fail
        Context anotherMock = Mockito.mock(Context.class);
        try {
            base.setContext(anotherMock);
            fail("Expected IllegalStateException when setting context a second time");
        } catch (IllegalStateException e) {
            // expected
        }

        // The original context must still be returned
        assertSame("Context should remain the originally set instance", mockContext, base.getContext());
    }
}
