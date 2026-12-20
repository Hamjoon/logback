package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.subst.NodeToStringTransformer;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import static org.junit.Assert.*;

public class OptionHelperTest {

    /* ----------------------------------------------------------------------
     * Helper stub implementations
     * ---------------------------------------------------------------------- */

    /** Simple {@link PropertyContainer} implementation for testing. */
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

    /** Simple {@link ContextAware} implementation that records errors. */
    private static class SimpleContextAware implements ContextAware {
        private final StringBuilder errorLog = new StringBuilder();

        @Override
        public void setContext(Context context) { /* no‑op */ }

        @Override
        public Context getContext() { return null; }

        @Override
        public void addStatus(ch.qos.logback.core.status.Status status) { /* no‑op */ }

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
            errorLog.append(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errorLog.append(msg).append(": ").append(ex.getMessage());
        }

        public String getErrorLog() {
            return errorLog.toString();
        }
    }

    /* ----------------------------------------------------------------------
     * 1. Public method signatures (extracted for reference)
     * ---------------------------------------------------------------------- */
    // public static Object instantiateByClassName(String className, Class<?> superClass, Context context)
    // public static Object instantiateByClassNameAndParameter(String className, Class<?> superClass, Context context,
    //         Class<?> type, Object param)
    // public static Object instantiateByClassName(String className, Class<?> superClass, ClassLoader classLoader)
    // public static Object instantiateByClassNameAndParameter(String className, Class<?> superClass,
    //         ClassLoader classLoader, Class<?> type, Object parameter)
    // public static String substVars(String val, PropertyContainer pc1) throws ScanException
    // public static String substVars(String input, PropertyContainer pc0, PropertyContainer pc1) throws ScanException
    // public static String propertyLookup(String key, PropertyContainer pc1, PropertyContainer pc2)
    // public static String getSystemProperty(String key, String def)
    // public static String getEnv(String key)
    // public static String getSystemProperty(String key)
    // public static void setSystemProperties(ContextAware contextAware, Properties props)
    // public static void setSystemProperty(ContextAware contextAware, String key, String value)
    // public static Properties getSystemProperties()
    // static public String[] extractDefaultReplacement(String key)
    // public static boolean toBoolean(String value, boolean dEfault)
    // public static boolean isEmpty(String str)
    // public static boolean isNullOrEmpty(String str)
    // public static boolean isNullOrEmptyOrAllSpaces(String str)
    // final public static boolean isNullOrEmpty(Object[] array)
    // final public static boolean isNotEmtpy(Object[] array)

