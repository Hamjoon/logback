package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.util.PropertySetter;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertySetter_getObj_8_SBTest {

    @Test
    public void testGetObj() {
        // A simple bean to be wrapped by PropertySetter
        class SimpleBean {
            private String name;
            public void setName(String name) { this.name = name; }
            public String getName() { return name; }
        }

        SimpleBean bean = new SimpleBean();
        // PropertySetter has a constructor that accepts the target object.
        PropertySetter setter = new PropertySetter(bean);

        // Verify that getObj() returns the exact instance we passed in.
        Object returned = setter.getObj();
        assertSame("PropertySetter#getObj() should return the original object", bean, returned);
    }
}
