package ch.qos.logback.core.joran.util.beans;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Map;

/**
 * Tests for {@link BeanDescription#getAdder(String)}.
 */
public class BeanDescription_getAdder_7_SBTest {

    /**
     * Verifies that {@code BeanDescription#getAdder(String)} returns the correct
     * {@link Method} for a known adder and {@code null} for an unknown property.
     */
    @Test
    public void testGetAdder() {
        // Arrange: create a BeanDescription for a simple bean that defines an adder.
        // The BeanDescription constructor requires three maps; we provide empty ones
        // because the class itself is sufficient for the test.
        BeanDescription bd = new BeanDescription(
                TestBean.class,
                Collections.emptyMap(),
                Collections.emptyMap(),
                Collections.emptyMap()
        );

        // Act: retrieve the adder for the property "foo".
        Method adderMethod = bd.getAdder("foo");

        // Assert: the method should be found and have the expected signature.
        assertNotNull("Adder method for property 'foo' should not be null", adderMethod);
        assertEquals("addFoo", adderMethod.getName());
        assertEquals(void.class, adderMethod.getReturnType());
        assertArrayEquals(new Class<?>[]{String.class}, adderMethod.getParameterTypes());

        // Act & Assert: requesting an unknown property should yield null.
        assertNull("Adder method for unknown property should be null", bd.getAdder("unknown"));
    }

    /**
     * Simple bean used for testing. It contains a single adder method
     * following the Logback naming convention: {@code add + CapitalizedPropertyName}.
     */
    public static class TestBean {
        public void addFoo(String foo) {
            // no-op – only the method signature matters for the test
        }
    }
}
