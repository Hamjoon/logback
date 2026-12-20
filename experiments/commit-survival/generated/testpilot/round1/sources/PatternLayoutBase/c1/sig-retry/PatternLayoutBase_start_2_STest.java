package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link PatternLayoutBase#start()}.
 */
public class PatternLayoutBase_start_2_STest {

    @Test
    public void testStart() {
        // ---------- 1. Successful start with a valid pattern ----------
        Context ctx1 = Mockito.mock(Context.class);
        StatusManager sm1 = Mockito.mock(StatusManager.class);
        Mockito.when(ctx1.getStatusManager()).thenReturn(sm1);

        PatternLayoutBase<Object> layoutOk = new PatternLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // simple implementation sufficient for the test
                return event == null ? "" : event.toString();
            }

            @Override
            public Map<String, String> getDefaultConverterMap() {
                // an empty map is sufficient for this test – we are not exercising any converters
                return new HashMap<>();
            }
        };
        layoutOk.setContext(ctx1);
        layoutOk.setPattern("%msg"); // a simple, valid pattern
        layoutOk.start();

        // the layout should be started and no error status should have been added
        assertTrue("Layout should be started with a valid pattern", layoutOk.isStarted());
        Mockito.verify(sm1, Mockito.never()).add(Mockito.any(ErrorStatus.class));

        // ---------- 2. Unsuccessful start when pattern is null ----------
        Context ctx2 = Mockito.mock(Context.class);
        StatusManager sm2 = Mockito.mock(StatusManager.class);
        Mockito.when(ctx2.getStatusManager()).thenReturn(sm2);

        PatternLayoutBase<Object> layoutBad = new PatternLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                return event == null ? "" : event.toString();
            }

            @Override
            public Map<String, String> getDefaultConverterMap() {
                return new HashMap<>();
            }
        };
        layoutBad.setContext(ctx2);
        // do NOT set a pattern – it remains null
        layoutBad.start();

        // the layout must not be started
        assertFalse("Layout should NOT be started when pattern is null", layoutBad.isStarted());

        // an ErrorStatus must have been added to the status manager
        ArgumentCaptor<ErrorStatus> captor = ArgumentCaptor.forClass(ErrorStatus.class);
        Mockito.verify(sm2, Mockito.times(1)).add(captor.capture());
        ErrorStatus capturedStatus = captor.getValue();
        assertNotNull("ErrorStatus should be non‑null", capturedStatus);
        assertThat("Error message should mention missing pattern",
                capturedStatus.getMessage(), Matchers.containsString("null or empty pattern"));
    }
}
