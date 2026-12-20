package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ActionUtilTest {

    private static final String TEST_KEY = "actionUtilTestKey";
    private static final String TEST_VALUE = "actionUtilTestValue";

    private ModelInterpretationContext micWithNullContext;

    @Before
    public void setUp() {
        // ModelInterpretationContext that has a null Context – used to verify NPE for CONTEXT scope
        micWithNullContext = new ModelInterpretationContext((Context) null);
    }

    @After
    public void tearDown() {
        // Clean any system property that might have been set during the tests
        System.clearProperty(TEST_KEY);
    }

    /* -------------------------------------------------------------
     *  Tests for stringToScope(String)
     * ------------------------------------------------------------- */

    @Test
    public void testStringToScope_SystemExactCase() {
        assertEquals(ActionUtil.Scope.SYSTEM, ActionUtil.stringToScope("SYSTEM"));
    }

    @Test
    public void testStringToScope_SystemMixedCase() {
        assertEquals(ActionUtil.Scope.SYSTEM, ActionUtil.stringToScope("SyStEm"));
    }

    @Test
    public void testStringToScope_ContextExactCase() {
        assertEquals(ActionUtil.Scope.CONTEXT, ActionUtil.stringToScope("CONTEXT"));
    }

    @Test
    public void testStringToScope_ContextMixedCase() {
        assertEquals(ActionUtil.Scope.CONTEXT, ActionUtil.stringToScope("cOnTeXt"));
    }

    @Test
    public void testStringToScope_UnknownStringReturnsLocal() {
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope("UNKNOWN"));
    }

    @Test
    public void testStringToScope_EmptyStringReturnsLocal() {
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope(""));
    }

    @Test
    public void testStringToScope_NullReturnsLocal() {
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope(null));
    }

    /* -------------------------------------------------------------
     *  Tests for setProperty(ModelInterpretationContext, String, String, Scope)
     * ------------------------------------------------------------- */

    @Test
    public void testSetProperty_LocalScopeAddsSubstitutionProperty() {
        ModelInterpretationContext mic = new ModelInterpretationContext(new ch.qos.logback.core.ContextBase());
        ActionUtil.setProperty(mic, TEST_KEY, TEST_VALUE, ActionUtil.Scope.LOCAL);

        // The property should be available via getProperty (which looks into substitution properties)
        assertThat(mic.getProperty(TEST_KEY), is(TEST_VALUE));
    }

    @Test
    public void testSetProperty_SystemScopeSetsSystemProperty() {
        // Ensure the property is not already set
        System.clearProperty(TEST_KEY);
        ModelInterpretationContext mic = new ModelInterpretationContext(new ch.qos.logback.core.ContextBase());

        ActionUtil.setProperty(mic, TEST_KEY, TEST_VALUE, ActionUtil.Scope.SYSTEM);

        // OptionHelper.setSystemProperty ultimately puts the value into java.lang.System properties
        assertThat(System.getProperty(TEST_KEY), is(TEST_VALUE));
    }

    @Test(expected = NullPointerException.class)
    public void testSetProperty_ContextScopeWithNullContextThrowsNPE() {
        // micWithNullContext has a null internal Context; invoking CONTEXT scope should NPE
        ActionUtil.setProperty(micWithNullContext, TEST_KEY, TEST_VALUE, ActionUtil.Scope.CONTEXT);
    }

    @Test(expected = NullPointerException.class)
    public void testSetProperty_NullScopeThrowsNPE() {
        ModelInterpretationContext mic = new ModelInterpretationContext(new ch.qos.logback.core.ContextBase());
        // Passing null as the scope triggers a NPE when the switch statement is evaluated
        ActionUtil.setProperty(mic, TEST_KEY, TEST_VALUE, null);
    }

    @Test
    public void testSetProperty_NullKeyAndValueInLocalScope() {
        ModelInterpretationContext mic = new ModelInterpretationContext(new ch.qos.logback.core.ContextBase());

        // According to the underlying implementation, null keys/values are allowed
        // and will be stored as null in the substitution map.
        ActionUtil.setProperty(mic, null, null, ActionUtil.Scope.LOCAL);

        // Retrieval with a null key should return null
        assertNull(mic.getProperty(null));
    }

    @Test
    public void testSetProperty_NullKeyAndValueInSystemScope() {
        // System properties do not accept null keys – this should raise an IllegalArgumentException
        ModelInterpretationContext mic = new ModelInterpretationContext(new ch.qos.logback.core.ContextBase());

        try {
            ActionUtil.setProperty(mic, null, null, ActionUtil.Scope.SYSTEM);
            fail("Expected IllegalArgumentException when setting a null system property key");
        } catch (IllegalArgumentException expected) {
            // Expected path
        }
    }
}
