package ch.qos.logback.core.model;

import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.ContextBase;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Properties;

import static org.junit.Assert.*;

public class ModelUtilTest {

    private ModelInterpretationContext mic;
    private ContextBase context;

    @Before
    public void setUp() {
        context = new ContextBase();
        mic = new ModelInterpretationContext(context);
    }

    @After
    public void tearDown() {
        // clean any system properties that might have been set during the tests
        System.clearProperty("test.system.key");
        System.clearProperty("null.key");
    }

    /* ----------------------------------------------------------------------
     *  Public methods of ModelUtil (extracted)
     * ----------------------------------------------------------------------
     *
     *  static public void resetForReuse(Model model)
     *  static public void setProperty(ModelInterpretationContext mic,
     *                                 String key,
     *                                 String value,
     *                                 Scope scope)
     *  static public void setProperties(ModelInterpretationContext ic,
     *                                  Properties props,
     *                                  Scope scope)
     *
     */

    /* ----------------------------------------------------------------------
     *  Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testResetForReuse_NullModel() {
        // Should simply return without throwing
        ModelUtil.resetForReuse(null);
    }

    /**
     * Helper subclass that records whether resetForReuse() was called.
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

    @Test
    public void testResetForReuse_NonNullModel() {
        TestModel model = new TestModel();
        assertFalse("reset should not have been called yet", model.isResetCalled());

        ModelUtil.resetForReuse(model);
        assertTrue("resetForReuse should have been invoked", model.isResetCalled());
    }

    @Test
    public void testSetProperty_LocalScope() {
        String key = "local.key";
        String value = "localValue";

        ModelUtil.setProperty(mic, key, value, Scope.LOCAL);
        assertEquals("Local substitution property should be stored",
                value, mic.getProperty(key));
    }

    @Test
    public void testSetProperty_ContextScope() {
        String key = "context.key";
        String value = "contextValue";

        ModelUtil.setProperty(mic, key, value, Scope.CONTEXT);
        // Context properties are also visible through the MIC's property map
        assertEquals("Context property should be stored",
                value, mic.getProperty(key));
    }

    @Test
    public void testSetProperty_SystemScope() {
        String key = "test.system.key";
        String value = "systemValue";

        // Ensure the property is not already set
        System.clearProperty(key);
        assertNull(System.getProperty(key));

        ModelUtil.setProperty(mic, key, value, Scope.SYSTEM);
        assertEquals("System property should be set by OptionHelper",
                value, System.getProperty(key));
    }

    @Test(expected = NullPointerException.class)
    public void testSetProperty_NullMic() {
        ModelUtil.setProperty(null, "k", "v", Scope.LOCAL);
    }

    @Test(expected = NullPointerException.class)
    public void testSetProperty_NullScope() {
        ModelUtil.setProperty(mic, "k", "v", null);
    }

    @Test
    public void testSetProperties_LocalScope() {
        Properties props = new Properties();
        props.setProperty("p1", "v1");
        props.setProperty("p2", "v2");

        ModelUtil.setProperties(mic, props, Scope.LOCAL);

        assertEquals("v1", mic.getProperty("p1"));
        assertEquals("v2", mic.getProperty("p2"));
    }

    @Test
    public void testSetProperties_ContextScope() {
        Properties props = new Properties();
        props.setProperty("c1", "cv1");
        props.setProperty("c2", "cv2");

        ModelUtil.setProperties(mic, props, Scope.CONTEXT);

        // ContextUtil adds properties to the Context; they are visible via MIC as well
        assertEquals("cv1", mic.getProperty("c1"));
        assertEquals("cv2", mic.getProperty("c2"));
    }

    @Test
    public void testSetProperties_SystemScope() {
        Properties props = new Properties();
        props.setProperty("sys1", "sv1");
        props.setProperty("sys2", "sv2");

        // Ensure clean state
        System.clearProperty("sys1");
        System.clearProperty("sys2");

        ModelUtil.setProperties(mic, props, Scope.SYSTEM);

        assertEquals("sv1", System.getProperty("sys1"));
        assertEquals("sv2", System.getProperty("sys2"));
    }

    @Test(expected = NullPointerException.class)
    public void testSetProperties_NullProps() {
        ModelUtil.setProperties(mic, null, Scope.LOCAL);
    }

    @Test(expected = NullPointerException.class)
    public void testSetProperties_NullScope() {
        Properties props = new Properties();
        props.setProperty("k", "v");
        ModelUtil.setProperties(mic, props, null);
    }

    /* ----------------------------------------------------------------------
     *  Edge‑case tests for null/empty keys and values
     * ---------------------------------------------------------------------- */

    @Test
    public void testSetProperty_WithNullKey() {
        // According to the implementation a NullPointerException will be thrown
        // when the switch tries to evaluate the enum (scope is non‑null) and
        // the underlying OptionHelper or MIC receives a null key.
        try {
            ModelUtil.setProperty(mic, null, "someValue", Scope.LOCAL);
            fail("Expected NullPointerException for null key");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testSetProperty_WithNullValue() {
        String key = "null.value.key";
        // Setting a null value is allowed for the LOCAL scope (it will store null)
        ModelUtil.setProperty(mic, key, null, Scope.LOCAL);
        assertNull("Property value should be null after setting null", mic.getProperty(key));
    }

    @Test
    public void testSetProperties_WithEmptyProperties() {
        Properties empty = new Properties();
        // No exception should be thrown and nothing should be added
        ModelUtil.setProperties(mic, empty, Scope.LOCAL);
        assertTrue("No properties should be present", mic.getCopyOfPropertyMap().isEmpty());
    }
}
