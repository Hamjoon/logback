package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ContextAwareBase#getStatusManager()}.
 */
public class ContextAwareBase_getStatusManager_3_STest {

    @Test
    public void testGetStatusManager() {
        // Create the object under test
        ContextAwareBase base = new ContextAwareBase();

        // 1. No context and no explicit StatusManager → should return null
        assertNull("Expected null when neither context nor status manager is set", base.getStatusManager());

        // 2. Set an explicit StatusManager → should be returned
        StatusManager explicitSm = Mockito.mock(StatusManager.class);
        base.setStatusManager(explicitSm);
        assertSame("Explicitly set StatusManager should be returned", explicitSm, base.getStatusManager());

        // 3. Attach a Context that also provides a StatusManager.
        //    The explicit StatusManager should still take precedence.
        Context ctx = Mockito.mock(Context.class);
        StatusManager ctxSm = Mockito.mock(StatusManager.class);
        Mockito.when(ctx.getStatusManager()).thenReturn(ctxSm);
        base.setContext(ctx);
        assertSame("Explicit StatusManager should still be returned even after setting context",
                explicitSm, base.getStatusManager());

        // 4. Remove the explicit StatusManager (set to null) → should fall back to the Context's manager
        base.setStatusManager(null);
        assertSame("After clearing explicit manager, context's StatusManager should be returned",
                ctxSm, base.getStatusManager());

        // 5. Remove the Context as well → should return null again
        base.setContext(null);
        assertNull("With no context and no explicit manager, result should be null", base.getStatusManager());
    }
}
