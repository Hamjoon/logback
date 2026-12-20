package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.spi.BeanDescriptionCache;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;

public class PropertySetter_getByConcreteType_12_SBTest {

    // Simple bean used only for obtaining Method objects with different parameter types
    private static class TestBean {
        public void setString(String value) { /* no‑op */ }
        public void setList(List<String> value) { /* no‑op */ }
    }

    @Test
    public void testGetByConcreteType() throws Exception {
        // Arrange: create a PropertySetter for an arbitrary target object.
        // The constructor now requires a BeanDescriptionCache instance and the target object.
        PropertySetter setter = new PropertySetter(new BeanDescriptionCache(), new Object());

        // Obtain Method objects for the two setter methods defined above
        Method stringSetter = TestBean.class.getMethod("setString", String.class);
        Method listSetter   = TestBean.class.getMethod("setList", List.class);

        // Act & Assert: concrete, instantiable type (String) should be returned
        Class<?> concreteResult = setter.getByConcreteType("setString", stringSetter);
        assertEquals("Expected concrete type to be returned for String parameter",
                String.class, concreteResult);

        // Act & Assert: non‑instantiable type (interface List) should yield null
        Class<?> nonConcreteResult = setter.getByConcreteType("setList", listSetter);
        assertNull("Expected null for non‑instantiable (interface) parameter type", nonConcreteResult);
    }
}
