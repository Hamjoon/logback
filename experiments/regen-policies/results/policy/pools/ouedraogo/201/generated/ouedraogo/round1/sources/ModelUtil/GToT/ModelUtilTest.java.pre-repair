package ch.qos.logback.core.model;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import java.util.Properties;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ModelUtil}.
 *
 * The suite covers:
 * <ul>
 *   <li>All public static methods of {@code ModelUtil}</li>
 *   <li>Normal use‑cases</li>
 *   <li>Edge‑cases such as {@code null} arguments</li>
 *   <li>Behaviour of the delegated {@link PropertyModelHandlerHelper} methods</li>
 * </ul>
 *
 * No external mocking frameworks are used – only real objects that are
 * available in the public API of Logback Core.
 */
public class ModelUtilTest {

    /* --------------------------------------------------------------------- *
     *  Helper classes
     * --------------------------------------------------------------------- */

    /**
     * Simple {@link Model} subclass that records whether {@code resetForReuse()}
     * has been invoked.  The real {@code Model} class does not expose a
     * {@code resetForReuse()} method in the public API we were given, but the
     * {@code ModelUtil.resetForReuse(..)} implementation calls it, so we need a
     * concrete implementation for the test.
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

    /**
     * Factory method to obtain a ready‑to‑use {@link ModelInterpretationContext}
     * with a concrete {@link Context} implementation.
     */
    private static ModelInterpretationContext newMic() {
        Context ctx = new ContextBase();               // ContextBase is a concrete Context
        return new ModelInterpretationContext(ctx);
    }

    /* --------------------------------------------------------------------- *
     *  1.  resetForReuse(Model)
     * --------------------------------------------------------------------- */

    @Test
    public void resetForReuse_nullModel_shouldDoNothing() {
        // should not throw a NullPointerException
        ModelUtil.resetForReuse(null);
    }

    @Test
    public void resetForReuse_validModel_shouldDelegateCall() {
        TestModel model = new TestModel();
        assertFalse("reset flag must be false before call", model.isResetCalled());

        ModelUtil.resetForReuse(model);

        assertTrue("reset flag must be true after call", model.isResetCalled());
    }

    /* --------------------------------------------------------------------- *
     *  2.  setProperty(ModelInterpretationContext, String, String, Scope)
     * --------------------------------------------------------------------- */

    @Test
    public void setProperty_normalCase_shouldStoreProperty() {
        ModelInterpretationContext mic = newMic();
        String key = "myKey";
        String value = "myValue";

        ModelUtil.setProperty(mic, key, value, Scope.LOCAL);

        assertEquals("Property must be stored in the MIC", value, mic.getProperty(key));
    }

    @Test(expected = NullPointerException.class)
    public void setProperty_nullMic_shouldThrowNPE() {
        ModelUtil.setProperty(null, "k", "v", Scope.LOCAL);
    }

    @Test(expected = NullPointerException.class)
    public void setProperty_nullKey_shouldThrowNPE() {
        ModelInterpretationContext mic = newMic();
        ModelUtil.setProperty(mic, null, "v", Scope.LOCAL);
    }

    @Test(expected = NullPointerException.class)
    public void setProperty_nullValue_shouldThrowNPE() {
        ModelInterpretationContext mic = newMic();
        ModelUtil.setProperty(mic, "k", null, Scope.LOCAL);
    }

    @Test(expected = NullPointerException.class)
    public void setProperty_nullScope_shouldThrowNPE() {
        ModelInterpretationContext mic = newMic();
        ModelUtil.setProperty(mic, "k", "v", null);
    }

    /* --------------------------------------------------------------------- *
     *  3.  setProperties(ModelInterpretationContext, Properties, Scope)
     * --------------------------------------------------------------------- */

    @Test
    public void setProperties_normalCase_multipleEntries_shouldStoreAll() {
        ModelInterpretationContext mic = newMic();
        Properties props = new Properties();
        props.setProperty("p1", "v1");
        props.setProperty("p2", "v2");
        props.setProperty("p3", "v3");

        ModelUtil.setProperties(mic, props, Scope.CONTEXT);

        assertEquals("v1", mic.getProperty("p1"));
        assertEquals("v2", mic.getProperty("p2"));
        assertEquals("v3", mic.getProperty("p3"));
    }

    @Test
    public void setProperties_emptyProperties_shouldLeaveMapUnchanged() {
        ModelInterpretationContext mic = newMic();
        // pre‑populate with a known entry
        mic.addSubstitutionProperty("existing", "old");
        Properties empty = new Properties();

        ModelUtil.setProperties(mic, empty, Scope.SYSTEM);

        // the existing entry must still be present
        assertEquals("old", mic.getProperty("existing"));
    }

    @Test(expected = NullPointerException.class)
    public void setProperties_nullMic_shouldThrowNPE() {
        Properties props = new Properties();
        props.setProperty("k", "v");
        ModelUtil.setProperties(null, props, Scope.LOCAL);
    }

    @Test(expected = NullPointerException.class)
    public void setProperties_nullProperties_shouldThrowNPE() {
        ModelInterpretationContext mic = newMic();
        ModelUtil.setProperties(mic, null, Scope.LOCAL);
    }

    @Test(expected = NullPointerException.class)
    public void setProperties_nullScope_shouldThrowNPE() {
        ModelInterpretationContext mic = newMic();
        Properties props = new Properties();
        props.setProperty("k", "v");
        ModelUtil.setProperties(mic, props, null);
    }

    /* --------------------------------------------------------------------- *
     *  4.  Verification of method signatures (reflection based sanity check)
     * --------------------------------------------------------------------- */

    @Test
    public void publicMethodSignatures_matchExpectation() throws NoSuchMethodException {
        // resetForReuse
        assertNotNull(ModelUtil.class.getDeclaredMethod("resetForReuse", Model.class));

        // setProperty (deprecated)
        assertNotNull(ModelUtil.class.getDeclaredMethod("setProperty",
                ModelInterpretationContext.class, String.class, String.class, Scope.class));

        // setProperties (deprecated)
        assertNotNull(ModelUtil.class.getDeclaredMethod("setProperties",
                ModelInterpretationContext.class, Properties.class, Scope.class));
    }
}
