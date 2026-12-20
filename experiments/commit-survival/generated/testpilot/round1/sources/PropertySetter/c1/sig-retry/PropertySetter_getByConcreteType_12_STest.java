package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.spi.BeanDescriptionCache;
import ch.qos.logback.core.joran.util.PropertySetter;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;

public class PropertySetter_getByConcreteType_12_STest {

    // Simple bean used for the test
    public static class TestBean {
        // simple scalar property
        public void setAge(int age) { /* no‑op */ }

        // collection property with a generic element type
        public void setNames(List<String> names) { /* no‑op */ }
    }

    @Test
    public void testGetByConcreteType() throws Exception {
        // -----------------------------------------------------------------
        // 1. Verify that a non‑collection (scalar) property returns the
        //    exact parameter type.
        // -----------------------------------------------------------------
        TestBean bean = new TestBean();
        PropertySetter setter = new PropertySetter(new BeanDescriptionCache(), bean);

        Method setAgeMethod = TestBean.class.getMethod("setAge", int.class);
        Class<?> ageResult = setter.getByConcreteType("age", setAgeMethod);
        assertEquals("Scalar property should return its primitive type", int.class, ageResult);

        // -----------------------------------------------------------------
        // 2. Verify that a collection property returns the concrete element
        //    type (String in this case) rather than the raw collection type.
        // -----------------------------------------------------------------
        Method setNamesMethod = TestBean.class.getMethod("setNames", List.class);
        Class<?> namesResult = setter.getByConcreteType("names", setNamesMethod);
        assertEquals("Collection property should resolve to its generic element type",
                String.class, namesResult);
    }
}
