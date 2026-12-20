package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.joran.util.BeanDescriptionCache;
import org.junit.Test;

import static org.junit.Assert.*;

public class PropertySetter_setComplexProperty_7_STest {

    /**
     * Verifies that {@link PropertySetter#setComplexProperty(String, Object)} correctly
     * invokes the corresponding JavaBean setter on the target object.
     *
     * <p>The test creates a simple bean with a single complex property
     * {@code nested}. After calling {@code setComplexProperty("nested", nestedInstance)}
     * the bean must hold the exact same instance that was supplied.</p>
     *
     * @throws Exception if the setter throws an unexpected exception
     */
    @Test
    public void testSetComplexProperty() throws Exception {
        // Arrange: a bean with a complex property called "nested"
        TestBean bean = new TestBean();
        BeanDescriptionCache cache = new BeanDescriptionCache(); // required by the current API
        PropertySetter setter = new PropertySetter(cache, bean);
        DummyNested nestedInstance = new DummyNested("payload");

        // Act: set the complex property via PropertySetter
        setter.setComplexProperty("nested", nestedInstance);

        // Assert: the bean's getter returns the same instance that was supplied
        assertSame("The nested property should be set to the supplied instance",
                nestedInstance, bean.getNested());
    }

    /** Simple bean used as the target of PropertySetter. */
    public static class TestBean {
        private DummyNested nested;

        public void setNested(DummyNested nested) {
            this.nested = nested;
        }

        public DummyNested getNested() {
            return nested;
        }
    }

    /** Dummy complex object that will be injected into {@link TestBean}. */
    public static class DummyNested {
        private final String data;

        public DummyNested(String data) {
            this.data = data;
        }

        public String getData() {
            return data;
        }
    }
}
