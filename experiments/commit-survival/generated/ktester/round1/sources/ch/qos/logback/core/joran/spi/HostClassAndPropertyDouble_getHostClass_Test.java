import static org.junit.jupiter.api.Assertions.*;
import java.time.DayOfWeek;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class HostClassAndPropertyDouble_getHostClass_Test {

//     private HostClassAndPropertyDouble hostClassAndPropertyDouble;

    private Class<?> expectedClass;

    private static final String DUMMY_PROPERTY = "dummyProperty";

    class LocalClass {
    }

    // Helper classes used in the test matrix
    static class MyCustomClass {
    }

    static class InnerClass {
    }

//     class LocalClass {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a well‑known class (String) as the host class for deterministic results.
        expectedClass = String.class;
//         hostClassAndPropertyDouble = new HostClassAndPropertyDouble(expectedClass, DUMMY_PROPERTY);
    }

    @AfterEach
    void teardownAfterEach() {
        hostClassAndPropertyDouble = null;
        expectedClass = null;
    }

    // ---------- Parameter sources ----------
    static Stream<Arguments> standardAndPrimitiveAndArrayProvider() {
        return Stream.of(Arguments.of(String.class, "name", String.class), Arguments.of(int.class, "primitive", int.class), Arguments.of(List[].class, "array", List[].class), Arguments.of(MyCustomClass.class, "custom", MyCustomClass.class), Arguments.of(null, "nullHost", null));
    }

    static Stream<Arguments> interfaceAndAbstractProvider() {
        return Stream.of(Arguments.of(List.class, "interface", List.class), Arguments.of(Number.class, "abstract", Number.class));
    }

    static Stream<Arguments> enumAndAnnotationProvider() {
        return Stream.of(Arguments.of(DayOfWeek.class, "enum", DayOfWeek.class), Arguments.of(Override.class, "annotation", Override.class));
    }

    static Stream<Arguments> innerLocalAnonymousProvider() {
        // Local class defined inside this method
        class LocalClass {
        }
        Object anonymousInstance = new Object() {
        };
        Class<?> anonymousClass = anonymousInstance.getClass();
        return Stream.of(Arguments.of(InnerClass.class, "inner", InnerClass.class), Arguments.of(LocalClass.class, "local", LocalClass.class), Arguments.of(anonymousClass, "anonymous", anonymousClass));
    }

    static Stream<Arguments> multiDimensionalArrayProvider() {
        return Stream.of(Arguments.of(String[][].class, "multiArray", String[][].class), Arguments.of(int[].class, "primitiveArray", int[].class));
    }

    static Stream<Arguments> nullPropertyNameProvider() {
        return Stream.of(Arguments.of(Boolean.class, null, Boolean.class));
    }

    @Test
    void getHostClass_returnsClassProvidedInConstructor() {
        Class<?> actual = hostClassAndPropertyDouble.getHostClass();
        assertNotNull(actual, "The returned host class should not be null");
        assertEquals(expectedClass, actual, "The returned host class must match the one supplied to the constructor");
    }

    @Test
    void getHostClass_returnsSameInstanceReference() {
        Class<?> firstCall = hostClassAndPropertyDouble.getHostClass();
        Class<?> secondCall = hostClassAndPropertyDouble.getHostClass();
        assertSame(firstCall, secondCall, "Multiple invocations should return the exact same Class instance");
    }

    // ---------- Parameterized test methods ----------
//     @ParameterizedTest(name = "[{index}] hostClass={0}, propertyName={1}")
//     @MethodSource("standardAndPrimitiveAndArrayProvider")
//     void getHostClass_variousStandardTypes(Class<?> hostClass, String propertyName, Class<?> expected) {
//         HostClassAndPropertyDouble instance = new HostClassAndPropertyDouble(hostClass, propertyName);
//         assertEquals(expected, instance.getHostClass(), () -> "Expected getHostClass() to return " + expected + " for hostClass=" + hostClass);
//     }

//     @ParameterizedTest(name = "[{index}] hostClass={0}, propertyName={1}")
//     @MethodSource("interfaceAndAbstractProvider")
//     void getHostClass_interfaceAndAbstractTypes(Class<?> hostClass, String propertyName, Class<?> expected) {
//         HostClassAndPropertyDouble instance = new HostClassAndPropertyDouble(hostClass, propertyName);
//         assertEquals(expected, instance.getHostClass(), () -> "Interface/abstract handling failed for hostClass=" + hostClass);
//     }

//     @ParameterizedTest(name = "[{index}] hostClass={0}, propertyName={1}")
//     @MethodSource("enumAndAnnotationProvider")
//     void getHostClass_enumAndAnnotationTypes(Class<?> hostClass, String propertyName, Class<?> expected) {
//         HostClassAndPropertyDouble instance = new HostClassAndPropertyDouble(hostClass, propertyName);
//         assertEquals(expected, instance.getHostClass(), () -> "Enum/annotation handling failed for hostClass=" + hostClass);
//     }

//     @ParameterizedTest(name = "[{index}] hostClass={0}, propertyName={1}")
//     @MethodSource("innerLocalAnonymousProvider")
//     void getHostClass_innerLocalAnonymousTypes(Class<?> hostClass, String propertyName, Class<?> expected) {
//         HostClassAndPropertyDouble instance = new HostClassAndPropertyDouble(hostClass, propertyName);
//         assertEquals(expected, instance.getHostClass(), () -> "Failed for inner/local/anonymous class: " + hostClass);
//     }

//     @ParameterizedTest(name = "[{index}] hostClass={0}, propertyName={1}")
//     @MethodSource("multiDimensionalArrayProvider")
//     void getHostClass_multiDimensionalArrayTypes(Class<?> hostClass, String propertyName, Class<?> expected) {
//         HostClassAndPropertyDouble instance = new HostClassAndPropertyDouble(hostClass, propertyName);
//         assertEquals(expected, instance.getHostClass(), () -> "Array handling failed for hostClass=" + hostClass);
//     }

//     @ParameterizedTest(name = "[{index}] hostClass={0}, propertyName=null")
//     @MethodSource("nullPropertyNameProvider")
//     void getHostClass_nullPropertyNameDoesNotAffectResult(Class<?> hostClass, String propertyName, Class<?> expected) {
//         HostClassAndPropertyDouble instance = new HostClassAndPropertyDouble(hostClass, propertyName);
//         assertEquals(expected, instance.getHostClass(), () -> "When propertyName is null, getHostClass() should still return the hostClass");
//     }
}