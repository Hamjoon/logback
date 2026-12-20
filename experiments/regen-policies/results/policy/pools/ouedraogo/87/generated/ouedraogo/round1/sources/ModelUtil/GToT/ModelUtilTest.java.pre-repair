package ch.qos.logback.core.model;

import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.util.PropertyModelHandlerHelper;
import ch.qos.logback.core.Context;
import org.junit.Test;

import java.util.Properties;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ModelUtil}.
 *
 * <p>This test class covers:
 * <ul>
 *   <li>All public static methods of {@code ModelUtil}</li>
 *   <li>Typical use cases</li>
 *   <li>Edge‑case handling (null arguments, empty properties, etc.)</li>
 *   <li>Exception scenarios (expected NPEs)</li>
 * </ul>
 * </p>
 */
public class ModelUtilTest {

    /* --------------------------------------------------------------------- */
    /* Helper class to observe calls to Model.resetForReuse()                */
    /* --------------------------------------------------------------------- */
    /**
     * A concrete {@link Model} subclass that records whether {@code resetForReuse()}
     * has been invoked.  The original {@code Model} class already provides a
     * public {@code resetForReuse()} method (used by {@link ModelUtil}),
     * therefore we simply override it to set a flag.
     */
    private static class TestModel extends Model {
        private boolean resetCalled = false;

        @Override
        public void resetForReuse() {
            resetCalled = true;
            // Call the super implementation to keep any internal state consistent.
            super.resetForReuse();
        }

        public boolean isResetCalled() {
            return resetCalled;
        }
    }

    /* --------------------------------------------------------------------- */
    /* 1. resetForReuse(Model) – basic behaviour                              */
    /* --------------------------------------------------------------------- */
    @Test
    public void testResetForReuse_NullModelDoesNothing() {
        // Should simply return without throwing an exception.
        ModelUtil.resetForReuse(null);
        // No assertion needed – the test passes if no exception is thrown.
    }

    @Test
    public void testResetForReuse_ValidModelInvokesReset() {
        TestModel model = new TestModel();
        assertFalse("reset should not have been called yet", model.isResetCalled());

        ModelUtil.resetForReuse(model);

        assertTrue("resetForReuse should have been delegated to the model",
                model.isResetCalled());
    }

    /* --------------------------------------------------------------------- */
    /* 2. setProperty(ModelInterpretationContext, String, String, Scope)    */
    /* --------------------------------------------------------------------- */
    @Test
    public void testSetProperty_BasicLocalScope() {
        ModelInterpretationContext mic = new ModelInterpretationContext((Context) null);
        String key = "test.key";
        String value = "testValue";

        // Ensure the property does not exist before the call.
        assertNull(mic.getProperty(key));

        ModelUtil.setProperty(mic, key, value, Scope.LOCAL);

        // After the call the property must be present with the correct value.
        assertEquals(value, mic.getProperty(key));
    }

    @Test
    public void testSetProperty_BasicContextScope() {
        ModelInterpretationContext mic = new ModelInterpretationContext((Context) null);
        String key = "ctx.key";
        String value = "ctxValue";

        ModelUtil.setProperty(mic, key, value, Scope.CONTEXT);

        // Context scope also stores the property in the same map for the MIC.
        assertEquals(value, mic.getProperty(key));
    }

    @Test(expected = NullPointerException.class)
    public void testSetProperty_NullMicThrowsNPE() {
        ModelUtil.setProperty(null, "k", "v", Scope.LOCAL);
    }

    @Test(expected = NullPointerException.class)
    public void testSetProperty_NullKeyThrowsNPE() {
        ModelInterpretationContext mic = new ModelInterpretationContext((Context) null);
        ModelUtil.setProperty(mic, null, "v", Scope.LOCAL);
    }

    @Test
    public void testSetProperty_NullValueHandledGracefully() {
        ModelInterpretationContext mic = new ModelInterpretationContext((Context) null);
        String key = "null.value.key";

        // According to PropertyModelHandlerHelper contract a null value
        // results in the property being removed (or ignored).  The exact
        // behaviour is that getProperty returns null.
        ModelUtil.setProperty(mic, key, null, Scope.LOCAL);
        assertNull(mic.getProperty(key));
    }

    /* --------------------------------------------------------------------- */
    /* 3. setProperties(ModelInterpretationContext, Properties, Scope)       */
    /* --------------------------------------------------------------------- */
    @Test
    public void testSetProperties_BasicLocalScope() {
        ModelInterpretationContext mic = new ModelInterpretationContext((Context) null);
        Properties props = new Properties();
        props.setProperty("p1", "v1");
        props.setProperty("p2", "v2");
        props.setProperty("p3", "v3");

        ModelUtil.setProperties(mic, props, Scope.LOCAL);

        assertEquals("v1", mic.getProperty("p1"));
        assertEquals("v2", mic.getProperty("p2"));
        assertEquals("v3", mic.getProperty("p3"));
    }

    @Test
    public void testSetProperties_EmptyPropertiesNoSideEffect() {
        ModelInterpretationContext mic = new ModelInterpretationContext((Context) null);
        Properties empty = new Properties();

        // No exception and no properties added.
        ModelUtil.setProperties(mic, empty, Scope.LOCAL);
        assertTrue("property map should stay empty", mic.getCopyOfPropertyMap().isEmpty());
    }

    @Test(expected = NullPointerException.class)
    public void testSetProperties_NullMicThrowsNPE() {
        Properties props = new Properties();
        props.setProperty("k", "v");
        ModelUtil.setProperties(null, props, Scope.LOCAL);
    }

    @Test(expected = NullPointerException.class)
    public void testSetProperties_NullPropertiesThrowsNPE() {
        ModelInterpretationContext mic = new ModelInterpretationContext((Context) null);
        ModelUtil.setProperties(mic, null, Scope.LOCAL);
    }

    @Test
    public void testSetProperties_NullScopeUsesDefaultBehaviour() {
        // The helper treats a null scope as LOCAL; we verify that the property
        // is still stored.
        ModelInterpretationContext mic = new ModelInterpretationContext((Context) null);
        Properties props = new Properties();
        props.setProperty("k", "v");

        ModelUtil.setProperties(mic, props, null);

        assertEquals("v", mic.getProperty("k"));
    }

    /* --------------------------------------------------------------------- */
    /* 4. List of public methods (for documentation / sanity)               */
    /* --------------------------------------------------------------------- */
    /**
     * This test simply documents the public signatures of {@code ModelUtil}.
     * It does not contain executable assertions; the method exists so that
     * the test suite reflects the “extract and list” step required by the
     * exercise.
     */
    @Test
    public void listPublicMethods() {
        // 1) public static void resetForReuse(Model model)
        // 2) @Deprecated public static void setProperty(ModelInterpretationContext mic,
        //                                            String key, String value, Scope scope)
        // 3) @Deprecated public static void setProperties(ModelInterpretationContext mic,
        //                                              Properties props, Scope scope)
        // No assertions – this method is informational.
    }
}
