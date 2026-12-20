package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link BeanDescription#getPropertyNameToGetter()}.
 */
public class BeanDescription_getPropertyNameToGetter_2_SBTest {

    // Simple bean used for introspection
    public static class TestBean {
        private String name;
        private boolean active;
        private int count;

        public String getName() {
            return name;
        }

        public boolean isActive() {
            return active;
        }

        public int getCount() {
            return count;
        }

        // Not a bean property (no getter)
        public void setSomething(String something) {
        }
    }

    @Test
    public void testGetPropertyNameToGetter() throws Exception {
        // Arrange: create a BeanDescription for the TestBean class.
        // The BeanDescription constructor expects three maps (getter, setter, adder).
        // Supplying empty maps is sufficient for this test – the class will populate
        // the getter map on demand.
        BeanDescription beanDescription = new BeanDescription(
                TestBean.class,
                new HashMap<>(),
                new HashMap<>(),
                new HashMap<>()
        );

        // Act: retrieve the property‑name‑to‑getter map
        Map<String, Method> propertyNameToGetter = beanDescription.getPropertyNameToGetter();

        // Assert: the map contains the expected entries
        assertNotNull("Map should not be null", propertyNameToGetter);
        assertEquals("Map should contain exactly three getters", 3, propertyNameToGetter.size());

        // Expected getter methods
        Method getNameMethod = TestBean.class.getMethod("getName");
        Method isActiveMethod = TestBean.class.getMethod("isActive");
        Method getCountMethod = TestBean.class.getMethod("getCount");

        // Verify each property name maps to the correct Method instance
        assertSame("Getter for 'name' should be getName()", getNameMethod,
                propertyNameToGetter.get("name"));
        assertSame("Getter for 'active' should be isActive()", isActiveMethod,
                propertyNameToGetter.get("active"));
        assertSame("Getter for 'count' should be getCount()", getCountMethod,
                propertyNameToGetter.get("count"));
    }
}
