package ch.qos.logback.core.model;

import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.util.Properties;

/**
 * Tests for {@link ModelUtil#setProperties(ModelInterpretationContext, Properties, Scope)}.
 */
public class ModelUtil_setProperties_3_SBDTest {

    @Test
    public void testSetProperties() {
        // common test data
        Properties props = new Properties();
        props.setProperty("testKey1", "value1");
        props.setProperty("testKey2", "value2");

        /* -------------------------------------------------
         *  1. LOCAL scope – verify that addSubstitutionProperties
         *     is invoked on the ModelInterpretationContext.
         * ------------------------------------------------- */
        ModelInterpretationContext localIc = Mockito.mock(ModelInterpretationContext.class);
        ModelUtil.setProperties(localIc, props, Scope.LOCAL);
        Mockito.verify(localIc, Mockito.times(1)).addSubstitutionProperties(props);

        /* -------------------------------------------------
         *  2. CONTEXT scope – verify that the properties are
         *     added to the underlying Context.
         * ------------------------------------------------- */
        ContextBase context = new ContextBase();
        ModelInterpretationContext contextIc = new ModelInterpretationContext();
        contextIc.setContext(context);
        ModelUtil.setProperties(contextIc, props, Scope.CONTEXT);
        // each property should now be visible via the Context
        assertThat(context.getProperty("testKey1"), is("value1"));
        assertThat(context.getProperty("testKey2"), is("value2"));

        /* -------------------------------------------------
         *  3. SYSTEM scope – verify that the properties are set
         *     as system properties. Clean up afterwards.
         * ------------------------------------------------- */
        // use a mock ic – only its getContext() is consulted by OptionHelper
        ModelInterpretationContext systemIc = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(systemIc.getContext()).thenReturn(context);
        // ensure the keys are not already set
        System.clearProperty("testKey1");
        System.clearProperty("testKey2");

        ModelUtil.setProperties(systemIc, props, Scope.SYSTEM);
        assertThat(System.getProperty("testKey1"), is("value1"));
        assertThat(System.getProperty("testKey2"), is("value2"));

        // clean up system properties to avoid side‑effects for other tests
        System.clearProperty("testKey1");
        System.clearProperty("testKey2");
    }
}
