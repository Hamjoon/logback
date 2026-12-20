package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import ch.qos.logback.core.ContextBase;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Map;
import java.util.Properties;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ActionUtilTest {

    private static final String TEST_KEY = "actionUtil.testKey";
    private static final String TEST_VALUE_LOCAL = "localValue";
    private static final String TEST_VALUE_CONTEXT = "contextValue";
    private static final String TEST_VALUE_SYSTEM = "systemValue";

    private ModelInterpretationContext mic;
    private Context context;

    @Before
    public void setUp() {
        // ContextBase is the standard concrete implementation of Context in Logback.
        context = new ContextBase();
        mic = new ModelInterpretationContext(context);
        // Ensure the system property is not set before each test.
        System.clearProperty(TEST_KEY);
    }

    @After
    public void tearDown() {
        // Clean up the system property after each test to avoid side‑effects.
        System.clearProperty(TEST_KEY);
    }

    /**
     * Verify that {@code stringToScope} correctly maps known strings (case‑insensitive)
     * to the corresponding {@link Scope} values and defaults to {@code LOCAL}
     * for unknown inputs.
     */
    @Test
    public void testStringToScopeKnownValues() {
        assertEquals(Scope.SYSTEM, ActionUtil.stringToScope("SYSTEM"));
        assertEquals(Scope.SYSTEM, ActionUtil.stringToScope("system"));
        assertEquals(Scope.SYSTEM, ActionUtil.stringToScope("SyStEm"));

        assertEquals(Scope.CONTEXT, ActionUtil.stringToScope("CONTEXT"));
        assertEquals(Scope.CONTEXT, ActionUtil.stringToScope("context"));
        assertEquals(Scope.CONTEXT, ActionUtil.stringToScope("CoNtExT"));
    }

    @Test
    public void testStringToScopeDefaultAndNull() {
        // Unknown string should map to LOCAL
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope("unknown"));
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope(""));
        // Passing null results in a NullPointerException because of equalsIgnoreCase.
        try {
            ActionUtil.stringToScope(null);
            fail("Expected NullPointerException for null argument");
        } catch (NullPointerException e) {
            // expected
        }
    }

    /**
     * Verify that a property set with {@code Scope.LOCAL} ends up in the
     * substitution property map of the {@link ModelInterpretationContext}.
     */
    @Test
    public void testSetPropertyLocalScope() {
        ActionUtil.setProperty(mic, TEST_KEY, TEST_VALUE_LOCAL, Scope.LOCAL);

        Map<String, String> copy = mic.getCopyOfPropertyMap();
        assertNotNull("Property map must not be null", copy);
        assertThat(copy, hasEntry(TEST_KEY, TEST_VALUE_LOCAL));

        // Ensure the context and system property remain untouched.
        assertNull("Context should not contain the key", ((ContextBase) context).getProperty(TEST_KEY));
        assertNull("System property should not be set", System.getProperty(TEST_KEY));
    }

    /**
     * Verify that a property set with {@code Scope.CONTEXT} is stored in the
     * underlying {@link Context}.
     */
    @Test
    public void testSetPropertyContextScope() {
        ActionUtil.setProperty(mic, TEST_KEY, TEST_VALUE_CONTEXT, Scope.CONTEXT);

        // ContextBase provides getProperty; verify the value is stored there.
        String ctxValue = ((ContextBase) context).getProperty(TEST_KEY);
        assertEquals("Context property should match", TEST_VALUE_CONTEXT, ctxValue);

        // The substitution map must not contain the key.
        Map<String, String> copy = mic.getCopyOfPropertyMap();
        assertThat(copy.keySet(), not(hasItem(TEST_KEY)));

        // System property must still be null.
        assertNull(System.getProperty(TEST_KEY));
    }

    /**
     * Verify that a property set with {@code Scope.SYSTEM} updates the JVM
     * system properties via {@link OptionHelper#setSystemProperty}.
     */
    @Test
    public void testSetPropertySystemScope() {
        // Pre‑condition: system property should be absent.
        assertNull(System.getProperty(TEST_KEY));

        ActionUtil.setProperty(mic, TEST_KEY, TEST_VALUE_SYSTEM, Scope.SYSTEM);

        // System property must now be set.
        assertEquals(TEST_VALUE_SYSTEM, System.getProperty(TEST_KEY));

        // Neither the substitution map nor the Context should contain the key.
        assertThat(mic.getCopyOfPropertyMap().keySet(), not(hasItem(TEST_KEY)));
        assertNull(((ContextBase) context).getProperty(TEST_KEY));
    }

    /**
     * Ensure that later calls with a different scope overwrite previous values
     * according to the semantics of each storage location.
     */
    @Test
    public void testOverwriteAcrossScopes() {
        // 1. Set as LOCAL
        ActionUtil.setProperty(mic, TEST_KEY, TEST_VALUE_LOCAL, Scope.LOCAL);
        assertThat(mic.getCopyOfPropertyMap(), hasEntry(TEST_KEY, TEST_VALUE_LOCAL));

        // 2. Overwrite with CONTEXT – LOCAL map should stay unchanged, but Context gets the new value.
        ActionUtil.setProperty(mic, TEST_KEY, TEST_VALUE_CONTEXT, Scope.CONTEXT);
        assertEquals(TEST_VALUE_CONTEXT, ((ContextBase) context).getProperty(TEST_KEY));
        // LOCAL map still contains the original value.
        assertThat(mic.getCopyOfPropertyMap(), hasEntry(TEST_KEY, TEST_VALUE_LOCAL));

        // 3. Overwrite with SYSTEM – System property gets the new value; other storages unchanged.
        ActionUtil.setProperty(mic, TEST_KEY, TEST_VALUE_SYSTEM, Scope.SYSTEM);
        assertEquals(TEST_VALUE_SYSTEM, System.getProperty(TEST_KEY));
        // Verify earlier storages still hold their previous values.
        assertEquals(TEST_VALUE_CONTEXT, ((ContextBase) context).getProperty(TEST_KEY));
        assertThat(mic.getCopyOfPropertyMap(), hasEntry(TEST_KEY, TEST_VALUE_LOCAL));
    }

    /**
     * Verify that {@code setProperty} does not throw when the value is null.
     * The implementation stores the null value as a string "null" in the
     * respective location (this is the behaviour of the underlying
     * {@code putProperty} and {@code addSubstitutionProperty} methods).
     */
    @Test
    public void testSetPropertyWithNullValue() {
        // LOCAL
        ActionUtil.setProperty(mic, TEST_KEY, null, Scope.LOCAL);
        assertThat(mic.getCopyOfPropertyMap(), hasEntry(TEST_KEY, null));

        // CONTEXT
        ActionUtil.setProperty(mic, TEST_KEY, null, Scope.CONTEXT);
        assertNull(((ContextBase) context).getProperty(TEST_KEY));

        // SYSTEM – OptionHelper.setSystemProperty treats null as the string "null".
        ActionUtil.setProperty(mic, TEST_KEY, null, Scope.SYSTEM);
        assertEquals("null", System.getProperty(TEST_KEY));
    }
}
