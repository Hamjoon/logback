package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import static org.junit.Assert.*;

public class NoAutoStartUtilTest {

    /* --------------------------------------------------------------
     *  Helper annotations and test classes
     * -------------------------------------------------------------- */

    /** The annotation used by NoAutoStartUtil */
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface NoAutoStart {}

    /** A meta‑annotation that itself is annotated with @NoAutoStart */
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    @NoAutoStart
    public @interface MetaNoAutoStart {}

    /** Simple class without any annotation */
    public static class PlainClass {}

    /** Class directly annotated with @NoAutoStart */
    @NoAutoStart
    public static class DirectlyAnnotatedClass {}

    /** Interface annotated with @NoAutoStart */
    @NoAutoStart
    public interface AnnotatedInterface {}

    /** Class that implements an interface annotated with @NoAutoStart */
    public static class ImplementsAnnotatedInterface implements AnnotatedInterface {}

    /** Super‑class annotated with @NoAutoStart */
    @NoAutoStart
    public static class AnnotatedSuperClass {}

    /** Sub‑class that does **not** repeat the annotation */
    public static class SubClassWithoutAnnotation extends AnnotatedSuperClass {}

    /** Class annotated with a meta‑annotation (should be ignored by the utility) */
    @MetaNoAutoStart
    public static class MetaAnnotatedClass {}

    /** Minimal LifeCycle implementation used for the shouldBeStarted tests */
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

    /** LifeCycle implementation that is also annotated with @NoAutoStart */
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

    /* --------------------------------------------------------------
     *  Tests for notMarkedWithNoAutoStart(Object)
     * -------------------------------------------------------------- */

    @Test
    public void notMarkedWithNoAutoStart_nullObject_returnsFalse() {
        assertFalse(NoAutoStartUtil.notMarkedWithNoAutoStart(null));
    }

    @Test
    public void notMarkedWithNoAutoStart_plainClass_returnsTrue() {
        PlainClass obj = new PlainClass();
        assertTrue(NoAutoStartUtil.notMarkedWithNoAutoStart(obj));
    }

    @Test
    public void notMarkedWithNoAutoStart_directlyAnnotated_returnsFalse() {
        DirectlyAnnotatedClass obj = new DirectlyAnnotatedClass();
        assertFalse(NoAutoStartUtil.notMarkedWithNoAutoStart(obj));
    }

    @Test
    public void notMarkedWithNoAutoStart_interfaceAnnotation_returnsFalse() {
        ImplementsAnnotatedInterface obj = new ImplementsAnnotatedInterface();
        assertFalse(NoAutoStartUtil.notMarkedWithNoAutoStart(obj));
    }

    @Test
    public void notMarkedWithNoAutoStart_superclassAnnotation_returnsFalse() {
        SubClassWithoutAnnotation obj = new SubClassWithoutAnnotation();
        assertFalse(NoAutoStartUtil.notMarkedWithNoAutoStart(obj));
    }

    @Test
    public void notMarkedWithNoAutoStart_metaAnnotation_isIgnored_returnsTrue() {
        MetaAnnotatedClass obj = new MetaAnnotatedClass();
        // Meta‑annotations are not considered by findAnnotation, so the class appears un‑annotated.
        assertTrue(NoAutoStartUtil.notMarkedWithNoAutoStart(obj));
    }

    /* --------------------------------------------------------------
     *  Tests for shouldBeStarted(Object)
     * -------------------------------------------------------------- */

    @Test
    public void shouldBeStarted_nonLifeCycleObject_returnsFalse() {
        PlainClass obj = new PlainClass();
        assertFalse(NoAutoStartUtil.shouldBeStarted(obj));
    }

    @Test
    public void shouldBeStarted_lifecycleNotAnnotated_returnsTrue() {
        SimpleLifeCycle lc = new SimpleLifeCycle();
        assertTrue(NoAutoStartUtil.shouldBeStarted(lc));
    }

    @Test
    public void shouldBeStarted_lifecycleAnnotated_returnsFalse() {
        AnnotatedLifeCycle lc = new AnnotatedLifeCycle();
        assertFalse(NoAutoStartUtil.shouldBeStarted(lc));
    }

    /* --------------------------------------------------------------
     *  Additional sanity checks (indirectly exercising the private findAnnotation)
     * -------------------------------------------------------------- */

    @Test
    public void notMarkedWithNoAutoStart_complexHierarchy_noAnnotation_returnsTrue() {
        class Base {}
        class Mid extends Base {}
        class Leaf extends Mid {}
        Leaf leaf = new Leaf();
        assertTrue(NoAutoStartUtil.notMarkedWithNoAutoStart(leaf));
    }

    @Test
    public void notMarkedWithNoAutoStart_complexHierarchy_withAnnotationOnGrandParent_returnsFalse() {
        @NoAutoStart
        class GrandParent {}
        class Parent extends GrandParent {}
        class Child extends Parent {}
        Child child = new Child();
        assertFalse(NoAutoStartUtil.notMarkedWithNoAutoStart(child));
    }
}
