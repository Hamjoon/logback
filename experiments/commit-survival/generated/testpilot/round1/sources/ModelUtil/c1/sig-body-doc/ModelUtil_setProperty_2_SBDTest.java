package ch.qos.logback.core.model;

import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.Context;
import org.junit.After;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ModelUtil_setProperty_2_SBDTest {

    private static final String SYS_KEY = "ModelUtilTest.systemKey";

    @After
    public void cleanUpSystemProperty() {
        System.clearProperty(SYS_KEY);
    }

    @Test
    public void testSetProperty() {
        // --------------------------------------------------------------------
        // Arrange
        // --------------------------------------------------------------------
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Context context = Mockito.mock(Context.class);
        Mockito.when(mic.getContext()).thenReturn(context);

        // --------------------------------------------------------------------
        // Act & Assert – LOCAL scope
        // --------------------------------------------------------------------
        ModelUtil.setProperty(mic, "localKey", "localValue", Scope.LOCAL);
        Mockito.verify(mic, Mockito.times(1))
                .addSubstitutionProperty("localKey", "localValue");

        // --------------------------------------------------------------------
        // Act & Assert – CONTEXT scope
        // --------------------------------------------------------------------
        ModelUtil.setProperty(mic, "ctxKey", "ctxValue", Scope.CONTEXT);
        Mockito.verify(context, Mockito.times(1))
                .putProperty("ctxKey", "ctxValue");

        // --------------------------------------------------------------------
        // Act & Assert – SYSTEM scope
        // --------------------------------------------------------------------
        // Ensure the property is not present before the call
        assertNull(System.getProperty(SYS_KEY));

        ModelUtil.setProperty(mic, SYS_KEY, "systemValue", Scope.SYSTEM);

        // OptionHelper.setSystemProperty ultimately calls System.setProperty,
        // so we can verify the side‑effect directly.
        assertThat(System.getProperty(SYS_KEY), is("systemValue"));
    }
}
