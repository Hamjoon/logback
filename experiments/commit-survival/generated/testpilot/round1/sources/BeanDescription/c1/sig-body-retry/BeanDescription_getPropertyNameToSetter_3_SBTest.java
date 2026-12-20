package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;
import java.lang.reflect.Method;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class BeanDescription_getPropertyNameToSetter_3_SBTest {

    // Simple bean used for introspection
    public static class TestBean {
        private String name;
        private int age;

        public void setName(String name) {
            this.name = name;
        }

        public void setAge(int age) {
            this.age = age;
        }

        // getters are irrelevant for this test but added for completeness
        public String getName() {
            return name;
        }

        public int getAge() {
            return age;
        }
    }

    @Test
    public void testGetPropertyNameToSetter() throws Exception {
        // Arrange: obtain a BeanDescription for the TestBean class via the public factory method
        BeanDescription beanDescription = BeanDescription.getBeanDescription(TestBean.class);

        // Act: retrieve the map of property names to setter methods
        Map<String, Method> propertyNameToSetter = beanDescription.getPropertyNameToSetter();

        // Assert: the map contains exactly the expected entries
        assertNotNull("Map should not be null", propertyNameToSetter);
        assertThat("Map should contain exactly two entries", propertyNameToSetter.keySet(),
                containsInAnyOrder("name", "age"));
        assertEquals("Map size should be 2", 2, propertyNameToSetter.size());

        // Verify that each entry points to the correct Method instance
        Method expectedSetName = TestBean.class.getMethod("setName", String.class);
        Method expectedSetAge = TestBean.class.getMethod("setAge", int.class);

        assertThat(propertyNameToSetter, hasEntry("name", expectedSetName));
        assertThat(propertyNameToSetter, hasEntry("age", expectedSetAge));
    }
}
