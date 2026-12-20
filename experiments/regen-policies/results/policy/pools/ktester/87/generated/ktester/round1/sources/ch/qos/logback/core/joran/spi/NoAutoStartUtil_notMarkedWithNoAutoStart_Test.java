package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.annotation.*;
import java.lang.reflect.Proxy;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class NoAutoStartUtil_notMarkedWithNoAutoStart_Test {

    @NoAutoStart
    private static class DoNotAutoStart {
        // Empty – the presence of the annotation is what matters.
    }

    @NoAutoStart
    public interface NoAutoStartInterface {
        // Marker interface.
    }

    private static class ComponentWithNoAutoStartOnInterface implements NoAutoStartInterface {
        // Empty implementation.
    }

    private static class ComponentWithNoAutoStartOnAncestor extends DoNotAutoStart {
        // Empty implementation.
    }

    private static class ComponentWithAncestorImplementingInterfaceWithNoAutoStart extends ComponentWithNoAutoStartOnInterface {
        // Empty implementation.
    }

    /**
     * No annotation – should be considered “not marked”.
     */
    private static class UnannotatedClass {
    }

    /**
     * Directly annotated with @NoAutoStart.
     */
    @NoAutoStart
    private static class AnnotatedClass {
    }

    /**
     * Sub‑class of an annotated class – inherits the annotation if it is @Inherited.
     */
    private static class SubClassOfAnnotated extends AnnotatedClass {
    }

    /**
     * Sub‑class of an unannotated class – should stay unannotated.
     */
    private static class SubClassOfUnannotated extends UnannotatedClass {
    }

    /**
     * Interface annotated with @NoAutoStart.
     */
    @NoAutoStart
    private interface AnnotatedInterface {
    }

    /**
     * A non‑annotated interface used to verify mixed‑interface scenarios.
     */
    private interface OtherInterface {
    }

    /**
     * Implements only the annotated interface.
     */
    private static class ImplementsAnnotatedInterface implements AnnotatedInterface {
    }

    /**
     * Implements both an annotated and a non‑annotated interface.
     */
    private static class ImplementsAnnotatedAndOtherInterface implements AnnotatedInterface, OtherInterface {
    }

    static Stream<Arguments> notMarkedWithNoAutoStartProvider() {
        return Stream.of(Arguments.of(null, false, "When the argument is null the method should immediately return false (first branch)."), Arguments.of(new UnannotatedClass(), true, "Object whose class is not annotated with @NoAutoStart – findAnnotation returns null, so the method returns true."), Arguments.of(new AnnotatedClass(), false, "Object whose class is directly annotated with @NoAutoStart – findAnnotation returns the annotation, so the method returns false."), Arguments.of(new SubClassOfAnnotated(), false, "Subclass of a class annotated with @NoAutoStart. If the annotation is @Inherited, findAnnotation will locate it and the method should return false."), Arguments.of(new SubClassOfUnannotated(), true, "Subclass of a class that is not annotated. No @NoAutoStart is found, so the method should return true."));
    }

    static Stream<Arguments> notMarkedWithNoAutoStartAdditionalProvider() {
        // dynamic proxy that implements the annotated interface
        Object proxy = Proxy.newProxyInstance(NoAutoStartUtil_notMarkedWithNoAutoStart_Test.class.getClassLoader(), new Class[] { AnnotatedInterface.class }, (proxyObj, method, args) -> null);
        return Stream.of(Arguments.of(Integer.valueOf(42), true, "A standard JDK class (Integer) is not annotated with @NoAutoStart, so the method should return true."), Arguments.of(new String[] { "a", "b" }, true, "An array object is not annotated; the method should return true."), Arguments.of(new ImplementsAnnotatedInterface(), false, "Class implements an interface that is directly annotated with @NoAutoStart; findAnnotation should locate the annotation on the interface, resulting in false."), Arguments.of(proxy, false, "A dynamic proxy implements an annotated interface; the utility should detect the annotation via the proxy's interfaces and return false."), Arguments.of(new ImplementsAnnotatedAndOtherInterface(), false, "Class implements both an annotated interface and a non‑annotated interface; presence of the annotated interface causes the method to return false."));
    }

    @Test
    void commonObject() {
        Object o = new Object();
        assertTrue(NoAutoStartUtil.notMarkedWithNoAutoStart(o), "A plain Object should not be marked with @NoAutoStart");
    }

    @Test
    void markedWithNoAutoStart() {
        DoNotAutoStart o = new DoNotAutoStart();
        assertFalse(NoAutoStartUtil.notMarkedWithNoAutoStart(o), "An instance of a class annotated with @NoAutoStart must return false");
    }

    @Test
    void noAutoStartOnInterface() {
        ComponentWithNoAutoStartOnInterface o = new ComponentWithNoAutoStartOnInterface();
        assertFalse(NoAutoStartUtil.notMarkedWithNoAutoStart(o), "Annotation on a directly implemented interface must be detected");
    }

    @Test
    void noAutoStartOnAncestor() {
        ComponentWithNoAutoStartOnAncestor o = new ComponentWithNoAutoStartOnAncestor();
        assertFalse(NoAutoStartUtil.notMarkedWithNoAutoStart(o), "Annotation on a superclass must be detected");
    }

    @Test
    void noAutoStartOnInterfaceImplementedByAncestor() {
        ComponentWithAncestorImplementingInterfaceWithNoAutoStart o = new ComponentWithAncestorImplementingInterfaceWithNoAutoStart();
        assertFalse(NoAutoStartUtil.notMarkedWithNoAutoStart(o), "Annotation on an interface implemented by a superclass must be detected");
    }

    /**
     * Covers the five cases described in the first group of the JSON input:
     * <ul>
     *   <li>null argument – should return {@code false}</li>
     *   <li>object whose class is not annotated – should return {@code true}</li>
     *   <li>object whose class is directly annotated – should return {@code false}</li>
     *   <li>sub‑class of an annotated class – should return {@code false}</li>
     *   <li>sub‑class of an unannotated class – should return {@code true}</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("notMarkedWithNoAutoStartProvider")
    void notMarkedWithNoAutoStart(Object o, boolean expected, String description) {
        assertEquals(expected, NoAutoStartUtil.notMarkedWithNoAutoStart(o), description);
    }

    /**
     * Covers the additional cases:
     * <ul>
     *   <li>standard JDK class (Integer) – true</li>
     *   <li>array object – true</li>
     *   <li>class implementing an annotated interface – false</li>
     *   <li>dynamic proxy implementing an annotated interface – false</li>
     *   <li>class implementing both annotated and non‑annotated interfaces – false</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("notMarkedWithNoAutoStartAdditionalProvider")
    void notMarkedWithNoAutoStartAdditional(Object o, boolean expected, String description) {
        assertEquals(expected, NoAutoStartUtil.notMarkedWithNoAutoStart(o), description);
    }
}