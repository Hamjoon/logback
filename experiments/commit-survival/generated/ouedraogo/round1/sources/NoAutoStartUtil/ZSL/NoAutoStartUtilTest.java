package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NoAutoStartUtilTest {

    /**
     * A simple class **without** the {@code @NoAutoStart} annotation.
     */
    static class PlainClass {
        // no fields or methods required
    }

    /**
     * A class **with** the {@code @NoAutoStart} annotation.
     */
    @NoAutoStart
    static class AnnotatedClass {
        // no fields or methods required
    }

    /**
     * A subclass of {@link AnnotatedClass} that does **not** repeat the annotation.
     * This helps us verify that the utility method checks only the concrete
     * object's class and does not rely on annotation inheritance.
     */
    static class SubclassOfAnnotated extends AnnotatedClass {
        // no fields or methods required
    }

    /**
     * Verify that passing {@code null} returns {@code false}.
     */
    @Test
    public void testNullInputReturnsFalse() {
        boolean result = NoAutoStartUtil.notMarkedWithNoAutoStart(null);
        assertFalse("null should return false", result);
        // also demonstrate Hamcrest usage
        assertThat(result, is(false));
    }

    /**
     * Verify that an object whose class is **not** annotated with {@code @NoAutoStart}
     * yields {@code true}.
     */
    @Test
    public void testObjectWithoutAnnotationReturnsTrue() {
        PlainClass plain = new PlainClass();
        boolean result = NoAutoStartUtil.notMarkedWithNoAutoStart(plain);
        assertTrue("PlainClass should not be marked with @NoAutoStart", result);
        assertThat(result, is(true));
    }

    /**
     * Verify that an object whose class **is** annotated with {@code @NoAutoStart}
     * yields {@code false}.
     */
    @Test
    public void testObjectWithAnnotationReturnsFalse() {
        AnnotatedClass annotated = new AnnotatedClass();
        boolean result = NoAutoStartUtil.notMarkedWithNoAutoStart(annotated);
        assertFalse("AnnotatedClass should be marked with @NoAutoStart", result);
        assertThat(result, is(false));
    }

    /**
     * Verify that a subclass of an annotated class, which does **not** repeat the
     * annotation, is considered *not* marked with {@code @NoAutoStart}. This
     * confirms that the method does not consult super‑classes for the annotation.
     */
    @Test
    public void testSubclassWithoutAnnotationReturnsTrue() {
        SubclassOfAnnotated sub = new SubclassOfAnnotated();
        boolean result = NoAutoStartUtil.notMarkedWithNoAutoStart(sub);
        assertTrue("Subclass without its own @NoAutoStart should be considered not marked", result);
        assertThat(result, is(true));
    }

    /**
     * Additional sanity check: an object of a *different* class that also lacks the
     * annotation should still return {@code true}. This ensures there is no hidden
     * state carried over between calls.
     */
    @Test
    public void testAnotherPlainObjectReturnsTrue() {
        String str = "test string";
        boolean result = NoAutoStartUtil.notMarkedWithNoAutoStart(str);
        assertTrue("String class is not annotated with @NoAutoStart", result);
    }
}
