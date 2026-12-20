package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class BeanDescriptionFactory_create_1_SBTest {

    // Sample bean used for the test
    public static class SampleBean {
        private String name;
        private boolean active;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public boolean isActive() {
            return active;
        }

        public void setActive(boolean active) {
            this.active = active;
        }

        // adder method – property name should be "item"
        public void addItem(String item) {
            // no‑op for test
        }
    }

    @Test
    public void testCreate() throws Exception {
        // Arrange – create factory with a mocked Context (required by ContextAwareBase)
        BeanDescriptionFactory factory = new BeanDescriptionFactory();
        Context mockContext = Mockito.mock(Context.class);
        factory.setContext(mockContext);

        // Act – create BeanDescription for SampleBean
        BeanDescription beanDesc = factory.create(SampleBean.class);

        // Use reflection to obtain the internal maps from BeanDescription
        Field getterField = BeanDescription.class.getDeclaredField("propertyNameToGetter");
        Field setterField = BeanDescription.class.getDeclaredField("propertyNameToSetter");
        Field adderField = BeanDescription.class.getDeclaredField("propertyNameToAdder");
        getterField.setAccessible(true);
        setterField.setAccessible(true);
        adderField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<String, Method> getters = (Map<String, Method>) getterField.get(beanDesc);
        @SuppressWarnings("unchecked")
        Map<String, Method> setters = (Map<String, Method>) setterField.get(beanDesc);
        @SuppressWarnings("unchecked")
        Map<String, Method> adders = (Map<String, Method>) adderField.get(beanDesc);

        // Assert getters
        assertThat(getters, hasKey("name"));
        assertThat(getters.get("name").getName(), is("getName"));
        assertThat(getters, hasKey("active"));
        assertThat(getters.get("active").getName(), is("isActive"));

        // Assert setters
        assertThat(setters, hasKey("name"));
        assertThat(setters.get("name").getName(), is("setName"));
        assertThat(setters, hasKey("active"));
        assertThat(setters.get("active").getName(), is("setActive"));

        // Assert adder
        assertThat(adders, hasKey("item"));
        assertThat(adders.get("item").getName(), is("addItem"));
    }
}
