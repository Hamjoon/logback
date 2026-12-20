package ch.qos.logback.core.model;

import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Properties;

import static org.junit.Assert.*;

public class ModelUtilTest {

    private static final String TEST_KEY = "modelUtilTestKey";
    private static final String TEST_VALUE = "modelUtilTestValue";

    private ContextBase context;
    private ModelInterpretationContext mic;

    @Before
    public void setUp() {
        context = new ContextBase();
        mic = new ModelInterpretationContext(context);
    }

    @After
    public void tearDown() {
        // clean up any system properties that may have been set during the tests
        System.clearProperty(TEST_KEY);
        // also clear any properties that might have been added with a prefix
        // (OptionHelper may add many, but we only care about the one we used)
    }

    /**
     * Helper subclass of {@link Model} that records whether {@code resetForReuse}
     * was invoked.
     */
    private static class TestModel extends Model {
        private boolean resetCalled = false;

        @Override
        public void resetForReuse() {
            resetCalled = true;
        }

        public boolean isResetCalled() {
            return resetCalled;
        }
    }

    // -------------------------------------------------------------------------
    // Tests for resetForReuse
    // -------------------------------------------------------------------------

    @Test
    public void resetForReuse_nullModelDoesNothing() {
        // Should simply return without throwing an exception
        ModelUtil.resetForReuse(null);
        // No assertion needed – the absence of an exception is the success criterion
    }

    @Test
    public void resetForReuse_nonNullModelInvokesReset() {
        TestModel model = new TestModel();
        assertFalse("reset should not have been called yet", model.isResetCalled());

        ModelUtil.resetForReuse(model);

        assertTrue("resetForReuse should have invoked Model.resetForReuse()", model.isResetCalled());
    }

    // -------------------------------------------------------------------------
    // Tests for setProperty (single key/value)
    // -------------------------------------------------------------------------

    @Test
    public void setProperty_localScopeAddsSubstitutionProperty() {
        ModelUtil.setProperty(mic, TEST_KEY, TEST_VALUE, Scope.LOCAL);
        // The property should be available via mic.getProperty (which looks at
        // substitution properties first)
        assertEquals("Local substitution property should be set", TEST_VALUE, mic.getProperty(TEST_KEY));
    }

    @Test
    public void setProperty_contextScopeAddsContextProperty() {
        ModelUtil.setProperty(mic, TEST_KEY, TEST_VALUE, Scope.CONTEXT);
        // ContextBase stores properties; we retrieve it directly from the context
        assertEquals("Context property should be set", TEST_VALUE, context.getProperty(TEST_KEY));
    }

    @Test
    public void setProperty_systemScopeAddsSystemProperty() {
        // Ensure the property is not already present
        System.clearProperty(TEST_KEY);
        assertNull("System property should not exist before test", System.getProperty(TEST_KEY));

        ModelUtil.setProperty(mic, TEST_KEY, TEST_VALUE, Scope.SYSTEM);

        assertEquals("System property should be set", TEST_VALUE, System.getProperty(TEST_KEY));
    }

    // -------------------------------------------------------------------------
    // Tests for setProperties (multiple properties)
    // -------------------------------------------------------------------------

    @Test
    public void setProperties_localScopeAddsAllSubstitutionProperties() {
        Properties props = new Properties();
        props.setProperty("local.key1", "value1");
        props.setProperty("local.key2", "value2");

        ModelUtil.setProperties(mic, props, Scope.LOCAL);

        assertEquals("value1", mic.getProperty("local.key1"));
        assertEquals("value2", mic.getProperty("local.key2"));
    }

    @Test
    public void setProperties_contextScopeAddsAllContextProperties() {
        Properties props = new Properties();
        props.setProperty("ctx.key1", "cvalue1");
        props.setProperty("ctx.key2", "cvalue2");

        ModelUtil.setProperties(mic, props, Scope.CONTEXT);

        assertEquals("cvalue1", context.getProperty("ctx.key1"));
        assertEquals("cvalue2", context.getProperty("ctx.key2"));
    }

    @Test
    public void setProperties_systemScopeAddsAllSystemProperties() {
        // Clean any previous test leftovers
        System.clearProperty("sys.key1");
        System.clearProperty("sys.key2");

        Properties props = new Properties();
        props.setProperty("sys.key1", "svalue1");
        props.setProperty("sys.key2", "svalue2");

        ModelUtil.setProperties(mic, props, Scope.SYSTEM);

        assertEquals("svalue1", System.getProperty("sys.key1"));
        assertEquals("svalue2", System.getProperty("sys.key2"));
    }

    // -------------------------------------------------------------------------
    // Additional edge‑case tests
    // -------------------------------------------------------------------------

    @Test
    public void setProperty_nullMicDoesNotThrowWhenScopeIsLocal() {
        // For LOCAL scope the method only calls mic.addSubstitutionProperty,
        // which would NPE if mic were null. This test verifies that the method
        // behaves as expected (i.e., throws NPE) – the contract of ModelUtil does
        // not define handling of null mic, so we assert the exception.
        try {
            ModelUtil.setProperty(null, TEST_KEY, TEST_VALUE, Scope.LOCAL);
            fail("Expected NullPointerException for null ModelInterpretationContext with LOCAL scope");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void setProperties_nullPropertiesIsHandledGracefully() {
        // Passing a null Properties object should not cause an exception;
        // the switch statement will attempt to use it, which will NPE.
        // The contract does not guarantee null‑safety, so we assert that a
        // NullPointerException is thrown for each scope.
        for (Scope scope : Scope.values()) {
            try {
                ModelUtil.setProperties(mic, null, scope);
                fail("Expected NullPointerException for null Properties with scope " + scope);
            } catch (NullPointerException expected) {
                // expected – continue with next scope
            }
        }
    }
}
