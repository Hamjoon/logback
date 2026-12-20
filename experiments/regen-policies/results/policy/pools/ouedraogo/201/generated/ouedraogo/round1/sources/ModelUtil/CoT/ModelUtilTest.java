package ch.qos.logback.core.model;

import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.util.PropertyModelHandlerHelper;
import org.junit.Test;

import java.util.Properties;

import static org.junit.Assert.*;

public class ModelUtilTest {

    /* ----------------------------------------------------------------------
     *  1.  Public method signatures extracted from ModelUtil
     * ---------------------------------------------------------------------- */
    // public static void resetForReuse(Model model)
    // @Deprecated public static void setProperty(ModelInterpretationContext mic,
    //                                            String key,
    //                                            String value,
    //                                            ActionUtil.Scope scope)
    // @Deprecated public static void setProperties(ModelInterpretationContext mic,
    //                                             Properties props,
    //                                             ActionUtil.Scope scope)

    /* ----------------------------------------------------------------------
     *  2.  Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testResetForReuse_NullModel_DoesNothing() {
        // should simply return without throwing any exception
        ModelUtil.resetForReuse(null);
        // nothing to assert – the test passes if no exception is raised
    }

    @Test
    public void testResetForReuse_NonNullModel_NoException() {
        Model model = new Model();               // default constructible
        // The Model class does not expose reset state, we only verify that the call does not explode
        ModelUtil.resetForReuse(model);
    }

    @Test
    public void testSetProperty_NormalCase() {
        // Prepare a MIC (Context may be null – the constructor accepts it)
        ModelInterpretationContext mic = new ModelInterpretationContext(null);

        String key = "myKey";
        String value = "myValue";

        // call the method under test
        ModelUtil.setProperty(mic, key, value, ActionUtil.Scope.LOCAL);

        // verify that the property has been stored in the MIC
        assertEquals("Property should be stored with the given value", value, mic.getProperty(key));
    }

    @Test
    public void testSetProperties_NormalCase() {
        ModelInterpretationContext mic = new ModelInterpretationContext(null);

        Properties props = new Properties();
        props.setProperty("p1", "v1");
        props.setProperty("p2", "v2");

        ModelUtil.setProperties(mic, props, ActionUtil.Scope.LOCAL);

        // verify each property
        assertEquals("v1", mic.getProperty("p1"));
        assertEquals("v2", mic.getProperty("p2"));
    }

    /* ----------------------------------------------------------------------
     *  3.  Edge‑case and exception handling tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testSetProperty_NullMic_ThrowsNullPointerException() {
        String key = "k";
        String value = "v";
        try {
            ModelUtil.setProperty(null, key, value, ActionUtil.Scope.LOCAL);
            fail("Expected NullPointerException when mic is null");
        } catch (NullPointerException expected) {
            // expected path
        }
    }

    @Test
    public void testSetProperty_NullKey_ThrowsNullPointerException() {
        ModelInterpretationContext mic = new ModelInterpretationContext(null);
        try {
            ModelUtil.setProperty(mic, null, "value", ActionUtil.Scope.LOCAL);
            fail("Expected NullPointerException when key is null");
        } catch (NullPointerException expected) {
            // expected path
        }
    }

    @Test
    public void testSetProperty_NullValue_AllowsNullValue() {
        // Some implementations allow a null value (property is set to null)
        ModelInterpretationContext mic = new ModelInterpretationContext(null);
        String key = "nullable";
        ModelUtil.setProperty(mic, key, null, ActionUtil.Scope.LOCAL);
        // The contract of ModelInterpretationContext#getProperty is to return null if absent
        // and also null if the value itself is null – both are indistinguishable.
        // The important part is that no exception is thrown.
        assertNull("Property value should be null", mic.getProperty(key));
    }

    @Test
    public void testSetProperties_NullMic_ThrowsNullPointerException() {
        Properties props = new Properties();
        props.setProperty("a", "1");
        try {
            ModelUtil.setProperties(null, props, ActionUtil.Scope.LOCAL);
            fail("Expected NullPointerException when mic is null");
        } catch (NullPointerException expected) {
            // expected path
        }
    }

    @Test
    public void testSetProperties_NullProperties_ThrowsNullPointerException() {
        ModelInterpretationContext mic = new ModelInterpretationContext(null);
        try {
            ModelUtil.setProperties(mic, null, ActionUtil.Scope.LOCAL);
            fail("Expected NullPointerException when properties argument is null");
        } catch (NullPointerException expected) {
            // expected path
        }
    }

    @Test
    public void testSetProperties_EmptyProperties_NoException() {
        ModelInterpretationContext mic = new ModelInterpretationContext(null);
        Properties empty = new Properties(); // no entries
        // Should simply do nothing but also not throw
        ModelUtil.setProperties(mic, empty, ActionUtil.Scope.LOCAL);
        // Verify that the property map stays empty
        assertTrue("Property map should be empty after setting empty Properties",
                mic.getCopyOfPropertyMap().isEmpty());
    }

    @Test
    public void testSetProperty_DifferentScopes_DoNotThrow() {
        ModelInterpretationContext mic = new ModelInterpretationContext(null);
        String key = "scopeKey";

        // LOCAL
        ModelUtil.setProperty(mic, key, "localValue", ActionUtil.Scope.LOCAL);
        assertEquals("localValue", mic.getProperty(key));

        // CONTEXT
        ModelUtil.setProperty(mic, key, "contextValue", ActionUtil.Scope.CONTEXT);
        assertEquals("contextValue", mic.getProperty(key));

        // SYSTEM
        ModelUtil.setProperty(mic, key, "systemValue", ActionUtil.Scope.SYSTEM);
        assertEquals("systemValue", mic.getProperty(key));
    }

    @Test
    public void testSetProperties_DifferentScopes_DoNotThrow() {
        ModelInterpretationContext mic = new ModelInterpretationContext(null);
        Properties props = new Properties();
        props.setProperty("sKey", "sVal");

        // LOCAL
        ModelUtil.setProperties(mic, props, ActionUtil.Scope.LOCAL);
        assertEquals("sVal", mic.getProperty("sKey"));

        // CONTEXT
        ModelUtil.setProperties(mic, props, ActionUtil.Scope.CONTEXT);
        assertEquals("sVal", mic.getProperty("sKey"));

        // SYSTEM
        ModelUtil.setProperties(mic, props, ActionUtil.Scope.SYSTEM);
        assertEquals("sVal", mic.getProperty("sKey"));
    }
}
