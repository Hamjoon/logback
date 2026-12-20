package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.subst.NodeToStringTransformer;
import ch.qos.logback.core.status.Status;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class OptionHelperTest {

    /* --------------------------------------------------------------------- */
    /* Helper stub implementations                                            */
    /* --------------------------------------------------------------------- */

    /** Simple PropertyContainer backed by a HashMap */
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

    /** Minimal ContextAware implementation that records errors */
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
        @Override public void addError(String msg, Throwable ex) { errorMessages.add(msg + " : " + ex); }

        List<String> getErrors() { return errorMessages; }
    }

    /** Dummy super‑class used for the instantiate tests */
    public static class DummySuper {}

    /** Class with a no‑arg constructor, used for successful instantiation */
    public static class DummySub extends DummySuper {
        public DummySub() {}
    }

    /** Class with a single‑arg constructor (String) */
    public static class DummyParam extends DummySuper {
        private final String value;
        public DummyParam(String value) { this.value = value; }
        public String getValue() { return value; }
    }

    /** Class that does NOT extend DummySuper – used for incompatibility test */
    public static class UnrelatedClass {}

    /* --------------------------------------------------------------------- */
    /* Test fixtures                                                          */
    /* --------------------------------------------------------------------- */

    private final Properties originalSystemProperties = new Properties();

    @Before
    public void captureSystemProperties() {
        // clone the current system properties so we can restore them later
        originalSystemProperties.putAll(System.getProperties());
    }

    @After
    public void restoreSystemProperties() {
        System.setProperties(originalSystemProperties);
    }

    /* --------------------------------------------------------------------- */
    /* instantiateByClassName / instantiateByClassNameAndParameter tests   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testInstantiateByClassName_success() throws Exception {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        Object obj = OptionHelper.instantiateByClassName(
                DummySub.class.getName(),
                DummySuper.class,
                cl);
        assertTrue(obj instanceof DummySub);
    }

    @Test(expected = IncompatibleClassException.class)
    public void testInstantiateByClassName_incompatibleClass() throws Exception {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        OptionHelper.instantiateByClassName(
                UnrelatedClass.class.getName(),
                DummySuper.class,
                cl);
    }

    @Test(expected = DynamicClassLoadingException.class)
    public void testInstantiateByClassName_classNotFound() throws Exception {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        OptionHelper.instantiateByClassName(
                "non.existent.ClassName",
                DummySuper.class,
                cl);
    }

    @Test(expected = NullPointerException.class)
    public void testInstantiateByClassName_nullClassName() throws Exception {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        OptionHelper.instantiateByClassName(null, DummySuper.class, cl);
    }

    @Test
    public void testInstantiateByClassNameAndParameter_success() throws Exception {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        Object obj = OptionHelper.instantiateByClassNameAndParameter(
                DummyParam.class.getName(),
                DummySuper.class,
                cl,
                String.class,
                "myValue");
        assertTrue(obj instanceof DummyParam);
        assertEquals("myValue", ((DummyParam) obj).getValue());
    }

    @Test(expected = IncompatibleClassException.class)
    public void testInstantiateByClassNameAndParameter_incompatible() throws Exception {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        OptionHelper.instantiateByClassNameAndParameter(
                UnrelatedClass.class.getName(),
                DummySuper.class,
                cl,
                String.class,
                "x");
    }

    @Test(expected = DynamicClassLoadingException.class)
    public void testInstantiateByClassNameAndParameter_classNotFound() throws Exception {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        OptionHelper.instantiateByClassNameAndParameter(
                "non.existent.Class",
                DummySuper.class,
                cl,
                String.class,
                "x");
    }

    /* --------------------------------------------------------------------- */
    /* propertyLookup tests                                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testPropertyLookup_findsInFirstContainer() {
        SimplePropertyContainer pc1 = new SimplePropertyContainer();
        SimplePropertyContainer pc2 = new SimplePropertyContainer();
        pc1.addSubstitutionProperty("key", "value1");
        pc2.addSubstitutionProperty("key", "value2");
        String result = OptionHelper.propertyLookup("key", pc1, pc2);
        assertEquals("value1", result);
    }

    @Test
    public void testPropertyLookup_fallbackToSecondContainer() {
        SimplePropertyContainer pc1 = new SimplePropertyContainer();
        SimplePropertyContainer pc2 = new SimplePropertyContainer();
        pc2.addSubstitutionProperty("key", "value2");
        String result = OptionHelper.propertyLookup("key", pc1, pc2);
        assertEquals("value2", result);
    }

    @Test
    public void testPropertyLookup_fallbackToSystemProperty() {
        SimplePropertyContainer pc1 = new SimplePropertyContainer();
        SimplePropertyContainer pc2 = new SimplePropertyContainer();
        String sysKey = "OptionHelperTest.sysProp";
        System.setProperty(sysKey, "sysValue");
        String result = OptionHelper.propertyLookup(sysKey, pc1, pc2);
        assertEquals("sysValue", result);
    }

    @Test
    public void testPropertyLookup_fallbackToEnvWhenSystemMissing() {
        // We cannot reliably set an environment variable in Java, so we only
        // verify that the method returns null when nothing is found.
        SimplePropertyContainer pc1 = new SimplePropertyContainer();
        SimplePropertyContainer pc2 = new SimplePropertyContainer();
        String result = OptionHelper.propertyLookup("UNLIKELY_ENV_VAR_12345", pc1, pc2);
        assertNull(result);
    }

    /* --------------------------------------------------------------------- */
    /* getSystemProperty / getEnv tests                                       */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetSystemProperty_withDefault() {
        String key = "OptionHelperTest.prop";
        System.clearProperty(key);
        assertEquals("def", OptionHelper.getSystemProperty(key, "def"));
        System.setProperty(key, "real");
        assertEquals("real", OptionHelper.getSystemProperty(key, "def"));
    }

    @Test
    public void testGetSystemProperty_withoutDefault() {
        String key = "OptionHelperTest.prop2";
        System.clearProperty(key);
        assertNull(OptionHelper.getSystemProperty(key));
        System.setProperty(key, "present");
        assertEquals("present", OptionHelper.getSystemProperty(key));
    }

    @Test
    public void testGetEnv() {
        // Simply ensure the method does not throw and returns whatever the JVM provides.
        String result = OptionHelper.getEnv("PATH");
        // result may be null on very restricted environments; the test only checks no exception.
        assertTrue(result == null || result instanceof String);
    }

    /* --------------------------------------------------------------------- */
    /* setSystemProperty / setSystemProperties tests                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSetSystemProperty_success() {
        SimpleContextAware ca = new SimpleContextAware();
        String key = "OptionHelperTest.setProp";
        OptionHelper.setSystemProperty(ca, key, "value");
        assertEquals("value", System.getProperty(key));
        assertTrue(ca.getErrors().isEmpty());
    }

    @Test
    public void testSetSystemProperties_multiple() {
        SimpleContextAware ca = new SimpleContextAware();
        Properties props = new Properties();
        props.setProperty("propA", "A");
        props.setProperty("propB", "B");
        OptionHelper.setSystemProperties(ca, props);
        assertEquals("A", System.getProperty("propA"));
        assertEquals("B", System.getProperty("propB"));
        assertTrue(ca.getErrors().isEmpty());
    }

    /* --------------------------------------------------------------------- */
    /* getSystemProperties test                                                */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetSystemProperties_notNull() {
        Properties props = OptionHelper.getSystemProperties();
        assertNotNull(props);
        // The returned object should contain at least the java.version property
        assertNotNull(props.getProperty("java.version"));
    }

    /* --------------------------------------------------------------------- */
    /* extractDefaultReplacement tests                                         */
    /* --------------------------------------------------------------------- */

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
    public void testExtractDefaultReplacement_multipleDefaultIndicators() {
        String[] result = OptionHelper.extractDefaultReplacement("a:-b:-c");
        // Only the first ":-" splits the key from the default part
        assertEquals("a", result[0]);
        assertEquals("b:-c", result[1]);
    }

    /* --------------------------------------------------------------------- */
    /* toBoolean tests                                                         */
    /* --------------------------------------------------------------------- */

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
        assertFalse(OptionHelper.toBoolean("  false  ", true));
    }

    @Test
    public void testToBoolean_unknownReturnsDefault() {
        assertTrue(OptionHelper.toBoolean("yes", true));
        assertFalse(OptionHelper.toBoolean("yes", false));
        assertTrue(OptionHelper.toBoolean("random", true));
        assertFalse(OptionHelper.toBoolean("random", false));
    }

    @Test
    public void testToBoolean_nullReturnsDefault() {
        assertTrue(OptionHelper.toBoolean(null, true));
        assertFalse(OptionHelper.toBoolean(null, false));
    }

    /* --------------------------------------------------------------------- */
    /* isEmpty / isNullOrEmpty / isNullOrEmptyOrAllSpaces tests               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIsEmpty_deprecatedAlias() {
        assertTrue(OptionHelper.isEmpty(null));
        assertTrue(OptionHelper.isEmpty(""));
        assertTrue(OptionHelper.isEmpty("   "));
        assertFalse(OptionHelper.isEmpty("x"));
    }

    @Test
    public void testIsNullOrEmpty() {
        assertTrue(OptionHelper.isNullOrEmpty(null));
        assertTrue(OptionHelper.isNullOrEmpty(""));
        assertTrue(OptionHelper.isNullOrEmpty("   "));
        assertFalse(OptionHelper.isNullOrEmpty("x"));
    }

    @Test
    public void testIsNullOrEmptyOrAllSpaces() {
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces(null));
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces(""));
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces("   "));
        assertFalse(OptionHelper.isNullOrEmptyOrAllSpaces("x"));
    }

    /* --------------------------------------------------------------------- */
    /* isNullOrEmpty(Object[]) / isNotEmtpy(Object[]) tests                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIsNullOrEmptyArray() {
        assertTrue(OptionHelper.isNullOrEmpty((Object[]) null));
        assertTrue(OptionHelper.isNullOrEmpty(new Object[0]));
        assertFalse(OptionHelper.isNullOrEmpty(new Object[]{1}));
    }

    @Test
    public void testIsNotEmtpyArray() {
        assertFalse(OptionHelper.isNotEmtpy((Object[]) null));
        assertFalse(OptionHelper.isNotEmtpy(new Object[0]));
        assertTrue(OptionHelper.isNotEmtpy(new Object[]{"a"}));
    }

    /* --------------------------------------------------------------------- */
    /* substVars tests (via NodeToStringTransformer)                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSubstVars_simpleReplacement() throws Exception {
        SimplePropertyContainer pc = new SimplePropertyContainer();
        pc.addSubstitutionProperty("myVar", "myValue");
        String input = "prefix-${myVar}-suffix";
        String result = OptionHelper.substVars(input, pc);
        assertEquals("prefix-myValue-suffix", result);
    }

    @Test
    public void testSubstVars_missingVariableLeavesPlaceholder() throws Exception {
        SimplePropertyContainer pc = new SimplePropertyContainer();
        String input = "value-${missingVar}";
        String result = OptionHelper.substVars(input, pc);
        // NodeToStringTransformer leaves the placeholder unchanged when the variable is undefined
        assertEquals("value-${missingVar}", result);
    }

    @Test(expected = ScanException.class)
    public void testSubstVars_malformedInputThrowsScanException() throws Exception {
        // An input that triggers a ScanException (e.g., an unclosed variable)
        SimplePropertyContainer pc = new SimplePropertyContainer();
        String input = "unclosed-${var";
        OptionHelper.substVars(input, pc);
    }
}
