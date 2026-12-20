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

/**
 * Comprehensive JUnit‑4 test suite for {@link ModelUtil}.
 *
 * The tests cover:
 * <ul>
 *   <li>{@link ModelUtil#resetForReuse(Model)}</li>
 *   <li>{@link ModelUtil#setProperty(ModelInterpretationContext,String,String,Scope)}</li>
 *   <li>{@link ModelUtil#setProperties(ModelInterpretationContext,Properties,Scope)}</li>
 * </ul>
 *
 * Only the public APIs that appear in the supplied source code or in the
 * dependency signatures are used.  No mocking frameworks are employed; real
 * objects are instantiated.  A tiny concrete {@link TestModel} subclass is
 * provided solely to observe the invocation of {@code resetForReuse()}.
 */
public class ModelUtilTest {

    /** Simple concrete {@link Model} that records whether {@code resetForReuse()}
     *  has been invoked. */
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

    /** A {@link ModelInterpretationContext} backed by a real {@link ContextBase}. */
    private ModelInterpretationContext mic;
    private ContextBase context;

    @Before
    public void setUp() {
        context = new ContextBase();
        mic = new ModelInterpretationContext(context);
    }

    @After
    public void tearDown() {
        // Clean any system properties that may have been set by the tests
        System.clearProperty("test.system.key");
        System.clearProperty("test.system.key2");
    }

    /* --------------------------------------------------------------------- *
     * resetForReuse()
     * --------------------------------------------------------------------- */

    @Test
    public void resetForReuse_withNullModel_shouldDoNothing() {
        // Should not throw NullPointerException
        ModelUtil.resetForReuse(null);
    }

    @Test
    public void resetForReuse_withValidModel_shouldInvokeReset() {
        TestModel model = new TestModel();
        assertFalse("reset should not have been called yet", model.isResetCalled());

        ModelUtil.resetForReuse(model);

        assertTrue("resetForReuse() must be delegated to the model", model.isResetCalled());
    }

    /* --------------------------------------------------------------------- *
     * setProperty() – LOCAL scope
     * --------------------------------------------------------------------- */

    @Test
    public void setProperty_localScope_addsSubstitutionProperty() {
        String key = "local.key";
        String value = "localValue";

        ModelUtil.setProperty(mic, key, value, Scope.LOCAL);

        // The substitution properties are exposed via getCopyOfPropertyMap()
        assertEquals("The substitution map must contain the key/value pair",
                value, mic.getCopyOfPropertyMap().get(key));
    }

    /* --------------------------------------------------------------------- *
     * setProperty() – CONTEXT scope
     * --------------------------------------------------------------------- */

    @Test
    public void setProperty_contextScope_putsPropertyIntoContext() {
        String key = "ctx.key";
        String value = "ctxValue";

        ModelUtil.setProperty(mic, key, value, Scope.CONTEXT);

        assertEquals("Context must contain the property set via CONTEXT scope",
                value, context.getProperty(key));
    }

    /* --------------------------------------------------------------------- *
     * setProperty() – SYSTEM scope
     * --------------------------------------------------------------------- */

    @Test
    public void setProperty_systemScope_setsSystemProperty() {
        String key = "test.system.key";
        String value = "systemValue";

        // Ensure a clean state
        System.clearProperty(key);
        assertNull("System property must be absent before test", System.getProperty(key));

        ModelUtil.setProperty(mic, key, value, Scope.SYSTEM);

        assertEquals("System property must be set by SYSTEM scope",
                value, System.getProperty(key));
    }

    /* --------------------------------------------------------------------- *
     * setProperties() – LOCAL scope
     * --------------------------------------------------------------------- */

    @Test
    public void setProperties_localScope_addsAllSubstitutionProperties() {
        Properties props = new Properties();
        props.setProperty("local.one", "one");
        props.setProperty("local.two", "two");

        ModelUtil.setProperties(mic, props, Scope.LOCAL);

        assertEquals("First property must be present",
                "one", mic.getCopyOfPropertyMap().get("local.one"));
        assertEquals("Second property must be present",
                "two", mic.getCopyOfPropertyMap().get("local.two"));
    }

    /* --------------------------------------------------------------------- *
     * setProperties() – CONTEXT scope
     * --------------------------------------------------------------------- */

    @Test
    public void setProperties_contextScope_addsAllPropertiesToContext() {
        Properties props = new Properties();
        props.setProperty("ctx.one", "c1");
        props.setProperty("ctx.two", "c2");

        ModelUtil.setProperties(mic, props, Scope.CONTEXT);

        assertEquals("First property must be in context",
                "c1", context.getProperty("ctx.one"));
        assertEquals("Second property must be in context",
                "c2", context.getProperty("ctx.two"));
    }

    /* --------------------------------------------------------------------- *
     * setProperties() – SYSTEM scope
     * --------------------------------------------------------------------- */

    @Test
    public void setProperties_systemScope_setsAllSystemProperties() {
        Properties props = new Properties();
        props.setProperty("test.system.key", "val1");
        props.setProperty("test.system.key2", "val2");

        // Clean possible leftovers
        System.clearProperty("test.system.key");
        System.clearProperty("test.system.key2");

        ModelUtil.setProperties(mic, props, Scope.SYSTEM);

        assertEquals("First system property must be set",
                "val1", System.getProperty("test.system.key"));
        assertEquals("Second system property must be set",
                "val2", System.getProperty("test.system.key2"));
    }

    /* --------------------------------------------------------------------- *
     * Edge cases – empty properties
     * --------------------------------------------------------------------- */

    @Test
    public void setProperties_withEmptyProperties_doesNotThrow() {
        Properties empty = new Properties();

        // Should be safe for each scope – we test LOCAL as representative
        ModelUtil.setProperties(mic, empty, Scope.LOCAL);
        // No exception means success; additionally, the substitution map stays empty
        assertTrue("Substitution map must stay empty when given empty Properties",
                mic.getCopyOfPropertyMap().isEmpty());
    }
}
