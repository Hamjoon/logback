package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ActionUtil#setProperty(ModelInterpretationContext, String, String, Scope)}.
 */
public class ActionUtil_setProperty_2_SBTest {

    @Test
    public void testSetProperty() {
        final String key = "actionUtil.test.key";
        final String value = "actionUtilTestValue";

        /* ---------- LOCAL scope ---------- */
        ModelInterpretationContext icLocal = Mockito.mock(ModelInterpretationContext.class);
        ActionUtil.setProperty(icLocal, key, value, Scope.LOCAL);
        // verify that the substitution property was added
        Mockito.verify(icLocal, Mockito.times(1))
               .addSubstitutionProperty(key, value);

        /* ---------- CONTEXT scope ---------- */
        ModelInterpretationContext icContext = Mockito.mock(ModelInterpretationContext.class);
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(icContext.getContext()).thenReturn(mockContext);
        ActionUtil.setProperty(icContext, key, value, Scope.CONTEXT);
        // verify that the property was stored in the context
        Mockito.verify(mockContext, Mockito.times(1))
               .putProperty(key, value);

        /* ---------- SYSTEM scope ---------- */
        // Ensure the system property is not set before the call
        System.clearProperty(key);
        ModelInterpretationContext icSystem = Mockito.mock(ModelInterpretationContext.class);
        ActionUtil.setProperty(icSystem, key, value, Scope.SYSTEM);
        // The OptionHelper implementation ultimately calls System.setProperty,
        // so we can assert the side‑effect on the JVM system properties.
        assertThat(System.getProperty(key), is(value));
        // clean up
        System.clearProperty(key);
    }
}
