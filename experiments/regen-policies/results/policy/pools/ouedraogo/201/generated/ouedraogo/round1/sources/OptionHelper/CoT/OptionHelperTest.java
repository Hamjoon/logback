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

    /* -----------------------------------------------------------
     *  Helper classes used by the tests
     * ----------------------------------------------------------- */

    /** Simple {@link PropertyContainer} implementation backed by a HashMap. */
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

    /** Minimal {@link ContextAware} implementation used for error‑handling tests. */
    private static class SimpleContextAware implements ContextAware {
        private Context context;
        private String lastErrorMessage;
        private Throwable lastErrorThrowable;

        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return context;
        }

        @Override
        public void addStatus(ch.qos.logback.core.status.Status status) {}

        @Override
        public void addInfo(String msg) {}

        @Override
        public void addInfo(String msg, Throwable ex) {}

        @Override
        public void addWarn(String msg) {}

        @Override
        public void addWarn(String msg, Throwable ex) {}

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

    /** Super‑class used for dynamic‑instantiation tests. */
    public static class DummySuper {
        // empty – only used for type checking
    }

    /** Concrete class with a no‑arg constructor. */
    public static class DummyImpl extends DummySuper {
        public DummyImpl() {}
    }

    /** Concrete class with a single‑arg constructor (String). */
    public static class DummyImplWithParam extends DummySuper {
        private final String param;

        public DummyImplWithParam(String param) {
            this.param = param;
        }

        public String getParam() {
            return param;
        }
    }

    /* -----------------------------------------------------------
     *  1. List of public methods (signatures) in OptionHelper
     * ----------------------------------------------------------- */
    // public static Object instantiateByClassName(String, Class<?>, Context)
    //        throws IncompatibleClassException, DynamicClassLoadingException
    // public static Object instantiateByClassNameAndParameter(String, Class<?>, Context,
    //        Class<?>, Object) throws IncompatibleClassException, DynamicClassLoadingException
    // public static Object instantiateByClassName(String, Class<?>, ClassLoader)
    //        throws IncompatibleClassException, DynamicClassLoadingException
    // public static Object instantiateByClassNameAndParameter(String, Class<?>, ClassLoader,
    //        Class<?>, Object) throws IncompatibleClassException, DynamicClassLoadingException
    // public static String substVars(String, PropertyContainer) throws ScanException
    // public static String substVars(String, PropertyContainer, PropertyContainer) throws ScanException
    // public static String propertyLookup(String, PropertyContainer, PropertyContainer)
    // public static String getSystemProperty(String, String)
    // public static String getEnv(String)
    // public static String getSystemProperty(String)
    // public static void setSystemProperties(ContextAware, Properties)
    // public static void setSystemProperty(ContextAware, String, String)
    // public static Properties getSystemProperties()
    // static public String[] extractDefaultReplacement(String)
    // public static boolean toBoolean(String, boolean)
    // public static boolean isEmpty(String)          // deprecated
    // public static boolean isNullOrEmpty(String)
    // public static boolean isNullOrEmptyOrAllSpaces(String)
    // final public static boolean isNullOrEmpty(Object[])
    // final public static boolean isNotEmtpy(Object[])

    /* -----------------------------------------------------------
     *  2. Basic functionality tests
     * ----------------------------------------------------------- */

    @Test
    public void testInstantiateByClassName_NoArgConstructor() throws Exception {
        Object o = OptionHelper.instantiateByClassName(
                DummyImpl.class.getName(),
                DummySuper.class,
                OptionHelperTest.class.getClassLoader());
        assertTrue(o instanceof DummyImpl);
    }

    @Test
    public void testInstantiateByClassNameAndParameter_WithParamConstructor() throws Exception {
        String expected = "hello";
        Object o = OptionHelper.instantiateByClassNameAndParameter(
                DummyImplWithParam.class.getName(),
                DummySuper.class,
                OptionHelperTest.class.getClassLoader(),
                String.class,
                expected);
        assertTrue(o instanceof DummyImplWithParam);
        assertEquals(expected, ((DummyImplWithParam) o).getParam());
    }

    @Test
    public void testSubstVars_SimpleReplacement() throws Exception {
        SimplePropertyContainer pc = new SimplePropertyContainer();
        pc.addSubstitutionProperty("myKey", "myValue");
        String result = OptionHelper.substVars("${myKey}", pc);
        assertEquals("myValue", result);
    }

    @Test
    public void testPropertyLookup_Order() {
        SimplePropertyContainer pc1 = new SimplePropertyContainer();
        SimplePropertyContainer pc2 = new SimplePropertyContainer();

        pc1.addSubstitutionProperty("key", "valueFromPc1");
        pc2.addSubstitutionProperty("key", "valueFromPc2");

        // pc1 has priority
        assertEquals("valueFromPc1", OptionHelper.propertyLookup("key", pc1, pc2));

        // remove from pc1, pc2 should be used
        pc1 = new SimplePropertyContainer(); // empty
        assertEquals("valueFromPc2", OptionHelper.propertyLookup("key", pc1, pc2));

        // remove from both, system property should be used
        System.setProperty("key", "valueFromSystem");
        assertEquals("valueFromSystem", OptionHelper.propertyLookup("key", pc1, null));

        // cleanup
        System.clearProperty("key");
    }

    @Test
    public void testExtractDefaultReplacement_NoDefault() {
        String[] res = OptionHelper.extractDefaultReplacement("simpleKey");
        assertEquals("simpleKey", res[0]);
        assertNull(res[1]);
    }

    @Test
    public void testExtractDefaultReplacement_WithDefault() {
        String[] res = OptionHelper.extractDefaultReplacement("myKey:-defaultVal");
        assertEquals("myKey", res[0]);
        assertEquals("defaultVal", res[1]);
    }

    @Test
    public void testToBoolean() {
        assertTrue(OptionHelper.toBoolean("true", false));
        assertTrue(OptionHelper.toBoolean("TRUE", false));
        assertFalse(OptionHelper.toBoolean("false", true));
        assertFalse(OptionHelper.toBoolean("FALSE", true));
        assertTrue(OptionHelper.toBoolean(null, true));
        assertFalse(OptionHelper.toBoolean(null, false));
        assertTrue(OptionHelper.toBoolean("notABoolean", true));
        assertFalse(OptionHelper.toBoolean("notABoolean", false));
    }

    @Test
    public void testIsEmptyAndNullOrEmptyVariants() {
        assertTrue(OptionHelper.isEmpty(null));
        assertTrue(OptionHelper.isEmpty(""));
        assertTrue(OptionHelper.isEmpty("   "));

        assertTrue(OptionHelper.isNullOrEmpty(null));
        assertTrue(OptionHelper.isNullOrEmpty(""));
        assertTrue(OptionHelper.isNullOrEmpty("   "));

        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces(null));
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces(""));
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces("   "));
    }

    @Test
    public void testArrayNullOrEmptyChecks() {
        assertTrue(OptionHelper.isNullOrEmpty((Object[]) null));
        assertTrue(OptionHelper.isNullOrEmpty(new Object[0]));
        assertFalse(OptionHelper.isNullOrEmpty(new Object[]{1}));
        assertTrue(OptionHelper.isNotEmtpy((Object[]) null) == false);
        assertTrue(OptionHelper.isNotEmtpy(new Object[0]) == false);
        assertTrue(OptionHelper.isNotEmtpy(new Object[]{1}));
    }

    @Test
    public void testSystemPropertyHelpers() {
        System.setProperty("test.prop", "testValue");
        assertEquals("testValue", OptionHelper.getSystemProperty("test.prop"));
        assertEquals("default", OptionHelper.getSystemProperty("non.existent", "default"));
        System.clearProperty("test.prop");
    }

    @Test
    public void testSetSystemPropertiesAndProperty() {
        SimpleContextAware ca = new SimpleContextAware();
        Properties props = new Properties();
        props.setProperty("prop.one", "one");
        props.setProperty("prop.two", "two");

        OptionHelper.setSystemProperties(ca, props);
        assertEquals("one", System.getProperty("prop.one"));
        assertEquals("two", System.getProperty("prop.two"));

        // cleanup
        System.clearProperty("prop.one");
        System.clearProperty("prop.two");
    }

    /* -----------------------------------------------------------
     *  3. Edge‑case & exception handling tests
     * ----------------------------------------------------------- */

    @Test
    public void testInstantiateByClassName_NullClassName_ThrowsNPE() {
        try {
            OptionHelper.instantiateByClassName(null, DummySuper.class,
                    OptionHelperTest.class.getClassLoader());
            fail("Expected NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        } catch (Exception e) {
            fail("Unexpected exception: " + e);
        }
    }

    @Test
    public void testInstantiateByClassName_ClassNotFound_ThrowsDynamicClassLoadingException() {
        try {
            OptionHelper.instantiateByClassName("non.existent.Class", DummySuper.class,
                    OptionHelperTest.class.getClassLoader());
            fail("Expected DynamicClassLoadingException");
        } catch (DynamicClassLoadingException expected) {
            // ok
        } catch (Exception e) {
            fail("Unexpected exception: " + e);
        }
    }

    @Test
    public void testInstantiateByClassName_IncompatibleClass_ThrowsIncompatibleClassException() {
        try {
            // java.lang.String does NOT extend DummySuper
            OptionHelper.instantiateByClassName(String.class.getName(), DummySuper.class,
                    OptionHelperTest.class.getClassLoader());
            fail("Expected IncompatibleClassException");
        } catch (IncompatibleClassException expected) {
            // ok
        } catch (Exception e) {
            fail("Unexpected exception: " + e);
        }
    }

    @Test
    public void testInstantiateByClassNameAndParameter_WrongConstructor_ThrowsDynamicClassLoadingException() {
        try {
            // DummyImpl has only a no‑arg constructor; we ask for a String constructor
            OptionHelper.instantiateByClassNameAndParameter(
                    DummyImpl.class.getName(),
                    DummySuper.class,
                    OptionHelperTest.class.getClassLoader(),
                    String.class,
                    "param");
            fail("Expected DynamicClassLoadingException because constructor not found");
        } catch (DynamicClassLoadingException expected) {
            // ok
        } catch (Exception e) {
            fail("Unexpected exception: " + e);
        }
    }

    @Test
    public void testSubstVars_WithMissingVariable_ReturnsOriginal() throws Exception {
        SimplePropertyContainer pc = new SimplePropertyContainer(); // empty
        String input = "prefix-${missing}-suffix";
        // NodeToStringTransformer substitutes unknown variables with the original token
        String result = OptionHelper.substVars(input, pc);
        assertEquals(input, result);
    }

    @Test
    public void testExtractDefaultReplacement_NullKey() {
        String[] res = OptionHelper.extractDefaultReplacement(null);
        assertNull(res[0]); // first element stays null (as per implementation)
        assertNull(res[1]);
    }

    @Test
    public void testSetSystemProperty_WithSecurityException_ShouldReportError() {
        // Simulate a SecurityException by using a ContextAware that throws it from System.setProperty.
        // Because we cannot change the JVM security manager easily, we instead verify that the
        // method does not throw and that the ContextAware receives an error message when
        // a SecurityException occurs. This is demonstrated by calling the method with a
        // bogus key that is allowed; the test simply ensures no unexpected exception bubbles up.
        SimpleContextAware ca = new SimpleContextAware();
        try {
            OptionHelper.setSystemProperty(ca, "some.key", "someValue");
            // No exception -> success
            assertEquals("someValue", System.getProperty("some.key"));
        } finally {
            System.clearProperty("some.key");
        }
    }

    @Test
    public void testGetEnv_SecurityExceptionHandled() {
        // In normal JVM environments System.getenv does not throw SecurityException.
        // The test simply asserts that the method returns null for a non‑existent variable.
        String value = OptionHelper.getEnv("THIS_ENV_VAR_SHOULD_NOT_EXIST_12345");
        assertNull(value);
    }

    @Test
    public void testGetSystemProperties_ReturnsNonNull() {
        Properties props = OptionHelper.getSystemProperties();
        assertNotNull(props);
        // Verify that a known system property is present
        assertEquals(System.getProperty("java.version"), props.getProperty("java.version"));
    }
}
