package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.subst.NodeToStringTransformer;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.security.Permission;
import java.security.PermissionCollection;
import java.security.Permissions;
import java.security.Policy;
import java.security.ProtectionDomain;
import java.util.*;

import static org.junit.Assert.*;

public class OptionHelperTest {

    /* ---------------------------------------------------------------------- */
    /* Helper classes used throughout the test suite                           */
    /* ---------------------------------------------------------------------- */

    /** Simple superclass for testing instantiation */
    public static class DummySuper {
    }

    /** Class with a default constructor that extends DummySuper */
    public static class DummyImpl extends DummySuper {
        public DummyImpl() {
        }
    }

    /** Class with a single-arg constructor that extends DummySuper */
    public static class DummyParamImpl extends DummySuper {
        private final String param;

        public DummyParamImpl(String param) {
            this.param = param;
        }

        public String getParam() {
            return param;
        }
    }

    /** Minimal implementation of PropertyContainer used for substitution tests */
    static class TestPropertyContainer implements PropertyContainer {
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

    /** Minimal implementation of ContextAware used for setSystemProperty tests */
    static class SimpleContextAware implements ContextAware {
        private final List<String> errors = new ArrayList<>();

        @Override
        public void setContext(Context context) {
        }

        @Override
        public Context getContext() {
            return null;
        }

        @Override
        public void addStatus(Status status) {
        }

        @Override
        public void addInfo(String msg) {
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
        }

        @Override
        public void addWarn(String msg) {
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
        }

        @Override
        public void addError(String msg) {
            errors.add(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errors.add(msg + " : " + ex.getClass().getSimpleName());
        }

        public List<String> getErrors() {
            return errors;
        }
    }

    /* ---------------------------------------------------------------------- */
    /* Test fixtures for SecurityManager manipulation                           */
    /* ---------------------------------------------------------------------- */

    private SecurityManager originalSecurityManager;

    @Before
    public void setUpSecurityManager() {
        originalSecurityManager = System.getSecurityManager();
    }

    @After
    public void restoreSecurityManager() {
        System.setSecurityManager(originalSecurityManager);
    }

    private void installDenyAllPropertyPermissionSecurityManager() {
        SecurityManager sm = new SecurityManager() {
            @Override
            public void checkPermission(Permission perm) {
                // Allow everything else
            }

            @Override
            public void checkPermission(Permission perm, Object context) {
                // Allow everything else
            }

            @Override
            public void checkPropertyAccess(String key) {
                // Deny all attempts to read/write system properties
                throw new SecurityException("Access denied for property: " + key);
            }
        };
        System.setSecurityManager(sm);
    }

