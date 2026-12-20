package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ContextAwareBase#getContext()}.
 *
 * The original test attempted to call {@code setContext(null)} after a non‑null
 * context had already been set.  {@link ContextAwareBase#setContext(Context)}
 * is designed to be called only once; subsequent calls (including with {@code null})
 * result in an {@code IllegalStateException}.  The test is therefore rewritten
 * to verify the contract without violating it.
 */
public class ContextAwareBase_getContext_2_SBTest {

    @Test
    public void testGetContextInitiallyNull() {
        // Create an instance of the class under test.
        ContextAwareBase base = new ContextAwareBase();

        // By default the context should be null.
        assertNull("Context should be null before it is set", base.getContext());
    }

    @Test
    public void testGetContextAfterSetting() {
        // Create an instance of the class under test.
        ContextAwareBase base = new ContextAwareBase();

        // Mock a Context and set it.
        Context mockContext = Mockito.mock(Context.class);
        base.setContext(mockContext);

        // The getter must return the same instance that was set.
        assertSame("Getter should return the context that was set", mockContext, base.getContext());
    }
}
