package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.subst.NodeToStringTransformer;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link OptionHelper}.
 *
 * The test class covers:
 * <ul>
 *   <li>All public methods (including overloads)</li>
 *   <li>Normal behaviour, edge cases and expected exceptions</li>
 *   <li>Utility methods that manipulate system properties / environment variables</li>
 * </ul>
 *
 * No external mocking frameworks are used – concrete helper classes are defined
 * inside the test file where required.
 */
public class OptionHelperTest {

    /* --------------------------------------------------------------------- *
     *  Helper classes used throughout the test suite                         *
     * --------------------------------------------------------------------- */

    /** Simple {@link PropertyContainer} implementation backed by a {@link Properties} map. */
    private static class SimplePropertyContainer implements PropertyContainer {
        private final Properties props = new Properties();

        @Override
        public void addSubstitutionProperty(String key, String value) {
            props.setProperty(key, value);
        }

        @Override
        public String getProperty(String key) {
            return props.getProperty(key);
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            Map<String, String> map = new HashMap<>();
            for (String name : props.stringPropertyNames()) {
                map.put(name, props.getProperty(name));
            }
            return map;
        }
    }

    /** Minimal {@link ContextAware} implementation that records error messages. */
    private static class RecordingContextAware implements ContextAware {
        private String lastErrorMessage;
        private Throwable lastErrorThrowable;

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
            this.lastErrorThrowable = ex;
        }

        public String getLastErrorMessage() {
            return lastErrorMessage;
        }