    /* ---------------------------------------------------------------------- */
    /* instantiateByClassName and instantiateByClassNameAndParameter tests    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testInstantiateByClassName_successful() throws Exception {
        Object obj = OptionHelper.instantiateByClassName(
                DummyImpl.class.getName(),
                DummySuper.class,
                this.getClass().getClassLoader());
        assertTrue(obj instanceof DummyImpl);
    }

    @Test(expected = IncompatibleClassException.class)
    public void testInstantiateByClassName_incompatibleClass() throws Exception {
        // String does not extend DummySuper
        OptionHelper.instantiateByClassName(
                String.class.getName(),
                DummySuper.class,
                this.getClass().getClassLoader());
    }

    @Test(expected = DynamicClassLoadingException.class)
    public void testInstantiateByClassName_classNotFound() throws Exception {
        OptionHelper.instantiateByClassName(
                "non.existent.FooBar",
                DummySuper.class,
                this.getClass().getClassLoader());
    }

    @Test
    public void testInstantiateByClassNameAndParameter_successful() throws Exception {
        String param = "hello";
        Object obj = OptionHelper.instantiateByClassNameAndParameter(
                DummyParamImpl.class.getName(),
                DummySuper.class,
                this.getClass().getClassLoader(),
                String.class,
                param);
        assertTrue(obj instanceof DummyParamImpl);
        assertEquals(param, ((DummyParamImpl) obj).getParam());
    }

    @Test(expected = DynamicClassLoadingException.class)
    public void testInstantiateByClassNameAndParameter_noSuchConstructor() throws Exception {
        // DummyImpl has no constructor that takes String
        OptionHelper.instantiateByClassNameAndParameter(
                DummyImpl.class.getName(),
                DummySuper.class,
                this.getClass().getClassLoader(),
                String.class,
                "value");
    }

    /* ---------------------------------------------------------------------- */
    /* substVars tests (variable substitution)                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSubstVars_simpleVariable() throws Exception {
        TestPropertyContainer pc = new TestPropertyContainer();
        pc.addSubstitutionProperty("myKey", "myValue");
        String result = OptionHelper.substVars("${myKey}", pc);
        assertEquals("myValue", result);
    }

    @Test(expected = ScanException.class)
    public void testSubstVars_invalidSyntaxThrowsScanException() throws Exception {
        // NodeToStringTransformer is expected to throw ScanException for malformed input
        // "${" is malformed because it never closes.
        OptionHelper.substVars("${", new TestPropertyContainer());
    }

    /* ---------------------------------------------------------------------- */
    /* propertyLookup tests                                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testPropertyLookup_usesCorrectPrecedence() {
        TestPropertyContainer pc1 = new TestPropertyContainer();
        TestPropertyContainer pc2 = new TestPropertyContainer();

        pc1.addSubstitutionProperty("key", "value1");
        pc2.addSubstitutionProperty("key", "value2");
        // system property fallback
        System.setProperty("key", "sysValue");

        String result = OptionHelper.propertyLookup("key", pc1, pc2);
        assertEquals("value1", result); // pc1 wins

        // remove from pc1, pc2 should win
        pc1 = new TestPropertyContainer(); // empty
        result = OptionHelper.propertyLookup("key", pc1, pc2);
        assertEquals("value2", result);

        // remove from both containers, system property should be used
        pc2 = new TestPropertyContainer();
        result = OptionHelper.propertyLookup("key", pc1, pc2);
        assertEquals("sysValue", result);

        // finally, remove system property and fallback to env (may be null)
        System.clearProperty("key");
        result = OptionHelper.propertyLookup("key", pc1, pc2);
        // we cannot guarantee an env variable named "key", so just verify that the method returns null or a value
        assertTrue(result == null || !result.isEmpty());
    }

    /* ---------------------------------------------------------------------- */
    /* getSystemProperty / getEnv tests                                        */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetSystemProperty_withDefault() {
        System.clearProperty("my.test.prop");
        String def = "defaultValue";
        assertEquals(def, OptionHelper.getSystemProperty("my.test.prop", def));
        System.setProperty("my.test.prop", "realValue");
        assertEquals("realValue", OptionHelper.getSystemProperty("my.test.prop", def));
    }

    @Test
    public void testGetSystemProperty_withoutDefault() {
        System.clearProperty("another.test.prop");
        assertNull(OptionHelper.getSystemProperty("another.test.prop"));
        System.setProperty("another.test.prop", "present");
        assertEquals("present", OptionHelper.getSystemProperty("another.test.prop"));
    }

    @Test
    public void testGetEnv_unknownKeyReturnsNull() {
        // Choose a key that is highly unlikely to exist
        String unknown = "THIS_ENV_VAR_SHOULD_NOT_EXIST_123456";
        assertNull(OptionHelper.getEnv(unknown));
    }

