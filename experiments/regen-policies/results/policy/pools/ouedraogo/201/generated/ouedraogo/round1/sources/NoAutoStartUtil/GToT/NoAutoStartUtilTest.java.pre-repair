package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;

import java.lang.annotation.Annotation;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.annotation.ElementType;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class NoAutoStartUtilTest {

    /* -------------------------------------------------------------
     *  Test helpers – dummy annotation and classes used by the tests
     * ------------------------------------------------------------- */

    /** Dummy annotation that mimics the real {@code NoAutoStart}. */
    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.TYPE, ElementType.ANNOTATION_TYPE})
    public @interface NoAutoStart {}

    /** Meta‑annotation that itself is annotated with {@code @NoAutoStart}. */
    @NoAutoStart
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface MetaNoAutoStart {}

    /** Simple {@link LifeCycle} implementation used in tests. */
    public static class SimpleLifeCycle implements LifeCycle {
        private boolean started = false;

        @Override public void start() { started = true; }
        @Override public void stop()  { started = false; }
        @Override public boolean isStarted() { return started; }
    }

    /** Same as {@link SimpleLifeCycle} but annotated with {@code @NoAutoStart}. */
    @NoAutoStart
    public static class AnnotatedLifeCycle extends SimpleLifeCycle {}

    /** Class that implements an interface annotated with {@code @NoAutoStart}. */
    public static class ImplementsAnnotatedInterface implements AnnotatedInterface {}

    /** Interface annotated with {@code @NoAutoStart}. */
    @NoAutoStart
    public interface AnnotatedInterface {}

    /** Class annotated with a meta‑annotation that eventually carries {@code @NoAutoStart}. */
    @MetaNoAutoStart
    public static class MetaAnnotatedClass {}

    /** Super‑class annotated with {@code @NoAutoStart}. */
    @NoAutoStart
    public static class SuperClassWithAnnotation {}

    /** Sub‑class that does **not** declare the annotation itself – it should inherit it via the search algorithm. */
    public static class SubClassInheritsAnnotation extends SuperClassWithAnnotation {}

    /** Plain class with no annotations at all. */
    public static class PlainClass {}

    /* -------------------------------------------------------------
     *  1.  List of public methods (extracted from NoAutoStartUtil)
     * -------------------------------------------------------------
     *
     *  public static boolean notMarkedWithNoAutoStart(Object o)
     *  public static boolean shouldBeStarted(Object o)
     */

    /* -------------------------------------------------------------
     *  2.  Basic test cases for the public methods
     * ------------------------------------------------------------- */

    @Test
    public void testNotMarkedWithNoAutoStart_nullInput_returnsFalse() {
        assertFalse(NoAutoStartUtil.notMarkedWithNoAutoStart(null));
    }

    @Test
    public void testNotMarkedWithNoAutoStart_plainObject_returnsTrue() {
        assertTrue(NoAutoStartUtil.notMarkedWithNoAutoStart(new PlainClass()));
    }

    @Test
    public void testNotMarkedWithNoAutoStart_directAnnotation_returnsFalse() {
        assertFalse(NoAutoStartUtil.notMarkedWithNoAutoStart(new AnnotatedLifeCycle()));
    }

    @Test
    public void testShouldBeStarted_notLifeCycle_returnsFalse() {
        assertFalse(NoAutoStartUtil.shouldBeStarted(new PlainClass()));
    }

    @Test
    public void testShouldBeStarted_lifeCycleNotAnnotated_returnsTrue() {
        assertTrue(NoAutoStartUtil.shouldBeStarted(new SimpleLifeCycle()));
    }

    @Test
    public void testShouldBeStarted_lifeCycleAnnotated_returnsFalse() {
        assertFalse(NoAutoStartUtil.shouldBeStarted(new AnnotatedLifeCycle()));
    }

    /* -------------------------------------------------------------
     *  3.  Edge‑case and exception‑handling scenarios
     * -------------------------------------------------------------
     *
     *   • Annotation present on a super‑class (search must climb hierarchy)
     *   • Annotation present on an implemented interface
     *   • Annotation present via a meta‑annotation
     *   • Multiple inheritance paths where only one path carries the annotation
     */

    @Test
    public void testNotMarkedWithNoAutoStart_annotationOnSuperclass_returnsFalse() {
        // SubClassInheritsAnnotation does not declare @NoAutoStart itself,
        // but its superclass does. The utility must find it.
        assertFalse(NoAutoStartUtil.notMarkedWithNoAutoStart(new SubClassInheritsAnnotation()));
    }

    @Test
    public void testNotMarkedWithNoAutoStart_annotationOnInterface_returnsFalse() {
        // The class implements an interface that carries the annotation.
        assertFalse(NoAutoStartUtil.notMarkedWithNoAutoStart(new ImplementsAnnotatedInterface()));
    }

    @Test
    public void testNotMarkedWithNoAutoStart_metaAnnotation_returnsFalse() {
        // The class is annotated with @MetaNoAutoStart which itself is meta‑annotated.
        assertFalse(NoAutoStartUtil.notMarkedWithNoAutoStart(new MetaAnnotatedClass()));
    }

    @Test
    public void testShouldBeStarted_interfaceAnnotatedObject_returnsFalse() {
        // Even though the object is a LifeCycle, the annotation is found on the
        // interface it implements, so it must not be started automatically.
        class LifeCycleViaInterface implements LifeCycle, AnnotatedInterface {
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return false; }
        }
        assertFalse(NoAutoStartUtil.shouldBeStarted(new LifeCycleViaInterface()));
    }

    @Test
    public void testNotMarkedWithNoAutoStart_multipleInterfaces_oneAnnotated_returnsFalse() {
        // Class implements two interfaces, only one of which is annotated.
        interface UnannotatedInterface {}
        @NoAutoStart interface AnotherAnnotatedInterface {}

        class MultiInterfaceClass implements UnannotatedInterface, AnotherAnnotatedInterface {}

        assertFalse(NoAutoStartUtil.notMarkedWithNoAutoStart(new MultiInterfaceClass()));
    }

    @Test
    public void testNotMarkedWithNoAutoStart_complexHierarchy_noAnnotation_returnsTrue() {
        // Deep hierarchy without any @NoAutoStart – should return true.
        class Level1 {}
        class Level2 extends Level1 {}
        class Level3 extends Level2 {}
        assertTrue(NoAutoStartUtil.notMarkedWithNoAutoStart(new Level3()));
    }

    /* -------------------------------------------------------------
     *  4.  Verification that the internal recursive algorithm does not
     *      fall into infinite loops (indirectly via a cyclic interface).
     * ------------------------------------------------------------- */

    @Test
    public void testFindAnnotation_cyclicInterfaceDoesNotLoop() {
        // Create a cyclic interface relationship via reflection proxies.
        // Java does not allow direct cyclic inheritance, so we simulate the
        // situation by using two interfaces that reference each other via
        // generic bounds – the utility should still terminate because it
        // tracks visited annotations.
        // The test simply ensures that the call returns promptly (no stack overflow).
        interface A extends B {}
        interface B extends A {}

        class ImplementsCyclic implements A {}

        // No @NoAutoStart is present anywhere; the method must safely return null.
        assertTrue(NoAutoStartUtil.notMarkedWithNoAutoStart(new ImplementsCyclic()));
    }

    /* -------------------------------------------------------------
     *  5.  Summary test that combines both utilities on a LifeCycle
     *      that is *not* annotated – the object should be startable.
     * ------------------------------------------------------------- */

    @Test
    public void testCombinedScenario_lifeCycleNotAnnotated_canBeStarted() {
        SimpleLifeCycle lc = new SimpleLifeCycle();
        assertTrue(NoAutoStartUtil.shouldBeStarted(lc));
        // Simulate the framework starting the component.
        if (NoAutoStartUtil.shouldBeStarted(lc)) {
            lc.start();
        }
        assertTrue(lc.isStarted());
    }
}
