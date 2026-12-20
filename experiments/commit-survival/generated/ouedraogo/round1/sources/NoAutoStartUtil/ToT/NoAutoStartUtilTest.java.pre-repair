package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link NoAutoStartUtil}.
 *
 * The tests cover:
 * <ul>
 *   <li>Null argument handling.</li>
 *   <li>Objects whose class is not annotated with {@code @NoAutoStart}.</li>
 *   <li>Objects whose class is annotated with {@code @NoAutoStart}.</li>
 *   <li>Inheritance edge‑case – annotation is not {@code @Inherited} in the
 *       Logback source, therefore a subclass should *not* inherit the
 *       annotation.</li>
 *   <li>Anonymous inner class without the annotation.</li>
 * </ul>
 */
public class NoAutoStartUtilTest {

    // -------------------------------------------------------------------------
    // Helper types used in the tests
    // -------------------------------------------------------------------------

    /** Simple class **without** the NoAutoStart annotation. */
    static class PlainClass {
    }

    /** Simple class **with** the NoAutoStart annotation. */
    @NoAutoStart
    static class AnnotatedClass {
    }

    /** Super‑class annotated, subclass is *not* annotated. */
    @NoAutoStart
    static class AnnotatedSuperClass {
    }

    static class SubClassOfAnnotated extends AnnotatedSuperClass {
    }

    // -------------------------------------------------------------------------
    // Test cases
    // -------------------------------------------------------------------------

    /** {@code null} should result in {@code false}. */
    @Test
    public void testNullArgumentReturnsFalse() {
        assertFalse("null argument must return false", NoAutoStartUtil.notMarkedWithNoAutoStart(null));
    }

    /** An instance of a class that has no annotation must return {@code true}. */
    @Test
    public void testObjectWithoutAnnotationReturnsTrue() {
        PlainClass plain = new PlainClass();
        assertTrue("PlainClass is not annotated, should return true",
                NoAutoStartUtil.notMarkedWithNoAutoStart(plain));
    }

    /** An instance of a class that *is* annotated must return {@code false}. */
    @Test
    public void testObjectWithAnnotationReturnsFalse() {
        AnnotatedClass annotated = new AnnotatedClass();
        assertFalse("AnnotatedClass is annotated, should return false",
                NoAutoStartUtil.notMarkedWithNoAutoStart(annotated));
    }

    /**
     * Annotation {@code @NoAutoStart} is *not* marked with {@code @Inherited}
     * in Logback, therefore a subclass does **not** inherit the annotation.
     * The utility must therefore return {@code true} for a subclass instance.
     */
    @Test
    public void testSubclassOfAnnotatedSuperclassIsNotConsideredAnnotated() {
        SubClassOfAnnotated sub = new SubClassOfAnnotated();
        assertTrue("Subclass should not inherit @NoAutoStart, should return true",
                NoAutoStartUtil.notMarkedWithNoAutoStart(sub));
    }

    /**
     * An anonymous inner class that does not carry the annotation should be
     * treated as a regular class without the annotation.
     */
    @Test
    public void testAnonymousClassWithoutAnnotationReturnsTrue() {
        Object anonymous = new Object() {
            // no @NoAutoStart here
        };
        assertTrue("Anonymous class without annotation should return true",
                NoAutoStartUtil.notMarkedWithNoAutoStart(anonymous));
    }

    /**
     * Verify that standard JDK classes (e.g., {@link Integer}) are treated as
     * not annotated.
     */
    @Test
    public void testJdkClassWithoutAnnotationReturnsTrue() {
        Integer number = Integer.valueOf(42);
        assertTrue("JDK classes are not annotated, should return true",
                NoAutoStartUtil.notMarkedWithNoAutoStart(number));
    }
}
