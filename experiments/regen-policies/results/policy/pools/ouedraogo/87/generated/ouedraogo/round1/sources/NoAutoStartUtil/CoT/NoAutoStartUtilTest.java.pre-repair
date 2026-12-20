package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;

import java.lang.annotation.Annotation;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class NoAutoStartUtilTest {

    /* --------------------------------------------------------------------- */
    /* Helper annotation – mimics the real NoAutoStart annotation used by the */
    /* library. It must be retained at runtime so that reflection can find it.*/
    /* --------------------------------------------------------------------- */
    @Retention(RetentionPolicy.RUNTIME)
    public @interface NoAutoStart {
    }

    /* --------------------------------------------------------------------- */
    /* Test classes used throughout the test suite                           */
    /* --------------------------------------------------------------------- */

    /** Plain class – no annotation, does not implement LifeCycle */
    public static class PlainObject {
    }

    /** Class annotated with @NoAutoStart */
    @NoAutoStart
    public static class AnnotatedObject {
    }

    /** Simple LifeCycle implementation without any annotation */
    public static class SimpleLifeCycle implements LifeCycle {
        private boolean started = false;

        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            started = false;
        }

        @Override
        public boolean isStarted() {
            return started;
        }
    }

    /** LifeCycle implementation that is also annotated */
    @NoAutoStart
    public static class AnnotatedLifeCycle implements LifeCycle {
        private boolean started = false;

        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            started = false;
        }

        @Override
        public boolean isStarted() {
            return started;
        }
    }

    /** Interface annotated with @NoAutoStart */
    @NoAutoStart
    public interface AnnotatedInterface {
    }

    /** Class that implements an annotated interface (no direct annotation) */
    public static class ImplementsAnnotatedInterface implements AnnotatedInterface {
    }

    /** Superclass annotated with @NoAutoStart */
    @NoAutoStart
    public static class SuperAnnotated {
    }

    /** Subclass that inherits from an annotated superclass */
    public static class SubClassOfAnnotated extends SuperAnnotated {
    }

    /** Interface without annotation, used to verify that non‑annotated interfaces are ignored */
    public interface PlainInterface {
    }

    /** Class that implements a plain interface and a LifeCycle – should be started */
    public static class LifeCycleWithPlainInterface implements LifeCycle, PlainInterface {
        private boolean started = false;

        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            started = false;
        }

        @Override
        public boolean isStarted() {
            return started;
        }
    }

    /* --------------------------------------------------------------------- */
    /* 1. Tests for public method: notMarkedWithNoAutoStart(Object)           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testNotMarkedWithNoAutoStart_NullArgument() {
        assertFalse("null argument should return false", NoAutoStartUtil.notMarkedWithNoAutoStart(null));
    }

    @Test
    public void testNotMarkedWithNoAutoStart_PlainObject() {
        PlainObject obj = new PlainObject();
        assertTrue("Plain object (no annotation) should be considered NOT marked", NoAutoStartUtil.notMarkedWithNoAutoStart(obj));
    }

    @Test
    public void testNotMarkedWithNoAutoStart_AnnotatedObject() {
        AnnotatedObject obj = new AnnotatedObject();
        assertFalse("Object annotated with @NoAutoStart should be reported as marked", NoAutoStartUtil.notMarkedWithNoAutoStart(obj));
    }

    @Test
    public void testNotMarkedWithNoAutoStart_SimpleLifeCycle() {
        SimpleLifeCycle lc = new SimpleLifeCycle();
        assertTrue("LifeCycle without annotation should be NOT marked", NoAutoStartUtil.notMarkedWithNoAutoStart(lc));
    }

    @Test
    public void testNotMarkedWithNoAutoStart_AnnotatedLifeCycle() {
        AnnotatedLifeCycle lc = new AnnotatedLifeCycle();
        assertFalse("LifeCycle annotated with @NoAutoStart should be marked", NoAutoStartUtil.notMarkedWithNoAutoStart(lc));
    }

    @Test
    public void testNotMarkedWithNoAutoStart_InterfaceAnnotationInheritedViaImplementation() {
        ImplementsAnnotatedInterface obj = new ImplementsAnnotatedInterface();
        assertFalse("Class implementing an annotated interface should be considered marked", NoAutoStartUtil.notMarkedWithNoAutoStart(obj));
    }

    @Test
    public void testNotMarkedWithNoAutoStart_AnnotationInheritedFromSuperclass() {
        SubClassOfAnnotated obj = new SubClassOfAnnotated();
        assertFalse("Subclass of an annotated superclass should be considered marked", NoAutoStartUtil.notMarkedWithNoAutoStart(obj));
    }

    /* --------------------------------------------------------------------- */
    /* 2. Tests for public method: shouldBeStarted(Object)                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testShouldBeStarted_NullArgument() {
        assertFalse("null argument should never be started", NoAutoStartUtil.shouldBeStarted(null));
    }

    @Test
    public void testShouldBeStarted_NonLifeCycleObject() {
        PlainObject obj = new PlainObject();
        assertFalse("Objects not implementing LifeCycle must not be started", NoAutoStartUtil.shouldBeStarted(obj));
    }

    @Test
    public void testShouldBeStarted_LifeCycleWithoutAnnotation() {
        SimpleLifeCycle lc = new SimpleLifeCycle();
        assertTrue("LifeCycle without @NoAutoStart should be started", NoAutoStartUtil.shouldBeStarted(lc));
    }

    @Test
    public void testShouldBeStarted_LifeCycleWithAnnotation() {
        AnnotatedLifeCycle lc = new AnnotatedLifeCycle();
        assertFalse("LifeCycle annotated with @NoAutoStart must NOT be started", NoAutoStartUtil.shouldBeStarted(lc));
    }

    @Test
    public void testShouldBeStarted_LifeCycleImplementingPlainInterface() {
        LifeCycleWithPlainInterface lc = new LifeCycleWithPlainInterface();
        assertTrue("LifeCycle implementing a non‑annotated interface should be started", NoAutoStartUtil.shouldBeStarted(lc));
    }

    /* --------------------------------------------------------------------- */
    /* 3. Direct tests for the private findAnnotation logic via the public   */
    /*    wrapper methods (notMarkedWithNoAutoStart). These tests cover the */
    /*    recursion through interfaces and super‑classes.                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testFindAnnotation_ThroughInterfaceHierarchy() {
        // The class implements an interface that carries the annotation.
        ImplementsAnnotatedInterface obj = new ImplementsAnnotatedInterface();
        // notMarkedWithNoAutoStart returns false when the annotation is found.
        assertFalse("Annotation should be found on implemented interface", NoAutoStartUtil.notMarkedWithNoAutoStart(obj));
    }

    @Test
    public void testFindAnnotation_ThroughSuperclassHierarchy() {
        // Subclass inherits annotation from its superclass.
        SubClassOfAnnotated obj = new SubClassOfAnnotated();
        assertFalse("Annotation should be found on superclass", NoAutoStartUtil.notMarkedWithNoAutoStart(obj));
    }

    /* --------------------------------------------------------------------- */
    /* 4. Defensive test – ensure that repeated calls do not cause stack overflow */
    /*    (simulating a potential cyclic reference). The current implementation */
    /*    does not keep a visited‑class set, but a visited‑annotation set, which   */
    /*    is sufficient for the library’s use‑case.                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testRepeatedCallsDoNotCauseInfiniteRecursion() {
        // Call the method many times on the same object; if recursion were faulty,
        // one of the calls would eventually throw a StackOverflowError.
        SimpleLifeCycle lc = new SimpleLifeCycle();
        for (int i = 0; i < 1000; i++) {
            assertTrue(NoAutoStartUtil.notMarkedWithNoAutoStart(lc));
        }
    }
}
