package ch.qos.logback.core.util;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.subst.NodeToStringTransformer;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import static org.junit.Assert.*;

public class OptionHelperTest {

    /* --------------------------------------------------------------
     *  Helper concrete implementations for the various Logback interfaces
     * -------------------------------------------------------------- */

    /** Minimal {@link PropertyContainer} implementation backed by a Map. */
    private static class SimplePropertyContainer implements PropertyContainer {
        private final Map<String, String> map = new HashMap<>();

        @Override
        public void addSubstitutionProperty(String key, String value) {
            map.put(key, value);
        }

        @Override
        public String getProperty(String key) {
            return map.get(key);
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return Collections.unmodifiableMap(map);
        }
    }

    /** Minimal {@link ContextAware} implementation that records the last error message. */
    private static class SimpleContextAware implements ContextAware {
        private String lastErrorMessage = null;
        private Throwable lastErrorCause = null;
        private Context context;

        @Override public void setContext(Context ctx) { this.context = ctx; }
        @Override public Context getContext() { return context; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) { this.lastErrorMessage = msg; }
        @Override public void addError(String msg, Throwable ex) {
            this.lastErrorMessage = msg;
            this.lastErrorCause = ex;
        }

        public String getLastErrorMessage() { return lastErrorMessage; }
        public Throwable getLastErrorCause() { return lastErrorCause; }
    }

