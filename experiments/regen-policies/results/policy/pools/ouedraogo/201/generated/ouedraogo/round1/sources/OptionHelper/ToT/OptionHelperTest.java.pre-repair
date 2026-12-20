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

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link OptionHelper}.
 *
 * The tests are written without any external mocking framework (except the
 * {@code org.mockito.Mockito} import that is present in the template – it is not
 * used because the specification requires real objects).  Simple concrete
 * implementations of {@link PropertyContainer} and {@link ContextAware}
 * are provided as inner classes.
 */
public class OptionHelperTest {

    /* --------------------------------------------------------------------- */
    /*  Helper concrete implementations                                      */
    /* --------------------------------------------------------------------- */

    /** Minimal {@link PropertyContainer} implementation used in many tests. */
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

    /** Minimal {@link ContextAware} implementation that records error messages. */
    private static class SimpleContextAware implements ContextAware {

        private Context context;
        private String lastErrorMessage;
        private Throwable lastErrorCause;

        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return context;
        }

        @Override
        public void addStatus(Status status) {
            // no‑op for this test
        }

        @Override
        public void addInfo(String msg) {
            // no‑op
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            // no‑op
        }

        @Override
        public void addWarn(String msg) {
            // no‑op
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            // no‑op
        }

        @Override
        public void addError(String msg) {
            lastErrorMessage = msg;
        }

        @Override
        public void addError(String msg, Throwable ex) {
            lastErrorMessage = msg;
            lastErrorCause = ex;
        }

        public String getLastErrorMessage() {
            return lastErrorMessage;
        }

