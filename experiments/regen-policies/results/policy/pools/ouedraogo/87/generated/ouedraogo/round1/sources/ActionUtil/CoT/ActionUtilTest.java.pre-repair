package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.ContextAwarePropertyContainer;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.After;
import org.junit.Test;

import java.util.Properties;

import static org.junit.Assert.*;

public class ActionUtilTest {

    /* --------------------------------------------------------------------- */
    /* 1.  Public API extraction (for reference)                             */
    /* --------------------------------------------------------------------- */
    // public static ActionUtil.Scope stringToScope(String scopeStr)
    // public static void setProperty(ContextAwarePropertyContainer ic,
    //                                 String key,
    //                                 String value,
    //                                 ActionUtil.Scope scope)

    /* --------------------------------------------------------------------- */
    /* 2.  Basic functional tests                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testStringToScope_system() {
        assertEquals(ActionUtil.Scope.SYSTEM,
                ActionUtil.stringToScope("SYSTEM"));
        assertEquals(ActionUtil.Scope.SYSTEM,
                ActionUtil.stringToScope("system"));
    }

    @Test
    public void testStringToScope_context() {
        assertEquals(ActionUtil.Scope.CONTEXT,
                ActionUtil.stringToScope("CONTEXT"));
        assertEquals(ActionUtil.Scope.CONTEXT,
                ActionUtil.stringToScope("context"));
    }

    @Test
    public void testStringToScope_defaultWhenUnknown() {
        assertEquals(ActionUtil.Scope.LOCAL,
                ActionUtil.stringToScope("UNKNOWN"));
        assertEquals(ActionUtil.Scope.LOCAL,
                ActionUtil.stringToScope(""));
    }

    @Test(expected = NullPointerException.class)
    public void testStringToScope_nullInput() {
        ActionUtil.stringToScope(null);
    }

    @Test
    public void testSetProperty_localScope() {
        Context context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        String key = "local.key";
        String value = "localValue";

        ActionUtil.setProperty(mic, key, value, ActionUtil.Scope.LOCAL);

        // LOCAL scope stores the property as a substitution property
        assertEquals(value, mic.getProperty(key));
    }

    @Test
    public void testSetProperty_systemScope() {
        Context context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        String key = "system.key";
        String value = "systemValue";

        // Ensure the property is not already set
        System.clearProperty(key);
        assertNull(System.getProperty(key));

        ActionUtil.setProperty(mic, key, value, ActionUtil.Scope.SYSTEM);

        // SYSTEM scope should set a real JVM system property
        assertEquals(value, System.getProperty(key));

        // Clean‑up to avoid side‑effects on other tests
        System.clearProperty(key);
    }

    @Test
    public void testSetProperty_contextScope() {
        // ContextBase implements the Context interface used by the MIC
        ContextBase context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        String key = "context.key";
        String value = "contextValue";

        ActionUtil.setProperty(mic, key, value, ActionUtil.Scope.CONTEXT);

        // CONTEXT scope stores the property in the Context object
        assertEquals(value, context.getProperty(key));
    }

    @Test(expected = NullPointerException.class)
    public void testSetProperty_nullContainer() {
        ActionUtil.setProperty(null, "k", "v", ActionUtil.Scope.LOCAL);
    }

    @Test(expected = NullPointerException.class)
    public void testSetProperty_nullKey() {
        Context context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        ActionUtil.setProperty(mic, null, "v", ActionUtil.Scope.LOCAL);
    }

    @Test(expected = NullPointerException.class)
    public void testSetProperty_nullValue() {
        Context context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        ActionUtil.setProperty(mic, "k", null, ActionUtil.Scope.LOCAL);
    }

    @Test(expected = NullPointerException.class)
    public void testSetProperty_nullScope() {
        Context context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        ActionUtil.setProperty(mic, "k", "v", null);
    }

    /* --------------------------------------------------------------------- */
    /* 3.  Edge‑case & exception handling tests                              */
    /* --------------------------------------------------------------------- */

    @Test
    public void testStringToScope_mixedCase() {
        // Mixed case should still be recognised (ignore‑case comparison)
        assertEquals(ActionUtil.Scope.SYSTEM,
                ActionUtil.stringToScope("SyStEm"));
        assertEquals(ActionUtil.Scope.CONTEXT,
                ActionUtil.stringToScope("CoNtExT"));
    }

    @Test
    public void testSetProperty_overwritesExistingLocal() {
        Context context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        String key = "dup.key";
        ActionUtil.setProperty(mic, key, "first", ActionUtil.Scope.LOCAL);
        ActionUtil.setProperty(mic, key, "second", ActionUtil.Scope.LOCAL);

        // The later call overwrites the previous value
        assertEquals("second", mic.getProperty(key));
    }

    @Test
    public void testSetProperty_overwritesExistingSystem() {
        String key = "dup.system";
        System.setProperty(key, "first");

        Context context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        ActionUtil.setProperty(mic, key, "second", ActionUtil.Scope.SYSTEM);

        assertEquals("second", System.getProperty(key));

        // clean‑up
        System.clearProperty(key);
    }

    @Test
    public void testSetProperty_overwritesExistingContext() {
        ContextBase context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        String key = "dup.context";
        context.putProperty(key, "first");
        ActionUtil.setProperty(mic, key, "second", ActionUtil.Scope.CONTEXT);

        assertEquals("second", context.getProperty(key));
    }

    @After
    public void tearDown() {
        // Ensure that any system property set during a test does not leak
        Properties sysProps = System.getProperties();
        sysProps.keySet().removeIf(k -> ((String) k).startsWith("system.") ||
                                         ((String) k).startsWith("dup.system"));
    }
}
