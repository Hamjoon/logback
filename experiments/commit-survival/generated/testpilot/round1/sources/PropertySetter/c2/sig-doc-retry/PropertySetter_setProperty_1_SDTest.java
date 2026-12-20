package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.joran.spi.DefaultClass;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.util.beans.BeanDescription;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.joran.util.beans.BeanUtil;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.util.PropertySetterException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link PropertySetter#setProperty(String, String)}.
 */
public class PropertySetter_setProperty_1_SDTest {

    /** Simple bean used for exercising property setting. */
    public static class TestBean {
        private String name;
        private int age;
        private boolean active;

        public void setName(String name) {
            this.name = name;
        }

        public void setAge(int age) {
            this.age = age;
        }

        public void setActive(boolean active) {
            this.active = active;
        }

        public String getName() {
            return name;
        }

        public int getAge() {
            return age;
        }

        public boolean isActive() {
            return active;
        }
    }

    @Test
    public void testSetProperty() throws Exception {
        // Arrange: create a bean and a PropertySetter for it.
        TestBean bean = new TestBean();

        // PropertySetter now requires a BeanDescriptionCache instance.
        BeanDescriptionCache cache = new BeanDescriptionCache();
        PropertySetter setter = new PropertySetter(cache, bean);

        // Act & Assert: set a String property.
        setter.setProperty("name", "Alice");
        assertThat(bean.getName(), Matchers.is("Alice"));

        // Act & Assert: set an int property (conversion from String).
        setter.setProperty("age", "30");
        assertThat(bean.getAge(), Matchers.is(30));

        // Act & Assert: set a boolean property (conversion from String).
        setter.setProperty("active", "true");
        assertThat(bean.isActive(), Matchers.is(true));

        // Act & Assert: unknown property should raise PropertySetterException.
        try {
            setter.setProperty("nonExisting", "value");
            fail("Expected PropertySetterException for unknown property");
        } catch (PropertySetterException e) {
            // Expected path – verify the message mentions the property name.
            assertThat(e.getMessage(), Matchers.containsString("nonExisting"));
        }
    }
}
