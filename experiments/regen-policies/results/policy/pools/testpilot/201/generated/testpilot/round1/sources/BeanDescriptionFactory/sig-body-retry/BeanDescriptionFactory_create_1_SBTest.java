package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionFactory;
import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

public class BeanDescriptionFactory_create_1_SBTest {

    /**
     * Simple bean used for the test. It deliberately defines two getters for the same
     * logical property ("name"): an {@code isName()} method (boolean) and a {@code getName()}
     * method (String). According to {@code BeanDescriptionFactory#create} this should trigger
     * a warning about multiple getters and the {@code isName()} method should be kept as the
     * getter for the property.
     */
    public static class TestBean {
        private String name;
        private boolean nameFlag;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public void addName(String extra) {
            this.name = (this.name == null ? "" : this.name) + extra;
        }

        // second getter for the same logical property "name"
        public boolean isName() {
            return nameFlag;
        }
    }

    @Test
    public void testCreate() throws Exception {
        // Arrange – create a spy of the factory so we can verify that a warning is emitted
        Context mockContext = mock(Context.class);
        BeanDescriptionFactory factory = spy(new BeanDescriptionFactory(mockContext));
        factory.setContext(mockContext);

        // Act – invoke the method under test
        BeanDescription bd = factory.create(TestBean.class);

        // Assert – the BeanDescription must contain the expected mappings
        // Use reflection to reach the private maps inside BeanDescription
        Method getterMapMethod = BeanDescription.class.getDeclaredMethod("getPropertyNameToGetter");
        getterMapMethod.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Method> getterMap = (Map<String, Method>) getterMapMethod.invoke(bd);

        Method setterMapMethod = BeanDescription.class.getDeclaredMethod("getPropertyNameToSetter");
        setterMapMethod.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Method> setterMap = (Map<String, Method>) setterMapMethod.invoke(bd);

        Method adderMapMethod = BeanDescription.class.getDeclaredMethod("getPropertyNameToAdder");
        adderMapMethod.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Method> adderMap = (Map<String, Method>) adderMapMethod.invoke(bd);

        // The property name derived from the methods should be "name"
        assertTrue("Getter map should contain property 'name'", getterMap.containsKey("name"));
        assertTrue("Setter map should contain property 'name'", setterMap.containsKey("name"));
        assertTrue("Adder map should contain property 'name'", adderMap.containsKey("name"));

        // Because a duplicate getter exists, the factory should have kept the "isName" method
        Method getter = getterMap.get("name");
        assertEquals("The retained getter should be the 'isName' method", "isName", getter.getName());

        // Verify the setter and adder are the expected ones
        assertEquals("setName", setterMap.get("name").getName());
        assertEquals("addName", adderMap.get("name").getName());

        // Verify that a warning about multiple getters was emitted exactly once
        verify(factory, times(1)).addWarn(contains("multiple getters"));
    }
}
