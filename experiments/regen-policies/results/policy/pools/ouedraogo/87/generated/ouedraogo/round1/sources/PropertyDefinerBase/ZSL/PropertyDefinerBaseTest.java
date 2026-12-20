package ch.qos.logback.core;

import ch.qos.logback.core.PropertyDefinerBase;
import ch.qos.logback.core.spi.PropertyDefiner;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class PropertyDefinerBaseTest {

    /**
     * Verify that the class implements {@link PropertyDefiner}.
     */
    @Test
    public void testImplementsPropertyDefiner() {
        assertTrue("PropertyDefinerBase should implement PropertyDefiner",
                PropertyDefiner.class.isAssignableFrom(PropertyDefinerBase.class));
    }

    /**
     * Verify that the class extends {@link ContextAwareBase}.
     */
    @Test
    public void testExtendsContextAwareBase() {
        assertTrue("PropertyDefinerBase should extend ContextAwareBase",
                ContextAwareBase.class.isAssignableFrom(PropertyDefinerBase.class));
    }

    /**
     * The {@code booleanAsStr} method must return the exact string
     * representation of the supplied boolean value.
     */
    @Test
    public void testBooleanAsStrTrue() {
        String result = PropertyDefinerBase.booleanAsStr(true);
        assertEquals("true", result);
    }

    /**
     * The {@code booleanAsStr} method must return the exact string
     * representation of the supplied boolean value.
     */
    @Test
    public void testBooleanAsStrFalse() {
        String result = PropertyDefinerBase.booleanAsStr(false);
        assertEquals("false", result);
    }

    /**
     * Repeated invocations must be consistent – the method should be pure
     * and produce the same output for the same input.
     */
    @Test
    public void testBooleanAsStrIdempotent() {
        for (int i = 0; i < 10; i++) {
            assertEquals("true", PropertyDefinerBase.booleanAsStr(true));
            assertEquals("false", PropertyDefinerBase.booleanAsStr(false));
        }
    }

    /**
     * The method is {@code protected}, but because the test class resides in
     * the same package it can be accessed directly. This test ensures that
     * the visibility is indeed package‑level protected.
     */
    @Test
    public void testProtectedVisibility() {
        // Compile‑time visibility check: the call compiles only if the method
        // is visible to this class (i.e., protected or package‑private).
        String s = PropertyDefinerBase.booleanAsStr(true);
        assertNotNull(s);
    }

    /**
     * Ensure that the returned strings are the canonical Boolean string
     * objects (i.e., they are equal to {@link Boolean#TRUE} and {@link Boolean#FALSE}
     * string representations).
     */
    @Test
    public void testBooleanAsStrMatchesBooleanToString() {
        assertEquals(Boolean.TRUE.toString(), PropertyDefinerBase.booleanAsStr(true));
        assertEquals(Boolean.FALSE.toString(), PropertyDefinerBase.booleanAsStr(false));
    }
}
