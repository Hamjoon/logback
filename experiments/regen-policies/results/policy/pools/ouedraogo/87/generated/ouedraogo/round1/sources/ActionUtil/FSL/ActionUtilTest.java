package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.After;
import org.junit.Test;

import static org.junit.Assert.*;

public class ActionUtilTest {

    /*** Tests for ActionUtil.stringToScope ***/

    @Test
    public void stringToScopeRecognisesSystem() {
        assertEquals(Scope.SYSTEM, ActionUtil.stringToScope("SYSTEM"));
        assertEquals(Scope.SYSTEM, ActionUtil.stringToScope("system"));
        assertEquals(Scope.SYSTEM, ActionUtil.stringToScope("SyStEm"));
    }

    @Test
    public void stringToScopeRecognisesContext() {
        assertEquals(Scope.CONTEXT, ActionUtil.stringToScope("CONTEXT"));
        assertEquals(Scope.CONTEXT, ActionUtil.stringToScope("context"));
        assertEquals(Scope.CONTEXT, ActionUtil.stringToScope("CoNtExT"));
    }

    @Test
    public void stringToScopeDefaultsToLocalWhenUnknown() {
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope("LOCAL")); // explicitly LOCAL
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope("foo"));
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope(""));
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope(null));
    }

    /*** Tests for ActionUtil.setProperty ***/

    // Helper to create a ModelInterpretationContext backed by a real Context implementation.
    private ModelInterpretationContext createMic() {
        Context ctx = new ContextBase();   // ContextBase is the standard concrete Context implementation.
        return new ModelInterpretationContext(ctx);
    }

    @Test
    public void setPropertyLocalAddsSubstitutionProperty() {
        ModelInterpretationContext mic = createMic();

        // Ensure the property does not exist before the call
        assertNull(mic.getProperty("myKey"));

        ActionUtil.setProperty(mic, "myKey", "myValue", Scope.LOCAL);

        // The property should now be available via getProperty (substitution map)
        assertEquals("myValue", mic.getProperty("myKey"));
    }

    @Test
    public void setPropertyContextWritesToContext() {
        ModelInterpretationContext mic = createMic();
        Context ctx = mic.getContext();

        // The context should initially have no such property
        assertNull(ctx.getProperty("ctxKey"));

        ActionUtil.setProperty(mic, "ctxKey", "ctxValue", Scope.CONTEXT);

        // The property must be stored in the Context
        assertEquals("ctxValue", ctx.getProperty("ctxKey"));
    }

    @Test
    public void setPropertySystemWritesSystemProperty() {
        final String sysKey = "actionUtil.test.sysKey";
        // Ensure clean state before test
        System.clearProperty(sysKey);

        ModelInterpretationContext mic = createMic();

        // No system property yet
        assertNull(System.getProperty(sysKey));

        ActionUtil.setProperty(mic, sysKey, "sysValue", Scope.SYSTEM);

        // Verify that the system property has been set
        assertEquals("sysValue", System.getProperty(sysKey));

        // Clean up to avoid side‑effects on other tests / the JVM
        System.clearProperty(sysKey);
    }

    @Test
    public void setPropertyHandlesNullValueGracefully() {
        ModelInterpretationContext mic = createMic();

        // LOCAL scope with null value
        ActionUtil.setProperty(mic, "nullLocal", null, Scope.LOCAL);
        assertNull(mic.getProperty("nullLocal"));

        // CONTEXT scope with null value
        ActionUtil.setProperty(mic, "nullContext", null, Scope.CONTEXT);
        assertNull(mic.getContext().getProperty("nullContext"));

        // SYSTEM scope with null value – OptionHelper treats null as removal of the property
        final String sysKey = "actionUtil.test.nullSys";
        System.clearProperty(sysKey);
        ActionUtil.setProperty(mic, sysKey, null, Scope.SYSTEM);
        assertNull(System.getProperty(sysKey));
    }

    /*** Cleanup (if any) ***/
    @After
    public void tearDown() {
        // Ensure any system properties set during a test are cleared.
        // This is defensive; individual tests already clear what they set.
        System.getProperties().keySet().removeIf(k -> {
            String key = k.toString();
            return key != null && key.startsWith("actionUtil.test.");
        });
    }
}
