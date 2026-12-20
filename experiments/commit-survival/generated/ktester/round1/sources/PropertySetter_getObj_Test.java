package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class PropertySetter_getObj_Test {

    /**
     * Shared Logback context used by the {@link BeanDescriptionCache}.
     */
    private static Context context;

    /**
     * Shared cache used by all {@link PropertySetter} instances in this test suite.
     */
    private static BeanDescriptionCache beanDescriptionCache;

    /**
     * The object that will be wrapped by the {@link PropertySetter} under test.
     */
    private Dummy targetObject;

    /**
     * Instance of the class under test.
     */
    private PropertySetter setter;

    /**
     * Simple POJO used as the target of the {@link PropertySetter}.
     */
    static class Dummy {

        private String name;

        public void setName(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }
    }

    /**
     * Subclass of {@link Dummy} to test that the concrete runtime type is preserved.
     */
    static class SubDummy extends Dummy {
        // No additional behaviour – just a distinct concrete class.
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise a fresh Context once for the whole test class.
        context = new ContextBase();
        // Initialise the BeanDescriptionCache that will be reused.
        beanDescriptionCache = new BeanDescriptionCache(context);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh dummy object for each test to avoid cross‑test contamination.
        targetObject = new Dummy();
        // Build the PropertySetter with the shared cache and the fresh dummy.
        setter = new PropertySetter(beanDescriptionCache, targetObject);
        // The PropertySetter needs a context to operate correctly (e.g., for status handling).
        setter.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – not strictly required but makes the intent explicit.
        setter = null;
        targetObject = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release static resources.
        beanDescriptionCache = null;
        context = null;
    }

    /**
     * Supplies a stream of objects of various kinds together with a short
     * description (used only for readability of test failures).
     */
//     private static Stream<org.junit.jupiter.params.provider.Arguments> objectProvider() {
//         // Mockito mock of Dummy
//         Dummy dummyMock = mock(Dummy.class);
//         // Dynamic proxy implementing Runnable and AutoCloseable
//         Object multiInterfaceProxy = Proxy.newProxyInstance(PropertySetter_getObj_Test.class.getClassLoader(), new Class<?>[] { Runnable.class, AutoCloseable.class }, new InvocationHandler() {
// 
//             @Override
//             public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
//                 // No‑op implementation
//                 return null;
//             }
//         });
//         return Stream.of(org.junit.jupiter.params.provider.Arguments.of(new Dummy(), "regular user‑defined class"), org.junit.jupiter.params.provider.Arguments.of(null, "null reference"), org.junit.jupiter.params.provider.Arguments.of(Integer.valueOf(42), "immutable Integer wrapper"), org.junit.jupiter.params.provider.Arguments.of("test", "String instance"), org.junit.jupiter.params.provider.Arguments.of(dummyMock, "Mockito mock"), org.junit.jupiter.params.provider.Arguments.of(new int[] { 1, 2, 3 }, "int array"), org.junit.jupiter.params.provider.Arguments.of(Arrays.asList("a", "b"), "List collection"), org.junit.jupiter.params.provider.Arguments.of(new SubDummy(), "subclass of user‑defined class"), org.junit.jupiter.params.provider.Arguments.of(Boolean.TRUE, "Boolean wrapper"), org.junit.jupiter.params.provider.Arguments.of(new Point(1, 2), "Java record"), org.junit.jupiter.params.provider.Arguments.of(multiInterfaceProxy, "multi‑interface dynamic proxy"));
//     }

    @Test
    void testGetObjReturnsProvidedObject() {
        // The focal assertion: getObj() must return the exact instance supplied to the constructor.
        assertSame(targetObject, setter.getObj(), "PropertySetter#getObj() should return the original object instance");
    }

    @Test
    void testGetObjAfterOtherOperations() {
        // Exercise other public methods to ensure they do not alter the stored object reference.
        setter.setProperty("name", "testName");
        // another public method
        setter.addBasicProperty("name", "anotherName");
        // Even after invoking other methods, the underlying object reference must stay the same.
        assertSame(targetObject, setter.getObj(), "The underlying object reference must remain unchanged after other operations");
    }

    @ParameterizedTest(name = "getObj() should return the exact instance for {1}")
    @MethodSource("objectProvider")
    void parameterisedGetObjReturnsExactInstance(Object providedObject, String description) {
        // Build a fresh PropertySetter for each supplied object.
        PropertySetter ps = new PropertySetter(beanDescriptionCache, providedObject);
        ps.setContext(context);
        // The reference returned by getObj() must be the same as the one supplied.
        assertSame(providedObject, ps.getObj(), () -> "Failed for case: " + description);
    }

    @Test
    void testGetObjRemainsUnchangedAfterComplexProperty() {
        // Use a distinct dummy to avoid interference with the default @BeforeEach instance.
        Dummy anotherDummy = new Dummy();
        PropertySetter ps = new PropertySetter(beanDescriptionCache, anotherDummy);
        ps.setContext(context);
        // Invoke a complex property setter (the actual implementation is not relevant for this test).
        ps.setComplexProperty("name", "complexValue");
        // Verify that the internal object reference has not been altered.
        assertSame(anotherDummy, ps.getObj(), "Object reference must stay unchanged after setComplexProperty");
    }
}