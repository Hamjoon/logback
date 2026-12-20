package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.After;
import org.junit.Test;

import static org.junit.Assert.*;

public class ActionUtilTest {

    /* --------------------------------------------------------------
     *  Tests for ActionUtil.stringToScope
     * -------------------------------------------------------------- */

    @Test
    public void testStringToScope_NullAndEmpty() {
        // null and empty strings should fall back to LOCAL
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope(null));
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope(""));
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope("   "));
    }

    @Test
    public void testStringToScope_ValidValuesCaseInsensitive() {
        assertEquals(Scope.SYSTEM, ActionUtil.stringToScope("SYSTEM"));
        assertEquals(Scope.SYSTEM, ActionUtil.stringToScope("system"));
        assertEquals(Scope.SYSTEM, ActionUtil.stringToScope("SyStEm"));

        assertEquals(Scope.CONTEXT, ActionUtil.stringToScope("CONTEXT"));
        assertEquals(Scope.CONTEXT, ActionUtil.stringToScope("context"));
        assertEquals(Scope.CONTEXT, ActionUtil.stringToScope("CoNtExT"));
    }

    @Test
    public void testStringToScope_UnknownValueFallsBackToLocal() {
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope("unknown"));
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope("LOCAL")); // even if LOCAL is supplied explicitly
    }

    /* --------------------------------------------------------------
     *  Tests for ActionUtil.setProperty
     * -------------------------------------------------------------- */

    private static final String TEST_KEY = "actionUtilTest.key";
    private static final String TEST_VALUE = "actionUtilTest.value";

    private final ContextBase context = new ContextBase();
    private final ModelInterpretationContext mic = new ModelInterpretationContext(context);

    @After
    public void cleanUpSystemProperty() {
        // Ensure we do not leave a system property behind after each test
        System.clearProperty(TEST_KEY);
    }

    @Test
    public void testSetProperty_LocalScope() {
        // pre‑condition: property must not exist
        assertNull(mic.getProperty(TEST_KEY));

        ActionUtil.setProperty(mic, TEST_KEY, TEST_VALUE, Scope.LOCAL);

        // addSubstitutionProperty stores the value in the MIC's own property map
        assertEquals(TEST_VALUE, mic.getProperty(TEST_KEY));
    }

    @Test
    public void testSetProperty_ContextScope() {
        // pre‑condition: context should not have the property
        assertNull(context.getProperty(TEST_KEY));

        ActionUtil.setProperty(mic, TEST_KEY, TEST_VALUE, Scope.CONTEXT);

        // The value must be stored in the Context associated with the MIC
        assertEquals(TEST_VALUE, context.getProperty(TEST_KEY));
    }

    @Test
    public void testSetProperty_SystemScope() {
        // Ensure the system property is not set before the test
        assertNull(OptionHelper.getSystemProperty(TEST_KEY));

        ActionUtil.setProperty(mic, TEST_KEY, TEST_VALUE, Scope.SYSTEM);

        // OptionHelper.setSystemProperty ultimately delegates to System.setProperty
        assertEquals(TEST_VALUE, OptionHelper.getSystemProperty(TEST_KEY));
        assertEquals(TEST_VALUE, System.getProperty(TEST_KEY));
    }

    @Test
    public void testSetProperty_NullKeyAndValue() {
        // The library does not explicitly forbid nulls; we verify that no NPE is thrown
        ActionUtil.setProperty(mic, null, null, Scope.LOCAL);
        // For LOCAL scope, a null key should not create an entry
        assertNull(mic.getProperty(null));

        ActionUtil.setProperty(mic, null, null, Scope.CONTEXT);
        // ContextBase tolerates null keys (they are ignored)
        assertNull(context.getProperty(null));

        ActionUtil.setProperty(mic, null, null, Scope.SYSTEM);
        // System properties ignore null keys – nothing should be added
        assertNull(OptionHelper.getSystemProperty(null));
    }

    @Test
    public void testSetProperty_OverwriteExistingValues() {
        // Set a value in each scope, then set a new value and verify it overwrites the old one

        // LOCAL
        ActionUtil.setProperty(mic, TEST_KEY, "first", Scope.LOCAL);
        assertEquals("first", mic.getProperty(TEST_KEY));
        ActionUtil.setProperty(mic, TEST_KEY, "second", Scope.LOCAL);
        assertEquals("second", mic.getProperty(TEST_KEY));

        // CONTEXT
        ActionUtil.setProperty(mic, TEST_KEY, "first", Scope.CONTEXT);
        assertEquals("first", context.getProperty(TEST_KEY));
        ActionUtil.setProperty(mic, TEST_KEY, "second", Scope.CONTEXT);
        assertEquals("second", context.getProperty(TEST_KEY));

        // SYSTEM
        ActionUtil.setProperty(mic, TEST_KEY, "first", Scope.SYSTEM);
        assertEquals("first", System.getProperty(TEST_KEY));
        ActionUtil.setProperty(mic, TEST_KEY, "second", Scope.SYSTEM);
        assertEquals("second", System.getProperty(TEST_KEY));
    }
}