        public Throwable getLastErrorThrowable() {
            return lastErrorThrowable;
        }
    }

    /** Dummy class used for the instantiate* tests (no‑arg constructor). */
    public static class DummySuper { }

    /** Concrete subclass with a public no‑arg constructor. */
    public static class Dummy extends DummySuper {
        public Dummy() { }
    }

    /** Concrete subclass with a public single‑arg constructor. */
    public static class DummyWithArg extends DummySuper {
        public DummyWithArg(String msg) { }
    }

    /** Class whose constructor deliberately throws an exception. */
    public static class DummyThrowing extends DummySuper {
        public DummyThrowing() {
            throw new RuntimeException("constructor failure");
        }
    }

    private static final String TEST_PROP_KEY = "OptionHelperTestKey";
    private static final String TEST_PROP_VALUE = "OptionHelperTestValue";
    private static final String TEST_ENV_KEY = "PATH"; // generally present on all OSes

    private final Properties originalSystemProperties = new Properties();

    @Before
    public void setUp() {
        // Preserve a copy of the current system properties so we can restore them later.
        originalSystemProperties.putAll(System.getProperties());
    }

    @After
    public void tearDown() {
        // Restore original system properties to avoid side effects on other tests.
        System.setProperties(originalSystemProperties);
    }

    /* --------------------------------------------------------------------- *
     *  instantiateByClassName / instantiateByClassNameAndParameter          *
     * --------------------------------------------------------------------- */

    @Test
    public void instantiateByClassName_successfulNoArg() throws Exception {
        Object o = OptionHelper.instantiateByClassName(
                Dummy.class.getName(),
                DummySuper.class,
                (Context) null);
        assertTrue(o instanceof Dummy);
    }

    @Test(expected = NullPointerException.class)
    public void instantiateByClassName_nullClassName_throwsNPE() throws Exception {
        OptionHelper.instantiateByClassName(null, DummySuper.class, (Context) null);
    }

    @Test(expected = IncompatibleClassException.class)
    public void instantiateByClassName_incompatibleSuperClass_throwsICE() throws Exception {
        // String is NOT assignable to DummySuper
        OptionHelper.instantiateByClassName(
                String.class.getName(),
                DummySuper.class,
                (Context) null);
    }

    @Test(expected = DynamicClassLoadingException.class)
    public void instantiateByClassName_unknownClass_throwsDcle() throws Exception {
        OptionHelper.instantiateByClassName(
                "non.existing.ClassName",
                DummySuper.class,
                (Context) null);
    }

    @Test
    public void instantiateByClassNameAndParameter_successfulWithArg() throws Exception {
        Object o = OptionHelper.instantiateByClassNameAndParameter(
                DummyWithArg.class.getName(),
                DummySuper.class,
                (Context) null,
                String.class,
                "hello");
        assertTrue(o instanceof DummyWithArg);
    }

    @Test(expected = DynamicClassLoadingException.class)
    public void instantiateByClassNameAndParameter_constructorThrows_throwsDcle() throws Exception {
        // The constructor throws RuntimeException -> wrapped into DynamicClassLoadingException
        OptionHelper.instantiateByClassNameAndParameter(
                DummyThrowing.class.getName(),
                DummySuper.class,
                (Context) null,
                null,
                null);
    }

    /* --------------------------------------------------------------------- *
     *  substVars – variable substitution                                    *
     * --------------------------------------------------------------------- */

    @Test
    public void substVars_simpleVariableReplacement() throws Exception {
        SimplePropertyContainer pc = new SimplePropertyContainer();
        pc.addSubstitutionProperty("myVar", "replaced");

        String input = "value=${myVar}";
        String result = OptionHelper.substVars(input, pc);
        assertEquals("value=replaced", result);
    }

    @Test(expected = ScanException.class)
    public void substVars_malformedExpression_throwsScanException() throws Exception {
        // NodeToStringTransformer throws ScanException for malformed syntax
        SimplePropertyContainer pc = new SimplePropertyContainer();
        String malformed = "${unclosed";
        OptionHelper.substVars(malformed, pc);
    }

    @Test(expected = NullPointerException.class)
    public void substVars_nullInput_throwsNPE() throws Exception {
        OptionHelper.substVars(null, new SimplePropertyContainer());
    }

    /* --------------------------------------------------------------------- *
     *  propertyLookup                                                       *
     * --------------------------------------------------------------------- */

    @Test
    public void propertyLookup_respectsLookupOrder() {
        SimplePropertyContainer pc1 = new SimplePropertyContainer();
        SimplePropertyContainer pc2 = new SimplePropertyContainer();

        // 1. pc1 contains the key
        pc1.addSubstitutionProperty(TEST_PROP_KEY, "pc1Value");
        assertEquals("pc1Value", OptionHelper.propertyLookup(TEST_PROP_KEY, pc1, pc2));

        // 2. pc1 missing, pc2 provides
        pc1 = new SimplePropertyContainer(); // empty
        pc2.addSubstitutionProperty(TEST_PROP_KEY, "pc2Value");
        assertEquals("pc2Value", OptionHelper.propertyLookup(TEST_PROP_KEY, pc1, pc2));

        // 3. Neither pc1 nor pc2, fallback to system property
        pc2 = new SimplePropertyContainer(); // empty
        System.setProperty(TEST_PROP_KEY, "sysValue");
        assertEquals("sysValue", OptionHelper.propertyLookup(TEST_PROP_KEY, pc1, pc2));

        // 4. Finally fallback to environment variable
        System.clearProperty(TEST_PROP_KEY);
        String envValue = System.getenv(TEST_PROP_KEY);
        assertEquals(envValue, OptionHelper.propertyLookup(TEST_PROP_KEY, pc1, pc2));
    }

    /* --------------------------------------------------------------------- *
     *  getSystemProperty (String, String) and (String)                      *
     * --------------------------------------------------------------------- */

    @Test
    public void getSystemProperty_withDefault_returnsDefaultWhenMissing() {
        System.clearProperty("non.existing.prop");
        assertEquals("defaultVal", OptionHelper.getSystemProperty("non.existing.prop", "defaultVal"));
    }

    @Test
    public void getSystemProperty_withoutDefault_returnsNullWhenMissing() {
        System.clearProperty("non.existing.prop");
        assertNull(OptionHelper.getSystemProperty("non.existing.prop"));
    }

    @Test
    public void getSystemProperty_returnsActualValue() {
        System.setProperty(TEST_PROP_KEY, TEST_PROP_VALUE);
        assertEquals(TEST_PROP_VALUE, OptionHelper.getSystemProperty(TEST_PROP_KEY));
        assertEquals(TEST_PROP_VALUE,
                OptionHelper.getSystemProperty(TEST_PROP_KEY, "someOtherDefault"));
    }

    /* --------------------------------------------------------------------- *
     *  getEnv                                                               *
     * --------------------------------------------------------------------- */

    @Test
    public void getEnv_existingKey_returnsValueOrNull() {
        // We cannot guarantee a particular env variable, but we can assert that the method
        // does not throw and returns either a non‑null value or null.
        String value = OptionHelper.getEnv(TEST_ENV_KEY);
        // value may be null on some restricted environments – the test only checks stability.
        assertTrue(value == null || value.length() > 0);
    }

    /* --------------------------------------------------------------------- *
     *  setSystemProperties / setSystemProperty                              *
     * --------------------------------------------------------------------- */

    @Test
    public void setSystemProperties_setsAllProvidedProperties() {
        Properties props = new Properties();
        props.setProperty("p1", "v1");
        props.setProperty("p2", "v2");

        OptionHelper.setSystemProperties(new RecordingContextAware(), props);

        assertEquals("v1", System.getProperty("p1"));
        assertEquals("v2", System.getProperty("p2"));
    }

    @Test
    public void setSystemProperty_handlesSecurityException() {
        // Install a SecurityManager that forbids setting system properties.
        SecurityManager original = System.getSecurityManager();
        try {
            System.setSecurityManager(new SecurityManager() {
                @Override
                public void checkPermission(java.security.Permission perm) {
                    // allow everything else
                }

                @Override
                public void checkPropertyAccess(String key) {
                    // allow read
                }

                @Override
                public void checkPermission(java.security.Permission perm, Object context) {
                    // allow
                }

                @Override
                public void checkSetFactory() { }

                @Override
                public void checkWrite(String file) { }

                @Override
                public void checkSecurityAccess(String target) { }

                @Override
                public void checkSystemClipboardAccess() { }

                @Override
                public void checkRead(String file) { }

                @Override
                public void checkPropertyAccess(String key, String value) {
                    // do nothing
                }

                @Override
                public void checkMemberAccess(Class<?> clazz, java.lang.reflect.Member member) { }

                @Override
                public void checkSetFactory(String name) { }

                @Override
                public void checkPermission(Permission perm, Object context) { }

                @Override
                public void checkPackageAccess(String pkg) { }

                @Override
                public void checkPackageDefinition(String pkg) { }

                @Override
                public void checkExec(String cmd) { }

                @Override
                public void checkCreateClassLoader() { }

                @Override
                public void checkAccess(Thread t) { }

                @Override
                public void checkAccess(ThreadGroup g) { }

                @Override
                public void checkPrintJobAccess() { }

                @Override
                public void checkMulticast(java.net.InetAddress maddr) { }

                @Override
                public void checkLink(String lib) { }

                @Override
                public void checkListen(int port) { }

                @Override
                public void checkListen(String host, int port) { }

                @Override
                public void checkConnect(String host, int port) { }

                @Override
                public void checkConnect(String host, int port, Object context) { }

                @Override
                public void checkAccept(String host, int port) { }

                @Override
                public void checkPermission(java.security.Permission perm) {
                    // allow everything except setting system properties
                    if (perm instanceof java.util.PropertyPermission && "write".equals(perm.getActions())) {
                        throw new SecurityException("disallowed");
                    }
                }
            });

            RecordingContextAware ca = new RecordingContextAware();
            OptionHelper.setSystemProperty(ca, "shouldFail", "value");

            // Property should not be set
            assertNull(System.getProperty("shouldFail"));
            // ContextAware must have recorded an error
            assertNotNull(ca.getLastErrorMessage());
            assertTrue(ca.getLastErrorMessage().contains("Failed to set system property"));
        } finally {
            System.setSecurityManager(original);
        }
    }

    /* --------------------------------------------------------------------- *
     *  getSystemProperties                                                   *
     * --------------------------------------------------------------------- */

    @Test
    public void getSystemProperties_returnsCurrentSystemProperties() {
        Properties props = OptionHelper.getSystemProperties();
        assertNotNull(props);
        // The returned object should contain at least the property we set in the test.
        System.setProperty(TEST_PROP_KEY, TEST_PROP_VALUE);
        assertEquals(TEST_PROP_VALUE, props.getProperty(TEST_PROP_KEY));
    }

    /* --------------------------------------------------------------------- *
     *  extractDefaultReplacement                                             *
     * --------------------------------------------------------------------- */

    @Test
    public void extractDefaultReplacement_nullKey_returnsArrayWithNulls() {
        String[] result = OptionHelper.extractDefaultReplacement(null);
        assertEquals(2, result.length);
        assertNull(result[0]);
        assertNull(result[1]);
    }

    @Test
    public void extractDefaultReplacement_withoutDefault_returnsKeyOnly() {
        String[] result = OptionHelper.extractDefaultReplacement("myKey");
        assertEquals("myKey", result[0]);
        assertNull(result[1]);
    }

    @Test
    public void extractDefaultReplacement_withDefault_returnsBothParts() {
        String[] result = OptionHelper.extractDefaultReplacement("myKey:-defaultVal");
        assertEquals("myKey", result[0]);
        assertEquals("defaultVal", result[1]);
    }

    /* --------------------------------------------------------------------- *
     *  toBoolean                                                             *
     * --------------------------------------------------------------------- */

    @Test
    public void toBoolean_recognisesTrueAndFalse() {
        assertTrue(OptionHelper.toBoolean("true", false));
        assertTrue(OptionHelper.toBoolean("TRUE", false));
        assertFalse(OptionHelper.toBoolean("false", true));
        assertFalse(OptionHelper.toBoolean("FALSE", true));
    }

    @Test
    public void toBoolean_ignoresCaseAndWhitespace() {
        assertTrue(OptionHelper.toBoolean("  TrUe  ", false));
        assertFalse(OptionHelper.toBoolean("\tfalse\n", true));
    }

    @Test
    public void toBoolean_unknownValue_returnsDefault() {
        assertTrue(OptionHelper.toBoolean("yes", true));
        assertFalse(OptionHelper.toBoolean("no", false));
    }

    @Test
    public void toBoolean_nullValue_returnsDefault() {
        assertTrue(OptionHelper.toBoolean(null, true));
        assertFalse(OptionHelper.toBoolean(null, false));
    }

    /* --------------------------------------------------------------------- *
     *  isEmpty (deprecated) – delegates to isNullOrEmptyOrAllSpaces       *
     * --------------------------------------------------------------------- */

    @Test
    public void isEmpty_delegatesCorrectly() {
        assertTrue(OptionHelper.isEmpty(null));
        assertTrue(OptionHelper.isEmpty(""));
        assertTrue(OptionHelper.isEmpty("   "));
        assertFalse(OptionHelper.isEmpty("x"));
    }

    /* --------------------------------------------------------------------- *
     *  isNullOrEmpty / isNullOrEmptyOrAllSpaces                            *
     * --------------------------------------------------------------------- */

    @Test
    public void isNullOrEmpty_behaviour() {
        assertTrue(OptionHelper.isNullOrEmpty(null));
        assertTrue(OptionHelper.isNullOrEmpty(""));
        assertTrue(OptionHelper.isNullOrEmpty("   "));
        assertFalse(OptionHelper.isNullOrEmpty("a"));
    }

    @Test
    public void isNullOrEmptyOrAllSpaces_behaviour() {
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces(null));
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces(""));
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces("   "));
        assertFalse(OptionHelper.isNullOrEmptyOrAllSpaces("b"));
    }

    /* --------------------------------------------------------------------- *
     *  isNullOrEmpty(Object[]) / isNotEmtpy(Object[])                       *
     * --------------------------------------------------------------------- */

    @Test
    public void isNullOrEmptyArray_behaviour() {
        assertTrue(OptionHelper.isNullOrEmpty((Object[]) null));
        assertTrue(OptionHelper.isNullOrEmpty(new Object[0]));
        assertFalse(OptionHelper.isNullOrEmpty(new Object[] { "x" }));
    }

    @Test
    public void isNotEmtpyArray_behaviour() {
        assertFalse(OptionHelper.isNotEmtpy((Object[]) null));
        assertFalse(OptionHelper.isNotEmtpy(new Object[0]));
        assertTrue(OptionHelper.isNotEmtpy(new Object[] { "x", "y" }));
    }
}
