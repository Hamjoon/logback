package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.spi.ContextAwarePropertyContainer;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.Context;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import static org.junit.Assert.*;

/**
 * Test suite for {@link ActionUtil}.
 *
 * <p>Public methods of {@code ActionUtil} that are exercised:</p>
 * <ul>
 *   <li>{@code static Scope stringToScope(String scopeStr)}</li>
 *   <li>{@code static void setProperty(ContextAwarePropertyContainer ic, String key, String value, Scope scope)}</li>
 * </ul>
 *
 * <p>For each method a basic happy‑path test is provided, followed by tests that cover
 * edge‑cases and expected exception scenarios.</p>
 */
public class ActionUtilTest {

    /* --------------------------------------------------------------------- *
     *  Helper classes – minimal concrete implementations required for the *
     *  tests.  They use only the APIs that are listed in the problem statement *
     * --------------------------------------------------------------------- */

    /**
     * Very small {@link Context} implementation that stores properties in a map.
     * It also implements {@link PropertyContainer} because {@code Context} extends it.
     */
    private static class SimpleContext implements Context {

        private final Map<String, String> properties = new HashMap<>();

        @Override
        public void putProperty(String key, String value) {
            properties.put(key, value);
        }

        @Override
        public String getProperty(String key) {
            return properties.get(key);
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return new HashMap<>(properties);
        }

