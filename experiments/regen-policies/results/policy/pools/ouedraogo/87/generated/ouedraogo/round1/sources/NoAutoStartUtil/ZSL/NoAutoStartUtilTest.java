package ch.qos.logback.core.joran.spi;
import ch.qos.logback.core.spi.LifeCycle;


import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.annotation.ElementType;

/**
 * Test suite for {@link NoAutoStartUtil}.
 * <p>
 * The tests cover:
 * <ul>
 *   <li>Behaviour of {@code notMarkedWithNoAutoStart} for null, plain classes,
 *       classes annotated directly, via interfaces and via super‑classes.</li>
 *   <li>Behaviour of {@code shouldBeStarted} for objects that are and are not
 *       {@link LifeCycle}s and that are (or are not) annotated with {@code @NoAutoStart}.</li>
 *   <li>Indirect verification of the private {@code findAnnotation} algorithm
 *       through the public methods that delegate to it.</li>
 * </ul>
 */
public class NoAutoStartUtilTest {

    // -------------------------------------------------------------------------
    // Supporting annotation and test types
    // -------------------------------------------------------------------------

    /** The annotation used by {@link NoAutoStartUtil}. */
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface NoAutoStart {
    }

    /** Simple meta‑annotation that itself is annotated with {@code @NoAutoStart}. */
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    @NoAutoStart
    public @interface MetaAnnotated {
    }

    /** Class without any annotation. */
    public static class PlainClass {
    }

    /** Class directly annotated with {@code @NoAutoStart}. */
    @NoAutoStart
    public static class DirectlyAnnotatedClass {
    }

    /** Interface annotated with {@code @NoAutoStart}. */
    @NoAutoStart
    public interface AnnotatedInterface {
    }

    /** Class implementing an interface that carries {@code @NoAutoStart}. */
    public static class ImplementsAnnotatedInterface implements AnnotatedInterface {
    }

    /** Super‑class annotated with {@code @NoAutoStart}. */
    @NoAutoStart
    public static class AnnotatedSuperClass {
    }

    /** Sub‑class that inherits the annotation from its super‑class. */
    public static class SubClass extends AnnotatedSuperClass {
    }

    /** Class annotated with a meta‑annotation that itself carries {@code @NoAutoStart}. */
    @MetaAnnotated
    public static class MetaAnnotatedClass {
    }

    /** Minimal {@link LifeCycle} implementation without any annotation. */
    public static class SimpleLifeCycle implements LifeCycle {
        private boolean started = false;
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }
    }

    /** {@link LifeCycle} implementation annotated with {@code @NoAutoStart}. */
    @NoAutoStart
    public static class AnnotatedLifeCycle implements LifeCycle {
        private boolean started = false;
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }
    }

    // -------------------------------------------------------------------------
    // Tests for notMarkedWithNoAutoStart
    // -------------------------------------------------------------------------

    @Test
    public void testNotMarkedWithNoAutoStart_NullReturnsFalse() {
        assertFalse("null argument should return false", NoAutoStartUtil.notMarkedWithNoAutoStart(null));
    }

    @Test
    public void testNotMarkedWithNoAutoStart_PlainClassReturnsTrue() {
        assertTrue("PlainClass is not annotated", NoAutoStartUtil.notMarkedWithNoAutoStart(new PlainClass()));
    }

    @Test
    public void testNotMarkedWithNoAutoStart_DirectAnnotationReturnsFalse() {
        assertFalse("DirectlyAnnotatedClass carries @NoAutoStart",
                NoAutoStartUtil.notMarkedWithNoAutoStart(new DirectlyAnnotatedClass()));
    }

    @Test
    public void testNotMarkedWithNoAutoStart_InterfaceAnnotationReturnsFalse() {
        assertFalse("ImplementsAnnotatedInterface inherits @NoAutoStart from interface",
                NoAutoStartUtil.notMarkedWithNoAutoStart(new ImplementsAnnotatedInterface()));
    }

    @Test
    public void testNotMarkedWithNoAutoStart_SuperclassAnnotationReturnsFalse() {
        assertFalse("SubClass inherits @NoAutoStart from its superclass",
                NoAutoStartUtil.notMarkedWithNoAutoStart(new SubClass()));
    }

    @Test
    public void testNotMarkedWithNoAutoStart_MetaAnnotationIsIgnored() {
        // The current implementation does *not* search meta‑annotations.
        assertTrue("MetaAnnotatedClass should be considered NOT annotated",
                NoAutoStartUtil.notMarkedWithNoAutoStart(new MetaAnnotatedClass()));
    }

    // -------------------------------------------------------------------------
    // Tests for shouldBeStarted
    // -------------------------------------------------------------------------

    @Test
    public void testShouldBeStarted_NonLifeCycleObjectReturnsFalse() {
        Object notLifeCycle = new PlainClass();
        assertFalse("Object not implementing LifeCycle must return false",
                NoAutoStartUtil.shouldBeStarted(notLifeCycle));
    }

    @Test
    public void testShouldBeStarted_UnannotatedLifeCycleReturnsTrue() {
        LifeCycle lc = new SimpleLifeCycle();
        assertTrue("Unannotated LifeCycle should be started automatically",
                NoAutoStartUtil.shouldBeStarted(lc));
    }

    @Test
    public void testShouldBeStarted_AnnotatedLifeCycleReturnsFalse() {
        LifeCycle lc = new AnnotatedLifeCycle();
        assertFalse("Annotated LifeCycle must NOT be started automatically",
                NoAutoStartUtil.shouldBeStarted(lc));
    }

    // -------------------------------------------------------------------------
    // Additional sanity checks (indirect verification of recursion)
    // -------------------------------------------------------------------------

    /** Interface hierarchy where the leaf interface carries the annotation. */
    public interface BaseAnnotatedInterface {
    }

    @NoAutoStart
    public interface LeafAnnotatedInterface extends BaseAnnotatedInterface {
    }

    /** Class implementing the leaf interface indirectly. */
    public static class IndirectInterfaceAnnotated implements LeafAnnotatedInterface {
    }

    @Test
    public void testNotMarkedWithNoAutoStart_IndirectInterfaceAnnotation() {
        assertFalse("IndirectInterfaceAnnotated should be considered annotated via leaf interface",
                NoAutoStartUtil.notMarkedWithNoAutoStart(new IndirectInterfaceAnnotated()));
    }

    /** Class extending a non‑annotated superclass but implementing an annotated interface. */
    public static class MixedInheritance extends PlainClass implements AnnotatedInterface {
    }

    @Test
    public void testNotMarkedWithNoAutoStart_MixedInheritance() {
        assertFalse("MixedInheritance should be considered annotated via its interface",
                NoAutoStartUtil.notMarkedWithNoAutoStart(new MixedInheritance()));
    }

    /** Ensure that the recursion stops at java.lang.Object without false positives. */
    @Test
    public void testNotMarkedWithNoAutoStart_ObjectClassIsHandledGracefully() {
        assertTrue("Object itself is not annotated",
                NoAutoStartUtil.notMarkedWithNoAutoStart(new Object()));
    }
}
