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
import org.junit.Before;
import org.junit.After;

import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class OptionHelperTest {

    /* --------------------------------------------------------------
     * Helper classes – minimal concrete implementations of the library
     * interfaces required for the tests.
     * -------------------------------------------------------------- */

    /** Minimal {@link Context} implementation – only the property‑related
     *  methods are functional; the rest are no‑ops. */
    static class SimpleContext implements Context {
        private final Map<String, String> properties = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return new Object(); }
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

    /** Minimal {@link ContextAware} implementation – records errors for
     *  verification. */
    static class SimpleContextAware implements ContextAware {
        private final List<String> errorMessages = new ArrayList<>();
        private Context context;

        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) { errorMessages.add(msg); }
        @Override public void addError(String msg, Throwable ex) { errorMessages.add(msg + " : " + ex); }

        List<String> getErrorMessages() { return errorMessages; }
    }

    /** Minimal {@link PropertyContainer} implementation backed by a map. */
    static class SimplePropertyContainer implements PropertyContainer {
        private final Map<String, String> map = new HashMap<>();

        void setProperty(String key, String value) { map.put(key, value); }

        @Override public String getProperty(String key) { return map.get(key); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(map); }
    }

    /* --------------------------------------------------------------
     * Test fixtures – simple classes used for the reflection based tests.
     * -------------------------------------------------------------- */

    /** Base class used for “compatible” checks. */
    public static class Base {}

    /** Class that correctly extends {@link Base}. */
    public static class Derived extends Base {}

    /** Unrelated class – used to trigger {@link IncompatibleClassException}. */
    public static class Unrelated {}

    /** Class with a public default constructor. */
    public static class NoArgClass {}

    /** Class with a single‑argument constructor (String). */
    public static class StringCtorClass {
        final String value;
        public StringCtorClass(String value) { this.value = value; }
        public String getValue() { return value; }
    }

    /* --------------------------------------------------------------
     * 1. Tests for the reflection/instantiation helpers
     * -------------------------------------------------------------- */

    @Test
    public void instantiateByClassName_success() throws Exception {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        Object obj = OptionHelper.instantiateByClassName(
                Derived.class.getName(),
                Base.class,
                cl);
        assertTrue(obj instanceof Derived);
    }

    @Test(expected = IncompatibleClassException.class)
    public void instantiateByClassName_incompatibleClass() throws Exception {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        OptionHelper.instantiateByClassName(
                Derived.class.getName(),
                Unrelated.class,
                cl);
    }

    @Test(expected = DynamicClassLoadingException.class)
    public void instantiateByClassName_classNotFound() throws Exception {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        OptionHelper.instantiateByClassName(
                "non.existent.ClassName",
                Object.class,
                cl);
    }

    @Test
    public void instantiateByClassNameAndParameter_success() throws Exception {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        Object obj = OptionHelper.instantiateByClassNameAndParameter(
                StringCtorClass.class.getName(),
                Object.class,
                cl,
                String.class,
                "testValue");
        assertTrue(obj instanceof StringCtorClass);
        assertEquals("testValue", ((StringCtorClass) obj).getValue());
    }

    @Test(expected = NullPointerException.class)
    public void instantiateByClassNameAndParameter_nullClassName() throws Exception {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        OptionHelper.instantiateByClassNameAndParameter(
                null,
                Object.class,
                cl,
                null,
                null);
    }

    @Test(expected = DynamicClassLoadingException.class)
    public void instantiateByClassNameAndParameter_noMatchingCtor() throws Exception {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        // StringCtorClass has a constructor (String) – we ask for (Integer) → mismatch
        OptionHelper.instantiateByClassNameAndParameter(
                StringCtorClass.class.getName(),
                Object.class,
                cl,
                Integer.class,
                42);
    }

    /* --------------------------------------------------------------
     * 2. Tests for variable substitution utilities
     * -------------------------------------------------------------- */

    @Test
    public void substVars_withoutVariables_returnsSameString() throws Exception {
        SimplePropertyContainer pc = new SimplePropertyContainer();
        String input = "plainText";
        String result = OptionHelper.substVars(input, pc);
        assertEquals(input, result);
    }

    @Test
    public void substVars_withVariable_isReplaced() throws Exception {
        SimplePropertyContainer pc = new SimplePropertyContainer();
        pc.setProperty("myVar", "substituted");
        String input = "value=${myVar}";
        String result = OptionHelper.substVars(input, pc);
        assertEquals("value=substituted", result);
    }

    @Test(expected = ScanException.class)
    public void substVars_malformedExpression_throwsScanException() throws Exception {
        SimplePropertyContainer pc = new SimplePropertyContainer();
        // "${" is not a valid variable reference and forces NodeToStringTransformer
        // to throw a ScanException.
        OptionHelper.substVars("${", pc);
    }

    /* --------------------------------------------------------------
     * 3. Tests for property lookup precedence
     * -------------------------------------------------------------- */

    @Test
    public void propertyLookup_precedenceWorks() {
        SimplePropertyContainer pc1 = new SimplePropertyContainer();
        SimplePropertyContainer pc2 = new SimplePropertyContainer();

        pc1.setProperty("key1", "value1");
        pc2.setProperty("key2", "value2");

        // System property will be used for key3
        System.setProperty("key3", "value3");

        assertEquals("value1", OptionHelper.propertyLookup("key1", pc1, pc2));
        assertEquals("value2", OptionHelper.propertyLookup("key2", pc1, pc2));
        assertEquals("value3", OptionHelper.propertyLookup("key3", pc1, pc2));
    }

    /* --------------------------------------------------------------
     * 4. Tests for System property / environment helpers
     * -------------------------------------------------------------- */

    @Test
    public void getSystemProperty_withDefault_returnsDefaultWhenMissing() {
        String missingKey = "optionhelper.test.missing";
        System.clearProperty(missingKey);
        String result = OptionHelper.getSystemProperty(missingKey, "defaultVal");
        assertEquals("defaultVal", result);
    }

    @Test
    public void getSystemProperty_withoutDefault_returnsNullWhenMissing() {
        String missingKey = "optionhelper.test.missing2";
        System.clearProperty(missingKey);
        assertNull(OptionHelper.getSystemProperty(missingKey));
    }

    @Test
    public void setSystemProperty_and_setSystemProperties_work() {
        SimpleContextAware ca = new SimpleContextAware();
        String key = "optionhelper.test.key";
        String value = "someValue";

        // single property
        OptionHelper.setSystemProperty(ca, key, value);
        assertEquals(value, System.getProperty(key));

        // multiple properties
        Properties props = new Properties();
        props.setProperty("opt.key1", "val1");
        props.setProperty("opt.key2", "val2");

        OptionHelper.setSystemProperties(ca, props);
        assertEquals("val1", System.getProperty("opt.key1"));
        assertEquals("val2", System.getProperty("opt.key2"));
    }

    @Test
    public void getSystemProperties_returnsNonNullMap() {
        Properties props = OptionHelper.getSystemProperties();
        assertNotNull(props);
        // The map should contain at least the property we just set
        String testKey = "optionhelper.test.sysprop";
        System.setProperty(testKey, "present");
        assertEquals("present", props.getProperty(testKey));
    }

    /* --------------------------------------------------------------
     * 5. Tests for default‑replacement extraction
     * -------------------------------------------------------------- */

    @Test
    public void extractDefaultReplacement_nullKey() {
        String[] result = OptionHelper.extractDefaultReplacement(null);
        assertNull(result[0]);
        assertNull(result[1]);
    }

    @Test
    public void extractDefaultReplacement_withoutDefault() {
        String key = "simpleKey";
        String[] result = OptionHelper.extractDefaultReplacement(key);
        assertEquals(key, result[0]);
        assertNull(result[1]);
    }

    @Test
    public void extractDefaultReplacement_withDefault() {
        String key = "host:-localhost";
        String[] result = OptionHelper.extractDefaultReplacement(key);
        assertEquals("host", result[0]);
        assertEquals("localhost", result[1]);
    }

    /* --------------------------------------------------------------
     * 6. Tests for boolean conversion utilities
     * -------------------------------------------------------------- */

    @Test
    public void toBoolean_handlesVariousInputs() {
        assertTrue(OptionHelper.toBoolean("true", false));
        assertTrue(OptionHelper.toBoolean(" TRUE ", false));
        assertFalse(OptionHelper.toBoolean("false", true));
        assertFalse(OptionHelper.toBoolean(" FALSE ", true));
        // unrecognised string → default
        assertTrue(OptionHelper.toBoolean("maybe", true));
        assertFalse(OptionHelper.toBoolean("maybe", false));
        // null → default
        assertTrue(OptionHelper.toBoolean(null, true));
        assertFalse(OptionHelper.toBoolean(null, false));
    }

    /* --------------------------------------------------------------
     * 7. Tests for string / array emptiness helpers
     * -------------------------------------------------------------- */

    @Test
    public void isNullOrEmpty_string_variations() {
        assertTrue(OptionHelper.isNullOrEmpty(null));
        assertTrue(OptionHelper.isNullOrEmpty(""));
        assertTrue(OptionHelper.isNullOrEmpty("   "));
        assertFalse(OptionHelper.isNullOrEmpty("x"));
        assertFalse(OptionHelper.isNullOrEmpty("  x  "));
    }

    @Test
    public void isEmpty_isDeprecatedAliasWorks() {
        assertEquals(OptionHelper.isNullOrEmpty(null), OptionHelper.isEmpty(null));
        assertEquals(OptionHelper.isNullOrEmpty("abc"), OptionHelper.isEmpty("abc"));
    }

    @Test
    public void isNullOrEmpty_array_variations() {
        assertTrue(OptionHelper.isNullOrEmpty((Object[]) null));
        assertTrue(OptionHelper.isNullOrEmpty(new Object[0]));
        assertFalse(OptionHelper.isNullOrEmpty(new Object[] { "elem" }));
    }

    @Test
    public void isNotEmtpy_array_variations() {
        assertFalse(OptionHelper.isNotEmtpy(null));
        assertFalse(OptionHelper.isNotEmtpy(new Object[0]));
        assertTrue(OptionHelper.isNotEmtpy(new Object[] { "elem" }));
    }
}
