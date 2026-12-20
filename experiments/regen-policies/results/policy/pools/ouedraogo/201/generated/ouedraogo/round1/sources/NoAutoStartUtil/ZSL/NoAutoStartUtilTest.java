package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.annotation.ElementType;

/**
 * Comprehensive tests for {@link NoAutoStartUtil}.
 *
 * The tests cover:
 * <ul>
 *   <li>Null handling in {@code notMarkedWithNoAutoStart}</li>
 *   <li>Direct annotation presence</li>
 *   <li>Annotation on a superclass</li>
 *   <li>Annotation on an implemented interface</li>
 *   <li>Combination of LifeCycle and annotation checks in {@code shouldBeStarted}</li>
 * </ul>
 */
public class NoAutoStartUtilTest {

    // ----------------------------------------------------------------------
    // Helper annotation used by the tests (the real library provides this)
    // ----------------------------------------------------------------------
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface NoAutoStart {
    }

    // ----------------------------------------------------------------------
    // Test fixtures
    // ----------------------------------------------------------------------
    /** No annotation at all */
    static class PlainObject {
    }

    /** Directly annotated with @NoAutoStart */
    @NoAutoStart
    static class DirectlyAnnotated {
    }

    /** Superclass is annotated */
    @NoAutoStart
    static class SuperAnnotated {
    }

    static class SubClassExtendsAnnotated extends SuperAnnotated {
    }

    /** Interface is annotated */
    @NoAutoStart
    interface AnnotatedInterface {
    }

    /** Class implements an annotated interface */
    static class ImplementsAnnotatedInterface implements AnnotatedInterface {
    }

    /** Class implements a non‑annotated interface (control) */
    interface UnannotatedInterface {
    }

    static class ImplementsUnannotatedInterface implements UnannotatedInterface {
    }

    /** LifeCycle implementation without @NoAutoStart */
    static class SimpleLifeCycle implements LifeCycle {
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

    /** LifeCycle implementation that is annotated */
    @NoAutoStart
    static class AnnotatedLifeCycle implements LifeCycle {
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

    /** LifeCycle that inherits annotation from a superclass */
    @NoAutoStart
    static class SuperAnnotatedLC implements LifeCycle {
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

    static class SubLCInheritsAnnotation extends SuperAnnotatedLC {
    }

    // ----------------------------------------------------------------------
    // Tests for notMarkedWithNoAutoStart(...)
    // ----------------------------------------------------------------------
    @Test
    public void testNotMarkedWithNoAutoStart_NullInput() {
        assertFalse("null should return false", NoAutoStartUtil.notMarkedWithNoAutoStart(null));
    }

    @Test
    public void testNotMarkedWithNoAutoStart_UnannotatedObject() {
        PlainObject obj = new PlainObject();
        assertTrue("Unannotated object should be considered NOT marked", NoAutoStartUtil.notMarkedWithNoAutoStart(obj));
    }

    @Test
    public void testNotMarkedWithNoAutoStart_DirectAnnotation() {
        DirectlyAnnotated obj = new DirectlyAnnotated();
        assertFalse("Directly annotated object should be considered marked", NoAutoStartUtil.notMarkedWithNoAutoStart(obj));
    }

    @Test
    public void testNotMarkedWithNoAutoStart_InheritedFromSuperclass() {
        SubClassExtendsAnnotated obj = new SubClassExtendsAnnotated();
        assertFalse("Annotation present on superclass should be detected", NoAutoStartUtil.notMarkedWithNoAutoStart(obj));
    }

    @Test
    public void testNotMarkedWithNoAutoStart_AnnotatedInterface() {
        ImplementsAnnotatedInterface obj = new ImplementsAnnotatedInterface();
        assertFalse("Annotation present on implemented interface should be detected", NoAutoStartUtil.notMarkedWithNoAutoStart(obj));
    }

    @Test
    public void testNotMarkedWithNoAutoStart_UnannotatedInterface() {
        ImplementsUnannotatedInterface obj = new ImplementsUnannotatedInterface();
        assertTrue("No annotation on interface hierarchy should yield true", NoAutoStartUtil.notMarkedWithNoAutoStart(obj));
    }

    // ----------------------------------------------------------------------
    // Tests for shouldBeStarted(...)
    // ----------------------------------------------------------------------
    @Test
    public void testShouldBeStarted_NonLifeCycleObject() {
        PlainObject obj = new PlainObject();
        assertFalse("Non‑LifeCycle objects must return false", NoAutoStartUtil.shouldBeStarted(obj));
    }

    @Test
    public void testShouldBeStarted_UnannotatedLifeCycle() {
        SimpleLifeCycle lc = new SimpleLifeCycle();
        assertTrue("Unannotated LifeCycle should be started", NoAutoStartUtil.shouldBeStarted(lc));
    }

    @Test
    public void testShouldBeStarted_DirectlyAnnotatedLifeCycle() {
        AnnotatedLifeCycle lc = new AnnotatedLifeCycle();
        assertFalse("Annotated LifeCycle must NOT be started", NoAutoStartUtil.shouldBeStarted(lc));
    }

    @Test
    public void testShouldBeStarted_InheritedAnnotationFromSuperclass() {
        SubLCInheritsAnnotation lc = new SubLCInheritsAnnotation();
        assertFalse("LifeCycle inheriting @NoAutoStart from superclass must NOT be started", NoAutoStartUtil.shouldBeStarted(lc));
    }

    @Test
    public void testShouldBeStarted_AnnotatedInterfaceImplementation() {
        ImplementsAnnotatedInterface obj = new ImplementsAnnotatedInterface();
        // obj is NOT a LifeCycle, but we can combine both aspects:
        // first verify that the annotation detection works (already covered)
        // then verify that a LifeCycle implementing the interface respects it.
        class LCImpl implements LifeCycle, AnnotatedInterface {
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
        LCImpl lc = new LCImpl();
        assertFalse("LifeCycle implementing an annotated interface must NOT be started", NoAutoStartUtil.shouldBeStarted(lc));
    }
}
