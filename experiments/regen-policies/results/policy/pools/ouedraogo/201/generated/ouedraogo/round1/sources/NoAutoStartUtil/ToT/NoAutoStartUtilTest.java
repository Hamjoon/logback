package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

import static org.junit.Assert.*;

public class NoAutoStartUtilTest {

    /* -------------------------------------------------------------
     *  Test annotation used by the utility class
     * ------------------------------------------------------------- */
    @Retention(RetentionPolicy.RUNTIME)
    public @interface NoAutoStart {
    }

    /* -------------------------------------------------------------
     *  Fixtures – plain classes / interfaces used for the tests
     * ------------------------------------------------------------- */

    /** No annotation, does not implement LifeCycle */
    public static class PlainClass {
    }

    /** Directly annotated with @NoAutoStart */
    @NoAutoStart
    public static class DirectlyAnnotated {
    }

    /** Interface annotated with @NoAutoStart */
    @NoAutoStart
    public interface AnnotatedInterface {
    }

    /** Class implements an annotated interface */
    public static class ImplementsAnnotatedInterface implements AnnotatedInterface {
    }

    /** Super‑class annotated, subclass is not */
    @NoAutoStart
    public static class AnnotatedSuperClass {
    }

    public static class SubClassOfAnnotatedSuper extends AnnotatedSuperClass {
    }

    /** Meta‑annotation scenario – should NOT be considered a match */
    @Retention(RetentionPolicy.RUNTIME)
    public @interface MetaNoAutoStart {
    }

    @MetaNoAutoStart
    public static class MetaAnnotatedClass {
    }

    /** Simple LifeCycle implementation without @NoAutoStart */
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

    /** LifeCycle implementation that is annotated */
    @NoAutoStart
    public static class AnnotatedLifeCycle implements LifeCycle {
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return false; }
    }

    /* -------------------------------------------------------------
     *  Tests for notMarkedWithNoAutoStart(Object)
     * ------------------------------------------------------------- */

    @Test
    public void testNotMarkedWithNoAutoStart_nullObject_returnsFalse() {
        assertFalse(NoAutoStartUtil.notMarkedWithNoAutoStart(null));
    }

    @Test
    public void testNotMarkedWithNoAutoStart_unannotatedObject_returnsTrue() {
        PlainClass plain = new PlainClass();
        assertTrue(NoAutoStartUtil.notMarkedWithNoAutoStart(plain));
    }

    @Test
    public void testNotMarkedWithNoAutoStart_directlyAnnotated_returnsFalse() {
        DirectlyAnnotated obj = new DirectlyAnnotated();
        assertFalse(NoAutoStartUtil.notMarkedWithNoAutoStart(obj));
    }

    @Test
    public void testNotMarkedWithNoAutoStart_interfaceAnnotation_returnsFalse() {
        ImplementsAnnotatedInterface obj = new ImplementsAnnotatedInterface();
        assertFalse(NoAutoStartUtil.notMarkedWithNoAutoStart(obj));
    }

    @Test
    public void testNotMarkedWithNoAutoStart_superclassAnnotation_returnsFalse() {
        SubClassOfAnnotatedSuper obj = new SubClassOfAnnotatedSuper();
        assertFalse(NoAutoStartUtil.notMarkedWithNoAutoStart(obj));
    }

    @Test
    public void testNotMarkedWithNoAutoStart_metaAnnotation_notConsidered() {
        MetaAnnotatedClass obj = new MetaAnnotatedClass();
        // The utility only looks for the exact NoAutoStart annotation, not meta‑annotations.
        assertTrue(NoAutoStartUtil.notMarkedWithNoAutoStart(obj));
    }

    /* -------------------------------------------------------------
     *  Tests for shouldBeStarted(Object)
     * ------------------------------------------------------------- */

    @Test
    public void testShouldBeStarted_nonLifeCycleObject_returnsFalse() {
        PlainClass plain = new PlainClass();
        assertFalse(NoAutoStartUtil.shouldBeStarted(plain));
    }

    @Test
    public void testShouldBeStarted_lifeCycleUnannotated_returnsTrue() {
        SimpleLifeCycle lc = new SimpleLifeCycle();
        assertTrue(NoAutoStartUtil.shouldBeStarted(lc));
    }

    @Test
    public void testShouldBeStarted_lifeCycleAnnotated_returnsFalse() {
        AnnotatedLifeCycle lc = new AnnotatedLifeCycle();
        assertFalse(NoAutoStartUtil.shouldBeStarted(lc));
    }

    /* -------------------------------------------------------------
     *  Additional sanity checks – indirect paths
     * ------------------------------------------------------------- */

    @Test
    public void testShouldBeStarted_lifeCycleViaAnnotatedInterface_returnsFalse() {
        ImplementsAnnotatedInterface obj = new ImplementsAnnotatedInterface();
        // The object does NOT implement LifeCycle, so shouldBeStarted must be false
        assertFalse(NoAutoStartUtil.shouldBeStarted(obj));
    }

    @Test
    public void testShouldBeStarted_lifeCycleViaAnnotatedSuperclass_returnsTrueOrFalse() {
        // SubClassOfAnnotatedSuper does NOT implement LifeCycle, therefore false regardless of annotation
        SubClassOfAnnotatedSuper obj = new SubClassOfAnnotatedSuper();
        assertFalse(NoAutoStartUtil.shouldBeStarted(obj));
    }
}
