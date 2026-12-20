package ch.qos.logback.core.model;

import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelUtil#setProperty(ModelInterpretationContext, String, String, Scope)}.
 */
public class ModelUtil_setProperty_2_SBTest {

    @Test
    public void testSetProperty() {
        // --------------------------------------------------------------------
        // Arrange
        // --------------------------------------------------------------------
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mic.getContext()).thenReturn(mockContext);

        final String localKey = "localKey";
        final String localValue = "localValue";

        final String ctxKey = "ctxKey";
        final String ctxValue = "ctxValue";

        final String sysKey = "sysKey";
        final String sysValue = "sysValue";

        // Ensure the system property is not present before the test
        String originalSysProp = System.getProperty(sysKey);
        if (originalSysProp != null) {
            System.clearProperty(sysKey);
        }

        try {
            // ----------------------------------------------------------------
            // Act – LOCAL scope
            // ----------------------------------------------------------------
            ModelUtil.setProperty(mic, localKey, localValue, Scope.LOCAL);

            // ----------------------------------------------------------------
            // Act – CONTEXT scope
            // ----------------------------------------------------------------
            ModelUtil.setProperty(mic, ctxKey, ctxValue, Scope.CONTEXT);

            // ----------------------------------------------------------------
            // Act – SYSTEM scope
            // ----------------------------------------------------------------
            ModelUtil.setProperty(mic, sysKey, sysValue, Scope.SYSTEM);

            // ----------------------------------------------------------------
            // Assert
            // ----------------------------------------------------------------
            // LOCAL: mic.addSubstitutionProperty should have been called once with the given key/value
            Mockito.verify(mic, Mockito.times(1))
                    .addSubstitutionProperty(localKey, localValue);

            // CONTEXT: mic.getContext().putProperty should have been called once with the given key/value
            Mockito.verify(mockContext, Mockito.times(1))
                    .putProperty(ctxKey, ctxValue);

            // SYSTEM: the system property must now be set
            assertThat(System.getProperty(sysKey), is(sysValue));

        } finally {
            // ----------------------------------------------------------------
            // Cleanup – restore original system property (if any)
            // ----------------------------------------------------------------
            if (originalSysProp != null) {
                System.setProperty(sysKey, originalSysProp);
            } else {
                System.clearProperty(sysKey);
            }
        }
    }
}
