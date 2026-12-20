package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.subst.NodeToStringTransformer;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.After;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class OptionHelperTest {

    /* --------------------------------------------------------------
     *  Helper concrete implementations for the library interfaces
     * -------------------------------------------------------------- */

    /** Simple {@link PropertyContainer} backed by a map */
    static class SimplePropertyContainer implements PropertyContainer {
        private final Map<String, String> map = new HashMap<>();

        void set(String key, String value) {
            map.put(key, value);
        }

        @Override
        public String getProperty(String key) {
            return map.get(key);
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return new HashMap<>(map);
        }
    }

    /** Minimal {@link ContextAware} that records error messages */
    static class SimpleContextAware implements ContextAware {
        private final List<String> errors = new ArrayList<>();
        private Context context;

        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return context;
        }

        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) { errors.add(msg); }
        @Override public void addError(String msg, Throwable ex) { errors.add(msg + ":" + ex); }

        List<String> getErrors() {
            return errors;
        }
    }

    /** Minimal {@link Context} implementation – only property handling matters */
    static class SimpleContext implements Context {
        private final SimplePropertyContainer pc = new SimplePropertyContainer();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return pc.getProperty(key); }
        @Override public void putProperty(String key, String value) { pc.set(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return pc.getCopyOfPropertyMap(); }
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return null; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /* --------------------------------------------------------------
     *  Test fixtures
     * -------------------------------------------------------------- */

    interface MySuper {}

    static class MyImpl implements MySuper {}

    static class MyOther {}

    static class ParamClass {
        final String value;
        ParamClass(String v) { this.value = v; }
    }

    private static final String TEST_PROP_KEY = "OptionHelperTest.key";
    private static final String TEST_PROP_VALUE = "OptionHelperTest.value";

    @After
    public void cleanUpSystemProperties() {
        System.clearProperty(TEST_PROP_KEY);
    }

    /* --------------------------------------------------------------
     *  instantiateByClassName / instantiateByClassNameAndParameter
     * -------------------------------------------------------------- */

    @Test
    public void instantiateByClassName_successful() throws Exception {
        Object o = OptionHelper.instantiateByClassName(
                MyImpl.class.getName(),
                MySuper.class,
                this.getClass().getClassLoader());
        assertTrue(o instanceof MyImpl);
    }

    @Test(expected = IncompatibleClassException.class)
    public void instantiateByClassName_incompatibleClass() throws Exception {
        OptionHelper.instantiateByClassName(
                MyOther.class.getName(),
                MySuper.class,
                this.getClass().getClassLoader());
    }

    @Test(expected = DynamicClassLoadingException.class)
    public void instantiateByClassName_classNotFound() throws Exception {
        OptionHelper.instantiateByClassName(
                "non.existent.FooBar",
                Object.class,
                this.getClass().getClassLoader());
    }

    @Test(expected = NullPointerException.class)
    public void instantiateByClassName_nullClassName() throws Exception {
        OptionHelper.instantiateByClassName(
                null,
                Object.class,
                this.getClass().getClassLoader());
    }

    @Test
    public void instantiateByClassNameAndParameter_successful() throws Exception {
        Object o = OptionHelper.instantiateByClassNameAndParameter(
                ParamClass.class.getName(),
                Object.class,
                this.getClass().getClassLoader(),
                String.class,
                "hello");
        assertTrue(o instanceof ParamClass);
        assertEquals("hello", ((ParamClass) o).value);
    }

    @Test
    public void instantiateByClassNameAndParameter_noParameterUsesDefaultConstructor() throws Exception {
        Object o = OptionHelper.instantiateByClassNameAndParameter(
                MyImpl.class.getName(),
                MySuper.class,
                this.getClass().getClassLoader(),
                null,
                null);
        assertTrue(o instanceof MyImpl);
    }

    /* --------------------------------------------------------------
     *  substVars
     * -------------------------------------------------------------- */

    @Test
    public void substVars_simpleSubstitution() throws Exception {
        SimplePropertyContainer pc = new SimplePropertyContainer();
        pc.set("myKey", "myValue");
        String result = OptionHelper.substVars("prefix-${myKey}-suffix", pc);
        assertEquals("prefix-myValue-suffix", result);
    }

    @Test(expected = ScanException.class)
    public void substVars_malformedVariableThrowsScanException() throws Exception {
        // NodeToStringTransformer throws ScanException for an unterminated "${"
        OptionHelper.substVars("bad-${", new SimplePropertyContainer());
    }

    /* --------------------------------------------------------------
     *  propertyLookup
     * -------------------------------------------------------------- */

    @Test
    public void propertyLookup_followsLookupOrder() {
        SimplePropertyContainer pc1 = new SimplePropertyContainer();
        SimplePropertyContainer pc2 = new SimplePropertyContainer();

        // pc1 does NOT contain the key
        // pc2 contains the key
        pc2.set("lookupKey", "fromPc2");

        // also set a system property (should be ignored because pc2 already has it)
        System.setProperty("lookupKey", "fromSystem");

        String value = OptionHelper.propertyLookup("lookupKey", pc1, pc2);
        assertEquals("fromPc2", value);
    }

    @Test
    public void propertyLookup_fallsBackToSystemPropertyWhenNotInContainers() {
        SimplePropertyContainer pc1 = new SimplePropertyContainer();
        SimplePropertyContainer pc2 = new SimplePropertyContainer();

        System.setProperty("fallbackKey", "systemValue");

        String value = OptionHelper.propertyLookup("fallbackKey", pc1, pc2);
        assertEquals("systemValue", value);
    }

    @Test
    public void propertyLookup_fallsBackToEnvIfSystemPropertyMissing() {
        // Choose a key that is very unlikely to exist as a system property.
        String envKey = "PATH"; // typical env variable, should exist on most OSes
        String envValue = System.getenv(envKey);
        assumeTrue("Environment variable PATH must be present for this test", envValue != null);

        SimplePropertyContainer pc1 = new SimplePropertyContainer();
        SimplePropertyContainer pc2 = new SimplePropertyContainer();

        String value = OptionHelper.propertyLookup(envKey, pc1, pc2);
        assertEquals(envValue, value);
    }

    /* --------------------------------------------------------------
     *  getSystemProperty (both overloads) & getEnv
     * -------------------------------------------------------------- */

    @Test
    public void getSystemProperty_withDefault() {
        System.setProperty(TEST_PROP_KEY, TEST_PROP_VALUE);
        assertEquals(TEST_PROP_VALUE,
                OptionHelper.getSystemProperty(TEST_PROP_KEY, "default"));
        assertEquals("default",
                OptionHelper.getSystemProperty("non.existent.key", "default"));
    }

    @Test
    public void getSystemProperty_withoutDefault() {
        System.setProperty(TEST_PROP_KEY, TEST_PROP_VALUE);
        assertEquals(TEST_PROP_VALUE, OptionHelper.getSystemProperty(TEST_PROP_KEY));
        assertNull(OptionHelper.getSystemProperty("non.existent.key"));
    }

    @Test
    public void getEnv_returnsNullWhenSecurityExceptionOrMissing() {
        // We cannot provoke a SecurityException in normal test execution,
        // but we can verify that a missing key yields null.
        assertNull(OptionHelper.getEnv("THIS_ENV_VAR_SHOULD_NOT_EXIST_12345"));
    }

    /* --------------------------------------------------------------
     *  setSystemProperty / setSystemProperties
     * -------------------------------------------------------------- */

    @Test
    public void setSystemProperty_successful() {
        SimpleContextAware ca = new SimpleContextAware();
        OptionHelper.setSystemProperty(ca, TEST_PROP_KEY, TEST_PROP_VALUE);
        assertEquals(TEST_PROP_VALUE, System.getProperty(TEST_PROP_KEY));
        assertTrue(ca.getErrors().isEmpty());
    }

    @Test
    public void setSystemProperties_multipleEntries() {
        SimpleContextAware ca = new SimpleContextAware();
        Properties props = new Properties();
        props.setProperty("p1", "v1");
        props.setProperty("p2", "v2");

        OptionHelper.setSystemProperties(ca, props);

        assertEquals("v1", System.getProperty("p1"));
        assertEquals("v2", System.getProperty("p2"));
        assertTrue(ca.getErrors().isEmpty());
    }

    /* --------------------------------------------------------------
     *  getSystemProperties
     * -------------------------------------------------------------- */

    @Test
    public void getSystemProperties_returnsSystemProperties() {
        Properties sysProps = OptionHelper.getSystemProperties();
        assertNotNull(sysProps);
        // At least the java.version property must be present in a standard JVM
        assertNotNull(sysProps.getProperty("java.version"));
    }

    /* --------------------------------------------------------------
     *  extractDefaultReplacement
     * -------------------------------------------------------------- */

    @Test
    public void extractDefaultReplacement_nullKey() {
        String[] result = OptionHelper.extractDefaultReplacement(null);
        assertEquals(2, result.length);
        assertNull(result[0]);
        assertNull(result[1]);
    }

    @Test
    public void extractDefaultReplacement_withoutDefault() {
        String[] result = OptionHelper.extractDefaultReplacement("myKey");
        assertEquals("myKey", result[0]);
        assertNull(result[1]);
    }

    @Test
    public void extractDefaultReplacement_withDefault() {
        String[] result = OptionHelper.extractDefaultReplacement("myKey:-defaultValue");
        assertEquals("myKey", result[0]);
        assertEquals("defaultValue", result[1]);
    }

    /* --------------------------------------------------------------
     *  toBoolean
     * -------------------------------------------------------------- */

    @Test
    public void toBoolean_handlesTrueFalseAndDefault() {
        assertTrue(OptionHelper.toBoolean("true", false));
        assertTrue(OptionHelper.toBoolean("  TRUE  ", false));
        assertFalse(OptionHelper.toBoolean("false", true));
        assertFalse(OptionHelper.toBoolean("  FALSE", true));
        assertTrue(OptionHelper.toBoolean(null, true));
        assertFalse(OptionHelper.toBoolean(null, false));
        assertTrue(OptionHelper.toBoolean("unexpected", true));
        assertFalse(OptionHelper.toBoolean("unexpected", false));
    }

    /* --------------------------------------------------------------
     *  isEmpty / isNullOrEmpty (String)
     * -------------------------------------------------------------- */

    @Test
    public void isEmpty_and_isNullOrEmpty_stringVariants() {
        assertTrue(OptionHelper.isEmpty(null));
        assertTrue(OptionHelper.isEmpty(""));
        assertTrue(OptionHelper.isEmpty("   "));
        assertFalse(OptionHelper.isEmpty("x"));
        assertFalse(OptionHelper.isEmpty("  x  "));

        // isNullOrEmpty should behave identically
        assertTrue(OptionHelper.isNullOrEmpty(null));
        assertTrue(OptionHelper.isNullOrEmpty(""));
        assertTrue(OptionHelper.isNullOrEmpty("   "));
        assertFalse(OptionHelper.isNullOrEmpty("a"));
    }

    /* --------------------------------------------------------------
     *  isNullOrEmpty(Object[]) and isNotEmtpy
     * -------------------------------------------------------------- */

    @Test
    public void arrayNullOrEmptyChecks() {
        Object[] nullArray = null;
        Object[] emptyArray = new Object[0];
        Object[] nonEmpty = new Object[] { "a", "b" };

        assertTrue(OptionHelper.isNullOrEmpty(nullArray));
        assertTrue(OptionHelper.isNullOrEmpty(emptyArray));
        assertFalse(OptionHelper.isNullOrEmpty(nonEmpty));

        assertFalse(OptionHelper.isNotEmtpy(nullArray));
        assertFalse(OptionHelper.isNotEmtpy(emptyArray));
        assertTrue(OptionHelper.isNotEmtpy(nonEmpty));
    }

    /* --------------------------------------------------------------
     *  Helper for conditional test execution (used in env test)
     * -------------------------------------------------------------- */
    private static void assumeTrue(String message, boolean condition) {
        if (!condition) {
            throw new org.junit.AssumptionViolatedException(message);
        }
    }
}
