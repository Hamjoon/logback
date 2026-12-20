package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class PropertySetter_setComplexProperty_8_SBTest {

    /**
     * Verify that {@link PropertySetter#setComplexProperty(String, Object)} correctly
     * finds the setter method for a complex property and invokes it with the supplied
     * value.
     */
    @Test
    public void testSetComplexProperty() {
        // Arrange: a simple bean with a complex‑type setter
        TestBean bean = new TestBean();
        Context context = new ContextBase();               // a minimal Context implementation

        // The current Logback API requires a BeanDescriptionCache instance when
        // constructing a PropertySetter.  Supplying a fresh cache is sufficient for
        // the purposes of this unit test.
        BeanDescriptionCache cache = new BeanDescriptionCache();
        PropertySetter setter = new PropertySetter(bean, context, cache);

        MyComponent component = new MyComponent();

        // Act: set the complex property named "foo"
        setter.setComplexProperty("foo", component);

        // Assert: the bean's setter was invoked and the field now holds the component
        assertSame("The complex property should be set on the target bean",
                component, bean.getFoo());
    }

    /* --------------------------------------------------------------------- */
    /* Helper classes used only by this test                                 */
    /* --------------------------------------------------------------------- */

    /**
     * A dummy component class used as the “complex” property value.
     */
    public static class MyComponent {
        // no behaviour needed
    }

    /**
     * A simple bean that exposes a setter for a complex property named {@code foo}.
     */
    public static class TestBean {
        private MyComponent foo;

        public void setFoo(MyComponent foo) {
            this.foo = foo;
        }

        public MyComponent getFoo() {
            return foo;
        }
    }
}