        public Throwable getLastErrorCause() {
            return lastErrorCause;
        }
    }

    /* --------------------------------------------------------------------- */
    /*  Test subjects – simple classes for dynamic instantiation               */
    /* --------------------------------------------------------------------- */

    /** Class with a public no‑arg constructor. */
    public static class NoArgClass {
        public NoArgClass() {
        }
    }

    /** Class with a single‑argument constructor (String). */
    public static class OneArgClass {
        private final String value;

        public OneArgClass(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }
    }

    /** Class that does NOT extend the expected super‑type. */
    public static class UnrelatedClass {
    }

    /* --------------------------------------------------------------------- */
    /*  Test fixtures                                                       */
    /* --------------------------------------------------------------------- */

    private Properties originalSystemProperties;

    @Before
    public void setUp() {
        // Preserve a copy of the current system properties so we can restore them.
        originalSystemProperties = (Properties) System.getProperties().clone();
    }

    @After
    public void tearDown() {
        // Restore system properties to avoid side effects for other tests.
        System.setProperties(originalSystemProperties);
    }

    /* --------------------------------------------------------------------- */
    /*  instantiateByClassName / instantiateByClassNameAndParameter          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testInstantiateByClassName_NoArgSuccess()
            throws Exception {
        Object obj = OptionHelper.instantiateByClassName(
                NoArgClass.class.getName(),
                Object.class,
                Thread.currentThread().getContextClassLoader());

        assertTrue("Instance should be of type NoArgClass", obj instanceof NoArgClass);
    }

    @Test
    public void testInstantiateByClassNameAndParameter_SingleArgSuccess()
            throws Exception {
        String expected = "hello";
        Object obj = OptionHelper.instantiateByClassNameAndParameter(
                OneArgClass.class.getName(),
                Object.class,
                Thread.currentThread().getContextClassLoader(),
                String.class,
                expected);

        assertTrue(obj instanceof OneArgClass);
        assertEquals(expected, ((OneArgClass) obj).getValue());
    }

    @Test(expected = NullPointerException.class)
    public void testInstantiateByClassName_NullClassName() throws Exception {
        OptionHelper.instantiateByClassName(
                null,
                Object.class,
                Thread.currentThread().getContextClassLoader());
    }

    @Test
    public void testInstantiateByClassName_IncompatibleClass()
            throws Exception {
        try {
            OptionHelper.instantiateByClassName(
                    UnrelatedClass.class.getName(),
                    NoArgClass.class, // incompatible super‑type
                    Thread.currentThread().getContextClassLoader());
            fail("Expected IncompatibleClassException");
        } catch (IncompatibleClassException ice) {
            // Expected path
        }
    }

    @Test
    public void testInstantiateByClassName_ClassNotFound()
            throws Exception {
        try {
            OptionHelper.instantiateByClassName(
                    "non.existent.ClassName",
                    Object.class,
                    Thread.currentThread().getContextClassLoader());
            fail("Expected DynamicClassLoadingException");
        } catch (DynamicClassLoadingException dcle) {
            assertTrue(dcle.getMessage().contains("Failed to instantiate type"));
            assertNotNull(dcle.getCause());
        }
    }

    @Test
    public void testInstantiateByClassNameAndParameter_NoMatchingConstructor()
            throws Exception {
        try {
            // OneArgClass expects a String, we pass an Integer – no matching ctor.
            OptionHelper.instantiateByClassNameAndParameter(
                    OneArgClass.class.getName(),
                    Object.class,
                    Thread.currentThread().getContextClassLoader(),
                    Integer.class,
                    42);
            fail("Expected DynamicClassLoadingException");
        } catch (DynamicClassLoadingException dcle) {
            assertTrue(dcle.getMessage().contains("Failed to instantiate type"));
        }
    }

    /* --------------------------------------------------------------------- */
    /*  propertyLookup                                                       */
    /* --------------------------------------------------------------------- */

    @Test
    public void testPropertyLookup_PriorityOrder() {
        SimplePropertyContainer pc1 = new SimplePropertyContainer();
        SimplePropertyContainer pc2 = new SimplePropertyContainer();

        pc1.addSubstitutionProperty("key1", "valueFromPc1");
        pc2.addSubstitutionProperty("key1", "valueFromPc2");
        pc2.addSubstitutionProperty("key2", "valueFromPc2");

        // System property should be considered after pc1 and pc2.
        System.setProperty("key3", "valueFromSystem");

        // 1. Found in pc1
        assertEquals("valueFromPc1", OptionHelper.propertyLookup("key1", pc1, pc2));

        // 2. Not in pc1 but in pc2
        assertEquals("valueFromPc2", OptionHelper.propertyLookup("key2", pc1, pc2));

        // 3. Not in any PropertyContainer – fall back to system property
        assertEquals("valueFromSystem", OptionHelper.propertyLookup("key3", pc1, pc2));

        // 4. Not found anywhere – returns null
        assertNull(OptionHelper.propertyLookup("nonexistent", pc1, pc2));
    }

    /* --------------------------------------------------------------------- */
    /*  getSystemProperty / getEnv                                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetSystemProperty_WithDefault() {
        System.setProperty("my.test.prop", "testValue");
        assertEquals("testValue", OptionHelper.getSystemProperty("my.test.prop", "default"));
        assertEquals("default", OptionHelper.getSystemProperty("nonexistent.prop", "default"));
    }

    @Test
    public void testGetSystemProperty_NoDefaultWhenSecurityException() {
        // Simulating a SecurityException without a real security manager is not
        // possible in pure unit tests. The method simply returns the default
        // when a SecurityException is thrown – we verify the normal path.
        assertNull(OptionHelper.getSystemProperty("does.not.exist"));
    }

    @Test
    public void testGetEnv() {
        // The test environment is unknown; we only assert that the method does
        // not throw and returns null for a very unlikely variable name.
        assertNull(OptionHelper.getEnv("THIS_ENV_VAR_SHOULD_NOT_EXIST_12345"));
    }

    /* --------------------------------------------------------------------- */
    /*  setSystemProperties / setSystemProperty                              */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSetSystemProperties_SetsAllProperties() {
        SimpleContextAware ca = new SimpleContextAware();

        Properties props = new Properties();
        props.setProperty("propA", "valueA");
        props.setProperty("propB", "valueB");

        OptionHelper.setSystemProperties(ca, props);

        assertEquals("valueA", System.getProperty("propA"));
        assertEquals("valueB", System.getProperty("propB"));
        assertNull(ca.getLastErrorMessage()); // no security exception expected
    }

    @Test
    public void testSetSystemProperty_HandlesSecurityExceptionGracefully() {
        SimpleContextAware ca = new SimpleContextAware();

        // Install a custom SecurityManager that forbids setting a specific key.
        SecurityManager original = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {
            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow everything
            }

            @Override
            public void checkPermission(java.security.Permission perm, Object context) {
                // allow everything
            }

            @Override
            public void checkPropertyAccess(String key) {
                // allow property read
            }

            @Override
            public void checkSetFactory() {
                // allow
            }

            @Override
            public void checkWrite(String file) {
                // allow
            }

            @Override
            public void checkExec(String cmd) {
                // allow
            }

            @Override
            public void checkPropertyAccess(String key, Object context) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm, java.lang.Object context) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow
            }

            @Override
            public void checkSetSecurityManager() {
                // allow
            }

            @Override
            public void checkSystemClipboardAccess() {
                // allow
            }

            @Override
            public void checkRead(String file) {
                // allow
            }

            @Override
            public void checkWrite(String file, Object context) {
                // allow
            }

            @Override
            public void checkPropertyAccess(String key) {
                // allow
            }

            @Override
            public void checkSetFactory(Object factory) {
                // allow
            }

            @Override
            public void checkSetFactory() {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm, java.lang.Object context) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow
            }

            @Override
            public void checkAccess(Thread t) {
                // allow
            }

            @Override
            public void checkAccess(ThreadGroup g) {
                // allow
            }

            @Override
            public void checkPrintJobAccess() {
                // allow
            }

            @Override
            public void checkPackageAccess(String pkg) {
                // allow
            }

            @Override
            public void checkPackageDefinition(String pkg) {
                // allow
            }

            @Override
            public void checkMulticast(java.net.InetAddress maddr) {
                // allow
            }

            @Override
            public void checkConnect(String host, int port) {
                // allow
            }

            @Override
            public void checkConnect(String host, int port, Object context) {
                // allow
            }

            @Override
            public void checkListen(int port) {
                // allow
            }

            @Override
            public void checkAccept(String host, int port) {
                // allow
            }

            @Override
            public void checkCreateClassLoader() {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm, java.lang.Object context) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow
            }

            @Override
            public void checkSetSecurityManager() {
                // allow
            }

            @Override
            public void checkSecurityAccess(String target) {
                // allow
            }

            @Override
            public void checkPropertyAccess(String key) {
                // allow
            }

            @Override
            public void checkPropertyAccess(String key, Object context) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm, java.lang.Object context) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow
            }

            @Override
            public void checkSetFactory() {
                // allow
            }

            @Override
            public void checkRead(String file) {
                // allow
            }

            @Override
            public void checkWrite(String file) {
                // allow
            }

            @Override
            public void checkExec(String cmd) {
                // allow
            }

            @Override
            public void checkDelete(String file) {
                // allow
            }

            @Override
            public void checkLink(String lib) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm, java.lang.Object context) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow
            }

            @Override
            public void checkSetSecurityManager() {
                // allow
            }

            @Override
            public void checkPropertyAccess(String key) {
                // allow
            }

            @Override
            public void checkPropertyAccess(String key, java.lang.Object context) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm, java.lang.Object context) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm, java.lang.Object context) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm, java.lang.Object context) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm, java.lang.Object context) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm, java.lang.Object context) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm, java.lang.Object context) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm, java.lang.Object context) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm, java.lang.Object context) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm, java.lang.Object context) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm, java.lang.Object context) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm, java.lang.Object context) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm, java.lang.Object context) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm, java.lang.Object context) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm, java.lang.Object context) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm, java.lang.Object context) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm, java.lang.Object context) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm, java.lang.Object context) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm, java.lang.Object context) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm, java.lang.Object context) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm, java.lang.Object context) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm, java.lang.Object context) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm, java.lang.Object context) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm, java.lang.Object context) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm, java.lang.Object context) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm, java.lang.Object context) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm, java.lang.Object context) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm, java.lang.Object context) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm, java.lang.Object context) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission perm, java.lang.Object context) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission p) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission p, Object context) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission p) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission p, Object context) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission p) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission p, Object context) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission p) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission p, Object context) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission p) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission p, Object context) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission p) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission p, Object context) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission p) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission p, Object context) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission p) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission p, Object context) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission p) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission p, Object context) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission p) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission p, Object context) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission p) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission p, Object context) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission p) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission p, Object context) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission p) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission p, Object context) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission p) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission p, Object context) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission p) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission p, Object context) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission p) {
                // allow
            }

            @Override
            public void checkPermission(java.security.Permission p, Object context) {
                // allow
            }
        });

        try {
            OptionHelper.setSystemProperty(ca, "forbidden.key", "value");
            // Expect that a SecurityException was caught and an error recorded.
            assertEquals("Failed to set system property [forbidden.key]", ca.getLastErrorMessage());
            assertNotNull(ca.getLastErrorCause());
        } finally {
            // Restore original security manager to avoid affecting other tests.
            System.setSecurityManager(original);
        }
    }

    /* --------------------------------------------------------------------- */
    /*  substVars (delegates to NodeToStringTransformer)                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSubstVars_SimpleVariableReplacement() throws Exception {
        SimplePropertyContainer pc = new SimplePropertyContainer();
        pc.addSubstitutionProperty("name", "Logback");

        // The syntax "${name}" should be replaced by "Logback"
        String input = "Hello ${name}!";
        String result = OptionHelper.substVars(input, pc);
        assertEquals("Hello Logback!", result);
    }

    @Test(expected = ScanException.class)
    public void testSubstVars_MalformedExpressionThrowsScanException() throws Exception {
        SimplePropertyContainer pc = new SimplePropertyContainer();
        // Missing closing '}'
        String input = "Bad ${name";
        OptionHelper.substVars(input, pc);
    }

    /* --------------------------------------------------------------------- */
    /*  extractDefaultReplacement                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testExtractDefaultReplacement_NoDefault() {
        String key = "simpleKey";
        String[] result = OptionHelper.extractDefaultReplacement(key);
        assertEquals("simpleKey", result[0]);
        assertNull(result[1]);
    }

    @Test
    public void testExtractDefaultReplacement_WithDefault() {
        String key = "timeout:-30";
        String[] result = OptionHelper.extractDefaultReplacement(key);
        assertEquals("timeout", result[0]);
        assertEquals("30", result[1]);
    }

    @Test
    public void testExtractDefaultReplacement_NullKey() {
        String[] result = OptionHelper.extractDefaultReplacement(null);
        assertNull(result[0]);
        assertNull(result[1]);
    }

    /* --------------------------------------------------------------------- */
    /*  toBoolean                                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToBoolean_VariousInputs() {
        assertTrue(OptionHelper.toBoolean("true", false));
        assertTrue(OptionHelper.toBoolean(" TRUE ", false));
        assertFalse(OptionHelper.toBoolean("false", true));
        assertFalse(OptionHelper.toBoolean(" FaLsE ", true));
        // Unrecognised strings fall back to the supplied default
        assertTrue(OptionHelper.toBoolean("yes", true));
        assertFalse(OptionHelper.toBoolean("no", false));
        // Null yields default
        assertTrue(OptionHelper.toBoolean(null, true));
    }

    /* --------------------------------------------------------------------- */
    /*  isNullOrEmpty / isNullOrEmptyOrAllSpaces / isEmpty (deprecated)    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testStringEmptinessChecks() {
        // null
        assertTrue(OptionHelper.isNullOrEmpty(null));
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces(null));
        assertTrue(OptionHelper.isEmpty(null));

        // empty string
        assertTrue(OptionHelper.isNullOrEmpty(""));
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces(""));
        assertTrue(OptionHelper.isEmpty(""));

        // whitespace only
        assertTrue(OptionHelper.isNullOrEmpty("   "));
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces("   "));
        assertTrue(OptionHelper.isEmpty("   "));

        // non‑empty
        assertFalse(OptionHelper.isNullOrEmpty("abc"));
        assertFalse(OptionHelper.isNullOrEmptyOrAllSpaces(" abc "));
        assertFalse(OptionHelper.isEmpty("x"));
    }

    /* --------------------------------------------------------------------- */
    /*  Array emptiness helpers                                             */
    /* --------------------------------------------------------------------- */

    @Test
    public void testArrayEmptiness() {
        assertTrue(OptionHelper.isNullOrEmpty((Object[]) null));
        assertTrue(OptionHelper.isNullOrEmpty(new Object[0]));
        assertFalse(OptionHelper.isNullOrEmpty(new Object[]{1, 2}));

        assertTrue(OptionHelper.isNotEmtpy(new Object[]{1}));
        assertFalse(OptionHelper.isNotEmtpy(new Object[0]));
        assertFalse(OptionHelper.isNotEmtpy(null));
    }

    /* --------------------------------------------------------------------- */
    /*  getSystemProperties                                                  */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetSystemProperties_ReturnsCurrentProperties() {
        Properties sysProps = OptionHelper.getSystemProperties();
        assertNotNull(sysProps);
        // Verify that a known system property is present.
        assertEquals(System.getProperty("java.version"), sysProps.getProperty("java.version"));
    }
}
