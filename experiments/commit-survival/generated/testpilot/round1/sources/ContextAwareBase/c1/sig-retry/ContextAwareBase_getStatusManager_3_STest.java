package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link ContextAwareBase#getStatusManager()}.
 *
 * <p>The original test tried to call {@code setStatusManager(...)} which is
 * {@code protected} in {@link ContextAwareBase}.  To be able to set an explicit
 * {@link StatusManager} we create a small public subclass that exposes a
 * public delegating method.</p>
 */
public class ContextAwareBase_getStatusManager_3_STest {

    /** Subclass that makes {@code setStatusManager} publicly accessible. */
    private static class TestableContextAwareBase extends ContextAwareBase {
        public void setStatusManagerPublic(StatusManager sm) {
            super.setStatusManager(sm);
        }
    }

    @Test
    public void testGetStatusManager() {
        // 1. No context and no explicit StatusManager -> should return null
        ContextAwareBase baseNoContext = new ContextAwareBase();
        assertNull("Expected null when neither context nor status manager is set",
                baseNoContext.getStatusManager());

        // 2. Explicitly set a StatusManager -> should return the same instance
        StatusManager explicitSm = Mockito.mock(StatusManager.class);
        TestableContextAwareBase baseWithSm = new TestableContextAwareBase();
        baseWithSm.setStatusManagerPublic(explicitSm);
        assertSame("Expected the explicitly set StatusManager to be returned",
                explicitSm, baseWithSm.getStatusManager());

        // 3. Set a Context that provides a StatusManager, no explicit StatusManager -> should delegate to context
        StatusManager ctxSm = Mockito.mock(StatusManager.class);
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(ctxSm);
        ContextAwareBase baseWithContext = new ContextAwareBase();
        baseWithContext.setContext(mockContext);
        assertSame("Expected the StatusManager from the Context to be returned",
                ctxSm, baseWithContext.getStatusManager());

        // 4. Both Context and explicit StatusManager are set -> explicit StatusManager takes precedence
        StatusManager anotherExplicitSm = Mockito.mock(StatusManager.class);
        TestableContextAwareBase baseBothSet = new TestableContextAwareBase();
        baseBothSet.setContext(mockContext);
        baseBothSet.setStatusManagerPublic(anotherExplicitSm);
        assertSame("When both are set, the explicit StatusManager should win",
                anotherExplicitSm, baseBothSet.getStatusManager());
    }
}
