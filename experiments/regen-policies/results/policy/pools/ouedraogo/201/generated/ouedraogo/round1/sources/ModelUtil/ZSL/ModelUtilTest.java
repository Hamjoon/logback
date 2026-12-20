package ch.qos.logback.core.model;

import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.util.PropertyModelHandlerHelper;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.util.Properties;

import static org.junit.Assert.*;

/**
 * Comprehensive unit tests for {@link ModelUtil}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>{@link ModelUtil#resetForReuse(Model)} – null handling and delegation.</li>
 *   <li>{@link ModelUtil#setProperty(ModelInterpretationContext,String,String,Scope)} – correct
 *       property insertion for the three scopes.</li>
 *   <li>{@link ModelUtil#setProperties(ModelInterpretationContext,Properties,Scope)} – bulk insertion.</li>
 * </ul>
 *
 * <p>No mocking frameworks are used for the library classes; real objects are instantiated.
 */
public class ModelUtilTest {

    /**
     * Helper subclass that records whether {@code resetForReuse()} was invoked.
     * The real {@code Model} class (in Logback) provides a {@code resetForReuse()}
     * method – we simply override it to set a flag.
     */
    private static class RecordingModel extends Model {
        private static final long serialVersionUID = 1L;
        boolean resetInvoked = false;

        @Override
        public void resetForReuse() {
            resetInvoked = true;
        }
    }

    /**
     * Verify that {@code resetForReuse(null)} is a no‑op and does not throw.
     */
    @Test
    public void testResetForReuseWithNull() {
        // Should simply return without an exception.
        ModelUtil.resetForReuse(null);
    }

    /**
     * Verify that {@code resetForReuse(Model)} delegates to the model's own
     * {@code resetForReuse()} method.
     */
    @Test
    public void testResetForReuseDelegates() {
        RecordingModel model = new RecordingModel();
        assertFalse("resetInvoked should be false before call", model.resetInvoked);

        ModelUtil.resetForReuse(model);

        assertTrue("resetInvoked should be true after call", model.resetInvoked);
    }

    /**
     * Helper method to create a fresh {@link ModelInterpretationContext} backed by a
     * real {@link ContextBase} (the standard Logback implementation of {@link Context}).
     */
    private ModelInterpretationContext newMic() {
        Context context = new ContextBase();
        return new ModelInterpretationContext(context);
    }

    /**
     * Verify that a single property is stored in the MIC for the LOCAL scope.
     */
    @Test
    public void testSetPropertyLocalScope() {
        ModelInterpretationContext mic = newMic();

        ModelUtil.setProperty(mic, "localKey", "localValue", Scope.LOCAL);

        assertEquals("Property should be stored for LOCAL scope", "localValue",
                mic.getProperty("localKey"));
    }

    /**
     * Verify that a single property is stored in the MIC for the CONTEXT scope.
     * The {@code PropertyModelHandlerHelper} treats CONTEXT the same as LOCAL for
     * the purpose of {@code getProperty()}, therefore we just assert presence.
     */
    @Test
    public void testSetPropertyContextScope() {
        ModelInterpretationContext mic = newMic();

        ModelUtil.setProperty(mic, "ctxKey", "ctxValue", Scope.CONTEXT);

        assertEquals("Property should be stored for CONTEXT scope", "ctxValue",
                mic.getProperty("ctxKey"));
    }

    /**
     * Verify that a single property is stored in the MIC for the SYSTEM scope.
     */
    @Test
    public void testSetPropertySystemScope() {
        ModelInterpretationContext mic = newMic();

        ModelUtil.setProperty(mic, "sysKey", "sysValue", Scope.SYSTEM);

        assertEquals("Property should be stored for SYSTEM scope", "sysValue",
                mic.getProperty("sysKey"));
    }

    /**
     * Verify that {@code setProperties(...)} correctly copies all entries from a
     * {@link Properties} object into the MIC.
     */
    @Test
    public void testSetPropertiesCopiesAll() {
        ModelInterpretationContext mic = newMic();

        Properties props = new Properties();
        props.setProperty("p1", "v1");
        props.setProperty("p2", "v2");
        props.setProperty("p3", "v3");

        ModelUtil.setProperties(mic, props, Scope.LOCAL);

        assertEquals("v1", mic.getProperty("p1"));
        assertEquals("v2", mic.getProperty("p2"));
        assertEquals("v3", mic.getProperty("p3"));
    }

    /**
     * Verify that calling {@code setProperty} with a {@code null} MIC results in a
     * {@link NullPointerException}. This matches the behaviour of the delegated
     * static method in {@link PropertyModelHandlerHelper}.
     */
    @Test(expected = NullPointerException.class)
    public void testSetPropertyNullMicThrowsNPE() {
        ModelUtil.setProperty(null, "k", "v", Scope.LOCAL);
    }

    /**
     * Verify that calling {@code setProperties} with a {@code null} MIC results in a
     * {@link NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testSetPropertiesNullMicThrowsNPE() {
        ModelUtil.setProperties(null, new Properties(), Scope.LOCAL);
    }

    /**
     * Verify that passing a {@code null} {@link Properties} object to
     * {@code setProperties} results in a {@link NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testSetPropertiesNullPropertiesThrowsNPE() {
        ModelInterpretationContext mic = newMic();
        ModelUtil.setProperties(mic, null, Scope.LOCAL);
    }

    /**
     * Verify that {@code setProperty} handles empty strings for key and value.
     */
    @Test
    public void testSetPropertyEmptyKeyAndValue() {
        ModelInterpretationContext mic = newMic();

        ModelUtil.setProperty(mic, "", "", Scope.LOCAL);

        // Empty key is allowed; retrieving with empty key should return empty value.
        assertEquals("Empty value expected for empty key", "", mic.getProperty(""));
    }

    /**
     * Verify that {@code setProperties} correctly handles an empty {@link Properties}
     * instance (i.e., it does not throw and leaves the MIC unchanged).
     */
    @Test
    public void testSetPropertiesEmptyProperties() {
        ModelInterpretationContext mic = newMic();

        // Pre‑populate MIC with a known property to ensure it stays untouched.
        ModelUtil.setProperty(mic, "preExisting", "keepMe", Scope.LOCAL);

        Properties empty = new Properties(); // no entries
        ModelUtil.setProperties(mic, empty, Scope.LOCAL);

        // The previously set property must still be present.
        assertEquals("keepMe", mic.getProperty("preExisting"));
    }
}
