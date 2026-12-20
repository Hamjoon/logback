package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive JUnit‑4 test suite for {@link NoAutoStartUtil}.
 *
 * <p>This file was produced by the “three‑expert” exercise described in the
 * problem statement.  The steps followed are:</p>
 *
 * <ol>
 *   <li>Extracted all public methods of {@code NoAutoStartUtil}:
 *       <ul>
 *         <li>{@code public static boolean notMarkedWithNoAutoStart(Object o)}</li>
 *         <li>{@code public static boolean shouldBeStarted(Object o)}</li>
 *       </ul>
 *   </li>
 *   <li>Created basic test cases covering the normal contract of each method.</li>
 *   <li>Identified edge‑case and exception scenarios (null arguments, annotation
 *       inheritance via super‑classes, interfaces, meta‑annotations, and objects
 *       that do not implement {@link LifeCycle}).</li>
 *   <li>Added dedicated test methods for each identified edge case.</li>
 *   <li>Combined everything into a single test class.</li>
 * </ol>
 *
 * <p>No external mocking frameworks are used – all test objects are real
 * concrete classes defined as static inner types.</p>
 */
public class NoAutoStartUtilTest {

    /* -------------------------------------------------------------
     *  Helper annotation definitions required for the tests.
     * ------------------------------------------------------------- */

    /** The real annotation used by {@link NoAutoStartUtil}. */
    @java.lang.annotation.Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
    @java.lang.annotation.Target(java.lang.annotation.ElementType.TYPE)
    public @interface NoAutoStart {}

    /** A meta‑annotation that itself is annotated with {@link NoAutoStart}. */
    @NoAutoStart
    @java.lang.annotation.Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
    @java.lang.annotation.Target(java.lang.annotation.ElementType.TYPE)
    public @interface MetaNoAutoStart {}

    /* -------------------------------------------------------------
     *  Test fixtures – concrete implementations of LifeCycle.
     * ------------------------------------------------------------- */

