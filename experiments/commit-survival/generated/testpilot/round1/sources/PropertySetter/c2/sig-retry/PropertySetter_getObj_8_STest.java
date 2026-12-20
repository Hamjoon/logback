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
 * Test for {@link PropertySetter#getObj()}.
 */
public class PropertySetter_getObj_8_STest {

    /** Simple bean used for the test. */
    public static class SimpleBean {
        private String name;

        public void setName(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }
    }

    @Test
    public void testGetObj() throws Exception {
        // Arrange: create a bean and a PropertySetter for it
        SimpleBean bean = new SimpleBean();

        // PropertySetter now requires a BeanDescriptionCache instance in its constructor
        BeanDescriptionCache cache = new BeanDescriptionCache();
        PropertySetter setter = new PropertySetter(cache, bean);

        // Act: retrieve the object via getObj()
        Object retrieved = setter.getObj();

        // Assert: the returned object is the same instance we passed in
        assertSame("getObj() should return the original bean instance", bean, retrieved);

        // Additional check: after setting a property the object reference must stay unchanged
        setter.setProperty("name", "testValue");
        assertEquals("The bean's property should be set correctly", "testValue", bean.getName());
        assertSame("Object reference must remain unchanged after property mutation",
                bean, setter.getObj());
    }
}
