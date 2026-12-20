package ch.qos.logback.core.model;

import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.InOrder;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class ModelUtil_setProperty_2_STest {

    @Test
    public void testSetProperty() {
        // ----- prepare mocks -------------------------------------------------
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        ch.qos.logback.core.Context context = mock(ch.qos.logback.core.Context.class);
        when(mic.getContext()).thenReturn(context);

        // ----- test LOCAL scope ------------------------------------------------
        ModelUtil.setProperty(mic, "localKey", "localVal", Scope.LOCAL);
        verify(mic, times(1)).addLocalProperty("localKey", "localVal");
        verifyNoMoreInteractions(mic);
        verifyZeroInteractions(context);

        // ----- test CONTEXT scope ---------------------------------------------
        ModelUtil.setProperty(mic, "ctxKey", "ctxVal", Scope.CONTEXT);
        verify(context, times(1)).putProperty("ctxKey", "ctxVal");
        // mic should not receive any further calls
        verifyNoMoreInteractions(mic);
        verifyNoMoreInteractions(context);

        // ----- test SYSTEM scope (value non‑null) -------------------------------
        String sysKey = "sysKey";
        String sysVal = "sysVal";
        // Preserve any existing system property
        String oldSysVal = System.getProperty(sysKey);
        try {
            ModelUtil.setProperty(mic, sysKey, sysVal, Scope.SYSTEM);
            assertThat(System.getProperty(sysKey), is(sysVal));
        } finally {
            // restore original value (or clear if it was absent)
            if (oldSysVal != null) {
                System.setProperty(sysKey, oldSysVal);
            } else {
                System.clearProperty(sysKey);
            }
        }

        // ----- test SYSTEM scope with null value (should become empty string) --
        String nullValKey = "nullValKey";
        ModelUtil.setProperty(mic, nullValKey, null, Scope.SYSTEM);
        assertThat(System.getProperty(nullValKey), is(""));
        System.clearProperty(nullValKey);

        // ----- test null key (nothing should happen) ---------------------------
        ModelUtil.setProperty(mic, null, "any", Scope.LOCAL);
        // No additional interactions beyond the ones already verified
        verifyNoMoreInteractions(mic);
        verifyNoMoreInteractions(context);
    }
}
