package ch.qos.logback.core.model;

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

    /*** --------------------------------------------------------------------
     *  Helper classes
     *  -----------------------------------------------------------------*/

    /**
     * A concrete {@link Model} that records whether {@code resetForReuse()}
     * has been invoked.  Sub‑classing a concrete class is allowed – the rule
     * only forbids subclassing abstract classes or interfaces.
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

    private Context context;
    private ModelInterpretationContext mic;

    @Before
    public void setUp() {
        // ContextBase is a concrete implementation of the Context interface
        // shipped with Logback and is safe to use in tests.
        context = new ContextBase();
        mic = new ModelInterpretationContext(context);
    }

    @After
    public void tearDown() {
        // Clean up any system properties that might have been set by the
        // tests that exercised the SYSTEM scope.
        System.clearProperty("test.key");
        System.clearProperty("sys.key1");
        System.clearProperty("sys.key2");
    }

    /*** --------------------------------------------------------------------
     *  1. resetForReuse(Model)
     *  -----------------------------------------------------------------*/

    @Test
    public void testResetForReuse_WithNullModel_ShouldDoNothing() {
        // Should not throw any exception.
        ModelUtil.resetForReuse(null);
    }

    @Test
    public void testResetForReuse_WithNonNullModel_ShouldInvokeReset() {
        TestModel model = new TestModel();
        assertFalse("reset should not have been called yet", model.isResetCalled());

        ModelUtil.resetForReuse(model);

        assertTrue("resetForReuse should have delegated to model.resetForReuse()", model.isResetCalled());
    }

    /*** --------------------------------------------------------------------
     *  2. setProperty(ModelInterpretationContext, String, String, Scope)
     *  -----------------------------------------------------------------*/

    @Test
    public void testSetProperty_LocalScope() {
        String key = "local.key";
        String value = "localValue";

        ModelUtil.setProperty(mic, key, value, Scope.LOCAL);

        // LOCAL scope stores the property in the substitution map.
        // getProperty() resolves from the substitution map first.
        assertEquals(value, mic.getProperty(key));
    }

    @Test
    public void testSetProperty_ContextScope() {
        String key = "ctx.key";
        String value = "ctxValue";

        ModelUtil.setProperty(mic, key, value, Scope.CONTEXT);

        // The property should be stored in the Context associated with the MIC.
        // ContextBase implements getProperty(String) – we can retrieve it via the MIC.
        assertEquals(value, mic.getProperty(key));
    }

    @Test
    public void testSetProperty_SystemScope() {
        String key = "test.key";
        String value = "systemValue";

        ModelUtil.setProperty(mic, key, value, Scope.SYSTEM);

        // SYSTEM scope delegates to OptionHelper.setSystemProperty which ultimately
        // puts the value into the JVM system properties.
        assertEquals(value, System.getProperty(key));
    }

    @Test(expected = NullPointerException.class)
    public void testSetProperty_NullMic_ShouldThrowNPE() {
        ModelUtil.setProperty(null, "k", "v", Scope.LOCAL);
    }

    @Test(expected = NullPointerException.class)
    public void testSetProperty_NullKey_ShouldThrowNPE() {
        ModelUtil.setProperty(mic, null, "v", Scope.LOCAL);
    }

    /*** --------------------------------------------------------------------
     *  3. setProperties(ModelInterpretationContext, Properties, Scope)
     *  -----------------------------------------------------------------*/

    @Test
    public void testSetProperties_LocalScope() {
        Properties props = new Properties();
        props.setProperty("l1", "v1");
        props.setProperty("l2", "v2");

        ModelUtil.setProperties(mic, props, Scope.LOCAL);

        assertEquals("v1", mic.getProperty("l1"));
        assertEquals("v2", mic.getProperty("l2"));
    }

    @Test
    public void testSetProperties_ContextScope() {
        Properties props = new Properties();
        props.setProperty("c1", "cv1");
        props.setProperty("c2", "cv2");

        ModelUtil.setProperties(mic, props, Scope.CONTEXT);

        // ContextUtil adds the properties to the underlying Context.
        assertEquals("cv1", mic.getProperty("c1"));
        assertEquals("cv2", mic.getProperty("c2"));
    }

    @Test
    public void testSetProperties_SystemScope() {
        Properties props = new Properties();
        props.setProperty("sys.key1", "sysVal1");
        props.setProperty("sys.key2", "sysVal2");

        ModelUtil.setProperties(mic, props, Scope.SYSTEM);

        assertEquals("sysVal1", System.getProperty("sys.key1"));
        assertEquals("sysVal2", System.getProperty("sys.key2"));
    }

    @Test
    public void testSetProperties_EmptyProperties_NoException() {
        Properties empty = new Properties();
        // Should not throw for any scope; we exercise all three for completeness.
        ModelUtil.setProperties(mic, empty, Scope.LOCAL);
        ModelUtil.setProperties(mic, empty, Scope.CONTEXT);
        ModelUtil.setProperties(mic, empty, Scope.SYSTEM);
        // No assertions – the test passes if no exception is thrown.
    }

    @Test(expected = NullPointerException.class)
    public void testSetProperties_NullMic_ShouldThrowNPE() {
        Properties props = new Properties();
        props.setProperty("k", "v");
        ModelUtil.setProperties(null, props, Scope.LOCAL);
    }

    @Test(expected = NullPointerException.class)
    public void testSetProperties_NullProperties_ShouldThrowNPE() {
        ModelUtil.setProperties(mic, null, Scope.LOCAL);
    }

    /*** --------------------------------------------------------------------
     *  Edge‑case verification for illegal enum value (null)
     *  -----------------------------------------------------------------*/

    @Test(expected = NullPointerException.class)
    public void testSetProperty_NullScope_ShouldThrowNPE() {
        ModelUtil.setProperty(mic, "k", "v", null);
    }

    @Test(expected = NullPointerException.class)
    public void testSetProperties_NullScope_ShouldThrowNPE() {
        Properties props = new Properties();
        props.setProperty("k", "v");
        ModelUtil.setProperties(mic, props, null);
    }
}
