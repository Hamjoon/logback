package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.subst.NodeToStringTransformer;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import static org.junit.Assert.*;

public class OptionHelperTest {

    /* ----------------------------------------------------------------------
     * Helper implementations for interfaces that are required by the tests
     * ---------------------------------------------------------------------- */

    /** Simple mutable PropertyContainer backed by a HashMap. */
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

    /** Simple ContextAware that records the last error message. */
    private static class SimpleContextAware implements ContextAware {
        private String lastErrorMessage;
        private Throwable lastErrorCause;

        @Override
        public void setContext(Context context) { }

        @Override
        public Context getContext() { return null; }

        @Override
        public void addStatus(Status status) { }

        @Override
        public void addInfo(String msg) { }

        @Override
        public void addInfo(String msg, Throwable ex) { }

        @Override
        public void addWarn(String msg) { }

        @Override
        public void addWarn(String msg, Throwable ex) { }

        @Override
        public void addError(String msg) {
            this.lastErrorMessage = msg;
        }

        @Override
        public void addError(String msg, Throwable ex) {
            this.lastErrorMessage = msg;
            this.lastErrorCause = ex;
        }

        public String getLastErrorMessage() {
            return lastErrorMessage;
        }

        public Throwable getLastErrorCause() {
            return lastErrorCause;
        }
    }

    /** Simple base class used for assignability checks. */
    public static class BaseClass { }

    /** Class with a public no‑arg constructor, used for successful instantiation. */
    public static class TestClass extends BaseClass { }

    /** Class with a constructor that takes a single String argument. */
    public static class TestClassWithParam extends BaseClass {
        private final String param;

        public TestClassWithParam(String param) {
            this.param = param;
        }

        public String getParam() {
            return param;
        }
    }

    /** Class that does *not* extend BaseClass – used to trigger IncompatibleClassException. */
    public static class UnrelatedClass { }

    private SimplePropertyContainer pc1;
    private SimplePropertyContainer pc2;
    private SimpleContextAware contextAware;

    @Before
    public void setUp() {
        pc1 = new SimplePropertyContainer();
        pc2 = new SimplePropertyContainer();
        contextAware = new SimpleContextAware();
    }

    /* ----------------------------------------------------------------------
     * Tests for instantiateByClassName* family
     * ---------------------------------------------------------------------- */

    @Test
    public void testInstantiateByClassName_success() throws Exception {
        Object obj = OptionHelper.instantiateByClassName(
                TestClass.class.getName(),
                BaseClass.class,
                this.getClass().getClassLoader()
        );
        assertTrue(obj instanceof TestClass);
    }

    @Test(expected = NullPointerException.class)
    public void testInstantiateByClassName_nullClassName() throws Exception {
        OptionHelper.instantiateByClassName(null, BaseClass.class, this.getClass().getClassLoader());
    }

    @Test(expected = IncompatibleClassException.class)
    public void testInstantiateByClassName_incompatibleClass() throws Exception {
        OptionHelper.instantiateByClassName(
                UnrelatedClass.class.getName(),
                BaseClass.class,
                this.getClass().getClassLoader()
        );
    }

    @Test
    public void testInstantiateByClassName_classNotFound() {
        try {
            OptionHelper.instantiateByClassName(
                    "non.existing.ClassName",
                    BaseClass.class,
                    this.getClass().getClassLoader()
            );
            fail("Expected DynamicClassLoadingException");
        } catch (DynamicClassLoadingException e) {
            // expected
        } catch (Exception e) {
            fail("Unexpected exception: " + e);
        }
    }

    @Test
    public void testInstantiateByClassNameAndParameter_success() throws Exception {
        Object obj = OptionHelper.instantiateByClassNameAndParameter(
                TestClassWithParam.class.getName(),
                BaseClass.class,
                this.getClass().getClassLoader(),
                String.class,
                "myParam"
        );
        assertTrue(obj instanceof TestClassWithParam);
        assertEquals("myParam", ((TestClassWithParam) obj).getParam());
    }

    @Test
    public void testInstantiateByClassNameAndParameter_noParamConstructor() throws Exception {
        // Same class as before but we pass null for type/param – should use default ctor
        Object obj = OptionHelper.instantiateByClassNameAndParameter(
                TestClass.class.getName(),
                BaseClass.class,
                this.getClass().getClassLoader(),
                null,
                null
        );
        assertTrue(obj instanceof TestClass);
    }

