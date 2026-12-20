package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.ContextAwarePropertyContainer;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.After;
import org.junit.Test;

import java.util.Map;
import java.util.Properties;

import static org.junit.Assert.*;

public class ActionUtilTest {

    /*** Helper methods ***/

    /** Creates a ModelInterpretationContext with a *null* underlying Context.
     *  This is sufficient for testing the LOCAL and SYSTEM scopes because they
     *  never touch {@code ic.getContext()}.
     */
    private ModelInterpretationContext createMic() {
        return new ModelInterpretationContext(null);
    }

    /** Removes a system property that may have been set during a test. */
    private void clearSystemProperty(String key) {
        if (key != null) {
            System.clearProperty(key);
        }
    }

    /*** Tests for {@link ActionUtil#stringToScope(String)} ***/

    @Test
    public void testStringToScope_ValidValues_IgnoresCase() {
        assertEquals(ActionUtil.Scope.SYSTEM, ActionUtil.stringToScope("SYSTEM"));
        assertEquals(ActionUtil.Scope.SYSTEM, ActionUtil.stringToScope("system"));
        assertEquals(ActionUtil.Scope.CONTEXT, ActionUtil.stringToScope("Context"));
        assertEquals(ActionUtil.Scope.CONTEXT, ActionUtil.stringToScope("cOnTeXt"));
        // Any other value (including the literal "LOCAL") should fall back to LOCAL
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope("LOCAL"));
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope("local"));
    }

    @Test
    public void testStringToScope_InvalidOrNull_ReturnsLocal() {
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope("unknown"));
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope(""));
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope(null));
    }

    /*** Tests for {@link ActionUtil#setProperty(ContextAwarePropertyContainer, String, String, ActionUtil.Scope)} ***/

    @Test
    public void testSetProperty_LocalScope_AddsSubstitutionProperty() {
        ModelInterpretationContext mic = createMic();
        String key = "localTestKey";
        String value = "localTestValue";

        // Pre‑condition: the property must not exist
        assertNull(mic.getProperty(key));

        ActionUtil.setProperty(mic, key, value, ActionUtil.Scope.LOCAL);

        // Verify that the property was added to the substitution map
        Map<String, String> copy = mic.getCopyOfPropertyMap();
        assertNotNull(copy);
        assertTrue(copy.containsKey(key));
        assertEquals(value, copy.get(key));
    }

    @Test
    public void testSetProperty_SystemScope_SetsSystemProperty() {
        String key = "actionUtilTest.systemKey";
        String value = "systemValue";

        // Ensure a clean slate
        clearSystemProperty(key);
        assertNull(System.getProperty(key));

        ModelInterpretationContext mic = createMic();
        ActionUtil.setProperty(mic, key, value, ActionUtil.Scope.SYSTEM);

        // Verify that the system property is now set
        assertEquals(value, System.getProperty(key));

        // Clean up
        clearSystemProperty(key);
    }

    @Test(expected = NullPointerException.class)
    public void testSetProperty_ContextScope_WithNullContext_ThrowsNPE() {
        // ModelInterpretationContext constructed with a null Context will
        // return null from getContext(). The ACTION method will therefore
        // dereference null and throw a NullPointerException.
        ModelInterpretationContext mic = createMic(); // underlying Context is null
        ActionUtil.setProperty(mic, "anyKey", "anyValue", ActionUtil.Scope.CONTEXT);
    }

    @Test
    public void testSetProperty_NullKeyOrValue_BehavesAccordingToUnderlyingImplementation() {
        ModelInterpretationContext mic = createMic();

        // Null key – the underlying addSubstitutionProperty will accept null
        // (the real Logback code treats a null key as a no‑op). We verify that
        // no exception is thrown and that the property map simply does not
        // contain a null key.
        try {
            ActionUtil.setProperty(mic, null, "someValue", ActionUtil.Scope.LOCAL);
        } catch (Exception e) {
            fail("setProperty should not throw when key is null for LOCAL scope");
        }
        assertFalse(mic.getCopyOfPropertyMap().containsKey(null));

        // Null value – also allowed for the substitution map.
        try {
            ActionUtil.setProperty(mic, "someKey", null, ActionUtil.Scope.LOCAL);
        } catch (Exception e) {
            fail("setProperty should not throw when value is null for LOCAL scope");
        }
        Map<String, String> copy = mic.getCopyOfPropertyMap();
        assertTrue(copy.containsKey("someKey"));
        assertNull(copy.get("someKey"));
    }

    /*** Cleanup after each test that may touch system properties ***/
    @After
    public void tearDown() {
        // Remove any system property that might have been left behind.
        // The key used in the test is known; clearing a non‑existent key is safe.
        clearSystemProperty("actionUtilTest.systemKey");
    }
}
