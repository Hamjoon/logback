package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.Context;
import org.junit.After;
import org.junit.Test;

import static org.junit.Assert.*;

public class ActionUtilTest {

    // -------------------------------------------------------------------------
    // Helper methods
    // -------------------------------------------------------------------------

    /**
     * Creates a {@link ModelInterpretationContext} that does not require a real
     * {@link Context} implementation. The {@code Context} argument is {@code null}
     * because the tests exercising {@code Scope.LOCAL} and {@code Scope.SYSTEM}
     * never dereference it.
     */
    private ModelInterpretationContext createMic() {
        // The public constructor accepts a Context; passing {@code null}
        // is safe for the operations we use in the tests.
        return new ModelInterpretationContext((Context) null);
    }

    // -------------------------------------------------------------------------
    // Tests for ActionUtil.stringToScope(...)
    // -------------------------------------------------------------------------

    @Test
    public void stringToScope_ShouldReturnSystem_ForExactMatch() {
        assertEquals(Scope.SYSTEM, ActionUtil.stringToScope("SYSTEM"));
    }

    @Test
    public void stringToScope_ShouldReturnSystem_IgnoringCase() {
        assertEquals(Scope.SYSTEM, ActionUtil.stringToScope("system"));
        assertEquals(Scope.SYSTEM, ActionUtil.stringToScope("SyStEm"));
    }

    @Test
    public void stringToScope_ShouldReturnContext_ForExactMatch() {
        assertEquals(Scope.CONTEXT, ActionUtil.stringToScope("CONTEXT"));
    }

    @Test
    public void stringToScope_ShouldReturnContext_IgnoringCase() {
        assertEquals(Scope.CONTEXT, ActionUtil.stringToScope("context"));
        assertEquals(Scope.CONTEXT, ActionUtil.stringToScope("CoNtExT"));
    }

    @Test
    public void stringToScope_ShouldDefaultToLocal_WhenUnknownString() {
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope("unknown"));
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope(""));
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope(null));
    }

    // -------------------------------------------------------------------------
    // Tests for ActionUtil.setProperty(...)
    // -------------------------------------------------------------------------

    @Test
    public void setProperty_ShouldStoreInMic_WhenScopeIsLocal() {
        ModelInterpretationContext mic = createMic();
        String key = "test.local.key";
        String value = "localValue";

        ActionUtil.setProperty(mic, key, value, Scope.LOCAL);

        // The value should be retrievable via getProperty()
        assertEquals(value, mic.getProperty(key));
    }

    @Test
    public void setProperty_ShouldSetSystemProperty_WhenScopeIsSystem() {
        ModelInterpretationContext mic = createMic();
        String key = "test.system.key";
        String value = "systemValue";

        // Ensure the property is not present before the call
        assertNull(System.getProperty(key));

        ActionUtil.setProperty(mic, key, value, Scope.SYSTEM);

        // Verify that the system property is now set
        assertEquals(value, System.getProperty(key));
    }

    @Test
    public void setProperty_ShouldThrowNPE_WhenSystemScopeAndNullKey() {
        ModelInterpretationContext mic = createMic();
        String value = "someValue";

        try {
            ActionUtil.setProperty(mic, null, value, Scope.SYSTEM);
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {
            // expected – System.setProperty throws NPE for a null key
        }
    }

    @Test
    public void setProperty_ShouldThrowNPE_WhenSystemScopeAndNullValue() {
        ModelInterpretationContext mic = createMic();
        String key = "null.value.key";

        try {
            ActionUtil.setProperty(mic, key, null, Scope.SYSTEM);
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {
            // expected – System.setProperty throws NPE for a null value
        }
    }

    // -------------------------------------------------------------------------
    // Cleanup
    // -------------------------------------------------------------------------

    /**
     * Remove any system properties that might have been set by the tests.
     * This method runs after each test method.
     */
    @After
    public void cleanUpSystemProperties() {
        System.clearProperty("test.system.key");
        System.clearProperty("null.value.key");
    }
}
