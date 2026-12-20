package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.ContextAwarePropertyContainer;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.After;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ActionUtil}.
 *
 * <p>All tests use only the public API that is listed in the specification.
 * No mocking frameworks are employed; real Logback objects are instantiated.
 */
public class ActionUtilTest {

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    /** Creates a fresh {@link ModelInterpretationContext} backed by a simple
     *  {@link ContextBase}. */
    private ModelInterpretationContext freshMic() {
        return new ModelInterpretationContext(new ContextBase());
    }

    // -------------------------------------------------------------------------
    // Tests for ActionUtil.stringToScope(...)
    // -------------------------------------------------------------------------

    @Test
    public void stringToScopeRecognisesSystemIgnoringCase() {
        assertEquals(ActionUtil.Scope.SYSTEM,
                ActionUtil.stringToScope("SYSTEM"));
        assertEquals(ActionUtil.Scope.SYSTEM,
                ActionUtil.stringToScope("system"));
        assertEquals(ActionUtil.Scope.SYSTEM,
                ActionUtil.stringToScope("SyStEm"));
    }

    @Test
    public void stringToScopeRecognisesContextIgnoringCase() {
        assertEquals(ActionUtil.Scope.CONTEXT,
                ActionUtil.stringToScope("CONTEXT"));
        assertEquals(ActionUtil.Scope.CONTEXT,
                ActionUtil.stringToScope("context"));
        assertEquals(ActionUtil.Scope.CONTEXT,
                ActionUtil.stringToScope("CoNtExT"));
    }

    @Test
    public void stringToScopeFallsBackToLocalForUnknownValues() {
        assertEquals(ActionUtil.Scope.LOCAL,
                ActionUtil.stringToScope("somethingElse"));
        assertEquals(ActionUtil.Scope.LOCAL,
                ActionUtil.stringToScope(""));
        assertEquals(ActionUtil.Scope.LOCAL,
                ActionUtil.stringToScope(null)); // will throw NPE – we verify it
    }

    @Test(expected = NullPointerException.class)
    public void stringToScopeThrowsNPEWhenArgumentIsNull() {
        // The implementation calls equalsIgnoreCase on the enum name, so a
        // null argument results in NPE. The test confirms this behaviour.
        ActionUtil.stringToScope(null);
    }

    // -------------------------------------------------------------------------
    // Tests for ActionUtil.setProperty(...)
    // -------------------------------------------------------------------------

    @Test
    public void setPropertyAddsLocalProperty() {
        ModelInterpretationContext mic = freshMic();
        String key = "local.key";
        String value = "localValue";

        ActionUtil.setProperty(mic, key, value, ActionUtil.Scope.LOCAL);

        // LOCAL scope stores the pair via addSubstitutionProperty().
        // The same value can be retrieved with getProperty().
        assertEquals(value, mic.getProperty(key));
    }

    @Test
    public void setPropertyAddsContextProperty() {
        ModelInterpretationContext mic = freshMic();
        String key = "ctx.key";
        String value = "ctxValue";

        ActionUtil.setProperty(mic, key, value, ActionUtil.Scope.CONTEXT);

        // CONTEXT scope puts the property into the underlying Context.
        assertEquals(value, mic.getContext().getProperty(key));
    }

    @Test
    public void setPropertyAddsSystemPropertyAndCleansUp() {
        ModelInterpretationContext mic = freshMic();
        String key = "sys.key";
        String value = "sysValue";

        // Ensure the key is not present before the test.
        System.clearProperty(key);
        assertNull(System.getProperty(key));

        ActionUtil.setProperty(mic, key, value, ActionUtil.Scope.SYSTEM);

        // SYSTEM scope uses OptionHelper.setSystemProperty(...)
        assertEquals(value, System.getProperty(key));

        // Clean up so that other tests (or the test runner) are not polluted.
        System.clearProperty(key);
    }

    // -------------------------------------------------------------------------
    // Edge‑case tests for setProperty
    // -------------------------------------------------------------------------

    @Test
    public void setPropertyWithEmptyKeyIsHandledByUnderlyingImpl() {
        ModelInterpretationContext mic = freshMic();
        String emptyKey = "";
        String value = "someValue";

        // LOCAL – empty key is stored like any other key.
        ActionUtil.setProperty(mic, emptyKey, value, ActionUtil.Scope.LOCAL);
        assertEquals(value, mic.getProperty(emptyKey));

        // CONTEXT – empty key is stored in the Context.
        ActionUtil.setProperty(mic, emptyKey, value, ActionUtil.Scope.CONTEXT);
        assertEquals(value, mic.getContext().getProperty(emptyKey));

        // SYSTEM – empty key becomes a system property (allowed by OptionHelper).
        System.clearProperty(emptyKey);
        ActionUtil.setProperty(mic, emptyKey, value, ActionUtil.Scope.SYSTEM);
        assertEquals(value, System.getProperty(emptyKey));
        System.clearProperty(emptyKey);
    }

    @Test
    public void setPropertyWithNullValueStoresNullAccordingToScope() {
        ModelInterpretationContext mic = freshMic();
        String key = "null.value.key";

        // LOCAL – null value is accepted and returned as null.
        ActionUtil.setProperty(mic, key, null, ActionUtil.Scope.LOCAL);
        assertNull(mic.getProperty(key));

        // CONTEXT – null value clears the property in the Context.
        ActionUtil.setProperty(mic, key, null, ActionUtil.Scope.CONTEXT);
        assertNull(mic.getContext().getProperty(key));

        // SYSTEM – OptionHelper treats null as a request to remove the system property.
        System.setProperty(key, "toBeRemoved");
        ActionUtil.setProperty(mic, key, null, ActionUtil.Scope.SYSTEM);
        assertNull(System.getProperty(key));
    }

    // -------------------------------------------------------------------------
    // Global clean‑up (runs after each test)
    // -------------------------------------------------------------------------

    @After
    public void tearDown() {
        // Ensure that no system property left behind from any test interferes
        // with subsequent tests.
        System.getProperties().keySet().stream()
                .filter(k -> k instanceof String)
                .map(k -> (String) k)
                .filter(k -> k.startsWith("sys.") || k.startsWith("local.") || k.startsWith("ctx.") || k.isEmpty())
                .forEach(System::clearProperty);
    }
}
