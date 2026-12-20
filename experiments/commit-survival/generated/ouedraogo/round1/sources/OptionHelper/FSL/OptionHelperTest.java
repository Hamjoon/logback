package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.subst.NodeToStringTransformer;
import org.junit.Test;
import org.junit.After;
import org.junit.Before;

import java.util.Properties;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class OptionHelperTest {

    /** Simple implementation of {@link PropertyContainer} used in the tests. */
    private static class SimplePropertyContainer implements PropertyContainer {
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

    /** Simple implementation of {@link ContextAware} used to capture error messages. */
    private static class SimpleContextAware implements ContextAware {
        private final StringBuilder errors = new StringBuilder();

        @Override public void setContext(ch.qos.logback.core.Context context) {}
        @Override public ch.qos.logback.core.Context getContext() { return null; }
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) { errors.append(msg).append('\n'); }
        @Override public void addError(String msg, Throwable ex) { errors.append(msg).append(": ").append(ex).append('\n'); }

        String getErrors() {
            return errors.toString();
        }
    }

    /** Helper classes for instantiate tests. */
    public static class SuperClass {}
    public static class SubClass extends SuperClass {
        public SubClass() {}
        public SubClass(String s) {}
    }

    private static final String TEST_KEY = "OptionHelperTest.key";
    private static final String TEST_VALUE = "OptionHelperTest.value";

    @Before
    public void setUp() {
        // Ensure the test property is not left over from previous runs
        System.clearProperty(TEST_KEY);
    }

    @After
    public void tearDown() {
        System.clearProperty(TEST_KEY);
    }

    /* ------------------------------------------------- */
    /*  instantiateByClassName (no‑arg)                 */
    /* ------------------------------------------------- */
    @Test
    public void testInstantiateByClassName_success() throws Exception {
        Object obj = OptionHelper.instantiateByClassName(
                SubClass.class.getName(),
                SuperClass.class,
                this.getClass().getClassLoader());

        assertNotNull(obj);
        assertTrue(obj instanceof SubClass);
    }

    @Test(expected = IncompatibleClassException.class)
    public void testInstantiateByClassName_incompatibleClass() throws Exception {
        // java.lang.String is not assignable to SuperClass
        OptionHelper.instantiateByClassName(
                String.class.getName(),
                SuperClass.class,
                this.getClass().getClassLoader());
    }

    @Test(expected = DynamicClassLoadingException.class)
    public void testInstantiateByClassName_classNotFound() throws Exception {
        OptionHelper.instantiateByClassName(
                "non.existent.ClassName",
                SuperClass.class,
                this.getClass().getClassLoader());
    }

    /* ------------------------------------------------- */
    /*  instantiateByClassNameAndParameter (one‑arg)    */
    /* ------------------------------------------------- */
    @Test
    public void testInstantiateByClassNameAndParameter_success() throws Exception {
        Object obj = OptionHelper.instantiateByClassNameAndParameter(
                SubClass.class.getName(),
                SuperClass.class,
                this.getClass().getClassLoader(),
                String.class,
                "dummy");

        assertNotNull(obj);
        assertTrue(obj instanceof SubClass);
    }

    @Test(expected = DynamicClassLoadingException.class)
    public void testInstantiateByClassNameAndParameter_noMatchingCtor() throws Exception {
        // SubClass has a ctor(String) but we ask for Integer – should fail with
        // NoSuchMethodException which is wrapped into DynamicClassLoadingException
        OptionHelper.instantiateByClassNameAndParameter(
                SubClass.class.getName(),
                SuperClass.class,
                this.getClass().getClassLoader(),
                Integer.class,
                123);
    }

    /* ------------------------------------------------- */
    /*  extractDefaultReplacement                        */
    /* ------------------------------------------------- */
    @Test
    public void testExtractDefaultReplacement_nullKey() {
        String[] result = OptionHelper.extractDefaultReplacement(null);
        assertNull(result[0]);
        assertNull(result[1]);
    }

    @Test
    public void testExtractDefaultReplacement_noDefault() {
        String[] result = OptionHelper.extractDefaultReplacement("myKey");
        assertEquals("myKey", result[0]);
        assertNull(result[1]);
    }

    @Test
    public void testExtractDefaultReplacement_withDefault() {
        String[] result = OptionHelper.extractDefaultReplacement("myKey:-defaultValue");
        assertEquals("myKey", result[0]);
        assertEquals("defaultValue", result[1]);
    }

    @Test
    public void testExtractDefaultReplacement_multipleDelimiters() {
        String[] result = OptionHelper.extractDefaultReplacement("a:-b:-c");
        // Only the first ":-" is treated as delimiter
        assertEquals("a", result[0]);
        assertEquals("b:-c", result[1]);
    }

    /* ------------------------------------------------- */
    /*  toBoolean                                         */
    /* ------------------------------------------------- */
    @Test
    public void testToBoolean_trueVariants() {
        assertTrue(OptionHelper.toBoolean("true", false));
        assertTrue(OptionHelper.toBoolean("  TRUE  ", false));
        assertTrue(OptionHelper.toBoolean("TrUe", false));
    }

    @Test
    public void testToBoolean_falseVariants() {
        assertFalse(OptionHelper.toBoolean("false", true));
        assertFalse(OptionHelper.toBoolean("  FALSE  ", true));
        assertFalse(OptionHelper.toBoolean("FaLsE", true));
    }

    @Test
    public void testToBoolean_unrecognisedFallsBackToDefault() {
        assertTrue(OptionHelper.toBoolean("yes", true));
        assertFalse(OptionHelper.toBoolean("no", false));
        assertTrue(OptionHelper.toBoolean("   ", true));
        assertFalse(OptionHelper.toBoolean(null, false));
    }

    /* ------------------------------------------------- */
    /*  isNullOrEmpty (String)                           */
    /* ------------------------------------------------- */
    @Test
    public void testIsNullOrEmpty_string_cases() {
        assertTrue(OptionHelper.isNullOrEmpty(null));
        assertTrue(OptionHelper.isNullOrEmpty(""));
        assertTrue(OptionHelper.isNullOrEmpty("   "));
        assertFalse(OptionHelper.isNullOrEmpty("x"));
        assertFalse(OptionHelper.isNullOrEmpty(" x "));
    }

    /* ------------------------------------------------- */
    /*  isNullOrEmpty / isNotEmtpy (Object[])            */
    /* ------------------------------------------------- */
    @Test
    public void testIsNullOrEmpty_array_cases() {
        assertTrue(OptionHelper.isNullOrEmpty((Object[]) null));
        assertTrue(OptionHelper.isNullOrEmpty(new Object[0]));
        assertFalse(OptionHelper.isNullOrEmpty(new Object[] { "a" }));
    }

    @Test
    public void testIsNotEmtpy_array_cases() {
        assertFalse(OptionHelper.isNotEmtpy((Object[]) null));
        assertFalse(OptionHelper.isNotEmtpy(new Object[0]));
        assertTrue(OptionHelper.isNotEmtpy(new Object[] { "a", "b" }));
    }

    /* ------------------------------------------------- */
    /*  getSystemProperty & getSystemProperties          */
    /* ------------------------------------------------- */
    @Test
    public void testGetSystemProperty_withDefault() {
        System.setProperty(TEST_KEY, TEST_VALUE);
        assertEquals(TEST_VALUE, OptionHelper.getSystemProperty(TEST_KEY, "default"));
        System.clearProperty(TEST_KEY);
        assertEquals("default", OptionHelper.getSystemProperty(TEST_KEY, "default"));
    }

    @Test
    public void testGetSystemProperty_withoutDefault() {
        System.setProperty(TEST_KEY, TEST_VALUE);
        assertEquals(TEST_VALUE, OptionHelper.getSystemProperty(TEST_KEY));
        System.clearProperty(TEST_KEY);
        assertNull(OptionHelper.getSystemProperty(TEST_KEY));
    }

    @Test
    public void testGetSystemProperties_notNull() {
        Properties props = OptionHelper.getSystemProperties();
        assertNotNull(props);
        // The property we just set should be present
        System.setProperty(TEST_KEY, TEST_VALUE);
        assertEquals(TEST_VALUE, props.getProperty(TEST_KEY));
        System.clearProperty(TEST_KEY);
    }

    /* ------------------------------------------------- */
    /*  getEnv                                            */
    /* ------------------------------------------------- */
    @Test
    public void testGetEnv_nonExistingKey() {
        // The key is very unlikely to exist in the environment
        String value = OptionHelper.getEnv("THIS_ENV_VAR_SHOULD_NOT_EXIST_12345");
        assertNull(value);
    }

    /* ------------------------------------------------- */
    /*  propertyLookup                                    */
    /* ------------------------------------------------- */
    @Test
    public void testPropertyLookup_precedence() {
        SimplePropertyContainer pc1 = new SimplePropertyContainer();
        SimplePropertyContainer pc2 = new SimplePropertyContainer();

        pc1.set("key1", "value1");
        pc2.set("key2", "value2");

        // key1 found in pc1
        assertEquals("value1", OptionHelper.propertyLookup("key1", pc1, pc2));

        // key2 not in pc1 but in pc2
        assertEquals("value2", OptionHelper.propertyLookup("key2", pc1, pc2));

        // key3 not in either container – fallback to system property / env
        System.setProperty("key3", "sysValue");
        assertEquals("sysValue", OptionHelper.propertyLookup("key3", pc1, pc2));
        System.clearProperty("key3");
    }

    /* ------------------------------------------------- */
    /*  setSystemProperty / setSystemProperties          */
    /* ------------------------------------------------- */
    @Test
    public void testSetSystemProperty_success() {
        SimpleContextAware ca = new SimpleContextAware();
        OptionHelper.setSystemProperty(ca, TEST_KEY, TEST_VALUE);
        assertEquals(TEST_VALUE, System.getProperty(TEST_KEY));
        assertEquals("", ca.getErrors()); // no errors recorded
        System.clearProperty(TEST_KEY);
    }

    @Test
    public void testSetSystemProperties_multiple() {
        SimpleContextAware ca = new SimpleContextAware();
        Properties props = new Properties();
        props.setProperty("a", "1");
        props.setProperty("b", "2");

        OptionHelper.setSystemProperties(ca, props);
        assertEquals("1", System.getProperty("a"));
        assertEquals("2", System.getProperty("b"));
        assertEquals("", ca.getErrors());

        System.clearProperty("a");
        System.clearProperty("b");
    }

    /* ------------------------------------------------- */
    /*  substVars (via NodeToStringTransformer)          */
    /* ------------------------------------------------- */
    @Test
    public void testSubstVars_simpleReplacement() throws Exception {
        SimplePropertyContainer pc = new SimplePropertyContainer();
        pc.set("var", "VALUE");

        String input = "prefix-${var}-suffix";
        String expected = "prefix-VALUE-suffix";

        String result = OptionHelper.substVars(input, pc);
        assertEquals(expected, result);
    }

    @Test
    public void testSubstVars_missingVariableLeavesPlaceholder() throws Exception {
        SimplePropertyContainer pc = new SimplePropertyContainer(); // empty

        String input = "a-${missing}-b";
        // NodeToStringTransformer leaves the placeholder unchanged when it cannot resolve it
        String result = OptionHelper.substVars(input, pc);
        assertEquals(input, result);
    }

    @Test(expected = ScanException.class)
    public void testSubstVars_malformedExpressionThrows() throws Exception {
        SimplePropertyContainer pc = new SimplePropertyContainer();
        // malformed: missing closing brace
        String input = "bad-${var";
        OptionHelper.substVars(input, pc);
    }

    /* ------------------------------------------------- */
    /*  Additional sanity check for deprecated isEmpty */
    /* ------------------------------------------------- */
    @Test
    public void testIsEmpty_deprecatedMethod() {
        assertTrue(OptionHelper.isEmpty(null));
        assertTrue(OptionHelper.isEmpty(""));
        assertFalse(OptionHelper.isEmpty("x"));
    }
}
