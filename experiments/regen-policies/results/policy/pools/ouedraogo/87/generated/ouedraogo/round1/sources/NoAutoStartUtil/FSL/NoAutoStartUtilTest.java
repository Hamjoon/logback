package ch.qos.logback.core.joran.spi;
import ch.qos.logback.core.spi.LifeCycle;


// ---------------------------------------------------------------------------
// Test helper annotation (the real library defines this, but we recreate it
// here so the tests compile and run against the source above).
// ---------------------------------------------------------------------------
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.annotation.ElementType;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@interface NoAutoStart {}

// ---------------------------------------------------------------------------
// Test helper classes used to exercise the annotation‑search algorithm.
// ---------------------------------------------------------------------------
/** Simple class without any annotation. */
class PlainObject {}

/** Class directly annotated with @NoAutoStart. */
@NoAutoStart
class DirectlyAnnotated {}

/** Interface annotated with @NoAutoStart. */
@NoAutoStart
interface AnnotatedInterface {}

/** Class that implements an interface annotated with @NoAutoStart. */
class ImplementsAnnotatedInterface implements AnnotatedInterface {}

/** Super‑class annotated with @NoAutoStart. */
@NoAutoStart
class AnnotatedSuperClass {}

class SubClassWithoutAnnotation extends AnnotatedSuperClass {}

/** Meta‑annotation that itself is annotated with @NoAutoStart. */
@NoAutoStart
@interface MetaNoAutoStart {}

@MetaNoAutoStart
class MetaAnnotatedClass {}

/** Minimal LifeCycle implementation used for shouldBeStarted tests. */
class SimpleLifeCycle implements LifeCycle {
    private boolean started = false;
    @Override public void start() { started = true; }
    @Override public void stop() { started = false; }
    @Override public boolean isStarted() { return started; }
}

/** LifeCycle implementation that is also @NoAutoStart‑annotated. */
@NoAutoStart
class NoAutoStartLifeCycle implements LifeCycle {
    private boolean started = false;
    @Override public void start() { started = true; }
    @Override public void stop() { started = false; }
    @Override public boolean isStarted() { return started; }
}

/** Class that implements LifeCycle indirectly via a super‑class. */
class LifeCycleSuper implements LifeCycle {
    private boolean started = false;
    @Override public void start() { started = true; }
    @Override public void stop() { started = false; }
    @Override public boolean isStarted() { return started; }
}
class LifeCycleSub extends LifeCycleSuper {}

public class NoAutoStartUtilTest {

    // -----------------------------------------------------------------------
    // Tests for notMarkedWithNoAutoStart(Object)
    // -----------------------------------------------------------------------

    @Test
    public void nullObjectReturnsFalse() {
        assertFalse("null should yield false", NoAutoStartUtil.notMarkedWithNoAutoStart(null));
    }

    @Test
    public void plainObjectIsNotMarked() {
        assertTrue("PlainObject has no annotation", NoAutoStartUtil.notMarkedWithNoAutoStart(new PlainObject()));
    }

    @Test
    public void directlyAnnotatedObjectIsMarked() {
        assertFalse("DirectlyAnnotated carries @NoAutoStart", NoAutoStartUtil.notMarkedWithNoAutoStart(new DirectlyAnnotated()));
    }

    @Test
    public void annotationOnInterfaceIsDetected() {
        assertFalse("ImplementsAnnotatedInterface should inherit @NoAutoStart from its interface",
                NoAutoStartUtil.notMarkedWithNoAutoStart(new ImplementsAnnotatedInterface()));
    }

    @Test
    public void annotationOnSuperclassIsDetected() {
        assertFalse("SubClassWithoutAnnotation inherits @NoAutoStart from its superclass",
                NoAutoStartUtil.notMarkedWithNoAutoStart(new SubClassWithoutAnnotation()));
    }

    @Test
    public void metaAnnotationDoesNotCount() {
        // findAnnotation looks for the exact annotation type; meta‑annotations are ignored.
        assertTrue("MetaAnnotatedClass should NOT be considered @NoAutoStart",
                NoAutoStartUtil.notMarkedWithNoAutoStart(new MetaAnnotatedClass()));
    }

    // -----------------------------------------------------------------------
    // Tests for shouldBeStarted(Object)
    // -----------------------------------------------------------------------

    @Test
    public void nonLifeCycleObjectIsNeverStarted() {
        assertFalse("PlainObject does not implement LifeCycle", NoAutoStartUtil.shouldBeStarted(new PlainObject()));
    }

    @Test
    public void lifeCycleWithoutNoAutoStartIsStarted() {
        SimpleLifeCycle lc = new SimpleLifeCycle();
        assertTrue("SimpleLifeCycle is a LifeCycle and not @NoAutoStart", NoAutoStartUtil.shouldBeStarted(lc));
    }

    @Test
    public void lifeCycleWithNoAutoStartIsNotStarted() {
        NoAutoStartLifeCycle lc = new NoAutoStartLifeCycle();
        assertFalse("NoAutoStartLifeCycle is annotated, should not be started", NoAutoStartUtil.shouldBeStarted(lc));
    }

    @Test
    public void lifeCycleViaSuperclassInheritanceRespectsAnnotation() {
        // LifeCycleSub inherits LifeCycle behavior from LifeCycleSuper (no annotation)
        LifeCycleSub sub = new LifeCycleSub();
        assertTrue("LifeCycleSub inherits LifeCycle without @NoAutoStart", NoAutoStartUtil.shouldBeStarted(sub));
    }

    @Test
    public void lifeCycleViaSuperclassWithAnnotationIsNotStarted() {
        // SubClassWithoutAnnotation already tested for annotation detection; it also implements LifeCycle via a dummy wrapper.
        class AnnotatedLifeCycle extends AnnotatedSuperClass implements LifeCycle {
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return false; }
        }
        AnnotatedLifeCycle obj = new AnnotatedLifeCycle();
        assertFalse("AnnotatedLifeCycle inherits @NoAutoStart from its superclass", NoAutoStartUtil.shouldBeStarted(obj));
    }

    // -----------------------------------------------------------------------
    // Additional sanity checks exercising the private findAnnotation logic indirectly.
    // -----------------------------------------------------------------------

    @Test
    public void findAnnotationSearchStopsAtObjectClass() {
        // Object.class has no @NoAutoStart – the algorithm must terminate without NPE.
        assertTrue("Object instance should be considered not marked",
                NoAutoStartUtil.notMarkedWithNoAutoStart(new Object()));
    }

    @Test
    public void multipleInterfaceHierarchyRespectsFirstMatch() {
        @NoAutoStart
        interface TopInterface {}

        interface MidInterface extends TopInterface {}

        class ImplementsMid implements MidInterface {}

        // The annotation lives on TopInterface; the search should climb the interface hierarchy.
        assertFalse("ImplementsMid should find @NoAutoStart on TopInterface",
                NoAutoStartUtil.notMarkedWithNoAutoStart(new ImplementsMid()));
    }
}
