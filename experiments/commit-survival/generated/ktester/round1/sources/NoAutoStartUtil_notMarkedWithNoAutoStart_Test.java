package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class NoAutoStartUtil_notMarkedWithNoAutoStart_Test {

    /**
     * Simple class without any annotation.
     */
    static class PlainObject {
    }

    /**
     * Simple class annotated with {@link NoAutoStart}.
     */
    @NoAutoStart
    static class AnnotatedObject {
    }

    /**
     * Class without the annotation – used for several test cases.
     */
    static class UnannotatedClass {
    }

    /**
     * Class annotated with {@link NoAutoStart}.
     */
    @NoAutoStart
    static class AnnotatedClass {
    }

    /**
     * Sub‑class of {@link AnnotatedClass} that does **not** redeclare the annotation.
     */
    static class SubclassOfAnnotatedClass extends AnnotatedClass {
    }

    /**
     * Sub‑class of {@link AnnotatedClass} that redeclares the annotation.
     */
    @NoAutoStart
    static class SubclassAnnotatedWithNoAutoStart extends AnnotatedClass {
    }

    /**
     * Interface annotated with {@link NoAutoStart}.
     */
    @NoAutoStart
    interface AnnotatedInterface {
    }

    /**
     * Class that implements an annotated interface – annotation is not inherited.
     */
    static class ImplementsAnnotatedInterface implements AnnotatedInterface {
    }

    /**
     * Supplies the objects and expected results for the parameterised test.
     */
    static Stream<Arguments> provideObjects() {
        // 1. Unannotated class instance → true
        UnannotatedClass unannotated = new UnannotatedClass();
        // 2. Annotated class instance → false
        AnnotatedClass annotated = new AnnotatedClass();
        // 3. Subclass of annotated class (no redeclaration) → true
        SubclassOfAnnotatedClass subclassNoAnno = new SubclassOfAnnotatedClass();
        // 4. Subclass that redeclares the annotation → false
        SubclassAnnotatedWithNoAutoStart subclassWithAnno = new SubclassAnnotatedWithNoAutoStart();
        // 5. Implements an annotated interface → true (annotation not inherited)
        ImplementsAnnotatedInterface implInterface = new ImplementsAnnotatedInterface();
        // 6. Anonymous inner class extending an unannotated class → true
        Object anonExtendingUnannotated = new UnannotatedClass() {
        };
        // 7. Anonymous inner class extending an annotated class → true (no inheritance)
        Object anonExtendingAnnotated = new AnnotatedClass() {
        };
        // 8. Dynamic proxy implementing an annotated interface → true
        Object proxy = Proxy.newProxyInstance(NoAutoStartUtil.class.getClassLoader(), new Class[] { AnnotatedInterface.class }, new InvocationHandler() {

            @Override
            public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                return null;
            }
        });
        return Stream.of(Arguments.of(unannotated, true, "Unannotated class should return true (annotation‑absent branch)."), Arguments.of(annotated, false, "Annotated class should return false (annotation‑present branch)."), Arguments.of(subclassNoAnno, true, "Subclass without redeclared @NoAutoStart should be treated as unannotated (getAnnotation does not inherit)."), Arguments.of(subclassWithAnno, false, "Subclass that itself is annotated should return false."), Arguments.of(implInterface, true, "Class implementing an annotated interface should return true (annotation not inherited)."), Arguments.of(anonExtendingUnannotated, true, "Anonymous inner class extending an unannotated class should return true."), Arguments.of(anonExtendingAnnotated, true, "Anonymous inner class extending an annotated class should return true (annotation not inherited)."), Arguments.of(proxy, true, "Dynamic proxy implementing an annotated interface should return true (proxy class has no annotation)."));
    }

    @Test
    void whenObjectIsNull_thenReturnsFalse() {
        assertFalse(NoAutoStartUtil.notMarkedWithNoAutoStart(null), "null should not be considered 'not marked with @NoAutoStart'");
    }

    @Test
    void whenObjectHasNoAnnotation_thenReturnsTrue() {
        PlainObject po = new PlainObject();
        assertTrue(NoAutoStartUtil.notMarkedWithNoAutoStart(po), "Object without @NoAutoStart should be reported as not marked");
    }

    @Test
    void whenObjectIsAnnotatedWithNoAutoStart_thenReturnsFalse() {
        AnnotatedObject ao = new AnnotatedObject();
        assertFalse(NoAutoStartUtil.notMarkedWithNoAutoStart(ao), "Object annotated with @NoAutoStart should be reported as marked");
    }

    /**
     * Parameterised test that iterates over the remaining scenarios described in the
     * JSON test case specification.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideObjects")
    void parameterisedScenarios(Object input, boolean expected, String description) {
        assertEquals(expected, NoAutoStartUtil.notMarkedWithNoAutoStart(input), description);
    }
}
