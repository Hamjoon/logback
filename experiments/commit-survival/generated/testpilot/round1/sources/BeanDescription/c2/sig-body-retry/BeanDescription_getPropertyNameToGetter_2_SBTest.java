package ch.qos.logback.core.joran.util.beans;

// ch.qos.logback.core.joran.util.beans.BeanDescription
import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.util.Map;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link BeanDescription#getPropertyNameToGetter()}.
 */
public class BeanDescription_getPropertyNameToGetter_2_SBTest {

    /**
     * Simple bean used for introspection.
     */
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

        // Not a getter according to JavaBeans spec (no "get" prefix and not boolean "is")
        public int fetchCount() {
            return count;
        }

        // Standard setter – should be ignored by the getter map
        public void setName(String name) {
            this.name = name;
        }
    }

    @Test
    public void testGetPropertyNameToGetter() throws Exception {
        // Create a BeanDescription for the test bean.
        // The constructor expects three additional maps (getter, setter, adder). Passing null lets
        // BeanDescription compute them lazily via introspection.
        BeanDescription beanDescription = new BeanDescription(TestBean.class, null, null, null);

        // Retrieve the map of property names to getter methods
        Map<String, Method> propertyNameToGetter = beanDescription.getPropertyNameToGetter();

        // Basic sanity checks
        assertNotNull("The map must not be null", propertyNameToGetter);
        // Only the two valid getters (getName, isActive) should be present
        assertEquals("Unexpected number of getters discovered", 2, propertyNameToGetter.size());

        // Verify that the expected property names are present
        assertThat(propertyNameToGetter.keySet(),
                Matchers.containsInAnyOrder("name", "active"));

        // Verify that the methods correspond to the correct getters
        Method nameGetter = propertyNameToGetter.get("name");
        Method activeGetter = propertyNameToGetter.get("active");

        assertNotNull("Getter for 'name' should not be null", nameGetter);
        assertNotNull("Getter for 'active' should not be null", activeGetter);

        // The method objects should be the exact ones declared in TestBean
        assertEquals("Getter for 'name' should be getName()", "getName", nameGetter.getName());
        assertEquals("Getter for 'active' should be isActive()", "isActive", activeGetter.getName());

        // Ensure the returned Method objects are declared on TestBean
        assertEquals("Getter for 'name' should be declared in TestBean",
                TestBean.class, nameGetter.getDeclaringClass());
        assertEquals("Getter for 'active' should be declared in TestBean",
                TestBean.class, activeGetter.getDeclaringClass());

        // Verify the return types are as expected
        assertEquals("Return type of 'name' getter should be String",
                String.class, nameGetter.getReturnType());
        assertEquals("Return type of 'active' getter should be boolean",
                boolean.class, activeGetter.getReturnType());
    }
}
