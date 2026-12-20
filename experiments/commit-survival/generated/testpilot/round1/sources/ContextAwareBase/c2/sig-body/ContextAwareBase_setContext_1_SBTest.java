package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ContextAwareBase_setContext_1_SBTest {

    @Test
    public void testSetContext() {
        // Arrange
        Context ctx1 = Mockito.mock(Context.class);
        ContextAwareBase base = new ContextAwareBase();

        // Act & Assert – first assignment works
        base.setContext(ctx1);
        assertSame("Context should be set to the first mock", ctx1, base.getContext());

        // Act & Assert – re‑assigning the same instance is a no‑op
        base.setContext(ctx1);
        assertSame("Re‑setting with the same context must not change it", ctx1, base.getContext());

        // Act & Assert – assigning a different context must fail
        Context ctx2 = Mockito.mock(Context.class);
        try {
            base.setContext(ctx2);
            fail("Expected IllegalStateException when setting a different context");
        } catch (IllegalStateException e) {
            assertEquals("Exception message should match", "Context has been already set", e.getMessage());
        }
    }
}
