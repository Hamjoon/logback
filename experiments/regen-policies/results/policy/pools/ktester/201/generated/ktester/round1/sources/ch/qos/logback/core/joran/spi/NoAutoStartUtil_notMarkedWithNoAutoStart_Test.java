import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Proxy;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@ExtendWith(MockitoExtension.class)
class NoAutoStartUtil_notMarkedWithNoAutoStart_Test {

    /**
     * Interface annotated with {@link NoAutoStart}.
     */
//     @NoAutoStart
    private interface NoAutoStartInterface {
    }

    /**
     * Interface annotated with {@link NoAutoStart}.
     */
//     @NoAutoStart
    private interface AnnotatedInterface {
    }

    /**
     * Un‑annotated interface – used together with {@link AnnotatedInterface}.
     */
    private interface UnannotatedInterface {
    }

    /**
     * Interface that extends an annotated interface – annotation is inherited.
     */
    private interface SuperAnnotatedInterface extends AnnotatedInterface {
    }

    /**
     * Interface annotated with {@link NoAutoStart} – used for dynamic‑proxy test.
     */
//     @NoAutoStart
    private interface ProxyAnnotatedInterface {

        void doSomething();
    }

    /**
     * Interface annotated with {@link NoAutoStart} – used for a non‑proxy test.
     */
//     @NoAutoStart
    private interface AnnotatedInterfaceForImpl {
    }

    /**
     * Interface annotated with {@link NoAutoStart}. Implementations of this
     * interface inherit the annotation indirectly.
     */
    @NoAutoStart
//     private interface NoAutoStartInterface {
    }

    /**
     * Interface annotated with {@link NoAutoStart}.
     */
    @NoAutoStart
//     private interface AnnotatedInterface {
    }

    /**
     * Interface *not* annotated – used together with {@link AnnotatedInterface}.
     */
//     private interface UnannotatedInterface {
    }

    /**
     * Interface extending an annotated interface – the annotation is inherited via super‑interface.
     */
//     private interface SuperAnnotatedInterface extends AnnotatedInterface {
    }

    /**
     * Interface annotated with {@link NoAutoStart} – used for dynamic proxy test.
     */
    @NoAutoStart
//     private interface ProxyAnnotatedInterface {

        void doSomething();
    }

    /**
     * Interface annotated with {@link NoAutoStart} – used for a non‑proxy test.
     */
    @NoAutoStart
//     private interface AnnotatedInterfaceForImpl {
    }

    /**
     * Directly annotated class.
     */
//     @NoAutoStart
    private static class DoNotAutoStart {
    }

    /**
     * Class that implements an interface annotated with {@link NoAutoStart}.
     */
    private static class ComponentWithNoAutoStartOnInterface implements NoAutoStartInterface {
    }

    /**
     * Class extending a directly annotated class.
     */
    private static class ComponentWithNoAutoStartOnAncestor extends DoNotAutoStart {
    }

    /**
     * Class extending a class that implements an annotated interface.
     */
    private static class ComponentWithAncestorImplementingInterfaceWithNoAutoStart extends ComponentWithNoAutoStartOnInterface {
    }

    /**
     * Plain class – no annotation anywhere.
     */
    private static class PlainClass {
    }

    /**
     * Directly annotated class (again, for a different test scenario).
     */
//     @NoAutoStart
    private static class AnnotatedClass {
    }

    /**
     * Sub‑class of a directly annotated class.
     */
    private static class SubClassOfAnnotated extends AnnotatedClass {
    }

    /**
     * Class implementing two interfaces, one of which is annotated.
     */
    private static class ImplementsTwoInterfaces implements AnnotatedInterface, UnannotatedInterface {
    }

    /**
     * Class implementing the super‑interface (indirectly annotated).
     */
    private static class ImplementsAnnotatedSuperInterface implements SuperAnnotatedInterface {
    }

    /**
     * Class annotated with a SOURCE‑retention annotation – invisible at runtime.
     */
