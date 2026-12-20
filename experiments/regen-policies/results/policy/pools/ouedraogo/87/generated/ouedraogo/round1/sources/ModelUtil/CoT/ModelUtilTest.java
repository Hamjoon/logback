package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.Context;
import java.util.Properties;
import org.mockito.Mockito;

/**
 * Comprehensive JUnit‑4 test suite for {@link ModelUtil}.
 *
 * The tests cover:
 *   1. Public method signatures extraction (documented in comments).
 *   2. Normal behaviour of each method.
 *   3. Edge‑case and exception handling (null arguments, empty collections,
 *      different {@link Scope} values, etc.).
 */
public class ModelUtilTest {

    /* --------------------------------------------------------------------
     * Helper class – a concrete {@link Model} that records whether
     * {@code resetForReuse()} has been invoked.
     * -------------------------------------------------------------------- */
    private static class TestModel extends Model {
        boolean resetCalled = false;

        @Override
        public void resetForReuse() {
            resetCalled = true;
        }
    }

    /* --------------------------------------------------------------------
     * 1. resetForReuse(Model)
     * -------------------------------------------------------------------- */

    /**
     * Signature: {@code static public void resetForReuse(Model model)}
     *
     * Passing a {@code null} model must be a no‑op and must not throw.
     */
    @Test
    public void testResetForReuse_NullModel() {
        // should simply return without exception
        ModelUtil.resetForReuse(null);
    }

    /**
     * Verify that a non‑null model receives the {@code resetForReuse()} call.
     */
    @Test
    public void testResetForReuse_InvokesReset() {
        TestModel model = new TestModel();
        assertFalse("resetCalled should be false before invocation", model.resetCalled);

        ModelUtil.resetForReuse(model);

        assertTrue("resetCalled should be true after invocation", model.resetCalled);
    }

    /* --------------------------------------------------------------------
     * 2. setProperty(ModelInterpretationContext, String, String, Scope)
     * -------------------------------------------------------------------- */

    /**
     * Signature: {@code static public void setProperty(ModelInterpretationContext mic,
     *                                                   String key,
     *                                                   String value,
     *                                                   Scope scope)}
     *
     * Basic positive test – property is stored and can be retrieved.
     */
    @Test
    public void testSetProperty_Basic() {
        Context ctx = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        String key = "myKey";
        String value = "myValue";

        ModelUtil.setProperty(mic, key, value, Scope.LOCAL);

        assertEquals("Property should be stored under the given key", value, mic.getProperty(key));
    }

    /**
     * Edge case – null key or null value.
     * The helper treats such inputs as “no property”, therefore the map must
     * not contain a corresponding entry (the contract of the underlying
     * {@code PropertyModelHandlerHelper} does not throw).
     */
    @Test
    public void testSetProperty_NullKeyOrValue() {
        Context ctx = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // null key
        ModelUtil.setProperty(mic, null, "someValue", Scope.LOCAL);
        assertNull("Null key should result in no entry", mic.getProperty(null));

        // null value
        ModelUtil.setProperty(mic, "someKey", null, Scope.LOCAL);
        assertNull("Null value should result in no entry", mic.getProperty("someKey"));
    }

    /**
     * Edge case – passing a {@code null} MIC must result in a
     * {@link NullPointerException}. The static helper does not guard against
     * a null container, so we assert the exception is propagated.
     */
    @Test(expected = NullPointerException.class)
    public void testSetProperty_NullMic() {
        ModelUtil.setProperty(null, "k", "v", Scope.LOCAL);
    }

    /**
     * Verify that the three defined {@link Scope}s are accepted.
     * The current implementation of {@code PropertyModelHandlerHelper} stores
     * all scopes in the same substitution map, so we simply check retrieval.
     */
    @Test
    public void testSetProperty_DifferentScopes() {
        Context ctx = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        ModelUtil.setProperty(mic, "localKey", "localVal", Scope.LOCAL);
        ModelUtil.setProperty(mic, "contextKey", "contextVal", Scope.CONTEXT);
        ModelUtil.setProperty(mic, "systemKey", "systemVal", Scope.SYSTEM);

        assertEquals("localVal", mic.getProperty("localKey"));
        assertEquals("contextVal", mic.getProperty("contextKey"));
        assertEquals("systemVal", mic.getProperty("systemKey"));
    }

    /* --------------------------------------------------------------------
     * 3. setProperties(ModelInterpretationContext, Properties, Scope)
     * -------------------------------------------------------------------- */

    /**
     * Signature: {@code static public void setProperties(ModelInterpretationContext mic,
     *                                                    Properties props,
     *                                                    Scope scope)}
     *
     * Normal case – a {@link Properties} instance with several entries is
     * correctly transferred to the MIC.
     */
    @Test
    public void testSetProperties_Basic() {
        Context ctx = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        Properties props = new Properties();
        props.setProperty("a", "1");
        props.setProperty("b", "2");

        ModelUtil.setProperties(mic, props, Scope.LOCAL);

        assertEquals("1", mic.getProperty("a"));
        assertEquals("2", mic.getProperty("b"));
    }

    /**
     * Edge case – empty {@link Properties}. No exception must be thrown and
     * the MIC's property map stays empty.
     */
    @Test
    public void testSetProperties_EmptyProperties() {
        Context ctx = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        Properties empty = new Properties();
        ModelUtil.setProperties(mic, empty, Scope.LOCAL);

        assertTrue("Property map should be empty after setting an empty Properties object",
                mic.getCopyOfPropertyMap().isEmpty());
    }

    /**
     * Edge case – {@code null} {@link Properties}. The static helper treats a
     * null argument as a no‑op, therefore the MIC should retain an empty map.
     */
    @Test
    public void testSetProperties_NullProperties() {
        Context ctx = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        ModelUtil.setProperties(mic, null, Scope.LOCAL);

        assertTrue("Property map should remain empty when null Properties is supplied",
                mic.getCopyOfPropertyMap().isEmpty());
    }

    /**
     * Edge case – {@code null} MIC for the bulk‑setter.
     */
    @Test(expected = NullPointerException.class)
    public void testSetProperties_NullMic() {
        Properties props = new Properties();
        props.setProperty("x", "y");
        ModelUtil.setProperties(null, props, Scope.LOCAL);
    }

    /* --------------------------------------------------------------------
     * Summary of public methods extracted from ModelUtil
     *
     * 1. static public void resetForReuse(Model model)
     * 2. @Deprecated static public void setProperty(ModelInterpretationContext mic,
     *                                             String key,
     *                                             String value,
     *                                             ActionUtil.Scope scope)
     * 3. @Deprecated static public void setProperties(ModelInterpretationContext mic,
     *                                               Properties props,
     *                                               ActionUtil.Scope scope)
     * -------------------------------------------------------------------- */
}
