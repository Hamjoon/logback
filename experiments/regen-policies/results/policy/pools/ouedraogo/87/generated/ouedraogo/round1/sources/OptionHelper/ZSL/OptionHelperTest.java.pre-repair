package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.subst.NodeToStringTransformer;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.subst.Node;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.*;

import static org.junit.Assert.*;

public class OptionHelperTest {

    // -------------------------------------------------------------------------
    // Helper concrete implementations for the library interfaces
    // -------------------------------------------------------------------------

    /** Simple {@link PropertyContainer} implementation backed by a Map */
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

    /** Simple {@link ContextAware} implementation that records error messages */
    private static class SimpleContextAware implements ContextAware {
        private final List<String> errors = new ArrayList<>();

        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) { errors.add(msg); }
        @Override public void addError(String msg, Throwable ex) { errors.add(msg + " : " + ex.getMessage()); }

        public List<String> getErrors() {
            return errors;
        }
    }

    // -------------------------------------------------------------------------
    // Dummy classes for instantiateByClassName tests
    // -------------------------------------------------------------------------

    /** Super‑type used in the tests */
    public static class SuperClass {
        public String hello() { return "super"; }
    }

    /** Simple implementation with a no‑arg constructor */
    public static class SimpleImpl extends SuperClass {
        public SimpleImpl() {}
    }

    /** Implementation with a single‑arg constructor */
    public static class ParamImpl extends SuperClass {
        private final String data;
        public ParamImpl(String data) { this.data = data; }
        public String getData() { return data; }
    }

    // -------------------------------------------------------------------------
    // Test fixtures
    // -------------------------------------------------------------------------

    private static final String TEST_SYS_PROP_KEY = "OptionHelperTest.sysProp";
    private static final String TEST_SYS_PROP_VALUE = "sysValue";

    @Before
    public void setUp() {
        System.setProperty(TEST_SYS_PROP_KEY, TEST_SYS_PROP_VALUE);
    }

    @After
    public void tearDown() {
        System.clearProperty(TEST_SYS_PROP_KEY);
    }

    // -------------------------------------------------------------------------
    // Tests for instantiateByClassName / instantiateByClassNameAndParameter
    // -------------------------------------------------------------------------

    @Test
    public void testInstantiateByClassName_successfulNoArg() throws Exception {
        Object obj = OptionHelper.instantiateByClassName(
                SimpleImpl.class.getName(),
                SuperClass.class,
                this.getClass().getClassLoader());

        assertTrue(obj instanceof SimpleImpl);
        assertEquals("super", ((SuperClass) obj).hello());
    }

    @Test
    public void testInstantiateByClassName_successfulWithParameter() throws Exception {
        Object obj = OptionHelper.instantiateByClassNameAndParameter(
                ParamImpl.class.getName(),
                SuperClass.class,
                this.getClass().getClassLoader(),
                String.class,
                "myData");

        assertTrue(obj instanceof ParamImpl);
        assertEquals("myData", ((ParamImpl) obj).getData());
    }

    @Test(expected = NullPointerException.class)
    public void testInstantiateByClassName_nullClassName() throws Exception {
        OptionHelper.instantiateByClassName(null, SuperClass.class, this.getClass().getClassLoader());
    }

    @Test(expected = IncompatibleClassException.class)
    public void testInstantiateByClassName_incompatibleSuperClass() throws Exception {
        // Attempt to load a class that does not extend SuperClass
        OptionHelper.instantiateByClassName(
                String.class.getName(),
                SuperClass.class,
                this.getClass().getClassLoader());
    }

    @Test
    public void testInstantiateByClassName_classNotFound() {
        try {
            OptionHelper.instantiateByClassName(
                    "non.existing.ClassName",
                    SuperClass.class,
                    this.getClass().getClassLoader());
            fail("Expected DynamicClassLoadingException");
        } catch (DynamicClassLoadingException e) {
            assertTrue(e.getMessage().contains("Failed to instantiate type"));
            assertNotNull(e.getCause());
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    // -------------------------------------------------------------------------
    // Tests for propertyLookup
    // -------------------------------------------------------------------------

    @Test
    public void testPropertyLookup_usesFirstContainer() {
        SimplePropertyContainer pc1 = new SimplePropertyContainer();
        SimplePropertyContainer pc2 = new SimplePropertyContainer();
        pc1.addSubstitutionProperty("key", "value1");
        pc2.addSubstitutionProperty("key", "value2");

        String val = OptionHelper.propertyLookup("key", pc1, pc2);
        assertEquals("value1", val);
    }

    @Test
    public void testPropertyLookup_fallsBackToSecondContainer() {
        SimplePropertyContainer pc1 = new SimplePropertyContainer();
        SimplePropertyContainer pc2 = new SimplePropertyContainer();
        pc2.addSubstitutionProperty("key", "value2");

        String val = OptionHelper.propertyLookup("key", pc1, pc2);
        assertEquals("value2", val);
    }

    @Test
    public void testPropertyLookup_fallsBackToSystemProperty() {
        SimplePropertyContainer pc1 = new SimplePropertyContainer();
        SimplePropertyContainer pc2 = new SimplePropertyContainer();

        String val = OptionHelper.propertyLookup(TEST_SYS_PROP_KEY, pc1, pc2);
        assertEquals(TEST_SYS_PROP_VALUE, val);
    }

    @Test
    public void testPropertyLookup_fallsBackToEnvWhenSystemMissing() {
        // Choose a key that is unlikely to exist as a system property
        String envKey = "PATH"; // most OS have this env variable
        System.clearProperty(envKey);
        SimplePropertyContainer pc1 = new SimplePropertyContainer();
        SimplePropertyContainer pc2 = new SimplePropertyContainer();

        String val = OptionHelper.propertyLookup(envKey, pc1, pc2);
        assertEquals(System.getenv(envKey), val);
    }

    @Test
    public void testPropertyLookup_returnsNullWhenNotFound() {
        SimplePropertyContainer pc1 = new SimplePropertyContainer();
        SimplePropertyContainer pc2 = new SimplePropertyContainer();

        String val = OptionHelper.propertyLookup("nonexistent.key", pc1, pc2);
        assertNull(val);
    }

    // -------------------------------------------------------------------------
    // Tests for getSystemProperty / getEnv
    // -------------------------------------------------------------------------

    @Test
    public void testGetSystemProperty_withDefault() {
        String val = OptionHelper.getSystemProperty("non.existing.prop", "defaultVal");
        assertEquals("defaultVal", val);
    }

    @Test
    public void testGetSystemProperty_withoutDefault() {
        String val = OptionHelper.getSystemProperty(TEST_SYS_PROP_KEY);
        assertEquals(TEST_SYS_PROP_VALUE, val);
    }

    @Test
    public void testGetEnv_knownVariable() {
        // Assuming the test environment has a variable named "HOME" (Unix) or "USERPROFILE" (Windows)
        String key = System.getenv("HOME") != null ? "HOME" : "USERPROFILE";
        String expected = System.getenv(key);
        assertEquals(expected, OptionHelper.getEnv(key));
    }

    // -------------------------------------------------------------------------
    // Tests for setSystemProperty / setSystemProperties
    // -------------------------------------------------------------------------

    @Test
    public void testSetSystemProperty_successful() {
        SimpleContextAware ca = new SimpleContextAware();
        String key = "OptionHelperTest.setProp";
        String value = "12345";

        // Ensure the property is not set before the call
        System.clearProperty(key);
        OptionHelper.setSystemProperty(ca, key, value);
        assertEquals(value, System.getProperty(key));
        assertTrue(ca.getErrors().isEmpty());
    }

    @Test
    public void testSetSystemProperty_securityException() {
        // Install a restrictive SecurityManager that throws on setProperty for a specific key
        SecurityManager original = System.getSecurityManager();
        try {
            System.setSecurityManager(new SecurityManager() {
                @Override
                public void checkPermission(java.security.Permission perm) {
                    // allow everything else
                }

                @Override
                public void checkPermission(java.security.Permission perm, Object context) {
                    // allow everything else
                }

                @Override
                public void checkPropertyAccess(String key) {
                    // allow read access
                }

                @Override
                public void checkSetFactory(java.lang.RuntimePermission perm) {
                    // no-op
                }

                @Override
                public void checkExec(String cmd) {}

                @Override
                public void checkRead(String file) {}

                @Override
                public void checkWrite(String file) {}

                @Override
                public void checkDelete(String file) {}

                @Override
                public void checkConnect(String host, int port) {}

                @Override
                public void checkListen(int port) {}

                @Override
                public void checkAccept(String host, int port) {}

                @Override
                public void checkPropertyAccess(String key) {}

                @Override
                public void checkPermission(java.security.Permission perm) {
                    // allow everything
                }

                @Override
                public void checkPermission(java.security.Permission perm, Object context) {
                    // allow everything
                }

                @Override
                public void checkSetFactory(java.lang.RuntimePermission perm) {}

                @Override
                public void checkSystemClipboardAccess() {}

                @Override
                public void checkAwtEventQueueAccess() {}

                @Override
                public void checkPackageAccess(String pkg) {}

                @Override
                public void checkPackageDefinition(String pkg) {}

                @Override
                public void checkSecurityAccess(String target) {}

                @Override
                public void checkSetFactory(java.lang.RuntimePermission perm) {}

                @Override
                public void checkSetFactory(java.lang.RuntimePermission perm, Object context) {}

                @Override
                public void checkPropertyAccess(String key) {}

                @Override
                public void checkPermission(java.security.Permission perm) {
                    if ("setProperty".equals(perm.getName())) {
                        // Simulate a security exception for the specific key
                        throw new SecurityException("Not allowed");
                    }
                }
            });

            SimpleContextAware ca = new SimpleContextAware();
            String key = "OptionHelperTest.forbidden";
            String value = "value";

            OptionHelper.setSystemProperty(ca, key, value);
            // Property should not be set
            assertNull(System.getProperty(key));
            // An error should have been recorded
            assertFalse(ca.getErrors().isEmpty());
            assertTrue(ca.getErrors().get(0).contains("Failed to set system property"));
        } finally {
            System.setSecurityManager(original);
        }
    }

    @Test
    public void testSetSystemProperties_multiple() {
        SimpleContextAware ca = new SimpleContextAware();
        Properties props = new Properties();
        props.setProperty("prop.one", "1");
        props.setProperty("prop.two", "2");

        // Clear before test
        System.clearProperty("prop.one");
        System.clearProperty("prop.two");

        OptionHelper.setSystemProperties(ca, props);

        assertEquals("1", System.getProperty("prop.one"));
        assertEquals("2", System.getProperty("prop.two"));
        assertTrue(ca.getErrors().isEmpty());
    }

    // -------------------------------------------------------------------------
    // Tests for getSystemProperties
    // -------------------------------------------------------------------------

    @Test
    public void testGetSystemProperties_returnsNonNull() {
        Properties props = OptionHelper.getSystemProperties();
        assertNotNull(props);
        // The property we set in @Before should be present
        assertEquals(TEST_SYS_PROP_VALUE, props.getProperty(TEST_SYS_PROP_KEY));
    }

    // -------------------------------------------------------------------------
    // Tests for extractDefaultReplacement
    // -------------------------------------------------------------------------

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
    public void testExtractDefaultReplacement_nullKey() {
        String[] result = OptionHelper.extractDefaultReplacement(null);
        assertNull(result[0]);
        assertNull(result[1]);
    }

    // -------------------------------------------------------------------------
    // Tests for toBoolean
    // -------------------------------------------------------------------------

    @Test
    public void testToBoolean_trueValues() {
        assertTrue(OptionHelper.toBoolean("true", false));
        assertTrue(OptionHelper.toBoolean("  TRUE  ", false));
        assertTrue(OptionHelper.toBoolean("TrUe", false));
    }

    @Test
    public void testToBoolean_falseValues() {
        assertFalse(OptionHelper.toBoolean("false", true));
        assertFalse(OptionHelper.toBoolean("  FALSE  ", true));
        assertFalse(OptionHelper.toBoolean("FaLsE", true));
    }

    @Test
    public void testToBoolean_invalidReturnsDefault() {
        assertTrue(OptionHelper.toBoolean("notABool", true));
        assertFalse(OptionHelper.toBoolean("notABool", false));
        assertTrue(OptionHelper.toBoolean(null, true));
        assertFalse(OptionHelper.toBoolean(null, false));
    }

    // -------------------------------------------------------------------------
    // Tests for isEmpty / isNullOrEmpty / isNullOrEmptyOrAllSpaces
    // -------------------------------------------------------------------------

    @Test
    public void testIsEmpty_delegatesToIsNullOrEmptyOrAllSpaces() {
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
        assertFalse(OptionHelper.isNullOrEmpty("a"));
    }

    @Test
    public void testIsNullOrEmptyOrAllSpaces() {
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces(null));
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces(""));
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces("   "));
        assertFalse(OptionHelper.isNullOrEmptyOrAllSpaces("abc"));
    }

    // -------------------------------------------------------------------------
    // Tests for array helpers
    // -------------------------------------------------------------------------

    @Test
    public void testIsNullOrEmptyArray() {
        assertTrue(OptionHelper.isNullOrEmpty((Object[]) null));
        assertTrue(OptionHelper.isNullOrEmpty(new Object[0]));
        assertFalse(OptionHelper.isNullOrEmpty(new Object[] { "a" }));
    }

    @Test
    public void testIsNotEmtpyArray() {
        assertFalse(OptionHelper.isNotEmtpy((Object[]) null));
        assertFalse(OptionHelper.isNotEmtpy(new Object[0]));
        assertTrue(OptionHelper.isNotEmtpy(new Object[] { "a", "b" }));
    }

    // -------------------------------------------------------------------------
    // Tests for substVars (variable substitution)
    // -------------------------------------------------------------------------

    @Test
    public void testSubstVars_simpleReplacement() throws ScanException {
        SimplePropertyContainer pc0 = new SimplePropertyContainer();
        SimplePropertyContainer pc1 = new SimplePropertyContainer();

        pc0.addSubstitutionProperty("name", "John");
        pc1.addSubstitutionProperty("greeting", "Hello ${name}");

        String result = OptionHelper.substVars("${greeting}!", pc0, pc1);
        // Expected: "Hello John!"
        assertEquals("Hello John!", result);
    }

    @Test(expected = ScanException.class)
    public void testSubstVars_invalidVariableThrowsScanException() throws ScanException {
        // NodeToStringTransformer throws ScanException when variable cannot be resolved
        SimplePropertyContainer pc0 = new SimplePropertyContainer();
        SimplePropertyContainer pc1 = new SimplePropertyContainer();

        // No property defined for "missing"
        OptionHelper.substVars("${missing}", pc0, pc1);
    }
}