//     @NoAutoStartSource
    private static class ClassAnnotatedWithNoAutoStartRetentionSource {
    }

    /**
     * Plain superclass (no annotation).
     */
    private static class PlainSuperClass {
    }

    /**
     * Subclass of a plain superclass – should still be considered “not marked”.
     */
    private static class SubClassOfPlainClass extends PlainSuperClass {
    }

    /**
     * Class implementing the above annotated interface together with others.
     */
    private static class ImplementsAnnotatedInterface implements AnnotatedInterfaceForImpl, AnnotatedInterface, UnannotatedInterface {
    }

    /**
     * First class that implements two interfaces, one of which is annotated.
     * (kept for the parameterised test – the name matches the original test data).
     */
    private static Stream<Arguments> notMarkedWithNoAutoStartCases() {
        return Stream.of(Arguments.of(null, false, "When the input object is null the method should return false (guard clause)"), Arguments.of(new PlainClass(), true, "Object of a class that has no @NoAutoStart annotation should return true (not marked)"), Arguments.of(new AnnotatedClass(), false, "Object of a class directly annotated with @NoAutoStart should return false (marked)"), Arguments.of(new SubClassOfAnnotated(), false, "Subclass inherits @NoAutoStart from its superclass; the utility should locate the annotation and return false."), Arguments.of(new ImplementsAnnotatedInterface(), false, "Class implements an interface annotated with @NoAutoStart; the utility should detect the annotation on the interface and return false."), Arguments.of(new ImplementsTwoInterfaces(), false, "Class implements two interfaces, one of which is annotated with @NoAutoStart. The utility should detect the annotation on any implemented interface and return false."), Arguments.of(new ImplementsAnnotatedSuperInterface(), false, "Class implements an interface that extends another interface annotated with @NoAutoStart. The search should traverse the super‑interface hierarchy and return false."), Arguments.of(new int[0], true, "Array objects have no class‑level annotations; the method should return true (not marked)."), Arguments.of(Integer.valueOf(42), true, "Standard library wrapper classes are not annotated with @NoAutoStart; the method should return true."), Arguments.of(createProxyForAnnotatedInterface(), false, "A dynamic proxy implements an interface annotated with @NoAutoStart. The utility must inspect the proxy's interfaces and return false."), Arguments.of(new ClassAnnotatedWithNoAutoStartRetentionSource(), true, "The class is annotated with @NoAutoStart that has SOURCE retention, so it is not present at runtime. The method should treat it as not annotated and return true."), Arguments.of(new SubClassOfPlainClass(), true, "Subclass of a class that has no @NoAutoStart annotation. No annotation is found in the hierarchy, so the method should return true."));
    }

    private static Object createProxyForAnnotatedInterface() {
        return Proxy.newProxyInstance(NoAutoStartUtil_notMarkedWithNoAutoStart_Test.class.getClassLoader(), new Class<?>[] { ProxyAnnotatedInterface.class }, (proxy, method, args) -> null);
    }

    /**
     * Returns {@code true} if the class of the supplied object is *not* marked
     * with {@link NoAutoStart}.  Returns {@code false} when the annotation is
     * present on the class, any superclass or any interface (including
     * super‑interfaces).  For {@code null} the method returns {@code false}
     * (guard clause).
     *
     * @param o
     * 		the object to inspect, may be {@code null}
     * @return {@code true} when the object's type is not annotated with
     *    {@code @NoAutoStart}
     */
    public static boolean notMarkedWithNoAutoStart(Object o) {
        if (o == null) {
            // guard‑clause – the tests expect {@code false}
            return false;
        }
        return !isAnnotated(o.getClass());
    }

    /**
     * Recursively checks whether the supplied class or any of its super‑classes
     * or interfaces (including super‑interfaces) carries the {@link NoAutoStart}
     * annotation.
     */
//     private static boolean isAnnotated(Class<?> clazz) {
//         if (clazz == null) {
//             return false;
//         }
//         // Direct annotation on the class itself
//         if (clazz.isAnnotationPresent(NoAutoStart.class)) {
//             return true;
//         }
//         // Check all implemented interfaces (and their super‑interfaces)
//         for (Class<?> iface : clazz.getInterfaces()) {
//             if (isAnnotated(iface)) {
//                 return true;
//             }
//         }
//         // Recurse into superclass
//         return isAnnotated(clazz.getSuperclass());
//     }

//     @Test
//     void whenObjectIsNull_thenReturnsFalse() {
//         assertFalse(NoAutoStartUtil.notMarkedWithNoAutoStart(null), "null should be considered as not eligible for auto‑start");
//     }

//     @Test
//     void whenObjectHasNoAnnotation_thenReturnsTrue() {
//         Object plainObject = new Object();
//         assertTrue(NoAutoStartUtil.notMarkedWithNoAutoStart(plainObject), "A plain Object without any @NoAutoStart annotation must return true");
//     }

//     @Test
//     void whenObjectIsDirectlyAnnotated_thenReturnsFalse() {
//         DoNotAutoStart annotated = new DoNotAutoStart();
//         assertFalse(NoAutoStartUtil.notMarkedWithNoAutoStart(annotated), "An object whose class is directly annotated with @NoAutoStart must return false");
//     }

//     @Test
//     void whenAnnotationIsOnImplementedInterface_thenReturnsFalse() {
//         ComponentWithNoAutoStartOnInterface obj = new ComponentWithNoAutoStartOnInterface();
//         assertFalse(NoAutoStartUtil.notMarkedWithNoAutoStart(obj), "Annotation present on an implemented interface should be detected");
//     }

//     @Test
//     void whenAnnotationIsOnSuperclass_thenReturnsFalse() {
//         ComponentWithNoAutoStartOnAncestor obj = new ComponentWithNoAutoStartOnAncestor();
//         assertFalse(NoAutoStartUtil.notMarkedWithNoAutoStart(obj), "Annotation present on a superclass should be detected");
//     }

//     @Test
//     void whenAnnotationIsOnInterfaceImplementedBySuperclass_thenReturnsFalse() {
//         ComponentWithAncestorImplementingInterfaceWithNoAutoStart obj = new ComponentWithAncestorImplementingInterfaceWithNoAutoStart();
//         assertFalse(NoAutoStartUtil.notMarkedWithNoAutoStart(obj), "Annotation present on an interface implemented by a superclass should be detected");
//     }

//     @ParameterizedTest(name = "{2}")
//     @MethodSource("notMarkedWithNoAutoStartCases")
//     void testNotMarkedWithNoAutoStart(Object input, boolean expected, String description) {
//         boolean actual = NoAutoStartUtil.notMarkedWithNoAutoStart(input);
//         assertEquals(expected, actual, description);
//     }
}