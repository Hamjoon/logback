package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Map;

/**
 * Test for {@link BeanDescription#getPropertyNameToAdder()}.
 */
public class BeanDescription_getPropertyNameToAdder_6_SBTest {

    /**
     * Simple bean with a single adder method. The adder follows the
     * Logback naming convention: {@code addXxx(...)} where the property name
     * is the decapitalised {@code Xxx}.
     */
    public static class TestBean {
        public void addFoo(String foo) {
            // no‑op
        }
    }

    @Test
    public void testGetPropertyNameToAdder() throws Exception {
        // Arrange: create a BeanDescription for the test bean.
        // The current BeanDescription constructor requires the three
        // property‑to‑method maps; we provide empty maps because we only
        // need the adder map for this test.
        BeanDescription beanDescription = new BeanDescription(
                TestBean.class,
                Collections.emptyMap(),
                Collections.emptyMap(),
                Collections.emptyMap()
        );

        // Act: retrieve the map of property name → adder method
        Map<String, Method> propertyNameToAdder = beanDescription.getPropertyNameToAdder();

        // Assert: the map is not null and contains the expected entry
        assertNotNull("The propertyNameToAdder map should not be null", propertyNameToAdder);
        assertTrue("The map should contain the property name 'foo'", propertyNameToAdder.containsKey("foo"));

        // The expected Method object for addFoo(String)
        Method expectedMethod = TestBean.class.getMethod("addFoo", String.class);
        assertEquals("The adder method for property 'foo' should be addFoo(String)",
                     expectedMethod, propertyNameToAdder.get("foo"));

        // Optionally verify that no other entries are present
        assertEquals("The map should contain exactly one entry", 1, propertyNameToAdder.size());
    }
}
