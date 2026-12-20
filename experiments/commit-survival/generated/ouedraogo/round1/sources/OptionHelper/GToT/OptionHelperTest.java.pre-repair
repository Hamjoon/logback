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

import java.lang.reflect.Constructor;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import static org.junit.Assert.*;

public class OptionHelperTest {

    /* --------------------------------------------------------------
     *  Helper stub implementations (no external mocking)
     * -------------------------------------------------------------- */

    /** Minimal {@link PropertyContainer} implementation used in tests. */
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
            return Collections.unmodifiableMap(map);
        }
    }

    /** Minimal {@link ContextAware} implementation used in tests. */
    private static class SimpleContextAware implements ContextAware {
        private final StringBuilder errors = new StringBuilder();

        @Override
        public void setContext(Context context) { /* no‑op */ }

        @Override
        public Context getContext() { return null; }

        @Override
        public void addStatus(Status status) { /* no‑op */ }

        @Override
        public void addInfo(String msg) { /* no‑op */ }

        @Override
        public void addInfo(String msg, Throwable ex) { /* no‑op */ }

        @Override
        public void addWarn(String msg) { /* no‑op */ }

        @Override
        public void addWarn(String msg, Throwable ex) { /* no‑op */ }

        @Override
        public void addError(String msg) {
            errors.append(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errors.append(msg).append(": ").append(ex.getMessage());
        }

        String getErrors() {
            return errors.toString();
        }
    }

    /** Class with public no‑arg constructor – used for instantiate tests. */
    public static class NoArgClass {
        public NoArgClass() { }
    }

    /** Class with a constructor that takes a single String argument. */
    public static class ArgClass {
        private final String value;

        public ArgClass(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }
    }

    /** Class that does NOT extend the requested super‑type – used for incompatibility test. */
    public static class UnrelatedClass { }

    private String originalSystemProperty;

    @Before
    public void setUp() {
        // preserve a system property that we might manipulate
        originalSystemProperty = System.getProperty("optionhelper.test.prop");
    }

    @After
    public void tearDown() {
        // restore the original value (or clear if it was null)
        if (originalSystemProperty != null) {
            System.setProperty("optionhelper.test.prop", originalSystemProperty);
        } else {
            System.clearProperty("optionhelper.test.prop");
        }
    }

    /* --------------------------------------------------------------
     *  Tests for instantiateByClassName / instantiateByClassNameAndParameter
     * -------------------------------------------------------------- */

    @Test
    public void testInstantiateByClassName_NoArg_Success() throws Exception {
        Object obj = OptionHelper.instantiateByClassName(
                NoArgClass.class.getName(),
                Object.class,
                this.getClass().getClassLoader());

        assertNotNull(obj);
        assertTrue(obj instanceof NoArgClass);
    }

    @Test
    public void testInstantiateByClassNameAndParameter_WithArg_Success() throws Exception {
        Object obj = OptionHelper.instantiateByClassNameAndParameter(
                ArgClass.class.getName(),
                Object.class,
                this.getClass().getClassLoader(),
                String.class,
                "hello");

        assertNotNull(obj);
        assertTrue(obj instanceof ArgClass);
        assertEquals("hello", ((ArgClass) obj).getValue());
    }

    @Test(expected = NullPointerException.class)
    public void testInstantiateByClassName_NullClassName_ThrowsNPE() throws Exception {
        OptionHelper.instantiateByClassName(null, Object.class, this.getClass().getClassLoader());
    }

    @Test
    public void testInstantiateByClassName_ClassNotFound_ThrowsDynamicClassLoadingException() {
        try {
            OptionHelper.instantiateByClassName(
                    "non.existent.ClassName",
                    Object.class,
                    this.getClass().getClassLoader());
            fail("Expected DynamicClassLoadingException");
        } catch (DynamicClassLoadingException e) {
            assertTrue(e.getMessage().contains("Failed to instantiate type"));
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    @Test
    public void testInstantiateByClassName_IncompatibleClass_ThrowsIncompatibleClassException() {
        try {
            OptionHelper.instantiateByClassName(
                    UnrelatedClass.class.getName(),
                    NoArgClass.class,   // expecting a subclass of NoArgClass
                    this.getClass().getClassLoader());
            fail("Expected IncompatibleClassException");
        } catch (IncompatibleClassException e) {
            // expected
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    /* --------------------------------------------------------------
     *  Tests for variable substitution (substVars)
     * -------------------------------------------------------------- */

    @Test
    public void testSubstVars_NoPlaceholders_ReturnsSameString() throws Exception {
        SimplePropertyContainer pc = new SimplePropertyContainer();
        String input = "plain text";
        String result = OptionHelper.substVars(input, pc);
        assertEquals(input, result);
    }

    @Test
    public void testSubstVars_WithPlaceholder_UsesPropertyContainer() throws Exception {
        SimplePropertyContainer pc = new SimplePropertyContainer();
        pc.put("name", "World");
        String input = "Hello ${name}";
        // NodeToStringTransformer substitutes ${...} automatically
        String result = OptionHelper.substVars(input, pc);
        assertEquals("Hello World", result);
    }

    @Test(expected = ScanException.class)
    public void testSubstVars_MalformedPlaceholder_ThrowsScanException() throws Exception {
        SimplePropertyContainer pc = new SimplePropertyContainer();
        // malformed: missing closing '}'
        String input = "Hello ${name";
        OptionHelper.substVars(input, pc);
    }

    /* --------------------------------------------------------------
     *  Tests for propertyLookup
     * -------------------------------------------------------------- */

    @Test
    public void testPropertyLookup_FindsInFirstContainer() {
        SimplePropertyContainer pc1 = new SimplePropertyContainer();
        SimplePropertyContainer pc2 = new SimplePropertyContainer();
        pc1.put("key", "value1");
        pc2.put("key", "value2");
        assertEquals("value1", OptionHelper.propertyLookup("key", pc1, pc2));
    }

    @Test
    public void testPropertyLookup_FallsBackToSecondContainer() {
        SimplePropertyContainer pc1 = new SimplePropertyContainer();
        SimplePropertyContainer pc2 = new SimplePropertyContainer();
        pc2.put("key", "value2");
        assertEquals("value2", OptionHelper.propertyLookup("key", pc1, pc2));
    }

    @Test
    public void testPropertyLookup_FallsBackToSystemProperty() {
        SimplePropertyContainer pc1 = new SimplePropertyContainer();
        SimplePropertyContainer pc2 = new SimplePropertyContainer();
        System.setProperty("optionhelper.test.prop", "sysValue");
        assertEquals("sysValue", OptionHelper.propertyLookup("optionhelper.test.prop", pc1, pc2));
    }

    @Test
    public void testPropertyLookup_FallsBackToEnv() {
        SimplePropertyContainer pc1 = new SimplePropertyContainer();
        SimplePropertyContainer pc2 = new SimplePropertyContainer();
        // Most CI environments have "PATH" defined; we use it as a known env variable.
        String envValue = System.getenv("PATH");
        if (envValue != null) {
            assertEquals(envValue, OptionHelper.propertyLookup("PATH", pc1, pc2));
        }
    }

    /* --------------------------------------------------------------
     *  Tests for system property helpers
     * -------------------------------------------------------------- */

    @Test
    public void testGetSystemProperty_WithDefault() {
        System.setProperty("optionhelper.test.prop", "present");
        assertEquals("present", OptionHelper.getSystemProperty("optionhelper.test.prop", "default"));
        System.clearProperty("optionhelper.test.prop");
        assertEquals("default", OptionHelper.getSystemProperty("optionhelper.test.prop", "default"));
    }

    @Test
    public void testGetSystemProperty_NoDefault() {
        System.setProperty("optionhelper.test.prop", "present");
        assertEquals("present", OptionHelper.getSystemProperty("optionhelper.test.prop"));
        System.clearProperty("optionhelper.test.prop");
        assertNull(OptionHelper.getSystemProperty("optionhelper.test.prop"));
    }

    @Test
    public void testGetEnv_ReturnsValueOrNull() {
        // Use a standard environment variable that is very likely to exist.
        String path = OptionHelper.getEnv("PATH");
        if (path != null) {
            assertEquals(System.getenv("PATH"), path);
        } else {
            // If the CI environment hides PATH, the method should simply return null.
            assertNull(path);
        }
    }

    @Test
    public void testSetSystemProperty_Success() {
        SimpleContextAware ca = new SimpleContextAware();
        OptionHelper.setSystemProperty(ca, "optionhelper.test.prop", "newValue");
        assertEquals("newValue", System.getProperty("optionhelper.test.prop"));
    }

    @Test
    public void testSetSystemProperty_SecurityExceptionHandled() {
        // Simulate a SecurityException by installing a restrictive SecurityManager.
        // The test restores the original manager afterwards.
        SecurityManager original = System.getSecurityManager();
        try {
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
                    throw new SecurityException("disallowed");
                }

                @Override
                public void checkSetFactory() {
                    throw new SecurityException("disallowed");
                }

                @Override
                public void checkWrite(String file) {
                    throw new SecurityException("disallowed");
                }
            });
            SimpleContextAware ca = new SimpleContextAware();
            OptionHelper.setSystemProperty(ca, "optionhelper.test.prop", "value");
            assertTrue(ca.getErrors().contains("Failed to set system property"));
        } finally {
            System.setSecurityManager(original);
        }
    }

    @Test
    public void testSetSystemProperties_IteratesAllEntries() {
        SimpleContextAware ca = new SimpleContextAware();
        Properties props = new Properties();
        props.setProperty("p1", "v1");
        props.setProperty("p2", "v2");
        OptionHelper.setSystemProperties(ca, props);
        assertEquals("v1", System.getProperty("p1"));
        assertEquals("v2", System.getProperty("p2"));
    }

    @Test
    public void testGetSystemProperties_ReturnsNonNull() {
        Properties props = OptionHelper.getSystemProperties();
        assertNotNull(props);
        // The returned Properties should contain at least the "java.version" key.
        assertNotNull(props.getProperty("java.version"));
    }

    /* --------------------------------------------------------------
     *  Tests for extractDefaultReplacement
     * -------------------------------------------------------------- */

    @Test
    public void testExtractDefaultReplacement_NoDefault() {
        String[] result = OptionHelper.extractDefaultReplacement("simpleKey");
        assertEquals("simpleKey", result[0]);
        assertNull(result[1]);
    }

    @Test
    public void testExtractDefaultReplacement_WithDefault() {
        String[] result = OptionHelper.extractDefaultReplacement("key:-defaultVal");
        assertEquals("key", result[0]);
        assertEquals("defaultVal", result[1]);
    }

    @Test
    public void testExtractDefaultReplacement_NullKey() {
        String[] result = OptionHelper.extractDefaultReplacement(null);
        assertNull(result[0]);
        assertNull(result[1]);
    }

    /* --------------------------------------------------------------
     *  Tests for toBoolean
     * -------------------------------------------------------------- */

    @Test
    public void testToBoolean_NullReturnsDefault() {
        assertTrue(OptionHelper.toBoolean(null, true));
        assertFalse(OptionHelper.toBoolean(null, false));
    }

    @Test
    public void testToBoolean_ValidValues() {
        assertTrue(OptionHelper.toBoolean("true", false));
        assertFalse(OptionHelper.toBoolean("false", true));
        assertTrue(OptionHelper.toBoolean("  TrUe  ", false));
        assertFalse(OptionHelper.toBoolean("\tFALSE\n", true));
    }

    @Test
    public void testToBoolean_InvalidReturnsDefault() {
        assertTrue(OptionHelper.toBoolean("yes", true));
        assertFalse(OptionHelper.toBoolean("no", false));
    }

    /* --------------------------------------------------------------
     *  Tests for isEmpty / isNullOrEmpty (String)
     * -------------------------------------------------------------- */

    @Test
    public void testIsEmpty_DelegatesToIsNullOrEmpty() {
        assertTrue(OptionHelper.isEmpty(null));
        assertTrue(OptionHelper.isEmpty(""));
        assertTrue(OptionHelper.isEmpty("   "));
        assertFalse(OptionHelper.isEmpty("x"));
    }

    @Test
    public void testIsNullOrEmpty_VariousInputs() {
        assertTrue(OptionHelper.isNullOrEmpty(null));
        assertTrue(OptionHelper.isNullOrEmpty(""));
        assertTrue(OptionHelper.isNullOrEmpty("   "));
        assertFalse(OptionHelper.isNullOrEmpty("a"));
        assertFalse(OptionHelper.isNullOrEmpty(" a "));
    }

    /* --------------------------------------------------------------
     *  Tests for array utilities
     * -------------------------------------------------------------- */

    @Test
    public void testIsNullOrEmpty_Array() {
        assertTrue(OptionHelper.isNullOrEmpty((Object[]) null));
        assertTrue(OptionHelper.isNullOrEmpty(new Object[0]));
        assertFalse(OptionHelper.isNullOrEmpty(new Object[] { "x" }));
    }

    @Test
    public void testIsNotEmtpy_Array() {
        assertFalse(OptionHelper.isNotEmtpy(null));
        assertFalse(OptionHelper.isNotEmtpy(new Object[0]));
        assertTrue(OptionHelper.isNotEmtpy(new Object[] { "x", "y" }));
    }
}
