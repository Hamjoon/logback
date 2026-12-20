package ch.qos.logback.core.joran.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.joran.util.BeanDescriptionCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertySetter_getObjClass_4_SBTest {

    /**
     * Simple bean used as the target object for PropertySetter.
     */
    public static class DummyBean {
        private String name;
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
    }

    @Test
    public void testGetObjClass() {
        // Arrange: create a dummy bean instance
        DummyBean bean = new DummyBean();

        // Act: create a PropertySetter for the bean and retrieve its object class
        BeanDescriptionCache cache = new BeanDescriptionCache();
        PropertySetter setter = new PropertySetter(cache, bean);
        Class<?> objClass = setter.getObjClass();

        // Assert: the returned class should be exactly DummyBean.class
        assertSame("PropertySetter#getObjClass() should return the bean's class",
                DummyBean.class, objClass);
    }
}
