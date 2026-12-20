package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link ContextAwareBase#getStatusManager()}.
 *
 * The original test tried to call {@code setStatusManager(...)} which does not exist
 * in {@link ContextAwareBase}.  To manipulate the internal {@code statusManager}
 * field we use reflection.
 */
public class ContextAwareBase_getStatusManager_3_STest {

    /**
     * Helper that injects a {@link StatusManager} into a {@link ContextAwareBase}
     * instance via reflection.
     */
    private static void injectStatusManager(ContextAwareBase base, StatusManager sm) {
        try {
            Field field = ContextAwareBase.class.getDeclaredField("statusManager");
            field.setAccessible(true);
            field.set(base, sm);
        } catch (Exception e) {
            throw new RuntimeException("Unable to inject StatusManager", e);
        }
    }

    @Test
    public void testGetStatusManager() {
        // Create the object under test
        ContextAwareBase base = new ContextAwareBase();

        // 1. No context and no explicit StatusManager → should return null
        assertNull("Expected null when neither context nor status manager is set",
                base.getStatusManager());

        // 2. Set an explicit StatusManager → should be returned
        StatusManager explicitSm = Mockito.mock(StatusManager.class);
        injectStatusManager(base, explicitSm);
        assertSame("Explicitly set StatusManager should be returned",
                explicitSm, base.getStatusManager());

        // 3. Attach a Context that also provides a StatusManager.
        //    The explicit StatusManager should still take precedence.
        Context ctx = Mockito.mock(Context.class);
        StatusManager ctxSm = Mockito.mock(StatusManager.class);
        Mockito.when(ctx.getStatusManager()).thenReturn(ctxSm);
        base.setContext(ctx);
        assertSame("Explicit StatusManager should still be returned even after setting context",
                explicitSm, base.getStatusManager());

        // 4. Remove the explicit StatusManager (set to null) → should fall back to the Context's manager
        injectStatusManager(base, null);
        assertSame("After clearing explicit manager, context's StatusManager should be returned",
                ctxSm, base.getStatusManager());

        // 5. Remove the Context as well → should return null again
        base.setContext(null);
        assertNull("With no context and no explicit manager, result should be null",
                base.getStatusManager());
    }
}