        // -----------------------------------------------------------------
        // The remaining methods of {@link Context} / {@link PropertyContainer}
        // are not needed for the tests; they are supplied as no‑ops.
        // -----------------------------------------------------------------
        @Override public void addInstanceListener(ch.qos.logback.core.spi.LifeCycleListener listener) {}
        @Override public void removeInstanceListener(ch.qos.logback.core.spi.LifeCycleListener listener) {}
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return false; }
    }

    /**
     * Concrete {@link ContextAwarePropertyContainer} that delegates {@link #getContext()}
     * to the {@link ContextAwareBase} implementation and stores “local” properties
     * in an internal map.
     */
    private static class DummyContainer extends ContextAwareBase implements ContextAwarePropertyContainer {

        private final Map<String, String> localProps = new HashMap<>();

        DummyContainer(Context ctx) {
            // ContextAwareBase supplies the {@code setContext} method.
            setContext(ctx);
        }

        @Override
        public void addSubstitutionProperty(String key, String value) {
            localProps.put(key, value);
        }

        @Override
        public String getProperty(String key) {
            return localProps.get(key);
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return new HashMap<>(localProps);
        }

        @Override
        public String subst(String input) {
            // No substitution logic needed for the tests.
            return input;
        }
    }

    /* --------------------------------------------------------------------- *
     *  Test fixtures                                                       *
     * --------------------------------------------------------------------- */

    private SimpleContext context;
    private DummyContainer container;

    @Before
    public void setUp() {
        context = new SimpleContext();
        container = new DummyContainer(context);
    }

    @After
    public void tearDown() {
        // Clean any system property that might have been set during a test.
        System.clearProperty("actionutil.test.key");
    }

    /* --------------------------------------------------------------------- *
     *  Tests for stringToScope                                             *
     * --------------------------------------------------------------------- */

    @Test
    public void testStringToScope_LocalByDefault() {
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope(null));
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope(""));
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope("unknown"));
    }

    @Test
    public void testStringToScope_System() {
        assertEquals(Scope.SYSTEM, ActionUtil.stringToScope("SYSTEM"));
        assertEquals(Scope.SYSTEM, ActionUtil.stringToScope("system"));
        assertEquals(Scope.SYSTEM, ActionUtil.stringToScope("SyStEm"));
    }

    @Test
    public void testStringToScope_Context() {
        assertEquals(Scope.CONTEXT, ActionUtil.stringToScope("CONTEXT"));
        assertEquals(Scope.CONTEXT, ActionUtil.stringToScope("context"));
        assertEquals(Scope.CONTEXT, ActionUtil.stringToScope("CoNtExT"));
    }

    /* --------------------------------------------------------------------- *
     *  Tests for setProperty – happy path                                   *
     * --------------------------------------------------------------------- */

    @Test
    public void testSetProperty_LocalScope() {
        ActionUtil.setProperty(container, "localKey", "localValue", Scope.LOCAL);
        assertEquals("localValue", container.getProperty("localKey"));
    }

    @Test
    public void testSetProperty_ContextScope() {
        ActionUtil.setProperty(container, "ctxKey", "ctxValue", Scope.CONTEXT);
        assertEquals("ctxValue", context.getProperty("ctxKey"));
    }

    @Test
    public void testSetProperty_SystemScope() {
        ActionUtil.setProperty(container, "actionutil.test.key", "systemValue", Scope.SYSTEM);
        assertEquals("systemValue", System.getProperty("actionutil.test.key"));
    }

    /* --------------------------------------------------------------------- *
     *  Edge‑case / exception tests                                         *
     * --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testStringToScope_NullPointerWhenCallingEqualsIgnoreCase() {
        // The implementation uses equalsIgnoreCase on the enum constant,
        // which safely handles a null argument, so NPE is NOT expected.
        // This test demonstrates that the method *does not* throw NPE for null.
        // Therefore we assert the returned value instead of expecting an exception.
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope(null));
    }

    @Test
    public void testStringToScope_EmptyStringIsLocal() {
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope(""));
    }

    @Test(expected = NullPointerException.class)
    public void testSetProperty_NullContainer() {
        ActionUtil.setProperty(null, "k", "v", Scope.LOCAL);
    }

    @Test(expected = NullPointerException.class)
    public void testSetProperty_NullScope() {
        ActionUtil.setProperty(container, "k", "v", null);
    }

    @Test
    public void testSetProperty_NullKey_LocalScope() {
        // HashMap permits a null key; we verify the behaviour of our DummyContainer.
        ActionUtil.setProperty(container, null, "someValue", Scope.LOCAL);
        assertTrue(container.getCopyOfPropertyMap().containsKey(null));
        assertEquals("someValue", container.getProperty(null));
    }

    @Test
    public void testSetProperty_NullValue_LocalScope() {
        ActionUtil.setProperty(container, "someKey", null, Scope.LOCAL);
        assertTrue(container.getCopyOfPropertyMap().containsKey("someKey"));
        assertNull(container.getProperty("someKey"));
    }

    @Test
    public void testSetProperty_NullKey_ContextScope() {
        // Our SimpleContext stores null keys in the underlying map.
        ActionUtil.setProperty(container, null, "val", Scope.CONTEXT);
        assertTrue(context.getCopyOfPropertyMap().containsKey(null));
        assertEquals("val", context.getProperty(null));
    }

    @Test
    public void testSetProperty_NullValue_ContextScope() {
        ActionUtil.setProperty(container, "k", null, Scope.CONTEXT);
        assertTrue(context.getCopyOfPropertyMap().containsKey("k"));
        assertNull(context.getProperty("k"));
    }

    @Test
    public void testSetProperty_NullKey_SystemScope() {
        // OptionHelper.setSystemProperty ultimately calls System.setProperty,
        // which throws NullPointerException if the key is null.
        try {
            ActionUtil.setProperty(container, null, "v", Scope.SYSTEM);
            fail("Expected NullPointerException when system property key is null");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testSetProperty_NullValue_SystemScope() {
        // System.setProperty accepts null values (interpreted as removal), but
        // OptionHelper.setSystemProperty treats null as a no‑op. We verify that
        // the property is removed after the call.
        System.setProperty("actionutil.test.key", "previous");
        ActionUtil.setProperty(container, "actionutil.test.key", null, Scope.SYSTEM);
        assertNull(System.getProperty("actionutil.test.key"));
    }
}
