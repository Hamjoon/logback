package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class NoAutoStartUtilTest {

    /**
     * Simple class **without** the {@code @NoAutoStart} annotation.
     */
    static class PlainClass {
        // no content needed
    }

    /**
     * Class **with** the {@code @NoAutoStart} annotation.
     */
    @NoAutoStart
    static class AnnotatedClass {
        // no content needed
    }

    /**
     * Sub‑class of an annotated class that does **not** repeat the annotation.
     * This helps verify that the annotation is not inherited (unless it is
     * declared {@code @Inherited} in the library, which we deliberately do not
     * rely on).
     */
    static class SubClassOfAnnotated extends AnnotatedClass {
        // no content needed
    }

    @Test
    public void testNullArgument() {
        // According to the contract, a null argument must yield false.
        assertFalse("null should return false", NoAutoStartUtil.notMarkedWithNoAutoStart(null));
    }

    @Test
    public void testObjectWithoutAnnotation() {
        PlainClass plain = new PlainClass();
        assertTrue("PlainClass is not annotated, should return true",
                NoAutoStartUtil.notMarkedWithNoAutoStart(plain));
    }

    @Test
    public void testObjectWithAnnotation() {
        AnnotatedClass annotated = new AnnotatedClass();
        assertFalse("AnnotatedClass is marked with @NoAutoStart, should return false",
                NoAutoStartUtil.notMarkedWithNoAutoStart(annotated));
    }

    @Test
    public void testSubclassOfAnnotatedWhenAnnotationNotInherited() {
        SubClassOfAnnotated sub = new SubClassOfAnnotated();
        // If the annotation is NOT @Inherited, the subclass should be considered NOT annotated.
        // The utility method does a direct getAnnotation() call, which respects inheritance rules.
        // Therefore we assert true – the subclass is *not* marked with NoAutoStart.
        assertTrue("Subclass without its own @NoAutoStart should be treated as not annotated",
                NoAutoStartUtil.notMarkedWithNoAutoStart(sub));
    }

    @Test
    public void testArrayObject() {
        // Arrays have a Class object but never carry custom annotations.
        String[] stringArray = new String[] { "a", "b" };
        assertTrue("Array instances are never annotated, should return true",
                NoAutoStartUtil.notMarkedWithNoAutoStart(stringArray));
    }

    @Test
    public void testStandardJDKObject() {
        // Any ordinary JDK class (e.g., Integer) will not have the library's annotation.
        Integer number = Integer.valueOf(42);
        assertTrue("Standard JDK classes are not annotated, should return true",
                NoAutoStartUtil.notMarkedWithNoAutoStart(number));
    }
}