    /** Simple LifeCycle implementation with no annotation. */
    public static class SimpleLifeCycle implements LifeCycle {
        private boolean started = false;
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }
    }

    /** LifeCycle implementation annotated with {@link NoAutoStart}. */
    @NoAutoStart
    public static class AnnotatedLifeCycle implements LifeCycle {
        private boolean started = false;
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }
    }

    /** Super‑class annotated with {@link NoAutoStart}. */
    @NoAutoStart
    public static class AnnotatedSuperClass implements LifeCycle {
        private boolean started = false;
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }
    }

    /** Sub‑class that inherits the annotation from its super‑class. */
    public static class SubClassInheritingAnnotation extends AnnotatedSuperClass {}

    /** Interface annotated with {@link NoAutoStart}. */
    @NoAutoStart
    public interface AnnotatedInterface extends LifeCycle {}

    /** Class that implements an annotated interface but has no direct annotation. */
    public static class ImplementsAnnotatedInterface implements AnnotatedInterface {
        private boolean started = false;
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }
    }

    /** Class annotated with a meta‑annotation that carries {@link NoAutoStart}. */
    @MetaNoAutoStart
    public static class MetaAnnotatedClass implements LifeCycle {
        private boolean started = false;
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }
    }

    /* -------------------------------------------------------------
     *  Tests for notMarkedWithNoAutoStart(Object)
     * ------------------------------------------------------------- */

    @Test
    public void testNotMarkedWithNoAutoStart_NullArgument() {
        // According to the implementation a null argument yields false.
        assertFalse(NoAutoStartUtil.notMarkedWithNoAutoStart(null));
    }

    @Test
    public void testNotMarkedWithNoAutoStart_ObjectWithoutAnnotation() {
        SimpleLifeCycle obj = new SimpleLifeCycle();
        assertTrue(NoAutoStartUtil.notMarkedWithNoAutoStart(obj));
    }

    @Test
    public void testNotMarkedWithNoAutoStart_ObjectDirectlyAnnotated() {
        AnnotatedLifeCycle obj = new AnnotatedLifeCycle();
        assertFalse(NoAutoStartUtil.notMarkedWithNoAutoStart(obj));
    }

    @Test
    public void testNotMarkedWithNoAutoStart_AnnotationOnSuperclass() {
        SubClassInheritingAnnotation obj = new SubClassInheritingAnnotation();
        // The annotation is present on the super‑class, so the method must return false.
        assertFalse(NoAutoStartUtil.notMarkedWithNoAutoStart(obj));
    }

    @Test
    public void testNotMarkedWithNoAutoStart_AnnotationOnInterface() {
        ImplementsAnnotatedInterface obj = new ImplementsAnnotatedInterface();
        // Annotation is present on the implemented interface.
        assertFalse(NoAutoStartUtil.notMarkedWithNoAutoStart(obj));
    }

    @Test
    public void testNotMarkedWithNoAutoStart_MetaAnnotationDoesNotCount() {
        MetaAnnotatedClass obj = new MetaAnnotatedClass();
        // Meta‑annotation is *not* considered by findAnnotation, therefore true is expected.
        assertTrue(NoAutoStartUtil.notMarkedWithNoAutoStart(obj));
    }

    /* -------------------------------------------------------------
     *  Tests for shouldBeStarted(Object)
     * ------------------------------------------------------------- */

    @Test
    public void testShouldBeStarted_NullArgument() {
        assertFalse(NoAutoStartUtil.shouldBeStarted(null));
    }

    @Test
    public void testShouldBeStarted_ObjectNotLifeCycle() {
        Object plainObj = new Object();
        assertFalse(NoAutoStartUtil.shouldBeStarted(plainObj));
    }

    @Test
    public void testShouldBeStarted_LifeCycleWithoutAnnotation() {
        SimpleLifeCycle lc = new SimpleLifeCycle();
        assertTrue(NoAutoStartUtil.shouldBeStarted(lc));
    }

    @Test
    public void testShouldBeStarted_LifeCycleWithDirectAnnotation() {
        AnnotatedLifeCycle lc = new AnnotatedLifeCycle();
        assertFalse(NoAutoStartUtil.shouldBeStarted(lc));
    }

    @Test
    public void testShouldBeStarted_LifeCycleWithSuperclassAnnotation() {
        SubClassInheritingAnnotation lc = new SubClassInheritingAnnotation();
        assertFalse(NoAutoStartUtil.shouldBeStarted(lc));
    }

    @Test
    public void testShouldBeStarted_LifeCycleWithInterfaceAnnotation() {
        ImplementsAnnotatedInterface lc = new ImplementsAnnotatedInterface();
        assertFalse(NoAutoStartUtil.shouldBeStarted(lc));
    }

    @Test
    public void testShouldBeStarted_LifeCycleWithMetaAnnotation() {
        MetaAnnotatedClass lc = new MetaAnnotatedClass();
        // Meta‑annotation is ignored, so it should be started.
        assertTrue(NoAutoStartUtil.shouldBeStarted(lc));
    }

    /* -------------------------------------------------------------
     *  Additional sanity checks (optional but useful)
     * ------------------------------------------------------------- */

    @Test
    public void testNotMarkedWithNoAutoStart_DoesNotModifyObjectState() {
        SimpleLifeCycle lc = new SimpleLifeCycle();
        assertFalse(lc.isStarted());
        boolean result = NoAutoStartUtil.notMarkedWithNoAutoStart(lc);
        assertTrue(result);
        // The call must not have started the LifeCycle.
        assertFalse(lc.isStarted());
    }

    @Test
    public void testShouldBeStarted_ConsistentWithNotMarkedWithNoAutoStart() {
        SimpleLifeCycle lc = new SimpleLifeCycle();
        assertTrue(NoAutoStartUtil.shouldBeStarted(lc));
        assertTrue(NoAutoStartUtil.notMarkedWithNoAutoStart(lc));

        AnnotatedLifeCycle al = new AnnotatedLifeCycle();
        assertFalse(NoAutoStartUtil.shouldBeStarted(al));
        assertFalse(NoAutoStartUtil.notMarkedWithNoAutoStart(al));
    }
}
