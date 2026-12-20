package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.subst.NodeToStringTransformer;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import static org.junit.Assert.*;

public class OptionHelperTest {

    /* --------------------------------------------------------------------- */
    /* Helper concrete implementations for the library interfaces            */
    /* --------------------------------------------------------------------- */

    /** Simple {@link PropertyContainer} backed by a map. */
    private static class SimplePropertyContainer implements PropertyContainer {
        private final Map<String, String> map = new HashMap<>();

        void put(String key, String value) {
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

    /** Minimal {@link ContextAware} that records error messages. */
    private static class SimpleContextAware implements ContextAware {
        private final List<String> errors = new ArrayList<>();
        private Context context;

        List<String> getErrors() {
            return errors;
        }

        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) { errors.add(msg); }
        @Override public void addError(String msg, Throwable ex) { errors.add(msg + " : " + ex); }
    }

    /** A class with a public no‑arg constructor. */
    public static class NoArgClass {
        public NoArgClass() {}
    }

    /** A class with a single‑arg constructor. */
    public static class OneArgClass {
        private final String value;
        public OneArgClass(String value) { this.value = value; }
        public String getValue() { return value; }
    }

    /** A class that does NOT extend the requested super type. */
    public static class UnrelatedClass {}

    /* --------------------------------------------------------------------- */
    /* Tests for instantiateByClassName / instantiateByClassNameAndParameter */
    /* --------------------------------------------------------------------- */

    @Test
    public void testInstantiateByClassName_successfulNoArg() throws Exception {
        Object obj = OptionHelper.instantiateByClassName(
                NoArgClass.class.getName(),
                Object.class,
                OptionHelperTest.class.getClassLoader());
        assertNotNull(obj);
        assertTrue(obj instanceof NoArgClass);
    }

    @Test
    public void testInstantiateByClassNameAndParameter_successful() throws Exception {
        String expected = "hello";
        Object obj = OptionHelper.instantiateByClassNameAndParameter(
                OneArgClass.class.getName(),
                Object.class,
                OptionHelperTest.class.getClassLoader(),
                String.class,
                expected);
        assertTrue(obj instanceof OneArgClass);
        assertEquals(expected, ((OneArgClass) obj).getValue());
    }

    @Test(expected = NullPointerException.class)
    public void testInstantiateByClassName_nullClassName() throws Exception {
        OptionHelper.instantiateByClassName(
                null,
                Object.class,
                OptionHelperTest.class.getClassLoader());
    }

    @Test(expected = IncompatibleClassException.class)
    public void testInstantiateByClassName_incompatibleSuperClass() throws Exception {
        OptionHelper.instantiateByClassName(
                UnrelatedClass.class.getName(),
                String.class, // String is not assignable from UnrelatedClass
                OptionHelperTest.class.getClassLoader());
    }

    @Test(expected = DynamicClassLoadingException.class)
    public void testInstantiateByClassName_nonExistentClass() throws Exception {
        OptionHelper.instantiateByClassName(
                "com.example.DoesNotExist",
                Object.class,
                OptionHelperTest.class.getClassLoader());
    }

