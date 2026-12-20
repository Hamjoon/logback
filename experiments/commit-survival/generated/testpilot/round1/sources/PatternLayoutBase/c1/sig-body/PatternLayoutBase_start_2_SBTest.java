package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.spi.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class PatternLayoutBase_start_2_SBTest {

    @Test
    public void testStart() {
        /* -------------------------------------------------
         * 1. Successful start with a valid pattern
         * ------------------------------------------------- */
        // mock context + status manager
        Context ctxSuccess = Mockito.mock(Context.class);
        StatusManager smSuccess = Mockito.mock(StatusManager.class);
        Mockito.when(ctxSuccess.getStatusManager()).thenReturn(smSuccess);

        // concrete layout
        TestPatternLayout<String> layoutSuccess = new TestPatternLayout<>();
        layoutSuccess.setContext(ctxSuccess);
        layoutSuccess.setPattern("%msg");          // a simple, valid pattern
        layoutSuccess.start();

        // layout must be started
        assertTrue("Layout should be started when a valid pattern is supplied", layoutSuccess.isStarted());

        // no error status should have been added
        Mockito.verify(smSuccess, Mockito.never()).add(Mockito.any(ErrorStatus.class));

        /* -------------------------------------------------
         * 2. Failure start with an empty (or null) pattern
         * ------------------------------------------------- */
        Context ctxFail = Mockito.mock(Context.class);
        StatusManager smFail = Mockito.mock(StatusManager.class);
        Mockito.when(ctxFail.getStatusManager()).thenReturn(smFail);

        TestPatternLayout<String> layoutFail = new TestPatternLayout<>();
        layoutFail.setContext(ctxFail);
        layoutFail.setPattern("");                // empty pattern triggers error handling
        layoutFail.start();

        // layout must NOT be started
        assertFalse("Layout must not be started when the pattern is empty", layoutFail.isStarted());

        // capture the error status that was added
        ArgumentCaptor<ErrorStatus> captor = ArgumentCaptor.forClass(ErrorStatus.class);
        Mockito.verify(smFail).add(captor.capture());
        ErrorStatus captured = captor.getValue();
        assertNotNull("An ErrorStatus should have been added", captured);
        assertThat(captured.getMessage(), org.hamcrest.Matchers.containsString("Empty or null pattern"));
    }

    /**
     * Minimal concrete subclass exposing the protected {@code pattern} field
     * so the test can set it directly.
     */
    private static class TestPatternLayout<E> extends PatternLayoutBase<E> {
        void setPattern(String p) {
            this.pattern = p;
        }
    }
}