    @Test
    public void testInstantiateByClassNameAndParameter_wrongConstructorSignature() {
        try {
            // Pass a type that does not match any constructor -> should wrap in DynamicClassLoadingException
            OptionHelper.instantiateByClassNameAndParameter(
                    TestClass.class.getName(),
                    BaseClass.class,
                    this.getClass().getClassLoader(),
                    Integer.class,
                    42
            );
            fail("Expected DynamicClassLoadingException");
        } catch (DynamicClassLoadingException e) {
            // expected
        } catch (Exception e) {
            fail("Unexpected exception: " + e);
        }
    }

    /* ----------------------------------------------------------------------
     * Tests for variable substitution (substVars)
     * ---------------------------------------------------------------------- */

    @Test
    public void testSubstVars_simpleReplacement() throws Exception {
        pc1.addSubstitutionProperty("name", "Bob");
        String result = OptionHelper.substVars("Hello ${name}", pc1);
        assertEquals("Hello Bob", result);
    }

    @Test
    public void testSubstVars_missingPropertyLeavesPlaceholder() throws Exception {
        // No property defined for "missing"
        String result = OptionHelper.substVars("Value is ${missing}", pc1);
        // NodeToStringTransformer leaves the placeholder unchanged when property is missing
        assertEquals("Value is ${missing}", result);
    }

    @Test(expected = ScanException.class)
    public void testSubstVars_malformedExpressionThrows() throws Exception {
        // "${" is not a valid variable expression and should cause ScanException
        OptionHelper.substVars("${", pc1);
    }

    @Test
    public void testSubstVars_twoContainersFirstWins() throws Exception {
        pc1.addSubstitutionProperty("key", "fromPc1");
        pc2.addSubstitutionProperty("key", "fromPc2");
        String result = OptionHelper.substVars("Value=${key}", pc1, pc2);
        assertEquals("Value=fromPc1", result);
    }

    @Test
    public void testSubstVars_secondContainerFallback() throws Exception {
        pc2.addSubstitutionProperty("key", "fromPc2");
        String result = OptionHelper.substVars("Value=${key}", pc1, pc2);
        assertEquals("Value=fromPc2", result);
    }

    /* ----------------------------------------------------------------------
     * Tests for propertyLookup
     * ---------------------------------------------------------------------- */

    @Test
    public void testPropertyLookup_usesPc1First() {
        pc1.addSubstitutionProperty("myKey", "pc1Value");
        pc2.addSubstitutionProperty("myKey", "pc2Value");
        System.setProperty("myKey", "systemValue");
        String val = OptionHelper.propertyLookup("myKey", pc1, pc2);
        assertEquals("pc1Value", val);
    }

    @Test
    public void testPropertyLookup_fallsBackToPc2() {
        pc2.addSubstitutionProperty("myKey", "pc2Value");
        String val = OptionHelper.propertyLookup("myKey", pc1, pc2);
        assertEquals("pc2Value", val);
    }

    @Test
    public void testPropertyLookup_fallsBackToSystemProperty() {
        System.setProperty("myKey", "systemValue");
        String val = OptionHelper.propertyLookup("myKey", pc1, pc2);
        assertEquals("systemValue", val);
        System.clearProperty("myKey");
    }

    @Test
    public void testPropertyLookup_fallsBackToEnv() {
        // Use a well‑known environment variable; it may be absent on some CI systems,
        // so we guard against null.
        String envVar = "PATH";
        String envVal = System.getenv(envVar);
        assertNotNull("Environment variable PATH should be defined on the test machine", envVal);
        String val = OptionHelper.propertyLookup(envVar, pc1, pc2);
        assertEquals(envVal, val);
    }

