package ch.qos.logback.core.joran.util.beans;

// ch.qos.logback.core.joran.util.beans.BeanDescription
// public Map<String, Method> getPropertyNameToSetter()
import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;
import java.lang.reflect.Method;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class BeanDescription_getPropertyNameToSetter_3_STest {

    // A simple bean used for introspection in the test
    public static class TestBean {
        private String name;
        private int age;
        private boolean active;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public int getAge() { return age; }
        public void setAge(int age) { this.age = age; }

        public boolean isActive() { return active; }
        public void setActive(boolean active) { this.active = active; }
    }

    @Test
    public void testGetPropertyNameToSetter() {
        // Arrange: create a BeanDescription for the TestBean class
        BeanDescription beanDescription = BeanDescription.getBeanDescription(TestBean.class);

        // Act: retrieve the map of property names to their setter methods
        Map<String, Method> propertyToSetter = beanDescription.getPropertyNameToSetter();

        // Assert: the map contains the expected property names
        assertThat(propertyToSetter.keySet(), hasItems("name", "age", "active"));

        // Assert: each entry maps to the correct setter method
        Method nameSetter = propertyToSetter.get("name");
        assertNotNull("Setter for 'name' should not be null", nameSetter);
        assertThat(nameSetter.getName(), is("setName"));
        assertThat(nameSetter.getParameterTypes().length, is(1));
        assertThat(nameSetter.getParameterTypes()[0], is(String.class));

        Method ageSetter = propertyToSetter.get("age");
        assertNotNull("Setter for 'age' should not be null", ageSetter);
        assertThat(ageSetter.getName(), is("setAge"));
        assertThat(ageSetter.getParameterTypes().length, is(1));
        assertThat(ageSetter.getParameterTypes()[0], is(int.class));

        Method activeSetter = propertyToSetter.get("active");
        assertNotNull("Setter for 'active' should not be null", activeSetter);
        assertThat(activeSetter.getName(), is("setActive"));
        assertThat(activeSetter.getParameterTypes().length, is(1));
        assertThat(activeSetter.getParameterTypes()[0], is(boolean.class));

        // Optional sanity check: the map should not contain unrelated entries
        assertThat(propertyToSetter.keySet(), not(hasItem("class")));
    }
}
