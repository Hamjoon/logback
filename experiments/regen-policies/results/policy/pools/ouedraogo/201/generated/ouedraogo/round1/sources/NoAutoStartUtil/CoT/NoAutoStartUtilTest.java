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
 *   <li>Basic functionality of the public methods.</li>
 *   <li>Edge cases such as {@code null} arguments.</li>
 *   <li>Annotation presence on the class itself, on a superclass,
 *       on an interface, and meta‑annotation handling via the utility's
 *       recursive search.</li>
 *   <li>Interaction with {@link LifeCycle} objects.</li>
 * </ul>
 */
public class NoAutoStartUtilTest {

    /* ---------------------------------------------------------------------- */
    /*  Helper types used in the test suite                                   */
    /* ---------------------------------------------------------------------- */

    /**
     * Minimal definition of the {@code NoAutoStart} annotation that the
     * production code expects.  It must be retained at runtime so that the
     * reflection utilities can discover it.
     */
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface NoAutoStart {
    }

    /**
     * Simple {@link LifeCycle} implementation used to verify the behaviour
     * of {@link NoAutoStartUtil#shouldBeStarted(Object)}.
     */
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

    /**
     * Same as {@link SimpleLifeCycle} but annotated with {@code NoAutoStart}.
     */
    @NoAutoStart
    public static class AnnotatedLifeCycle implements LifeCycle {
        private boolean started = false;

        @Override
        public void start() { started = true; }

        @Override
        public void stop() { started = false; }

        @Override
        public boolean isStarted() { return started; }
    }

    /**
     * A class that does **not** implement {@link LifeCycle} but is used to
     * test {@code shouldBeStarted} with non‑LifeCycle objects.
     */
    public static class PlainObject {
    }

    /**
     * Superclass annotated with {@code NoAutoStart}. Subclass does not repeat
     * the annotation – the utility must discover it through the superclass
     * chain.
     */
    @NoAutoStart
    public static class AnnotatedSuperClass implements LifeCycle {
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return false; }
    }

    public static class SubClassWithoutAnnotation extends AnnotatedSuperClass {
    }

    /**
     * Interface annotated with {@code NoAutoStart}. A concrete class implements
     * this interface; the annotation should be discovered via the interface
     * traversal.
     */
    @NoAutoStart
    public interface AnnotatedInterface extends LifeCycle { }

    public static class ImplementsAnnotatedInterface implements AnnotatedInterface {
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return false; }
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for notMarkedWithNoAutoStart(Object)                              */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testNotMarkedWithNoAutoStart_NullInput() {
        // According to the contract, null yields false.
        assertFalse(NoAutoStartUtil.notMarkedWithNoAutoStart(null));
    }

    @Test
    public void testNotMarkedWithNoAutoStart_ObjectWithoutAnnotation() {
        SimpleLifeCycle obj = new SimpleLifeCycle();
        assertTrue(NoAutoStartUtil.notMarkedWithNoAutoStart(obj));
    }

    @Test
    public void testNotMarkedWithNoAutoStart_ObjectWithDirectAnnotation() {
        AnnotatedLifeCycle obj = new AnnotatedLifeCycle();
        assertFalse(NoAutoStartUtil.notMarkedWithNoAutoStart(obj));
    }

    @Test
    public void testNotMarkedWithNoAutoStart_AnnotationOnSuperclass() {
        SubClassWithoutAnnotation obj = new SubClassWithoutAnnotation();
        // Annotation is on the superclass, so the method should return false.
        assertFalse(NoAutoStartUtil.notMarkedWithNoAutoStart(obj));
    }

    @Test
    public void testNotMarkedWithNoAutoStart_AnnotationOnInterface() {
        ImplementsAnnotatedInterface obj = new ImplementsAnnotatedInterface();
        // Annotation is on the interface, should be discovered.
        assertFalse(NoAutoStartUtil.notMarkedWithNoAutoStart(obj));
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for shouldBeStarted(Object)                                       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testShouldBeStarted_NullInput() {
        assertFalse(NoAutoStartUtil.shouldBeStarted(null));
    }

    @Test
    public void testShouldBeStarted_NonLifeCycleObject() {
        PlainObject obj = new PlainObject();
        assertFalse(NoAutoStartUtil.shouldBeStarted(obj));
    }

    @Test
    public void testShouldBeStarted_LifeCycleWithoutAnnotation() {
        SimpleLifeCycle obj = new SimpleLifeCycle();
        assertTrue(NoAutoStartUtil.shouldBeStarted(obj));
    }

    @Test
    public void testShouldBeStarted_LifeCycleWithDirectAnnotation() {
        AnnotatedLifeCycle obj = new AnnotatedLifeCycle();
        assertFalse(NoAutoStartUtil.shouldBeStarted(obj));
    }

    @Test
    public void testShouldBeStarted_LifeCycleAnnotationOnSuperclass() {
        SubClassWithoutAnnotation obj = new SubClassWithoutAnnotation();
        assertFalse(NoAutoStartUtil.shouldBeStarted(obj));
    }

    @Test
    public void testShouldBeStarted_LifeCycleAnnotationOnInterface() {
        ImplementsAnnotatedInterface obj = new ImplementsAnnotatedInterface();
        assertFalse(NoAutoStartUtil.shouldBeStarted(obj));
    }

    /* ---------------------------------------------------------------------- */
    /*  Additional sanity checks for the private helper (indirectly)           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testFindAnnotation_IndirectlyViaPublicMethod() {
        // The public method delegates to the private recursive search.
        // Ensure that a class without any annotation returns true for
        // "notMarkedWithNoAutoStart".
        PlainObject plain = new PlainObject();
        assertTrue(NoAutoStartUtil.notMarkedWithNoAutoStart(plain));
    }
}
