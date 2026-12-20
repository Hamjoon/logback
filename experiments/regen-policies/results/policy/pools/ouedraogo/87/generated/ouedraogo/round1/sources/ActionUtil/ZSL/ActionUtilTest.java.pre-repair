package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.ContextAwarePropertyContainer;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.After;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ActionUtilTest {

    // ----------------------------------------------------------------------
    // Helper constants
    // ----------------------------------------------------------------------
    private static final String LOCAL_KEY = "localTestKey";
    private static final String LOCAL_VALUE = "localTestValue";

    private static final String SYSTEM_KEY = "systemTestKey";
    private static final String SYSTEM_VALUE = "systemTestValue";

    // ----------------------------------------------------------------------
    // Cleanup after system‑property test
    // ----------------------------------------------------------------------
    @After
    public void clearSystemProperty() {
        System.clearProperty(SYSTEM_KEY);
    }

    // ----------------------------------------------------------------------
    // Tests for stringToScope
    // ----------------------------------------------------------------------
    @Test
    public void testStringToScopeRecognisesSystemIgnoreCase() {
        assertEquals(ActionUtil.Scope.SYSTEM, ActionUtil.stringToScope("SYSTEM"));
        assertEquals(ActionUtil.Scope.SYSTEM, ActionUtil.stringToScope("system"));
        assertEquals(ActionUtil.Scope.SYSTEM, ActionUtil.stringToScope("SyStEm"));
    }

    @Test
    public void testStringToScopeRecognisesContextIgnoreCase() {
        assertEquals(ActionUtil.Scope.CONTEXT, ActionUtil.stringToScope("CONTEXT"));
        assertEquals(ActionUtil.Scope.CONTEXT, ActionUtil.stringToScope("context"));
        assertEquals(ActionUtil.Scope.CONTEXT, ActionUtil.stringToScope("CoNtExT"));
    }

    @Test
    public void testStringToScopeDefaultsToLocal() {
        // unknown string
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope("unknown"));
        // empty string
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope(""));
        // null (equalsIgnoreCase safely returns false)
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope(null));
    }

    // ----------------------------------------------------------------------
    // Tests for setProperty – LOCAL scope
    // ----------------------------------------------------------------------
    @Test
    public void testSetPropertyLocalAddsSubstitutionProperty() {
        // ModelInterpretationContext implements ContextAwarePropertyContainer
        ContextAwarePropertyContainer mic = new ModelInterpretationContext(null);

        // Ensure the property is not present before the call
        assertNull(((ModelInterpretationContext) mic).getProperty(LOCAL_KEY));

        // Invoke the method under test
        ActionUtil.setProperty(mic, LOCAL_KEY, LOCAL_VALUE, ActionUtil.Scope.LOCAL);

        // Verify that the property is now stored as a substitution property
        assertEquals(LOCAL_VALUE, ((ModelInterpretationContext) mic).getProperty(LOCAL_KEY));
    }

    // ----------------------------------------------------------------------
    // Tests for setProperty – SYSTEM scope
    // ----------------------------------------------------------------------
    @Test
    public void testSetPropertySystemSetsSystemProperty() {
        // Use a fresh ModelInterpretationContext; the context is irrelevant for SYSTEM scope
        ContextAwarePropertyContainer mic = new ModelInterpretationContext(null);

        // Ensure the system property is not set beforehand
        assertNull(System.getProperty(SYSTEM_KEY));

        // Invoke the method under test
        ActionUtil.setProperty(mic, SYSTEM_KEY, SYSTEM_VALUE, ActionUtil.Scope.SYSTEM);

        // Verify that the system property has been set
        assertEquals(SYSTEM_VALUE, System.getProperty(SYSTEM_KEY));
    }

    // ----------------------------------------------------------------------
    // Tests for setProperty – CONTEXT scope
    // ----------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testSetPropertyContextThrowsWhenContextIsNull() {
        // ModelInterpretationContext constructed with a null Context
        ContextAwarePropertyContainer mic = new ModelInterpretationContext(null);

        // The implementation calls ic.getContext().putProperty(...).
        // Because the underlying context is null, a NullPointerException is expected.
        ActionUtil.setProperty(mic, "anyKey", "anyValue", ActionUtil.Scope.CONTEXT);
    }

    // ----------------------------------------------------------------------
    // Additional sanity test – verify that SYSTEM scope really uses OptionHelper
    // ----------------------------------------------------------------------
    @Test
    public void testSetPropertySystemUsesOptionHelperInternally() {
        // Spy on OptionHelper is not possible without mocking (which is prohibited),
        // therefore we rely on the observable side‑effect on System properties.
        ContextAwarePropertyContainer mic = new ModelInterpretationContext(null);
        ActionUtil.setProperty(mic, SYSTEM_KEY, SYSTEM_VALUE, ActionUtil.Scope.SYSTEM);
        // The effect is the same as the previous system‑property test; we assert again
        assertThat(System.getProperty(SYSTEM_KEY), is(SYSTEM_VALUE));
    }
}
