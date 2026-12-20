package ch.qos.logback.core.model;

import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelUtil#setProperty(ModelInterpretationContext, String, String, Scope)}.
 */
public class ModelUtil_setProperty_2_STest {

    @Test
    public void testSetProperty() {
        // --------------------------------------------------------------------
        // Arrange
        // --------------------------------------------------------------------
        // a real Context to be used for the CONTEXT scope
        ContextBase realContext = new ContextBase();

        // a mock ModelInterpretationContext – we only need to verify the LOCAL
        // branch and provide the Context for the CONTEXT branch
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mic.getContext()).thenReturn(realContext);
        // addSubstitutionProperty is a void method – we just let it do nothing
        Mockito.doNothing().when(mic).addSubstitutionProperty(Mockito.anyString(), Mockito.anyString());

        // --------------------------------------------------------------------
        // Act & Assert – LOCAL scope
        // --------------------------------------------------------------------
        ModelUtil.setProperty(mic, "localKey", "localValue", Scope.LOCAL);
        // verify that the mock was called with the expected arguments
        Mockito.verify(mic, Mockito.times(1))
                .addSubstitutionProperty("localKey", "localValue");

        // --------------------------------------------------------------------
        // Act & Assert – CONTEXT scope
        // --------------------------------------------------------------------
        ModelUtil.setProperty(mic, "ctxKey", "ctxValue", Scope.CONTEXT);
        // the property should now be stored in the real Context
        assertThat(realContext.getProperty("ctxKey"), Matchers.equalTo("ctxValue"));

        // --------------------------------------------------------------------
        // Act & Assert – SYSTEM scope
        // --------------------------------------------------------------------
        // make sure the system property is not already set
        System.clearProperty("sysKey");
        ModelUtil.setProperty(mic, "sysKey", "sysValue", Scope.SYSTEM);
        // OptionHelper.setSystemProperty ultimately calls System.setProperty
        assertThat(System.getProperty("sysKey"), Matchers.equalTo("sysValue"));

        // clean‑up the system property to avoid side effects for other tests
        System.clearProperty("sysKey");
    }
}
