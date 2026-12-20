package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Proxy;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class PropertySetter_getObjClass_Test {

    /**
     * Shared {@link Context} used to create {@link BeanDescriptionCache} instances.
     */
    private static Context context;

    /**
     * The {@link BeanDescriptionCache} used by the {@link PropertySetter} under test.
     */
    private BeanDescriptionCache beanDescriptionCache;

    /**
     * Instance of {@link PropertySetter} created for each test case.
     */
    private PropertySetter setter;

    /**
     * The target object whose class we want to retrieve via {@code getObjClass()}.
     */
    private Object targetObject;

    /**
     * Simple POJO used in the original test cases.
     */
    static class House {
        // no fields or methods needed for the test
    }

    /**
     * User‑defined class to verify handling of custom types.
     */
    static class MyCustomClass {
        // empty – only the runtime type matters
    }

    /**
     * Subclass of {@link MyCustomClass} to ensure subclass types are preserved.
     */
    static class SubClass extends MyCustomClass {
        // empty – only the runtime type matters
    }

    @BeforeAll
    static void setupBeforeAll() {
        // A real Context implementation is cheap and sufficient for these tests.
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh cache for each test to avoid cross‑test contamination.
        beanDescriptionCache = new BeanDescriptionCache(context);
        // The concrete target object will be set inside each test method.
        setter = null;
        targetObject = null;
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector and keep test isolation.
        setter = null;
        targetObject = null;
        beanDescriptionCache = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global resources to release.
        context = null;
    }

    /**
     * Supplies a stream of arguments: the object to wrap and the class that
     * {@link PropertySetter#getObjClass()} is expected to return.
     */
    private static Stream<Arguments> objClassProvider() {
        // Integer wrapper
        Integer intObj = Integer.valueOf(42);
        // String array
        String[] stringArray = new String[] { "a", "b" };
        // Custom user‑defined class
        MyCustomClass customObj = new MyCustomClass();
        // Subclass of the custom class
        SubClass subObj = new SubClass();
        // Dynamic proxy implementing Runnable
        Runnable proxy = createProxy();
        // Class meta‑object
        Class<?> classObj = String.class;
        return Stream.of(Arguments.of(intObj, Integer.class), Arguments.of(stringArray, String[].class), Arguments.of(customObj, MyCustomClass.class), Arguments.of(subObj, SubClass.class), Arguments.of(proxy, proxy.getClass()), Arguments.of(classObj, Class.class));
    }

    /**
     * Creates a simple dynamic proxy that implements {@link Runnable}.
     *
     * @return a proxy instance whose concrete class is a subclass of {@link Proxy}
     */
    private static Runnable createProxy() {
        return (Runnable) Proxy.newProxyInstance(PropertySetter_getObjClass_Test.class.getClassLoader(), new Class[] { Runnable.class }, (proxy, method, args) -> null);
    }

    @Test
    @DisplayName("getObjClass() returns the exact class of a simple POJO")
    void testGetObjClassWithSimpleObject() {
        // GIVEN
        // a regular POJO used in other tests
        targetObject = new House();
        setter = new PropertySetter(beanDescriptionCache, targetObject);
        // WHEN
        Class<?> result = setter.getObjClass();
        // THEN
        assertNotNull(result, "Resulting class should not be null");
        assertEquals(House.class, result, "getObjClass() should return the runtime class of the supplied object");
    }

    @Test
    @DisplayName("getObjClass() returns the subclass type when an anonymous subclass is used")
    void testGetObjClassWithAnonymousSubclass() {
        // GIVEN
        targetObject = new House() {
        };
        setter = new PropertySetter(beanDescriptionCache, targetObject);
        // WHEN
        Class<?> result = setter.getObjClass();
        // THEN
        assertNotNull(result, "Resulting class should not be null");
        assertEquals(targetObject.getClass(), result, "getObjClass() must reflect the actual subclass (anonymous) type");
        assertNotEquals(House.class, result, "The anonymous subclass should not be equal to the base class");
    }

    @Test
    @DisplayName("getObjClass() works with a different domain object (String)")
    void testGetObjClassWithString() {
        // GIVEN
        targetObject = "sample string";
        setter = new PropertySetter(beanDescriptionCache, targetObject);
        // WHEN
        Class<?> result = setter.getObjClass();
        // THEN
        assertEquals(String.class, result, "When a String is supplied, getObjClass() should return java.lang.String");
    }

    @Test
    @DisplayName("getObjClass() returns null when the wrapped object is null")
    void testGetObjClassWithNullObject() {
        // GIVEN
        targetObject = null;
        setter = new PropertySetter(beanDescriptionCache, targetObject);
        // WHEN
        Class<?> result = setter.getObjClass();
        // THEN
        assertNull(result, "When the wrapped object is null, getObjClass() should return null");
    }

    @ParameterizedTest(name = "{index}: object={0} → expected={1}")
    @MethodSource("objClassProvider")
    @DisplayName("getObjClass() returns the correct runtime class for a variety of objects")
    void testGetObjClassVarious(Object obj, Class<?> expectedClass) {
        // GIVEN
        targetObject = obj;
        setter = new PropertySetter(beanDescriptionCache, targetObject);
        // WHEN
        Class<?> result = setter.getObjClass();
        // THEN
        if (expectedClass == null) {
            assertNull(result, "Expected null class for null input");
        } else {
            assertEquals(expectedClass, result, () -> "Expected " + expectedClass.getName() + " but got " + result);
        }
    }
}