    /* --------------------------------------------------------------------- */
    /* Tests for property lookup utilities                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testPropertyLookup_usesFirstContainer() {
        SimplePropertyContainer pc1 = new SimplePropertyContainer();
        SimplePropertyContainer pc2 = new SimplePropertyContainer();
        pc1.put("key", "value1");
        pc2.put("key", "value2");
        String result = OptionHelper.propertyLookup("key", pc1, pc2);
        assertEquals("value1", result);
    }

    @Test
    public void testPropertyLookup_fallsBackToSecondContainer() {
        SimplePropertyContainer pc1 = new SimplePropertyContainer();
        SimplePropertyContainer pc2 = new SimplePropertyContainer();
        pc2.put("key", "value2");
        String result = OptionHelper.propertyLookup("key", pc1, pc2);
        assertEquals("value2", result);
    }

    @Test
    public void testPropertyLookup_fallsBackToSystemProperty() {
        String sysKey = "OptionHelperTest.sysProp";
        String sysValue = "sysValue";
        System.setProperty(sysKey, sysValue);

        SimplePropertyContainer pc1 = new SimplePropertyContainer();
        SimplePropertyContainer pc2 = new SimplePropertyContainer();

        String result = OptionHelper.propertyLookup(sysKey, pc1, pc2);
        assertEquals(sysValue, result);

        // clean up
        System.clearProperty(sysKey);
    }

    @Test
    public void testPropertyLookup_fallsBackToEnv() {
        // Choose a common environment variable that is likely to exist.
        String envKey = "PATH";
        String envValue = OptionHelper.getEnv(envKey);
        assertNotNull("Environment variable PATH should be present for this test", envValue);

        SimplePropertyContainer pc1 = new SimplePropertyContainer();
        SimplePropertyContainer pc2 = new SimplePropertyContainer();

        String result = OptionHelper.propertyLookup(envKey, pc1, pc2);
        assertEquals(envValue, result);
    }

    @Test
    public void testGetSystemProperty_withDefault() {
        String key = "OptionHelperTest.defaultProp";
        System.clearProperty(key);
        String def = "defaultValue";
        assertEquals(def, OptionHelper.getSystemProperty(key, def));
    }

    @Test
    public void testGetSystemProperty_withoutDefault() {
        String key = "OptionHelperTest.noDefaultProp";
        System.clearProperty(key);
        assertNull(OptionHelper.getSystemProperty(key));
    }

    @Test
    public void testSetSystemProperty_successful() {
        SimpleContextAware ca = new SimpleContextAware();
        String key = "OptionHelperTest.setProp";
        String value = "setValue";

        // ensure property not set before
        System.clearProperty(key);
        OptionHelper.setSystemProperty(ca, key, value);
        assertEquals(value, System.getProperty(key));
        assertTrue(ca.getErrors().isEmpty());

        // clean up
        System.clearProperty(key);
    }

    @Test
    public void testSetSystemProperties_multiple() {
        SimpleContextAware ca = new SimpleContextAware();
        Properties props = new Properties();
        props.setProperty("k1", "v1");
        props.setProperty("k2", "v2");

        // ensure clean state
        System.clearProperty("k1");
        System.clearProperty("k2");

        OptionHelper.setSystemProperties(ca, props);
        assertEquals("v1", System.getProperty("k1"));
        assertEquals("v2", System.getProperty("k2"));
        assertTrue(ca.getErrors().isEmpty());

        // clean up
        System.clearProperty("k1");
        System.clearProperty("k2");
    }

    @Test
    public void testGetSystemProperties_returnsSystemProperties() {
        Properties sysProps = OptionHelper.getSystemProperties();
        assertNotNull(sysProps);
        // The system properties map should contain at least the "java.version" property.
        assertNotNull(sysProps.getProperty("java.version"));
    }

    /* --------------------------------------------------------------------- */
    /* Tests for extractDefaultReplacement                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testExtractDefaultReplacement_nullKey() {
        String[] result = OptionHelper.extractDefaultReplacement(null);
        assertNull(result[0]);
        assertNull(result[1]);
    }

    @Test
    public void testExtractDefaultReplacement_withoutDefault() {
        String key = "myKey";
        String[] result = OptionHelper.extractDefaultReplacement(key);
        assertEquals("myKey", result[0]);
        assertNull(result[1]);
    }

    @Test
    public void testExtractDefaultReplacement_withDefault() {
        String key = "myKey:-defaultValue";
        String[] result = OptionHelper.extractDefaultReplacement(key);
        assertEquals("myKey", result[0]);
        assertEquals("defaultValue", result[1]);
    }

    /* --------------------------------------------------------------------- */
    /* Tests for boolean conversion                                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToBoolean_nullReturnsDefault() {
        assertTrue(OptionHelper.toBoolean(null, true));
        assertFalse(OptionHelper.toBoolean(null, false));
    }

    @Test
    public void testToBoolean_trueVariants() {
        assertTrue(OptionHelper.toBoolean("true", false));
        assertTrue(OptionHelper.toBoolean(" TRUE ", false));
        assertTrue(OptionHelper.toBoolean("TrUe", false));
    }

    @Test
    public void testToBoolean_falseVariants() {
        assertFalse(OptionHelper.toBoolean("false", true));
        assertFalse(OptionHelper.toBoolean(" FALSE ", true));
        assertFalse(OptionHelper.toBoolean("FaLsE", true));
    }

    @Test
    public void testToBoolean_unrecognisedReturnsDefault() {
        assertTrue(OptionHelper.toBoolean("yes", true));
        assertFalse(OptionHelper.toBoolean("yes", false));
    }

    /* --------------------------------------------------------------------- */
    /* Tests for isNullOrEmpty / isNotEmtpy for strings and arrays           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIsNullOrEmpty_string() {
        assertTrue(OptionHelper.isNullOrEmpty((String) null));
        assertTrue(OptionHelper.isNullOrEmpty(""));
        assertTrue(OptionHelper.isNullOrEmpty("   "));
        assertFalse(OptionHelper.isNullOrEmpty("x"));
    }

    @Test
    public void testIsNullOrEmpty_array() {
        assertTrue(OptionHelper.isNullOrEmpty((Object[]) null));
        assertTrue(OptionHelper.isNullOrEmpty(new Object[0]));
        assertFalse(OptionHelper.isNullOrEmpty(new Object[]{1}));
    }

    @Test
    public void testIsNotEmtpy_array() {
        assertFalse(OptionHelper.isNotEmtpy(null));
        assertFalse(OptionHelper.isNotEmtpy(new Object[0]));
        assertTrue(OptionHelper.isNotEmtpy(new Object[]{"a"}));
    }

    /* --------------------------------------------------------------------- */
    /* Tests for variable substitution (substVars)                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSubstVars_simpleVariable() throws Exception {
        SimplePropertyContainer pc = new SimplePropertyContainer();
        pc.put("name", "World");
        String input = "Hello ${name}";
        String result = OptionHelper.substVars(input, pc);
        assertEquals("Hello World", result);
    }

    @Test
    public void testSubstVars_missingVariableLeavesPlaceholder() throws Exception {
        SimplePropertyContainer pc = new SimplePropertyContainer(); // no entry for "missing"
        String input = "Value is ${missing}";
        String result = OptionHelper.substVars(input, pc);
        // NodeToStringTransformer leaves the placeholder unchanged when not resolvable
        assertEquals("Value is ${missing}", result);
    }

    @Test
    public void testSubstVars_nestedVariableResolution() throws Exception {
        SimplePropertyContainer pc0 = new SimplePropertyContainer();
        SimplePropertyContainer pc1 = new SimplePropertyContainer();
        pc0.put("first", "John");
        pc1.put("last", "Doe");
        String input = "${first} ${last}";
        String result = OptionHelper.substVars(input, pc0, pc1);
        assertEquals("John Doe", result);
    }

    @Test(expected = ScanException.class)
    public void testSubstVars_malformedExpressionThrowsScanException() throws Exception {
        SimplePropertyContainer pc = new SimplePropertyContainer();
        // The expression "${" is malformed and should trigger a ScanException from the transformer.
        OptionHelper.substVars("${", pc);
    }
}
