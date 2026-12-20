package ch.qos.logback.core.joran.spi;
import ch.qos.logback.core.spi.LifeCycle;


import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.annotation.ElementType;

/**
 * Unit tests for {@link NoAutoStartUtil}.
 *
 * The tests cover:
 * <ul>
 *   <li>Behaviour of {@code notMarkedWithNoAutoStart} for null, plain classes,
 *       classes annotated directly, via interface and via superclass.</li>
 *   <li>Behaviour of {@code shouldBeStarted} for objects that implement
 *       {@link LifeCycle} and are (or are not) marked with {@code @NoAutoStart}.</li>
 *   <li>Correct traversal of the annotation‑search algorithm (interfaces and
 *       super‑classes).</li>
 * </ul>
 */
public class NoAutoStartUtilTest {

    /* ---------------------------------------------------------------------- */
    /*  Test annotation definition                                            */
    /* ---------------------------------------------------------------------- */

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface NoAutoStart {
    }

    /* ---------------------------------------------------------------------- */
    /*  Helper classes for the various test scenarios                         */
    /* ---------------------------------------------------------------------- */

    // 1. No annotation, not a LifeCycle
    public static class PlainClass {
    }

    // 2. Directly annotated with @NoAutoStart
    @NoAutoStart
    public static class DirectlyAnnotated {
    }

    // 3. Interface annotated with @NoAutoStart
    @NoAutoStart
    public interface AnnotatedInterface {
    }

    // 4. Class implements an annotated interface (no direct annotation)
    public static class ImplementsAnnotatedInterface implements AnnotatedInterface {
    }

    // 5. Superclass annotated, subclass not annotated
    @NoAutoStart
    public static class AnnotatedSuperclass {
    }

    public static class SubclassInheritsAnnotation extends AnnotatedSuperclass {
    }

    // 6. LifeCycle implementation without @NoAutoStart
    public static class SimpleLifeCycle implements LifeCycle {
        private boolean started = false;
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }
    }

    // 7. LifeCycle implementation with direct @NoAutoStart
    @NoAutoStart
    public static class AnnotatedLifeCycle implements LifeCycle {
        private boolean started = false;
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }
    }

    // 8. LifeCycle implementation that inherits @NoAutoStart via interface
    public static class InterfaceAnnotatedLifeCycle implements AnnotatedInterface, LifeCycle {
        private boolean started = false;
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }
    }

    // 9. LifeCycle implementation that inherits @NoAutoStart via superclass
    @NoAutoStart
    public static class SuperAnnotatedLC implements LifeCycle {
        private boolean started = false;
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }
    }

    public static class SubLCInheritsFromSuper extends SuperAnnotatedLC {
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for notMarkedWithNoAutoStart                                      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testNotMarkedWithNoAutoStart_Null() {
        assertFalse("null argument should return false", NoAutoStartUtil.notMarkedWithNoAutoStart(null));
    }

    @Test
    public void testNotMarkedWithNoAutoStart_PlainClass() {
        assertTrue("Plain class without annotation should return true",
                NoAutoStartUtil.notMarkedWithNoAutoStart(new PlainClass()));
    }

    @Test
    public void testNotMarkedWithNoAutoStart_DirectAnnotation() {
        assertFalse("Directly annotated class should return false",
                NoAutoStartUtil.notMarkedWithNoAutoStart(new DirectlyAnnotated()));
    }

    @Test
    public void testNotMarkedWithNoAutoStart_InterfaceAnnotation() {
        assertFalse("Class implementing an annotated interface should return false",
                NoAutoStartUtil.notMarkedWithNoAutoStart(new ImplementsAnnotatedInterface()));
    }

    @Test
    public void testNotMarkedWithNoAutoStart_SuperclassAnnotation() {
        assertFalse("Subclass inheriting annotation from superclass should return false",
                NoAutoStartUtil.notMarkedWithNoAutoStart(new SubclassInheritsAnnotation()));
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for shouldBeStarted                                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testShouldBeStarted_NonLifeCycle() {
        // PlainClass is not a LifeCycle – should be false regardless of annotation
        assertFalse("Non‑LifeCycle object must return false",
                NoAutoStartUtil.shouldBeStarted(new PlainClass()));
    }

    @Test
    public void testShouldBeStarted_LifeCycle_NoAnnotation() {
        SimpleLifeCycle lc = new SimpleLifeCycle();
        assertTrue("LifeCycle without @NoAutoStart should be started",
                NoAutoStartUtil.shouldBeStarted(lc));
    }

    @Test
    public void testShouldBeStarted_LifeCycle_DirectAnnotation() {
        AnnotatedLifeCycle lc = new AnnotatedLifeCycle();
        assertFalse("LifeCycle directly annotated with @NoAutoStart must not be started",
                NoAutoStartUtil.shouldBeStarted(lc));
    }

    @Test
    public void testShouldBeStarted_LifeCycle_InheritedFromInterface() {
        InterfaceAnnotatedLifeCycle lc = new InterfaceAnnotatedLifeCycle();
        assertFalse("LifeCycle inheriting @NoAutoStart from an interface must not be started",
                NoAutoStartUtil.shouldBeStarted(lc));
    }

    @Test
    public void testShouldBeStarted_LifeCycle_InheritedFromSuperclass() {
        SubLCInheritsFromSuper lc = new SubLCInheritsFromSuper();
        assertFalse("LifeCycle inheriting @NoAutoStart from a superclass must not be started",
                NoAutoStartUtil.shouldBeStarted(lc));
    }

    /* ---------------------------------------------------------------------- */
    /*  Additional sanity checks for the private findAnnotation logic          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testFindAnnotation_ThroughInterfaceHierarchy() {
        // The public method notMarkedWithNoAutoStart uses findAnnotation internally.
        // ImplementsAnnotatedInterface implements an interface that is directly annotated.
        assertFalse("Annotation should be found on an implemented interface",
                NoAutoStartUtil.notMarkedWithNoAutoStart(new ImplementsAnnotatedInterface()));
    }

    @Test
    public void testFindAnnotation_ThroughSuperclassChain() {
        // SubclassInheritsAnnotation inherits the annotation from its direct superclass.
        assertFalse("Annotation should be found in the superclass chain",
                NoAutoStartUtil.notMarkedWithNoAutoStart(new SubclassInheritsAnnotation()));
    }

    @Test
    public void testFindAnnotation_NoAnnotationAnywhere() {
        // PlainClass has no annotation on itself, its interfaces, or its super‑classes.
        assertTrue("No annotation anywhere should result in true",
                NoAutoStartUtil.notMarkedWithNoAutoStart(new PlainClass()));
    }
}
