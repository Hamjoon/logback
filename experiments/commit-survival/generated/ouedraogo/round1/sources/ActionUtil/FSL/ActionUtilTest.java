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

    /**
     * Verify that {@link ActionUtil#stringToScope(String)} correctly maps known
     * strings to the corresponding {@link Scope} values and defaults to
     * {@code Scope.LOCAL} for any other input (including {@code null}).
     */
    @Test
    public void testStringToScope() {
        // exact matches (case‑insensitive)
        assertEquals(Scope.SYSTEM,  ActionUtil.stringToScope("SYSTEM"));
        assertEquals(Scope.SYSTEM,  ActionUtil.stringToScope("system"));
        assertEquals(Scope.CONTEXT, ActionUtil.stringToScope("CONTEXT"));
        assertEquals(Scope.CONTEXT, ActionUtil.stringToScope("cOnTeXt"));

        // unknown values fall back to LOCAL
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope("LOCAL"));   // explicit LOCAL not recognised
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope("foo"));
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope(""));
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope(null));
    }

    /**
     * Test {@link ActionUtil#setProperty(ModelInterpretationContext, String, String, Scope)}
     * for the {@code LOCAL} scope. The value must be stored as a substitution
     * property inside the {@link ModelInterpretationContext} and be retrievable
     * via {@code getProperty}.
     */
    @Test
    public void testSetPropertyLocalScope() {
        Context context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        String key = "local.key";
        String value = "localValue";

        ActionUtil.setProperty(mic, key, value, Scope.LOCAL);

        // The property should be available through the MIC's property lookup
        assertEquals(value, mic.getProperty(key));
    }

    /**
     * Test {@link ActionUtil#setProperty(ModelInterpretationContext, String, String, Scope)}
     * for the {@code SYSTEM} scope. The helper should delegate to
     * {@link OptionHelper#setSystemProperty}. After the call the system property
     * must be set, and it is cleared in {@link #tearDown()}.
     */
    @Test
    public void testSetPropertySystemScope() {
        Context context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        String key = "system.test.key";
        String value = "systemValue";

        // Ensure the property is not present before the test
        System.clearProperty(key);
        assertNull(System.getProperty(key));

        ActionUtil.setProperty(mic, key, value, Scope.SYSTEM);

        // Verify that the system property has been set
        assertEquals(value, System.getProperty(key));
    }

    /**
     * Test {@link ActionUtil#setProperty(ModelInterpretationContext, String, String, Scope)}
     * for the {@code CONTEXT} scope. The value must be stored in the underlying
     * {@link Context}. We use {@link ContextBase}, the standard concrete
     * implementation of {@link Context}.
     */
    @Test
    public void testSetPropertyContextScope() {
        ContextBase context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        String key = "context.key";
        String value = "contextValue";

        // Ensure the context does not already contain the key
        assertNull(context.getProperty(key));

        ActionUtil.setProperty(mic, key, value, Scope.CONTEXT);

        // The value should now be available from the context
        assertEquals(value, context.getProperty(key));
    }

    /**
     * Clean up any system properties that were set during the tests to avoid
     * side‑effects on other test classes.
     */
    @After
    public void tearDown() {
        System.clearProperty("system.test.key");
    }
}
