package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ContextAwareBase#addStatus(Status)}.
 */
public class ContextAwareBase_addStatus_5_STest {

    @Test
    public void testAddStatus() {
        // -----------------------------------------------------------------
        // 1. Verify that calling addStatus without a Context does not throw
        //    and does not interact with any StatusManager.
        // -----------------------------------------------------------------
        ContextAwareBase base = new ContextAwareBase();
        Status statusWithoutContext = new InfoStatus("no context", base);
        // should simply return without NPE
        base.addStatus(statusWithoutContext);

        // -----------------------------------------------------------------
        // 2. Verify that when a Context (and its StatusManager) is set,
        //    the status is delegated to the manager.
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        base.setContext(mockContext);
        // sanity check that the context was stored
        assertThat(base.getContext(), Matchers.sameInstance(mockContext));

        Status statusWithContext = new WarnStatus("with context", base);
        base.addStatus(statusWithContext);

        // Verify delegation
        Mockito.verify(mockStatusManager).add(statusWithContext);
    }
}
