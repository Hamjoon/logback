package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.util.PropertySetter;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class PropertySetter_getByConcreteType_12_STest {

    // Simple bean used for the test
    public static class SampleBean {
        private String name;
        private int[] numbers;
        private java.util.List<String> items;

        public void setName(String name) { this.name = name; }
        public void setNumbers(int[] numbers) { this.numbers = numbers; }
        public void setItems(java.util.List<String> items) { this.items = items; }
    }

    @Test
    public void testGetByConcreteType() throws Exception {
        // Arrange – create a PropertySetter for a SampleBean instance
        SampleBean bean = new SampleBean();
        PropertySetter setter = new PropertySetter(bean);

        // Act & Assert – simple String property
        Method setNameMethod = SampleBean.class.getMethod("setName", String.class);
        Class<?> nameType = setter.getByConcreteType("name", setNameMethod);
        assertEquals("Concrete type for property 'name' should be String.class", String.class, nameType);

        // Act & Assert – array property (int[])
        Method setNumbersMethod = SampleBean.class.getMethod("setNumbers", int[].class);
        Class<?> numbersType = setter.getByConcreteType("numbers", setNumbersMethod);
        assertEquals("Concrete type for property 'numbers' should be int[].class", int[].class, numbersType);

        // Act & Assert – generic collection property (List<String>)
        Method setItemsMethod = SampleBean.class.getMethod("setItems", java.util.List.class);
        Class<?> itemsType = setter.getByConcreteType("items", setItemsMethod);
        assertEquals("Concrete type for property 'items' should be List.class", java.util.List.class, itemsType);
    }
}
