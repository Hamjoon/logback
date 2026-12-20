package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.joran.util.BeanDescriptionCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link PropertySetter#addComplexProperty(String, Object)}.
 */
public class PropertySetter_addComplexProperty_4_SBTest {

    /**
     * Simple bean that records calls to an {@code addFoo} method.
     */
    public static class TestBean {
        private final List<Object> added = new ArrayList<>();

        public void addFoo(Object o) {
            added.add(o);
        }

        public List<Object> getAdded() {
            return added;
        }
    }

    @Test
    public void testAddComplexProperty() {
        // Arrange: a bean with an addFoo method and a PropertySetter for it.
        TestBean bean = new TestBean();
        BeanDescriptionCache cache = new BeanDescriptionCache();
        PropertySetter setter = new PropertySetter(cache, bean);

        // Act: invoke the complex‑property addition.
        String expectedValue = "myValue";
        setter.addComplexProperty("Foo", expectedValue);

        // Assert: the bean's addFoo method was called with the expected argument.
        List<Object> added = bean.getAdded();
        assertThat("addFoo should have been called exactly once with the supplied value",
                added, Matchers.contains((Object) expectedValue));
    }
}