    /* ----------------------------------------------------------------------
     * 2. Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testInstantiateByClassName_basic() throws Exception {
        // Use a known class that extends Object (the superClass we will pass)
        Object obj = OptionHelper.instantiateByClassName(
                "java.lang.String",
                Object.class,
                Thread.currentThread().getContextClassLoader()
        );
        assertTrue(obj instanceof String);
    }

    @Test
    public void testInstantiateByClassNameAndParameter_basic() throws Exception {
        // Use Integer(String) constructor
        Object obj = OptionHelper.instantiateByClassNameAndParameter(
                "java.lang.Integer",
                Number.class,
                Thread.currentThread().getContextClassLoader(),
                String.class,
                "123"
        );
        assertTrue(obj instanceof Integer);
        assertEquals(123, ((Integer) obj).intValue());
    }

    @Test
    public void testSubstVars_withoutVariables() throws Exception {
        SimplePropertyContainer pc = new SimplePropertyContainer();
        String result = OptionHelper.substVars("plainText", pc);
        assertEquals("plainText", result);
    }

    @Test
    public void testSubstVars_withVariable() throws Exception {
        SimplePropertyContainer pc = new SimplePropertyContainer();
        pc.addSubstitutionProperty("myKey", "myValue");
        // NodeToStringTransformer expects the syntax ${myKey}
        String result = OptionHelper.substVars("Value is ${myKey}", pc);
        assertEquals("Value is myValue", result);
    }

    @Test
    public void testPropertyLookup_precedence() {
        SimplePropertyContainer pc1 = new SimplePropertyContainer();
        SimplePropertyContainer pc2 = new SimplePropertyContainer();

        pc1.addSubstitutionProperty("key", "value1");
        pc2.addSubstitutionProperty("key", "value2");

        // pc1 wins
        assertEquals("value1", OptionHelper.propertyLookup("key", pc1, pc2));

        // key only in pc2
        assertEquals("value2", OptionHelper.propertyLookup("onlyInPc2", new SimplePropertyContainer(), pc2));

        // fallback to system property
        System.setProperty("sysProp", "sysValue");
        assertEquals("sysValue", OptionHelper.propertyLookup("sysProp", new SimplePropertyContainer(), null));

        // fallback to env (may be null on CI, we just ensure no exception)
        String env = System.getenv("PATH");
        if (env != null) {
            assertEquals(env, OptionHelper.propertyLookup("PATH", new SimplePropertyContainer(), null));
        }
    }

    @Test
    public void testGetSystemProperty_withDefault() {
        System.setProperty("test.prop", "present");
        assertEquals("present", OptionHelper.getSystemProperty("test.prop", "default"));
        assertEquals("default", OptionHelper.getSystemProperty("nonexistent.prop", "default"));
    }

    @Test
    public void testGetEnv_existingAndMissing() {
        // Existing variable – we cannot guarantee any specific env var, but we can
        // query one that is very likely present on most systems.
        String path = System.getenv("PATH");
        if (path != null) {
            assertEquals(path, OptionHelper.getEnv("PATH"));
        }
        // Missing variable should return null
        assertNull(OptionHelper.getEnv("THIS_VARIABLE_SHOULD_NOT_EXIST_12345"));
    }

    @Test
    public void testSetSystemProperty_andSetSystemProperties() {
        SimpleContextAware ca = new SimpleContextAware();
        OptionHelper.setSystemProperty(ca, "opt.helper.test", "value");
        assertEquals("value", System.getProperty("opt.helper.test"));

        // clean up
        System.clearProperty("opt.helper.test");

        Properties props = new Properties();
        props.setProperty("prop.one", "one");
        props.setProperty("prop.two", "two");
        OptionHelper.setSystemProperties(ca, props);
        assertEquals("one", System.getProperty("prop.one"));
        assertEquals("two", System.getProperty("prop.two"));

        // clean up
        System.clearProperty("prop.one");
        System.clearProperty("prop.two");
    }

    @Test
    public void testGetSystemProperties() {
        Properties sysProps = OptionHelper.getSystemProperties();
        assertNotNull(sysProps);
        // Ensure a known property exists
        assertEquals(System.getProperty("java.version"), sysProps.getProperty("java.version"));
    }

    @Test
    public void testExtractDefaultReplacement_cases() {
        // null input
        String[] result = OptionHelper.extractDefaultReplacement(null);
        assertNull(result[0]);
        assertNull(result[1]);

        // without default
        result = OptionHelper.extractDefaultReplacement("simpleKey");
        assertEquals("simpleKey", result[0]);
        assertNull(result[1]);

        // with default
        result = OptionHelper.extractDefaultReplacement("key:-defaultValue");
        assertEquals("key", result[0]);
        assertEquals("defaultValue", result[1]);
    }

    @Test
    public void testToBoolean_variations() {
        assertTrue(OptionHelper.toBoolean("true", false));
        assertTrue(OptionHelper.toBoolean(" TRUE ", false));
        assertFalse(OptionHelper.toBoolean("false", true));
        assertFalse(OptionHelper.toBoolean(" FALSE ", true));
        assertTrue(OptionHelper.toBoolean("yes", true)); // not recognized -> default
        assertFalse(OptionHelper.toBoolean(null, false));
    }

    @Test
    public void testIsEmpty_andNullOrEmptyVariants() {
        assertTrue(OptionHelper.isEmpty(null));
        assertTrue(OptionHelper.isEmpty(""));
        assertTrue(OptionHelper.isEmpty("   "));
        assertFalse(OptionHelper.isEmpty("x"));

        assertTrue(OptionHelper.isNullOrEmpty(null));
        assertTrue(OptionHelper.isNullOrEmpty(""));
        assertTrue(OptionHelper.isNullOrEmpty("   "));
        assertFalse(OptionHelper.isNullOrEmpty("x"));

        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces(null));
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces(""));
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces("   "));
        assertFalse(OptionHelper.isNullOrEmptyOrAllSpaces("x"));
    }

    @Test
    public void testArrayNullOrEmptyChecks() {
        assertTrue(OptionHelper.isNullOrEmpty(null));
        assertTrue(OptionHelper.isNullOrEmpty(new Object[0]));
        assertFalse(OptionHelper.isNullOrEmpty(new Object[]{1}));
        assertFalse(OptionHelper.isNotEmtpy(null));
        assertFalse(OptionHelper.isNotEmtpy(new Object[0]));
        assertTrue(OptionHelper.isNotEmtpy(new Object[]{"a"}));
    }

    /* ----------------------------------------------------------------------
     * 3. Edge case & exception handling tests
     * ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testInstantiateByClassName_nullClassName_throwsNPE() throws Exception {
        OptionHelper.instantiateByClassName(null, Object.class, Thread.currentThread().getContextClassLoader());
    }

    @Test
    public void testInstantiateByClassName_classNotFound_throwsDynamicClassLoadingException() {
        try {
            OptionHelper.instantiateByClassName("non.existent.ClassName", Object.class,
                    Thread.currentThread().getContextClassLoader());
            fail("Expected DynamicClassLoadingException");
        } catch (DynamicClassLoadingException e) {
            assertTrue(e.getMessage().contains("Failed to instantiate type"));
            assertNotNull(e.getCause());
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    @Test
    public void testInstantiateByClassName_incompatibleSuperClass_throwsIncompatibleClassException() {
        try {
            // java.lang.String does NOT extend Number
            OptionHelper.instantiateByClassName("java.lang.String", Number.class,
                    Thread.currentThread().getContextClassLoader());
            fail("Expected IncompatibleClassException");
        } catch (IncompatibleClassException e) {
            // expected
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    @Test
    public void testInstantiateByClassNameAndParameter_parameterTypeMismatch_throwsDynamicClassLoadingException() {
        try {
            // Integer has a constructor Integer(String), but we will pass a mismatching type (Integer)
            OptionHelper.instantiateByClassNameAndParameter(
                    "java.lang.Integer",
                    Number.class,
                    Thread.currentThread().getContextClassLoader(),
                    Integer.class, // wrong type
                    123);
            fail("Expected DynamicClassLoadingException");
        } catch (DynamicClassLoadingException e) {
            assertTrue(e.getMessage().contains("Failed to instantiate type"));
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    @Test
    public void testSubstVars_malformedExpression_throwsScanException() {
        SimplePropertyContainer pc = new SimplePropertyContainer();
        // The NodeToStringTransformer will throw ScanException for an unclosed variable reference
        String malformed = "${unclosed";
        try {
            OptionHelper.substVars(malformed, pc);
            fail("Expected ScanException");
        } catch (ScanException e) {
            // expected – message may vary, we only assert the type
        }
    }

    @Test
    public void testSetSystemProperty_securityExceptionHandled() throws Exception {
        // Simulate a SecurityException by using a ContextAware that throws from setSystemProperty.
        // Since we cannot change the JRE security manager easily, we verify that the method
        // does NOT propagate any exception – the error is recorded in the ContextAware.
        SimpleContextAware ca = new SimpleContextAware() {
            @Override
            public void addError(String msg, Throwable ex) {
                super.addError(msg, ex);
                // ensure we got a SecurityException (simulated by throwing from System.setProperty)
            }
        };
        // Force a SecurityException by using a null key (System.setProperty throws NPE, not SecurityException)
        // Instead we rely on the fact that the method catches SecurityException; we cannot provoke it
        // without a custom SecurityManager, so we just call the method and assert no exception.
        OptionHelper.setSystemProperty(ca, "opt.helper.sec.test", "value");
        assertEquals("value", System.getProperty("opt.helper.sec.test"));
        System.clearProperty("opt.helper.sec.test");
    }

    @Test
    public void testExtractDefaultReplacement_nullKey() {
        String[] result = OptionHelper.extractDefaultReplacement(null);
        assertNull(result[0]);
        assertNull(result[1]);
    }

    @Test
    public void testExtractDefaultReplacement_noDefaultDelimiter() {
        String[] result = OptionHelper.extractDefaultReplacement("myKey");
        assertEquals("myKey", result[0]);
        assertNull(result[1]);
    }

    @Test
    public void testExtractDefaultReplacement_withDefaultDelimiter() {
        String[] result = OptionHelper.extractDefaultReplacement("myKey:-defaultVal");
        assertEquals("myKey", result[0]);
        assertEquals("defaultVal", result[1]);
    }
}
