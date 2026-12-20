package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link PropertySetter#setContext(Context)}.
 */
public class PropertySetter_setContext_1_STest {

    /**
     * Verifies that {@code PropertySetter#setContext} correctly propagates the supplied
     * {@link Context} to the target object when the target implements {@code ContextAware},
     * and that it silently ignores targets that do not implement the interface.
     */
    @Test
    public void testSetContext() {
        // ----- scenario 1: target implements ContextAware (via ContextAwareBase) -----
        Context mockContext = Mockito.mock(Context.class);
        DummyTarget targetWithContext = new DummyTarget();

        // PropertySetter now requires a BeanDescriptionCache instance as first argument.
        BeanDescriptionCache cache = new BeanDescriptionCache();
        PropertySetter setterWithAware = new PropertySetter(cache, targetWithContext);

        // before setting, the context should be null
        assertNull("Pre‑condition: context should be null", targetWithContext.getContext());

        // invoke the method under test
        setterWithAware.setContext(mockContext);

        // after setting, the target must hold the same context instance
        assertSame("Context should be propagated to the target", mockContext, targetWithContext.getContext());

        // ----- scenario 2: target does NOT implement ContextAware -----
        Object plainTarget = new Object();
        PropertySetter setterWithoutAware = new PropertySetter(cache, plainTarget);

        // This call must not throw any exception even though the target cannot accept a Context.
        // If an exception is thrown the test will fail automatically.
        setterWithoutAware.setContext(mockContext);
        // No further assertions are needed; the absence of an exception is the success condition.
    }

    /**
     * Simple target class that extends {@link ContextAwareBase} so it implements
     * {@code ContextAware}. This allows us to verify that the context is correctly set.
     */
    public static class DummyTarget extends ContextAwareBase {
        // No additional behaviour required for the test.
    }
}
