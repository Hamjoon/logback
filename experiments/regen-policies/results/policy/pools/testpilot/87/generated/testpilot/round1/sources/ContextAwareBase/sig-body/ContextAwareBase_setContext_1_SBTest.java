package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ContextAwareBase_setContext_1_SBTest {

    @Test
    public void testSetContext() {
        // Arrange
        Context context1 = Mockito.mock(Context.class);
        Context context2 = Mockito.mock(Context.class);
        ContextAwareBase base = new ContextAwareBase();

        // Act & Assert – first set should succeed
        base.setContext(context1);
        assertSame("Context should be stored after first set", context1, base.getContext());

        // Act & Assert – setting the same instance again must be a no‑op, not an exception
        base.setContext(context1);
        assertSame("Context should remain unchanged when set with the same instance", context1, base.getContext());

        // Act & Assert – setting a different context must throw IllegalStateException
        try {
            base.setContext(context2);
            fail("Expected IllegalStateException when setting a different Context after one has already been set");
        } catch (IllegalStateException e) {
            // expected exception
            assertEquals("Context has been already set", e.getMessage());
        }
    }
}