    /** Minimal {@link Context} implementation – only the methods needed for the tests. */
    private static class SimpleContext implements Context {
        private final SimplePropertyContainer propertyContainer = new SimplePropertyContainer();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return propertyContainer.getProperty(key); }
        @Override public void putProperty(String key, String value) { propertyContainer.addSubstitutionProperty(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return propertyContainer.getCopyOfPropertyMap(); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return null; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /* --------------------------------------------------------------
     *  Classes used for instantiateByClassName tests
     * -------------------------------------------------------------- */

    /** Simple class with a no‑arg constructor. */
    public static class DummySuperClass {}

    /** Class that extends DummySuperClass and has a default constructor. */
    public static class Dummy extends DummySuperClass {}

    /** Class that extends DummySuperClass and has a constructor that takes a String. */
    public static class DummyWithParam extends DummySuperClass {
        public final String received;
        public DummyWithParam(String param) { this.received = param; }
    }

    /* --------------------------------------------------------------
     *  Tests for instantiateByClassName / instantiateByClassNameAndParameter
     * -------------------------------------------------------------- */

    @Test
    public void testInstantiateByClassName_success() throws Exception {
        Object obj = OptionHelper.instantiateByClassName(
                Dummy.class.getName(),
                DummySuperClass.class,
                Thread.currentThread().getContextClassLoader()
        );
        assertTrue(obj instanceof Dummy);
    }

    @Test(expected = NullPointerException.class)
    public void testInstantiateByClassName_nullClassName() throws Exception {
        OptionHelper.instantiateByClassName(null, DummySuperClass.class,
                Thread.currentThread().getContextClassLoader());
    }

    @Test(expected = IncompatibleClassException.class)
    public void testInstantiateByClassName_incompatibleSuperClass() throws Exception {
        // java.lang.String does NOT extend DummySuperClass
        OptionHelper.instantiateByClassName(
                String.class.getName(),
                DummySuperClass.class,
                Thread.currentThread().getContextClassLoader()
        );
    }

    @Test
    public void testInstantiateByClassNameAndParameter_success() throws Exception {
        String param = "hello";
        Object obj = OptionHelper.instantiateByClassNameAndParameter(
                DummyWithParam.class.getName(),
                DummySuperClass.class,
                Thread.currentThread().getContextClassLoader(),
                String.class,
                param
        );
        assertTrue(obj instanceof DummyWithParam);
        assertEquals(param, ((DummyWithParam) obj).received);
    }

    @Test(expected = DynamicClassLoadingException.class)
    public void testInstantiateByClassName_classNotFound() throws Exception {
        OptionHelper.instantiateByClassName(
                "non.existing.ClassName",
                Object.class,
                Thread.currentThread().getContextClassLoader()
        );
    }

    /* --------------------------------------------------------------
     *  Tests for substVars (variable substitution)
     * -------------------------------------------------------------- */

    @Test
    public void testSubstVars_simpleVariable() throws Exception {
        SimplePropertyContainer pc = new SimplePropertyContainer();
        pc.addSubstitutionProperty("user", "alice");

        String result = OptionHelper.substVars("Hello ${user}!", pc);
        assertEquals("Hello alice!", result);
    }

    @Test
    public void testSubstVars_withDefaultWhenMissing() throws Exception {
        SimplePropertyContainer pc = new SimplePropertyContainer(); // empty
        String result = OptionHelper.substVars("Value is ${missing:-default}", pc);
        assertEquals("Value is default", result);
    }

    @Test
    public void testSubstVars_multipleContainers() throws Exception {
        SimplePropertyContainer pc0 = new SimplePropertyContainer();
        SimplePropertyContainer pc1 = new SimplePropertyContainer();
        pc0.addSubstitutionProperty("first", "1st");
        pc1.addSubstitutionProperty("second", "2nd");

        String input = "${first}-${second}-${third:-fallback}";
        String result = OptionHelper.substVars(input, pc0, pc1);
        assertEquals("1st-2nd-fallback", result);
    }

    /* --------------------------------------------------------------
     *  Tests for propertyLookup
     * -------------------------------------------------------------- */

    @Test
    public void testPropertyLookup_findsInFirstContainer() {
        SimplePropertyContainer pc1 = new SimplePropertyContainer();
        SimplePropertyContainer pc2 = new SimplePropertyContainer();
        pc1.addSubstitutionProperty("key", "value1");
        pc2.addSubstitutionProperty("key", "value2");

        assertEquals("value1", OptionHelper.propertyLookup("key", pc1, pc2));
    }

    @Test
    public void testPropertyLookup_fallsBackToSecondContainer() {
        SimplePropertyContainer pc1 = new SimplePropertyContainer();
        SimplePropertyContainer pc2 = new SimplePropertyContainer();
        pc2.addSubstitutionProperty("key", "value2");

        assertEquals("value2", OptionHelper.propertyLookup("key", pc1, pc2));
    }

    @Test
    public void testPropertyLookup_fallsBackToSystemProperty() {
        SimplePropertyContainer pc1 = new SimplePropertyContainer();
        String sysKey = "optionhelper.test.sysprop";
        String sysVal = "sysValue";

        // set a temporary system property
        String old = System.getProperty(sysKey);
        System.setProperty(sysKey, sysVal);
        try {
            assertEquals(sysVal, OptionHelper.propertyLookup(sysKey, pc1, null));
        } finally {
            // restore original value
            if (old != null) {
                System.setProperty(sysKey, old);
            } else {
                System.clearProperty(sysKey);
            }
        }
    }

    /* --------------------------------------------------------------
     *  Tests for getSystemProperty (both overloads)
     * -------------------------------------------------------------- */

    @Test
    public void testGetSystemProperty_withDefault() {
        String key = "optionhelper.test.withDefault";
        String old = System.getProperty(key);
        System.setProperty(key, "present");
        try {
            assertEquals("present", OptionHelper.getSystemProperty(key, "default"));
            System.clearProperty(key);
            assertEquals("default", OptionHelper.getSystemProperty(key, "default"));
        } finally {
            if (old != null) {
                System.setProperty(key, old);
            } else {
                System.clearProperty(key);
            }
        }
    }

    @Test
    public void testGetSystemProperty_noDefault() {
        String key = "optionhelper.test.noDefault";
        String old = System.getProperty(key);
        System.setProperty(key, "value");
        try {
            assertEquals("value", OptionHelper.getSystemProperty(key));
            System.clearProperty(key);
            assertNull(OptionHelper.getSystemProperty(key));
        } finally {
            if (old != null) {
                System.setProperty(key, old);
            } else {
                System.clearProperty(key);
            }
        }
    }

    /* --------------------------------------------------------------
     *  Tests for setSystemProperties / setSystemProperty
     * -------------------------------------------------------------- */

    @Test
    public void testSetSystemProperty_successful() {
        SimpleContextAware ca = new SimpleContextAware();
        String key = "optionhelper.test.setprop";
        String value = "someValue";

        // Ensure the property is not set before the call
        System.clearProperty(key);
        try {
            OptionHelper.setSystemProperty(ca, key, value);
            assertEquals(value, System.getProperty(key));
            assertNull(ca.getLastErrorMessage()); // no error should be recorded
        } finally {
            System.clearProperty(key);
        }
    }

    @Test
    public void testSetSystemProperties_bulk() {
        SimpleContextAware ca = new SimpleContextAware();
        Properties props = new Properties();
        props.setProperty("bulk.key1", "v1");
        props.setProperty("bulk.key2", "v2");

        // Clean up any leftovers
        System.clearProperty("bulk.key1");
        System.clearProperty("bulk.key2");
        try {
            OptionHelper.setSystemProperties(ca, props);
            assertEquals("v1", System.getProperty("bulk.key1"));
            assertEquals("v2", System.getProperty("bulk.key2"));
            assertNull(ca.getLastErrorMessage());
        } finally {
            System.clearProperty("bulk.key1");
            System.clearProperty("bulk.key2");
        }
    }

    /* --------------------------------------------------------------
     *  Tests for getSystemProperties
     * -------------------------------------------------------------- */

    @Test
    public void testGetSystemProperties_notNull() {
        Properties sysProps = OptionHelper.getSystemProperties();
        assertNotNull(sysProps);
        // The property set in the JVM should be present
        assertEquals(System.getProperty("java.version"), sysProps.getProperty("java.version"));
    }

    /* --------------------------------------------------------------
     *  Tests for extractDefaultReplacement
     * -------------------------------------------------------------- */

    @Test
    public void testExtractDefaultReplacement_noDefault() {
        String[] result = OptionHelper.extractDefaultReplacement("simpleKey");
        assertEquals("simpleKey", result[0]);
        assertNull(result[1]);
    }

    @Test
    public void testExtractDefaultReplacement_withDefault() {
        String[] result = OptionHelper.extractDefaultReplacement("key:-defaultValue");
        assertEquals("key", result[0]);
        assertEquals("defaultValue", result[1]);
    }

    @Test
    public void testExtractDefaultReplacement_nullKey() {
        String[] result = OptionHelper.extractDefaultReplacement(null);
        assertNull(result[0]);
        assertNull(result[1]);
    }

    /* --------------------------------------------------------------
     *  Tests for toBoolean
     * -------------------------------------------------------------- */

    @Test
    public void testToBoolean_trueValues() {
        assertTrue(OptionHelper.toBoolean("true", false));
        assertTrue(OptionHelper.toBoolean(" TRUE ", false));
        assertTrue(OptionHelper.toBoolean("TrUe", false));
    }

    @Test
    public void testToBoolean_falseValues() {
        assertFalse(OptionHelper.toBoolean("false", true));
        assertFalse(OptionHelper.toBoolean(" FALSE ", true));
        assertFalse(OptionHelper.toBoolean("FaLsE", true));
    }

    @Test
    public void testToBoolean_unrecognisedFallsBackToDefault() {
        assertTrue(OptionHelper.toBoolean("yes", true));
        assertFalse(OptionHelper.toBoolean("no", false));
        assertTrue(OptionHelper.toBoolean(null, true));
        assertFalse(OptionHelper.toBoolean(null, false));
    }

    /* --------------------------------------------------------------
     *  Tests for isEmpty / isNullOrEmpty / isNullOrEmptyOrAllSpaces
     * -------------------------------------------------------------- */

    @Test
    public void testIsEmpty_variants() {
        assertTrue(OptionHelper.isEmpty(null));
        assertTrue(OptionHelper.isEmpty(""));
        assertTrue(OptionHelper.isEmpty("   "));
        assertFalse(OptionHelper.isEmpty("x"));
        assertFalse(OptionHelper.isEmpty(" x "));
    }

    @Test
    public void testIsNullOrEmptyAndAllSpaces() {
        assertTrue(OptionHelper.isNullOrEmpty(null));
        assertTrue(OptionHelper.isNullOrEmpty(""));
        assertTrue(OptionHelper.isNullOrEmpty("   "));
        assertFalse(OptionHelper.isNullOrEmpty("a"));
        assertFalse(OptionHelper.isNullOrEmpty(" a "));
    }

    @Test
    public void testIsNullOrEmptyOrAllSpaces() {
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces(null));
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces(""));
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces("   "));
        assertFalse(OptionHelper.isNullOrEmptyOrAllSpaces("b"));
    }

    /* --------------------------------------------------------------
     *  Tests for array helpers isNullOrEmpty(Object[]) and isNotEmtpy
     * -------------------------------------------------------------- */

    @Test
    public void testArrayHelpers() {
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
     *  Tests for getEnv – limited to the normal (non‑exception) path
     * -------------------------------------------------------------- */

    @Test
    public void testGetEnv_existingVariable() {
        // Most JVMs have the "PATH" environment variable; we just verify that the call does not throw
        String env = OptionHelper.getEnv("PATH");
        // The value may be null on exotic platforms, but the method must return null rather than throwing
        // So we simply assert that the call completes.
        assertTrue(env == null || env.length() > 0);
    }
}
