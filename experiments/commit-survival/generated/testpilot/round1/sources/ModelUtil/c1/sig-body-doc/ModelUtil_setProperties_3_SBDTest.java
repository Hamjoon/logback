package ch.qos.logback.core.model;

import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.util.OptionHelper;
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
        props.setProperty("testKey", "testValue");

        /* -------------------------------------------------
         * 1. LOCAL scope – should delegate to ic.addSubstitutionProperties
         * ------------------------------------------------- */
        ModelInterpretationContext icLocal = Mockito.mock(ModelInterpretationContext.class);
        ModelUtil.setProperties(icLocal, props, Scope.LOCAL);
        Mockito.verify(icLocal, Mockito.times(1))
               .addSubstitutionProperties(Mockito.eq(props));

        /* -------------------------------------------------
         * 2. CONTEXT scope – should add properties to the underlying Context
         * ------------------------------------------------- */
        ContextBase context = new ContextBase();
        ModelInterpretationContext icContext = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(icContext.getContext()).thenReturn(context);

        ModelUtil.setProperties(icContext, props, Scope.CONTEXT);
        // ContextUtil adds each property as a context property; verify it is present
        assertThat(context.getProperty("testKey"), is("testValue"));

        /* -------------------------------------------------
         * 3. SYSTEM scope – should set system properties via OptionHelper
         * ------------------------------------------------- */
        // Ensure the system property is not present before the call
        System.clearProperty("testKey");
        ModelInterpretationContext icSystem = Mockito.mock(ModelInterpretationContext.class);
        ModelUtil.setProperties(icSystem, props, Scope.SYSTEM);
        assertThat(System.getProperty("testKey"), is("testValue"));
        // clean up
        System.clearProperty("testKey");
    }
}
