package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class PropertySetter_getObjClass_Test {

    /**
     * Shared {@link Context} used to create {@link BeanDescriptionCache} instances.
     */
    private static Context sharedContext;

    /**
     * The {@link BeanDescriptionCache} used for each test case.
     */
    private BeanDescriptionCache beanDescriptionCache;

    /**
     * The {@link PropertySetter} instance under test.
     */
    private PropertySetter setter;

    interface Service {

        void execute();
    }

    /**
     * Simple service interface used for proxy‑related tests.
     */
//     interface Service {

        void execute();
    }

    /**
     * Simple service interface used for proxy‑related tests.
     */
//     interface Service {

        void execute();
    }

    /**
     * A simple POJO used as the target object for the {@link PropertySetter}.
     */
    private static class Dummy {
        // No behaviour needed – we only care about its class.
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise a single Context that can be reused across tests.
        sharedContext = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh BeanDescriptionCache for each test to avoid cross‑test pollution.
        beanDescriptionCache = new BeanDescriptionCache(sharedContext);
        // Instantiate the object whose class we want to verify.
        Dummy dummy = new Dummy();
        // Create the PropertySetter under test.
        setter = new PropertySetter(beanDescriptionCache, dummy);
        // The PropertySetter extends ContextAwareBase; set the context so that
        // internal logging does not fail (even though getObjClass() does not need it).
        setter.setContext(sharedContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear references – not strictly required but makes intent clear.
        setter = null;
        beanDescriptionCache = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the shared context.
        sharedContext = null;
    }

    /**
     * Supplies a stream of arguments: the target object and the class we expect
     * {@link PropertySetter#getObjClass()} to return.
     */
    private static Stream<Arguments> nonNullObjectsProvider() {
        return Stream.of(// plain String
        Arguments.of("a string", String.class), // ArrayList instance
        Arguments.of(new ArrayList<>(), ArrayList.class), // LinkedList (subclass of AbstractList)
        Arguments.of(new LinkedList<>(), LinkedList.class), // String array
        Arguments.of(new String[] { "a", "b" }, String[].class), // Integer (boxed primitive)
        Arguments.of(Integer.valueOf(42), Integer.class), // Enum constant
        Arguments.of(DayOfWeek.MONDAY, DayOfWeek.class), // Anonymous inner class instance – expected will be computed inside the test
        Arguments.of(new Object() {
        }, null));
    }

    /**
     * Verifies that {@link PropertySetter#getObjClass()} returns the exact runtime
     * class of the object supplied to the constructor.
     */
    @Test
    void getObjClassReturnsObjectClass() {
        // The expected class is the runtime class of the Dummy instance.
        Class<?> expected = Dummy.class;
        // Exercise the method under test.
        Class<?> actual = setter.getObjClass();
        // Verify the contract.
        assertEquals(expected, actual, "PropertySetter#getObjClass() should return the class of the target object");
    }

    /**
     * Additional sanity check: ensure that two different target objects with
     * different runtime types yield different results from {@code getObjClass()}.
     */
    @Test
    void getObjClassReflectsDifferentTargetTypes() {
        // First target – Dummy.
        Dummy dummy = new Dummy();
        PropertySetter dummySetter = new PropertySetter(beanDescriptionCache, dummy);
        dummySetter.setContext(sharedContext);
        Class<?> dummyClass = dummySetter.getObjClass();
        // Second target – a built‑in type (String).
        String str = "test";
        PropertySetter stringSetter = new PropertySetter(beanDescriptionCache, str);
        stringSetter.setContext(sharedContext);
        Class<?> stringClass = stringSetter.getObjClass();
        // The classes must be distinct.
        assertEquals(Dummy.class, dummyClass);
        assertEquals(String.class, stringClass);
        // Sanity: they are not equal to each other.
        assertNotEquals(dummyClass, stringClass, "Different target objects should produce different classes");
    }

    @ParameterizedTest(name = "[{index}] getObjClass() for instance of {0}")
    @MethodSource("nonNullObjectsProvider")
    @DisplayName("getObjClass returns the exact runtime class of the wrapped object")
    void getObjClassReturnsExactRuntimeClass(Object target, Class<?> expected) {
        // Arrange – create the PropertySetter for the supplied target object.
        setter = new PropertySetter(beanDescriptionCache, target);
        setter.setContext(sharedContext);
        // Act
        Class<?> actual = setter.getObjClass();
        // Assert
        if (expected != null) {
            // Simple equality check for the cases where we know the concrete class.
            assertEquals(expected, actual, () -> "Expected getObjClass() to return " + expected.getName() + " but got " + (actual != null ? actual.getName() : "null"));
        } else {
            // For the anonymous class we only know that it must be an anonymous subclass.
            assertNotNull(actual, "Anonymous instance should yield a non‑null class");
            assertTrue(actual.isAnonymousClass(), "Class should be anonymous for the anonymous inner class case");
            // Additionally, it must not be exactly Object.class.
            assertNotEquals(Object.class, actual, "Anonymous class must not be java.lang.Object");
        }
    }

    @Test
    @DisplayName("getObjClass returns null when PropertySetter is constructed with null")
    void getObjClassReturnsNullForNullWrappedObject() {
        // Arrange – pass null as the target object.
        setter = new PropertySetter(beanDescriptionCache, null);
        setter.setContext(sharedContext);
        // Act
        Class<?> actual = setter.getObjClass();
        // Assert
        assertNull(actual, "When constructed with null, getObjClass() should return null");
    }

    @Test
    @DisplayName("getObjClass returns a Proxy subclass for a dynamic proxy instance")
    void getObjClassReturnsProxyClassForDynamicProxy() {
        // Create a proxy instance implementing Service.
        Service proxyInstance = (Service) Proxy.newProxyInstance(Service.class.getClassLoader(), new Class<?>[] { Service.class }, new InvocationHandler() {

            @Override
            public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                // no‑op
                return null;
            }
        });
        // Arrange
        setter = new PropertySetter(beanDescriptionCache, proxyInstance);
        setter.setContext(sharedContext);
        // Act
        Class<?> actual = setter.getObjClass();
        // Assert – the class should be a generated subclass of java.lang.reflect.Proxy.
        assertNotNull(actual, "Proxy instance should yield a non‑null class");
        assertEquals(Proxy.class, actual.getSuperclass(), "The runtime class of a dynamic proxy must extend java.lang.reflect.Proxy");
    }
}