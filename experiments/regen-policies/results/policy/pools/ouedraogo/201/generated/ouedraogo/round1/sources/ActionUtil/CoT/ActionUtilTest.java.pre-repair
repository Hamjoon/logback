package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.ContextAwarePropertyContainer;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.After;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class ActionUtilTest {

    /* ----------------------------------------------------------------------
     *  List of public methods in ActionUtil (extracted from the source)
     * ---------------------------------------------------------------------- 
     *   public static Scope stringToScope(String scopeStr)
     *   public static void setProperty(ContextAwarePropertyContainer ic,
     *                                   String key,
     *                                   String value,
     *                                   Scope scope)
     * ---------------------------------------------------------------------- */

    /* ----------------------------------------------------------------------
     *  Basic tests for stringToScope
     * ---------------------------------------------------------------------- */

    @Test
    public void testStringToScope_System() {
        assertEquals(Scope.SYSTEM, ActionUtil.stringToScope("SYSTEM"));
    }

    @Test
    public void testStringToScope_System_IgnoringCase() {
        assertEquals(Scope.SYSTEM, ActionUtil.stringToScope("system"));
        assertEquals(Scope.SYSTEM, ActionUtil.stringToScope("SyStEm"));
    }

    @Test
    public void testStringToScope_Context() {
        assertEquals(Scope.CONTEXT, ActionUtil.stringToScope("CONTEXT"));
    }

    @Test
    public void testStringToScope_Context_IgnoringCase() {
        assertEquals(Scope.CONTEXT, ActionUtil.stringToScope("context"));
        assertEquals(Scope.CONTEXT, ActionUtil.stringToScope("CoNtExT"));
    }

    @Test
    public void testStringToScope_UnknownFallsBackToLocal() {
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope("LOCAL"));
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope("something-else"));
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope(""));
    }

    @Test(expected = NullPointerException.class)
    public void testStringToScope_NullArgument() {
        ActionUtil.stringToScope(null);
    }

    /* ----------------------------------------------------------------------
     *  Basic tests for setProperty – each Scope
     * ---------------------------------------------------------------------- */

    private final String TEST_KEY = "actionUtilTestKey";
    private final String TEST_VALUE = "actionUtilTestValue";

    private ModelInterpretationContext createMic() {
        // ContextBase is the default concrete implementation of Context in Logback.
        return new ModelInterpretationContext(new ContextBase());
    }

    @Test
    public void testSetProperty_LocalScope() {
        ModelInterpretationContext mic = createMic();

        // pre‑condition: the property must not exist
        assertNull(mic.getProperty(TEST_KEY));

        ActionUtil.setProperty(mic, TEST_KEY, TEST_VALUE, Scope.LOCAL);

        // LOCAL scope stores the property inside the MIC itself
        assertEquals(TEST_VALUE, mic.getProperty(TEST_KEY));
    }

    @Test
    public void testSetProperty_ContextScope() {
        ModelInterpretationContext mic = createMic();

        // Ensure the context does not already contain the key
        assertNull(mic.getContext().getProperty(TEST_KEY));

        ActionUtil.setProperty(mic, TEST_KEY, TEST_VALUE, Scope.CONTEXT);

        // CONTEXT scope stores the property in the underlying Context
        assertEquals(TEST_VALUE, mic.getContext().getProperty(TEST_KEY));
    }

    @Test
    public void testSetProperty_SystemScope() {
        ModelInterpretationContext mic = createMic();

        // Clean any previous system property
        System.clearProperty(TEST_KEY);
        assertNull(System.getProperty(TEST_KEY));

        ActionUtil.setProperty(mic, TEST_KEY, TEST_VALUE, Scope.SYSTEM);

        // SYSTEM scope delegates to OptionHelper.setSystemProperty → System.setProperty
        assertEquals(TEST_VALUE, System.getProperty(TEST_KEY));
    }

    @After
    public void cleanUpSystemProperty() {
        // Remove the test system property so that it does not affect other tests
        System.clearProperty(TEST_KEY);
    }

    /* ----------------------------------------------------------------------
     *  Edge‑case / exception tests for setProperty
     * ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testSetProperty_NullContainer() {
        ActionUtil.setProperty(null, TEST_KEY, TEST_VALUE, Scope.LOCAL);
    }

    @Test(expected = NullPointerException.class)
    public void testSetProperty_NullKey_LocalScope() {
        ModelInterpretationContext mic = createMic();
        ActionUtil.setProperty(mic, null, TEST_VALUE, Scope.LOCAL);
    }

    @Test(expected = NullPointerException.class)
    public void testSetProperty_NullKey_ContextScope() {
        ModelInterpretationContext mic = createMic();
        ActionUtil.setProperty(mic, null, TEST_VALUE, Scope.CONTEXT);
    }

    @Test(expected = NullPointerException.class)
    public void testSetProperty_NullKey_SystemScope() {
        ModelInterpretationContext mic = createMic();
        ActionUtil.setProperty(mic, null, TEST_VALUE, Scope.SYSTEM);
    }

    @Test
    public void testSetProperty_NullValue_LocalScope() {
        ModelInterpretationContext mic = createMic();
        ActionUtil.setProperty(mic, TEST_KEY, null, Scope.LOCAL);
        assertNull(mic.getProperty(TEST_KEY));
    }

    @Test
    public void testSetProperty_NullValue_ContextScope() {
        ModelInterpretationContext mic = createMic();
        ActionUtil.setProperty(mic, TEST_KEY, null, Scope.CONTEXT);
        assertNull(mic.getContext().getProperty(TEST_KEY));
    }

    @Test
    public void testSetProperty_NullValue_SystemScope() {
        ModelInterpretationContext mic = createMic();
        // System properties treat null as the string "null"
        ActionUtil.setProperty(mic, TEST_KEY, null, Scope.SYSTEM);
        assertEquals("null", System.getProperty(TEST_KEY));
    }

    @Test
    public void testSetProperty_EmptyStringKey_LocalScope() {
        ModelInterpretationContext mic = createMic();
        ActionUtil.setProperty(mic, "", TEST_VALUE, Scope.LOCAL);
        assertEquals(TEST_VALUE, mic.getProperty(""));
    }

    @Test
    public void testSetProperty_EmptyStringKey_ContextScope() {
        ModelInterpretationContext mic = createMic();
        ActionUtil.setProperty(mic, "", TEST_VALUE, Scope.CONTEXT);
        assertEquals(TEST_VALUE, mic.getContext().getProperty(""));
    }

    @Test
    public void testSetProperty_EmptyStringKey_SystemScope() {
        ModelInterpretationContext mic = createMic();
        ActionUtil.setProperty(mic, "", TEST_VALUE, Scope.SYSTEM);
        assertEquals(TEST_VALUE, System.getProperty(""));
    }
}
