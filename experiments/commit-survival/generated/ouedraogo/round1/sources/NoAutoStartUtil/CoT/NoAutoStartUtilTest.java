package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class NoAutoStartUtilTest {

    /**
     * Public methods of {@link NoAutoStartUtil}:
     * <ul>
     *   <li>static public boolean notMarkedWithNoAutoStart(Object o)</li>
     * </ul>
     */

    // -------------------------------------------------------------------------
    // Helper classes for the tests
    // -------------------------------------------------------------------------

    /** A simple class **without** the NoAutoStart annotation. */
    static class PlainClass {
        // no fields or methods needed
    }

    /** A simple class **with** the NoAutoStart annotation. */
    @NoAutoStart
    static class AnnotatedClass {
        // no fields or methods needed
    }

    /** Subclass of an annotated class, but **without** the annotation itself. */
    static class SubClassOfAnnotated extends AnnotatedClass {
        // no fields or methods needed
    }

    // -------------------------------------------------------------------------
    // Basic functionality tests
    // -------------------------------------------------------------------------

    @Test
    public void testNotMarkedWithNoAutoStart_NullInput() {
        // According to the contract, null should result in false
        assertFalse("null argument should return false", NoAutoStartUtil.notMarkedWithNoAutoStart(null));
    }

    @Test
    public void testNotMarkedWithNoAutoStart_ObjectWithoutAnnotation() {
        PlainClass plain = new PlainClass();
        assertTrue("Object of a class without @NoAutoStart should return true",
                NoAutoStartUtil.notMarkedWithNoAutoStart(plain));
    }

    @Test
    public void testNotMarkedWithNoAutoStart_ObjectWithAnnotation() {
        AnnotatedClass annotated = new AnnotatedClass();
        assertFalse("Object of a class with @NoAutoStart should return false",
                NoAutoStartUtil.notMarkedWithNoAutoStart(annotated));
    }

    // -------------------------------------------------------------------------
    // Edge‑case tests
    // -------------------------------------------------------------------------

    @Test
    public void testNotMarkedWithNoAutoStart_SubclassWithoutAnnotation() {
        // The method checks the *runtime* class, not its super‑classes.
        SubClassOfAnnotated sub = new SubClassOfAnnotated();
        assertTrue("Subclass that does not repeat the annotation should be considered not marked",
                NoAutoStartUtil.notMarkedWithNoAutoStart(sub));
    }

    @Test
    public void testNotMarkedWithNoAutoStart_ArrayObject() {
        // An array type never carries the NoAutoStart annotation.
        int[] intArray = new int[5];
        assertTrue("Array objects should return true (no annotation possible)",
                NoAutoStartUtil.notMarkedWithNoAutoStart(intArray));
    }

    @Test
    public void testNotMarkedWithNoAutoStart_PrimitiveWrapper() {
        // Wrapper classes (e.g., Integer) are not annotated.
        Integer integer = Integer.valueOf(10);
        assertTrue("Wrapper objects should return true (no annotation)",
                NoAutoStartUtil.notMarkedWithNoAutoStart(integer));
    }

    @Test
    public void testNotMarkedWithNoAutoStart_StringObject() {
        // java.lang.String is not annotated with NoAutoStart.
        String str = "test";
        assertTrue("String objects should return true (no annotation)",
                NoAutoStartUtil.notMarkedWithNoAutoStart(str));
    }

    // -------------------------------------------------------------------------
    // Exception‑handling verification (method does not throw)
    // -------------------------------------------------------------------------

    @Test
    public void testNotMarkedWithNoAutoStart_DoesNotThrowForAnyObject() {
        // Verify that the method never throws for a variety of inputs.
        Object[] samples = {
                null,
                new PlainClass(),
                new AnnotatedClass(),
                new SubClassOfAnnotated(),
                new int[]{1,2,3},
                Integer.valueOf(5),
                "sample"
        };
        for (Object o : samples) {
            try {
                NoAutoStartUtil.notMarkedWithNoAutoStart(o);
            } catch (Exception e) {
                fail("Method threw an unexpected exception for input: " + o + " -> " + e);
            }
        }
    }
}
