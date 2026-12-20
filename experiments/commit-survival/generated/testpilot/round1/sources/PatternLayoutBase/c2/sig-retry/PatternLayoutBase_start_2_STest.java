package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.spi.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@link PatternLayoutBase#start()} method via a minimal concrete
 * implementation of {@link PatternLayoutBase}. The concrete class is defined
 * inside this test to avoid a dependency on {@code logback-classic}.
 */
public class PatternLayoutBase_start_2_STest {

    /**
     * Minimal concrete implementation of {@link PatternLayoutBase}. It uses an
     * {@link IdentityCompositeConverter} as the head converter so that the
     * layout can be started without needing any real conversion logic.
     */
    private static class SimplePatternLayout extends PatternLayoutBase<Object> {

        @Override
        protected void buildCompositeConverter() {
            // Use the identity converter – it simply returns the event as‑is.
            this.head = new IdentityCompositeConverter<>();
        }

        @Override
        protected void postCompile() {
            // No additional processing required for the test.
        }
    }

    @Test
    public void testStart() {
        // -----------------------------------------------------------------
        // 1) Verify that a null pattern causes start() to fail and an
        //    ErrorStatus is added to the StatusManager.
        // -----------------------------------------------------------------
        Context ctxNull = Mockito.mock(Context.class);
        StatusManager smNull = Mockito.mock(StatusManager.class);
        Mockito.when(ctxNull.getStatusManager()).thenReturn(smNull);

        SimplePatternLayout layoutNull = new SimplePatternLayout();
        layoutNull.setContext(ctxNull);
        layoutNull.setPattern(null);          // deliberately null
        layoutNull.start();

        assertFalse("Layout should not be started when pattern is null", layoutNull.isStarted());

        Mockito.verify(smNull).add(Mockito.argThat(status ->
                status instanceof ErrorStatus &&
                ((ErrorStatus) status).getMessage().contains("Empty or null pattern")
        ));

        // -----------------------------------------------------------------
        // 2) Verify that a valid pattern starts the layout without adding any
        //    error status.
        // -----------------------------------------------------------------
        Context ctxOk = Mockito.mock(Context.class);
        StatusManager smOk = Mockito.mock(StatusManager.class);
        Mockito.when(ctxOk.getStatusManager()).thenReturn(smOk);

        SimplePatternLayout layoutOk = new SimplePatternLayout();
        layoutOk.setContext(ctxOk);
        layoutOk.setPattern("%msg");          // a simple, valid pattern
        layoutOk.start();

        assertTrue("Layout should be started with a valid pattern", layoutOk.isStarted());

        // No error status should have been added for the successful start.
        Mockito.verify(smOk, Mockito.never()).add(Mockito.any());
    }
}
