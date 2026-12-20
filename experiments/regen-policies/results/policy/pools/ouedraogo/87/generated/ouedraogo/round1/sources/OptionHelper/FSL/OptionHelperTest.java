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
import static org.junit.Assert.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;
import java.lang.reflect.Constructor;

/**
 * Comprehensive JUnit‑4 test suite for {@link OptionHelper}.
 *
 * The test creates tiny concrete implementations of the various Logback
 * interfaces (Context, PropertyContainer, ContextAware) because the
 * instructions forbid the use of mocking frameworks.
 */
public class OptionHelperTest {

    /* --------------------------------------------------------------
     *  Helper concrete implementations
     * -------------------------------------------------------------- */

    /** Minimal {@link PropertyContainer} implementation backed by a map. */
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
            return new HashMap<>(map);
        }
    }

    /** Minimal {@link Context} implementation – most methods are no‑ops. */
    private static class SimpleContext implements Context {
        private final SimplePropertyContainer pc = new SimplePropertyContainer();

        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return this; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}

        // PropertyContainer delegation
        @Override public void addSubstitutionProperty(String key, String value) { pc.addSubstitutionProperty(key, value); }
        @Override public String getProperty(String key) { return pc.getProperty(key); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return pc.getCopyOfPropertyMap(); }

        // Remaining Context methods – simple stubs
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public void putProperty(String key, String value) { pc.addSubstitutionProperty(key, value); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Minimal {@link ContextAware} implementation that records error messages. */
    private static class SimpleContextAware implements ContextAware {
        private final List<String> errorMessages = new ArrayList<>();

        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) { errorMessages.add(msg); }
        @Override public void addError(String msg, Throwable ex) { errorMessages.add(msg + " : " + ex.getMessage()); }

        public List<String> getErrorMessages() { return errorMessages; }
    }

    /* --------------------------------------------------------------
     *  Test data classes used for instantiate* tests
     * -------------------------------------------------------------- */

    /** Super‑type used for type compatibility checks. */
    public static class SuperType {}

    /** Simple class that extends {@link SuperType} and has a default constructor. */
    public static class SimpleImpl extends SuperType {}

    /** Class with a single‑arg constructor (String). */
    public static class StringCtor extends SuperType {
        final String payload;
        public StringCtor(String payload) { this.payload = payload; }
    }

    /* --------------------------------------------------------------
     *  Tests for instantiateByClassName / instantiateByClassNameAndParameter
     * -------------------------------------------------------------- */

    @Test
    public void testInstantiateByClassName_success() throws Exception {
        ClassLoader cl = OptionHelperTest.class.getClassLoader();
        Object o = OptionHelper.instantiateByClassName(
                SimpleImpl.class.getName(),
                SuperType.class,
                cl);
        assertTrue(o instanceof SimpleImpl);
    }

    @Test
    public void testInstantiateByClassNameAndParameter_success() throws Exception {
        ClassLoader cl = OptionHelperTest.class.getClassLoader();
        Object o = OptionHelper.instantiateByClassNameAndParameter(
                StringCtor.class.getName(),
                SuperType.class,
                cl,
                String.class,
                "hello");
        assertTrue(o instanceof StringCtor);
        assertEquals("hello", ((StringCtor) o).payload);
    }

    @Test(expected = NullPointerException.class)
    public void testInstantiateByClassName_nullClassName() throws Exception {
        OptionHelper.instantiateByClassName(null, SuperType.class, OptionHelperTest.class.getClassLoader());
    }

    @Test
    public void testInstantiateByClassName_incompatibleClass() {
        try {
            OptionHelper.instantiateByClassName(
                    SimpleImpl.class.getName(),
                    List.class, // List is not a super‑type of SimpleImpl
                    OptionHelperTest.class.getClassLoader());
            fail("Expected IncompatibleClassException");
        } catch (IncompatibleClassException ice) {
            // expected
        } catch (Exception e) {
            fail("Unexpected exception: " + e);
        }
    }

    @Test
    public void testInstantiateByClassName_classNotFound() {
        try {
            OptionHelper.instantiateByClassName(
                    "non.existent.ClassName",
                    SuperType.class,
                    OptionHelperTest.class.getClassLoader());
            fail("Expected DynamicClassLoadingException");
        } catch (DynamicClassLoadingException dcle) {
            // expected
        } catch (Exception e) {
            fail("Unexpected exception: " + e);
        }
    }

    /* --------------------------------------------------------------
     *  Tests for variable substitution (substVars)
     * -------------------------------------------------------------- */

    @Test
    public void testSubstVars_simpleReplacement() throws Exception {
        SimplePropertyContainer pc0 = new SimplePropertyContainer();
        pc0.addSubstitutionProperty("name", "Logback");
        String input = "Welcome ${name}";
        String result = OptionHelper.substVars(input, pc0);
        assertEquals("Welcome Logback", result);
    }

    @Test
    public void testSubstVars_multipleContainers() throws Exception {
        SimplePropertyContainer pc0 = new SimplePropertyContainer(); // first container – empty
        SimplePropertyContainer pc1 = new SimplePropertyContainer();
        pc1.addSubstitutionProperty("host", "localhost");
        String input = "http://${host}:8080";
        String result = OptionHelper.substVars(input, pc0, pc1);
        assertEquals("http://localhost:8080", result);
    }

    @Test(expected = ScanException.class)
    public void testSubstVars_invalidSyntaxThrowsScanException() throws Exception {
        // NodeToStringTransformer throws ScanException for malformed ${...} (e.g. missing '}')
        SimplePropertyContainer pc = new SimplePropertyContainer();
        OptionHelper.substVars("bad ${var", pc);
    }

    /* --------------------------------------------------------------
     *  Tests for propertyLookup
     * -------------------------------------------------------------- */

    @Test
    public void testPropertyLookup_usesFirstContainer() {
        SimplePropertyContainer pc1 = new SimplePropertyContainer();
        SimplePropertyContainer pc2 = new SimplePropertyContainer();
        pc1.addSubstitutionProperty("key", "value1");
        pc2.addSubstitutionProperty("key", "value2");
        String result = OptionHelper.propertyLookup("key", pc1, pc2);
        assertEquals("value1", result);
    }

    @Test
    public void testPropertyLookup_fallsBackToSecondContainer() {
        SimplePropertyContainer pc1 = new SimplePropertyContainer();
        SimplePropertyContainer pc2 = new SimplePropertyContainer();
        pc2.addSubstitutionProperty("key", "value2");
        String result = OptionHelper.propertyLookup("key", pc1, pc2);
        assertEquals("value2", result);
    }

    @Test
    public void testPropertyLookup_fallsBackToSystemProperty() {
        final String sysKey = "OptionHelperTest.sysProp";
        final String sysValue = "systemValue";
        System.setProperty(sysKey, sysValue);
        SimplePropertyContainer pc1 = new SimplePropertyContainer();
        SimplePropertyContainer pc2 = new SimplePropertyContainer();
        String result = OptionHelper.propertyLookup(sysKey, pc1, pc2);
        assertEquals(sysValue, result);
        System.clearProperty(sysKey);
    }

    @Test
    public void testPropertyLookup_fallsBackToEnv() {
        // Use an environment variable that is almost certainly present on any OS.
        String envKey = "PATH";
        String envValue = System.getenv(envKey);
        assumeTrue("PATH env variable must exist for this test", envValue != null && !envValue.isEmpty());
        SimplePropertyContainer pc1 = new SimplePropertyContainer();
        SimplePropertyContainer pc2 = new SimplePropertyContainer();
        String result = OptionHelper.propertyLookup(envKey, pc1, pc2);
        assertEquals(envValue, result);
    }

    /* --------------------------------------------------------------
     *  Tests for system property / env helpers
     * -------------------------------------------------------------- */

    @Test
    public void testGetSystemProperty_existing() {
        final String key = "OptionHelperTest.tmpProp";
        final String value = "tmpValue";
        System.setProperty(key, value);
        assertEquals(value, OptionHelper.getSystemProperty(key));
        System.clearProperty(key);
    }

    @Test
    public void testGetSystemProperty_withDefault() {
        final String key = "OptionHelperTest.missingProp";
        final String def = "defaultVal";
        System.clearProperty(key);
        assertEquals(def, OptionHelper.getSystemProperty(key, def));
    }

    @Test
    public void testGetEnv_existing() {
        // "HOME" is usually defined on Unix/macOS; on Windows "USERPROFILE" is typical.
        String key = System.getProperty("os.name").toLowerCase().contains("win") ? "USERPROFILE" : "HOME";
        String env = OptionHelper.getEnv(key);
        assertNotNull("Environment variable should be present", env);
    }

    @Test
    public void testSetSystemProperty_and_setSystemProperties() {
        SimpleContextAware ca = new SimpleContextAware();

        // single property
        OptionHelper.setSystemProperty(ca, "OptionHelperTest.single", "one");
        assertEquals("one", System.getProperty("OptionHelperTest.single"));
        System.clearProperty("OptionHelperTest.single");

        // batch version
        Properties batch = new Properties();
        batch.setProperty("OptionHelperTest.batch1", "v1");
        batch.setProperty("OptionHelperTest.batch2", "v2");
        OptionHelper.setSystemProperties(ca, batch);
        assertEquals("v1", System.getProperty("OptionHelperTest.batch1"));
        assertEquals("v2", System.getProperty("OptionHelperTest.batch2"));
        System.clearProperty("OptionHelperTest.batch1");
        System.clearProperty("OptionHelperTest.batch2");
    }

    @Test
    public void testGetSystemProperties_returnsLiveProperties() {
        Properties props = OptionHelper.getSystemProperties();
        // Changing the returned object should affect System properties (they are the same instance)
        String key = "OptionHelperTest.liveTest";
        props.setProperty(key, "live");
        assertEquals("live", System.getProperty(key));
        System.clearProperty(key);
    }

    /* --------------------------------------------------------------
     *  Tests for extractDefaultReplacement
     * -------------------------------------------------------------- */

    @Test
    public void testExtractDefaultReplacement_nullKey() {
        String[] result = OptionHelper.extractDefaultReplacement(null);
        assertNull(result[0]);
        assertNull(result[1]);
    }

    @Test
    public void testExtractDefaultReplacement_noDefault() {
        String key = "plainKey";
        String[] result = OptionHelper.extractDefaultReplacement(key);
        assertEquals(key, result[0]);
        assertNull(result[1]);
    }

    @Test
    public void testExtractDefaultReplacement_withDefault() {
        String key = "myKey:-defaultValue";
        String[] result = OptionHelper.extractDefaultReplacement(key);
        assertEquals("myKey", result[0]);
        assertEquals("defaultValue", result[1]);
    }

    /* --------------------------------------------------------------
     *  Tests for toBoolean
     * -------------------------------------------------------------- */

    @Test
    public void testToBoolean_trueValues() {
        assertTrue(OptionHelper.toBoolean("true", false));
        assertTrue(OptionHelper.toBoolean("TRUE", false));
        assertTrue(OptionHelper.toBoolean("  true  ", false));
    }

    @Test
    public void testToBoolean_falseValues() {
        assertFalse(OptionHelper.toBoolean("false", true));
        assertFalse(OptionHelper.toBoolean("FALSE", true));
        assertFalse(OptionHelper.toBoolean("\tfalse\n", true));
    }

    @Test
    public void testToBoolean_invalidOrNull() {
        assertTrue(OptionHelper.toBoolean("notABool", true));
        assertFalse(OptionHelper.toBoolean("notABool", false));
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
    public void testIsNullOrEmpty_variants() {
        assertTrue(OptionHelper.isNullOrEmpty(null));
        assertTrue(OptionHelper.isNullOrEmpty(""));
        assertTrue(OptionHelper.isNullOrEmpty("   "));
        assertFalse(OptionHelper.isNullOrEmpty("a"));
    }

    @Test
    public void testIsNullOrEmptyOrAllSpaces_variants() {
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces(null));
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces("   "));
        assertFalse(OptionHelper.isNullOrEmptyOrAllSpaces("b"));
    }

    /* --------------------------------------------------------------
     *  Tests for array utilities
     * -------------------------------------------------------------- */

    @Test
    public void testIsNullOrEmpty_array() {
        assertTrue(OptionHelper.isNullOrEmpty((Object[]) null));
        assertTrue(OptionHelper.isNullOrEmpty(new Object[0]));
        assertFalse(OptionHelper.isNullOrEmpty(new Object[] { "elem" }));
    }

    @Test
    public void testIsNotEmtpy_array() {
        assertFalse(OptionHelper.isNotEmtpy((Object[]) null));
        assertFalse(OptionHelper.isNotEmtpy(new Object[0]));
        assertTrue(OptionHelper.isNotEmtpy(new Object[] { 1, 2 }));
    }
}
