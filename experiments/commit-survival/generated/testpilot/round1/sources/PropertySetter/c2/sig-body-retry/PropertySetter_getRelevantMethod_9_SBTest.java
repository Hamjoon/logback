package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.joran.spi.BeanDescriptionCache;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

public class PropertySetter_getRelevantMethod_9_SBTest {

    // Simple bean with both a setter and an adder for the property name "child"
    public static class TestBean {
        public void setChild(String value) { /* no‑op */ }
        public void addChild(Object obj) { /* no‑op */ }
    }

    @Test
    public void testGetRelevantMethod() {
        // Arrange
        TestBean bean = new TestBean();
        BeanDescriptionCache cache = new BeanDescriptionCache();
        PropertySetter setter = new PropertySetter(cache, bean);

        // Act & Assert – collection aggregation should resolve to the adder method
        Method adderMethod = setter.getRelevantMethod("child", AggregationType.AS_COMPLEX_PROPERTY_COLLECTION);
        assertNotNull("Adder method should not be null", adderMethod);
        assertEquals("addChild", adderMethod.getName());

        // Act & Assert – simple property aggregation should resolve to the setter method
        Method setterMethod = setter.getRelevantMethod("child", AggregationType.AS_COMPLEX_PROPERTY);
        assertNotNull("Setter method should not be null", setterMethod);
        assertEquals("setChild", setterMethod.getName());

        // Act & Assert – any other aggregation type must cause IllegalStateException
        try {
            setter.getRelevantMethod("child", AggregationType.AS_BASIC_PROPERTY);
            fail("Expected IllegalStateException for unsupported aggregation type");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(), containsString(AggregationType.AS_BASIC_PROPERTY.toString()));
        }
    }
}