    /* ----------------------------------------------------------------------
     * Tests for system property utilities
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetSystemProperty_withDefault() {
        System.setProperty("test.prop", "propValue");
        String val = OptionHelper.getSystemProperty("test.prop", "default");
        assertEquals("propValue", val);
        System.clearProperty("test.prop");
    }

    @Test
    public void testGetSystemProperty_missingReturnsDefault() {
        String val = OptionHelper.getSystemProperty("non.existing.prop", "default");
        assertEquals("default", val);
    }

    @Test
    public void testGetSystemProperty_noDefault() {
        System.setProperty("test.prop2", "value2");
        String val = OptionHelper.getSystemProperty("test.prop2");
        assertEquals("value2", val);
        System.clearProperty("test.prop2");
    }

    @Test
    public void testGetEnv_existingVariable() {
        String path = System.getenv("PATH");
        assertNotNull("PATH env variable should exist", path);
        assertEquals(path, OptionHelper.getEnv("PATH"));
    }

    @Test
    public void testGetSystemProperties_returnsSystemProperties() {
        Properties sysProps = OptionHelper.getSystemProperties();
        assertNotNull(sysProps);
        // Spot‑check a known property
        assertEquals(System.getProperty("java.version"), sysProps.getProperty("java.version"));
    }

    @Test
    public void testSetSystemProperty_success() {
        OptionHelper.setSystemProperty(contextAware, "tmp.prop", "tmpValue");
        assertEquals("tmpValue", System.getProperty("tmp.prop"));
        System.clearProperty("tmp.prop");
    }

    @Test
    public void testSetSystemProperty_securityExceptionIsHandled() {
        // Install a SecurityManager that forbids setting a property.
        SecurityManager original = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {
            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow everything except setting a system property
                if (perm instanceof java.util.PropertyPermission && "setProperty".equals(perm.getActions())) {
                    throw new SecurityException("disallowed");
                }
            }
        });

        try {
            OptionHelper.setSystemProperty(contextAware, "should.fail", "value");
            // The property must not have been set
            assertNull(System.getProperty("should.fail"));
            // The ContextAware must have recorded an error
            assertNotNull(contextAware.getLastErrorMessage());
            assertTrue(contextAware.getLastErrorMessage().contains("Failed to set system property"));
        } finally {
            // Restore original security manager to avoid side effects for other tests
            System.setSecurityManager(original);
        }
    }

    @Test
    public void testSetSystemProperties_iteratesAllEntries() {
        Properties props = new Properties();
        props.setProperty("a", "1");
        props.setProperty("b", "2");
        OptionHelper.setSystemProperties(contextAware, props);
        assertEquals("1", System.getProperty("a"));
        assertEquals("2", System.getProperty("b"));
        System.clearProperty("a");
        System.clearProperty("b");
    }

    /* ----------------------------------------------------------------------
     * Tests for extractDefaultReplacement
     * ---------------------------------------------------------------------- */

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
        String[] result = OptionHelper.extractDefaultReplacement("myKey:-defaultVal");
        assertEquals("myKey", result[0]);
        assertEquals("defaultVal", result[1]);
    }

    @Test
    public void testExtractDefaultReplacement_defaultAtEnd() {
        String[] result = OptionHelper.extractDefaultReplacement("myKey:-");
        assertEquals("myKey", result[0]);
        assertEquals("", result[1]);
    }

    /* ----------------------------------------------------------------------
     * Tests for toBoolean
     * ---------------------------------------------------------------------- */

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
    public void testToBoolean_invalidReturnsDefault() {
        assertTrue(OptionHelper.toBoolean("yes", true));
        assertFalse(OptionHelper.toBoolean("no", false));
        assertTrue(OptionHelper.toBoolean("something", true));
        assertFalse(OptionHelper.toBoolean("something", false));
    }

    @Test
    public void testToBoolean_nullUsesDefault() {
        assertTrue(OptionHelper.toBoolean(null, true));
        assertFalse(OptionHelper.toBoolean(null, false));
    }

    /* ----------------------------------------------------------------------
     * Tests for string‑emptiness helpers
     * ---------------------------------------------------------------------- */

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
        assertFalse(OptionHelper.isNullOrEmpty("abc"));
    }

    @Test
    public void testIsNullOrEmptyOrAllSpaces() {
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces(null));
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces(""));
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces(" \t\n"));
        assertFalse(OptionHelper.isNullOrEmptyOrAllSpaces("x"));
    }

    /* ----------------------------------------------------------------------
     * Tests for array‑emptiness helpers
     * ---------------------------------------------------------------------- */

    @Test
    public void testIsNullOrEmptyArray() {
        assertTrue(OptionHelper.isNullOrEmpty((Object[]) null));
        assertTrue(OptionHelper.isNullOrEmpty(new Object[0]));
        assertFalse(OptionHelper.isNullOrEmpty(new Object[]{1, 2}));
    }

    @Test
    public void testIsNotEmtpyArray() {
        assertFalse(OptionHelper.isNotEmtpy((Object[]) null));
        assertFalse(OptionHelper.isNotEmtpy(new Object[0]));
        assertTrue(OptionHelper.isNotEmtpy(new Object[]{"a"}));
    }
}
