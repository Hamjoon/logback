package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;

import java.beans.Introspector;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests for {@link BeanDescription#getPropertyNameToGetter()}.
 */
public class BeanDescription_getPropertyNameToGetter_2_SBTest {

    // Simple bean used for the test
    public static class TestBean {
        private String name;
        private boolean active;

        public String getName() {
            return name;
        }

        public boolean isActive() {
            return active;
        }

        // setters are irrelevant for this test
        public void setName(String name) {
            this.name = name;
        }

        public void setActive(boolean active) {
            this.active = active;
        }
    }

    @Test
    public void testGetPropertyNameToGetter() throws Exception {
        // Build the expected getter map manually (the same logic that BeanDescription uses)
        Map<String, Method> expectedGetterMap = new HashMap<>();
        for (Method m : TestBean.class.getMethods()) {
            if (m.getParameterCount() != 0) {
                continue; // not a getter
            }
            String methodName = m.getName();
            if (methodName.startsWith("get") && methodName.length() > 3 && !m.getReturnType().equals(void.class)) {
                String prop = Introspector.decapitalize(methodName.substring(3));
                expectedGetterMap.put(prop, m);
            } else if (methodName.startsWith("is") && methodName.length() > 2 &&
                    (m.getReturnType().equals(boolean.class) || m.getReturnType().equals(Boolean.class))) {
                String prop = Introspector.decapitalize(methodName.substring(2));
                expectedGetterMap.put(prop, m);
            }
        }

        // Create a BeanDescription using the public constructor that accepts the three maps.
        // The setter and field maps are not needed for this test, so we pass empty maps.
        BeanDescription beanDescription = new BeanDescription(
                TestBean.class,
                expectedGetterMap,
                Collections.emptyMap(),
                Collections.emptyMap()
        );

        // Retrieve the map of property names to getter methods from the BeanDescription
        Map<String, Method> propertyNameToGetter = beanDescription.getPropertyNameToGetter();

        // Basic sanity checks
        assertNotNull("The map should not be null", propertyNameToGetter);
        assertEquals("The map should contain exactly two entries", 2, propertyNameToGetter.size());

        // Expected getter methods obtained via reflection
        Method expectedNameGetter = TestBean.class.getMethod("getName");
        Method expectedActiveGetter = TestBean.class.getMethod("isActive");

        // Verify that the map contains the correct mappings
        assertSame("Getter for property 'name' should be getName()", expectedNameGetter,
                propertyNameToGetter.get("name"));
        assertSame("Getter for property 'active' should be isActive()", expectedActiveGetter,
                propertyNameToGetter.get("active"));
    }
}
