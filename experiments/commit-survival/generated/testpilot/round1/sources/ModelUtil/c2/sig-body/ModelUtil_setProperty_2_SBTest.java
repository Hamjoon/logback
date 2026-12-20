package ch.qos.logback.core.model;

import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelUtil#setProperty(ModelInterpretationContext, String, String, ActionUtil.Scope)}.
 */
public class ModelUtil_setProperty_2_SBTest {

    @Test
    public void testSetProperty() {
        // Arrange
        final String key = "testKey";
        final String value = "testValue";

        // Mock the ModelInterpretationContext
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);

        // Mock the Context that is returned from mic.getContext()
        ch.qos.logback.core.Context context = Mockito.mock(ch.qos.logback.core.Context.class);
        Mockito.when(mic.getContext()).thenReturn(context);

        // ---- LOCAL scope ----
        ModelUtil.setProperty(mic, key, value, ActionUtil.Scope.LOCAL);
        // Verify that the property was added as a substitution property
        Mockito.verify(mic, Mockito.times(1)).addSubstitutionProperty(key, value);
        // No interaction with context for LOCAL
        Mockito.verifyNoMoreInteractions(context);

        // Reset interactions for the next part
        Mockito.reset(mic, context);

        // ---- CONTEXT scope ----
        ModelUtil.setProperty(mic, key, value, ActionUtil.Scope.CONTEXT);
        // Verify that the property was stored in the context
        Mockito.verify(mic, Mockito.times(1)).getContext();
        Mockito.verify(context, Mockito.times(1)).putProperty(key, value);
        // No substitution property should be added for CONTEXT
        Mockito.verify(mic, Mockito.never()).addSubstitutionProperty(Mockito.anyString(), Mockito.anyString());

        // Reset interactions for the next part
        Mockito.reset(mic, context);

        // ---- SYSTEM scope ----
        // Ensure the system property is not set before the call
        System.clearProperty(key);
        try {
            ModelUtil.setProperty(mic, key, value, ActionUtil.Scope.SYSTEM);
            // OptionHelper.setSystemProperty ultimately calls System.setProperty,
            // so we can assert the side‑effect on the JVM system properties.
            assertThat(System.getProperty(key), is(value));
        } finally {
            // Clean up the system property to avoid side effects on other tests
            System.clearProperty(key);
        }

        // No interaction with mic or context should happen for SYSTEM scope
        Mockito.verifyZeroInteractions(mic);
        Mockito.verifyZeroInteractions(context);
    }
}