    /* ---------------------------------------------------------------------- */
    /* setSystemProperty / setSystemProperties tests                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSetSystemProperty_successful() {
        SimpleContextAware ca = new SimpleContextAware();
        String key = "optHelper.test.prop";
        String value = "testValue";
        // Ensure clean state
        System.clearProperty(key);
        OptionHelper.setSystemProperty(ca, key, value);
        assertEquals(value, System.getProperty(key));
        assertTrue(ca.getErrors().isEmpty());
    }

    @Test
    public void testSetSystemProperty_securityExceptionRecorded() {
        SimpleContextAware ca = new SimpleContextAware();
        String key = "optHelper.secure.prop";
        String value = "secureValue";

        // Install a SecurityManager that denies property access
        installDenyAllPropertyPermissionSecurityManager();

        OptionHelper.setSystemProperty(ca, key, value);
        // The property should not be set
        assertNull(System.getProperty(key));
        // An error must have been recorded
        assertFalse(ca.getErrors().isEmpty());
        assertTrue(ca.getErrors().get(0).contains(key));
    }

    @Test
    public void testSetSystemProperties_multipleEntries() {
        SimpleContextAware ca = new SimpleContextAware();
        Properties props = new Properties();
        props.setProperty("prop.one", "one");
        props.setProperty("prop.two", "two");

        // Clean any existing values
        System.clearProperty("prop.one");
        System.clearProperty("prop.two");

        OptionHelper.setSystemProperties(ca, props);
        assertEquals("one", System.getProperty("prop.one"));
        assertEquals("two", System.getProperty("prop.two"));
        assertTrue(ca.getErrors().isEmpty());
    }

    @Test
    public void testGetSystemProperties_returnsLiveProperties() {
        Properties all = OptionHelper.getSystemProperties();
        assertNotNull(all);
        // The returned object should be the same as System.getProperties() unless a security manager blocks it.
        // Verify that a known property is present.
        String javaVersion = System.getProperty("java.version");
        assertEquals(javaVersion, all.getProperty("java.version"));
    }

    /* ---------------------------------------------------------------------- */
    /* extractDefaultReplacement tests                                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testExtractDefaultReplacement_noDefault() {
        String key = "simpleKey";
        String[] result = OptionHelper.extractDefaultReplacement(key);
        assertEquals("simpleKey", result[0]);
        assertNull(result[1]);
    }

    @Test
    public void testExtractDefaultReplacement_withDefault() {
        String key = "myKey:-myDefault";
        String[] result = OptionHelper.extractDefaultReplacement(key);
        assertEquals("myKey", result[0]);
        assertEquals("myDefault", result[1]);
    }

    @Test
    public void testExtractDefaultReplacement_nullKey() {
        String[] result = OptionHelper.extractDefaultReplacement(null);
        assertNull(result[0]);
        assertNull(result[1]);
    }

    /* ---------------------------------------------------------------------- */
    /* toBoolean tests                                                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToBoolean_variousInputs() {
        assertTrue(OptionHelper.toBoolean("true", false));
        assertTrue(OptionHelper.toBoolean("TRUE", false));
        assertFalse(OptionHelper.toBoolean("false", true));
        assertFalse(OptionHelper.toBoolean("FALSE", true));
        // whitespace handling
        assertTrue(OptionHelper.toBoolean("  true  ", false));
        // unknown value falls back to default
        assertTrue(OptionHelper.toBoolean("yes", true));
        assertFalse(OptionHelper.toBoolean("yes", false));
        // null falls back to default
        assertTrue(OptionHelper.toBoolean(null, true));
        assertFalse(OptionHelper.toBoolean(null, false));
    }

    /* ---------------------------------------------------------------------- */
    /* isEmpty / isNullOrEmpty / isNullOrEmptyOrAllSpaces tests                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testStringEmptyChecks() {
        assertTrue(OptionHelper.isEmpty(null));
        assertTrue(OptionHelper.isEmpty(""));
        assertTrue(OptionHelper.isEmpty("   "));
        assertFalse(OptionHelper.isEmpty("x"));
        assertFalse(OptionHelper.isEmpty(" x "));
    }

    @Test
    public void testIsNullOrEmpty_variations() {
        assertTrue(OptionHelper.isNullOrEmpty(null));
        assertTrue(OptionHelper.isNullOrEmpty(""));
        assertTrue(OptionHelper.isNullOrEmpty("   "));
        assertFalse(OptionHelper.isNullOrEmpty("a"));
    }

    @Test
    public void testIsNullOrEmptyOrAllSpaces_variations() {
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces(null));
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces(""));
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces("   "));
        assertFalse(OptionHelper.isNullOrEmptyOrAllSpaces("b"));
    }

    /* ---------------------------------------------------------------------- */
    /* Array utility methods tests                                             */
    /* ---------------------------------------------------------------------- */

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
        assertTrue(OptionHelper.isNotEmtpy(new Object[]{"a", "b"}));
    }
}
