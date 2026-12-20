package ch.qos.logback.core.model;

import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.Context;
import org.junit.Test;
import java.util.Properties;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelUtil#setProperties(ModelInterpretationContext, Properties, Scope)}.
 */
public class ModelUtil_setProperties_3_STest {

    @Test
    public void testSetProperties() {
        // ---------- LOCAL scope ----------
        ModelInterpretationContext icLocal = Mockito.mock(ModelInterpretationContext.class);
        Context ctxLocal = Mockito.mock(Context.class);
        Mockito.when(icLocal.getContext()).thenReturn(ctxLocal);
        // simulate a context property that will be used for substitution
        Mockito.when(ctxLocal.getProperty("bar")).thenReturn("baz");

        Properties localProps = new Properties();
        localProps.setProperty("foo", "${bar}"); // value should be substituted to "baz"

        ModelUtil.setProperties(icLocal, localProps, Scope.LOCAL);

        // verify that the substituted value was added as an instance property
        Mockito.verify(icLocal, Mockito.times(1)).addInstanceProperty("foo", "baz");
        // no context or system interaction for LOCAL scope
        Mockito.verifyNoMoreInteractions(ctxLocal);
        Mockito.verifyNoMoreInteractions(icLocal);

        // ---------- CONTEXT scope ----------
        ModelInterpretationContext icContext = Mockito.mock(ModelInterpretationContext.class);
        Context ctxContext = Mockito.mock(Context.class);
        Mockito.when(icContext.getContext()).thenReturn(ctxContext);

        Properties contextProps = new Properties();
        contextProps.setProperty("cKey", "cValue");

        ModelUtil.setProperties(icContext, contextProps, Scope.CONTEXT);

        // verify that the property was stored in the context
        Mockito.verify(ctxContext, Mockito.times(1)).putProperty("cKey", "cValue");
        // no instance‑property interaction for CONTEXT scope
        Mockito.verify(icContext, Mockito.never()).addInstanceProperty(Mockito.anyString(), Mockito.anyString());

        // ---------- SYSTEM scope ----------
        // use a unique key to avoid clobbering existing system properties
        String sysKey = "ModelUtilTest.sysProp";
        String sysValue = "sysValue";

        // ensure the property is not present before the test
        assertNull(System.getProperty(sysKey));

        Properties sysProps = new Properties();
        sysProps.setProperty(sysKey, sysValue);

        // System scope does not need a real interpretation context, but we must pass a non‑null one
        ModelInterpretationContext icSystem = Mockito.mock(ModelInterpretationContext.class);
        Context ctxSystem = Mockito.mock(Context.class);
        Mockito.when(icSystem.getContext()).thenReturn(ctxSystem);

        try {
            ModelUtil.setProperties(icSystem, sysProps, Scope.SYSTEM);
            // after the call the system property must be set
            assertThat(System.getProperty(sysKey), is(sysValue));
        } finally {
            // clean up the system property to avoid side effects
            System.clearProperty(sysKey);
        }

        // verify that no other interactions happened for SYSTEM scope
        Mockito.verifyNoMoreInteractions(icSystem, ctxSystem);
    }
}
