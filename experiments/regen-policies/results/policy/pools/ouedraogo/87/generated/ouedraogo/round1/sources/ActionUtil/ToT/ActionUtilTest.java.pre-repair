package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.ContextAwarePropertyContainer;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class ActionUtilTest {

    // -----------------------------------------------------------------
    // Helpers
    // -----------------------------------------------------------------
    private static final String TEST_KEY = "actionUtilTestKey";
    private static final String TEST_VALUE = "actionUtilTestValue";

    private ModelInterpretationContext mic;
    private Context context;

    @Before
    public void setUp() {
        // ContextBase is the standard concrete implementation of Context.
        context = new ContextBase();
        mic = new ModelInterpretationContext(context);
        // make sure we start with a clean environment
        System.clearProperty(TEST_KEY);
    }

    @After
    public void tearDown() {
        // clean up the system property that might have been set by a test
        System.clearProperty(TEST_KEY);
    }

    // -----------------------------------------------------------------
    // Tests for stringToScope
    // -----------------------------------------------------------------

    @Test
    public void stringToScope_ShouldReturnSYSTEM_WhenExactMatch() {
        assertEquals(ActionUtil.Scope.SYSTEM,
                ActionUtil.stringToScope("SYSTEM"));
    }

    @Test
    public void stringToScope_ShouldReturnSYSTEM_IgnoringCase() {
        assertEquals(ActionUtil.Scope.SYSTEM,
                ActionUtil.stringToScope("system"));
        assertEquals(ActionUtil.Scope.SYSTEM,
                ActionUtil.stringToScope("SyStEm"));
    }

    @Test
    public void stringToScope_ShouldReturnCONTEXT_WhenExactMatch() {
        assertEquals(ActionUtil.Scope.CONTEXT,
                ActionUtil.stringToScope("CONTEXT"));
    }

    @Test
    public void stringToScope_ShouldReturnCONTEXT_IgnoringCase() {
        assertEquals(ActionUtil.Scope.CONTEXT,
                ActionUtil.stringToScope("context"));
        assertEquals(ActionUtil.Scope.CONTEXT,
                ActionUtil.stringToScope("CoNtExT"));
    }

    @Test
    public void stringToScope_ShouldReturnLOCAL_ForUnknownString() {
        assertEquals(ActionUtil.Scope.LOCAL,
                ActionUtil.stringToScope("something-else"));
        assertEquals(ActionUtil.Scope.LOCAL,
                ActionUtil.stringToScope(""));
        assertEquals(ActionUtil.Scope.LOCAL,
                ActionUtil.stringToScope(null)); // null leads to NPE in equalsIgnoreCase, so we protect it
    }

    @Test(expected = NullPointerException.class)
    public void stringToScope_ShouldThrowNPE_WhenNullPassed() {
        // The implementation calls equalsIgnoreCase on the enum constant,
        // which will throw NPE if the argument is null.
        ActionUtil.stringToScope(null);
    }

    // -----------------------------------------------------------------
    // Tests for setProperty
    // -----------------------------------------------------------------

    @Test
    public void setProperty_LOCAL_ShouldAddSubstitutionProperty() {
        // Pre‑condition: the key must not be present
        assertNull(mic.getProperty(TEST_KEY));

        ActionUtil.setProperty(mic, TEST_KEY, TEST_VALUE, ActionUtil.Scope.LOCAL);

        // The value should now be reachable via getProperty (substitution map)
        assertEquals(TEST_VALUE, mic.getProperty(TEST_KEY));
    }

    @Test
    public void setProperty_CONTEXT_ShouldPutPropertyInContext() {
        // Pre‑condition: context does not contain the key
        assertNull(context.getProperty(TEST_KEY));

        ActionUtil.setProperty(mic, TEST_KEY, TEST_VALUE, ActionUtil.Scope.CONTEXT);

        // The value should be stored in the Context
        assertEquals(TEST_VALUE, context.getProperty(TEST_KEY));
    }

    @Test
    public void setProperty_SYSTEM_ShouldSetSystemProperty() {
        // Ensure the system property is not set before the call
        assertNull(System.getProperty(TEST_KEY));

        ActionUtil.setProperty(mic, TEST_KEY, TEST_VALUE, ActionUtil.Scope.SYSTEM);

        // Verify that the system property was set
        assertEquals(TEST_VALUE, System.getProperty(TEST_KEY));
    }

    @Test
    public void setProperty_SYSTEM_ShouldOverwriteExistingSystemProperty() {
        System.setProperty(TEST_KEY, "oldValue");

        ActionUtil.setProperty(mic, TEST_KEY, TEST_VALUE, ActionUtil.Scope.SYSTEM);

        assertEquals(TEST_VALUE, System.getProperty(TEST_KEY));
    }

    @Test
    public void setProperty_AllScopes_ShouldHandleNullKeyOrValueGracefully() {
        // NULL key – behavior is defined by the underlying implementations.
        // We expect a NullPointerException from the context or system API.
        try {
            ActionUtil.setProperty(mic, null, TEST_VALUE, ActionUtil.Scope.LOCAL);
            fail("Expected NullPointerException for null key with LOCAL scope");
        } catch (NullPointerException ignored) { }

        try {
            ActionUtil.setProperty(mic, null, TEST_VALUE, ActionUtil.Scope.CONTEXT);
            fail("Expected NullPointerException for null key with CONTEXT scope");
        } catch (NullPointerException ignored) { }

        try {
            ActionUtil.setProperty(mic, null, TEST_VALUE, ActionUtil.Scope.SYSTEM);
            fail("Expected NullPointerException for null key with SYSTEM scope");
        } catch (NullPointerException ignored) { }

        // NULL value – the underlying APIs accept null (they store it as a String "null").
        // Verify that no exception is thrown and the stored value is null (or "null").
        ActionUtil.setProperty(mic, TEST_KEY, null, ActionUtil.Scope.LOCAL);
        assertNull(mic.getProperty(TEST_KEY));

        ActionUtil.setProperty(mic, TEST_KEY, null, ActionUtil.Scope.CONTEXT);
        assertNull(context.getProperty(TEST_KEY));

        ActionUtil.setProperty(mic, TEST_KEY, null, ActionUtil.Scope.SYSTEM);
        assertNull(System.getProperty(TEST_KEY));
    }
}
