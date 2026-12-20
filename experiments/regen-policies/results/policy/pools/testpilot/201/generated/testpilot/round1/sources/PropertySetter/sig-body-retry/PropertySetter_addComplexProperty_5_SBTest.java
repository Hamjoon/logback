package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;

/**
 * Tests for {@link PropertySetter#addComplexProperty(String, Object)}.
 */
public class PropertySetter_addComplexProperty_5_SBTest {

    /**
     * Verify that a correctly named {@code addXxx(...)} method is invoked when
     * {@code addComplexProperty} is called. The test bean records the objects
     * added via its {@code addFoo} method; after invoking the setter we assert
     * that the bean received the expected value.
     */
    @Test
    public void testAddComplexProperty() {
        // --------------------------------------------------------------
        // Arrange: a simple bean with an addFoo method
        // --------------------------------------------------------------
        class TestBean {
            private final List<Object> foos = new ArrayList<>();

            public void addFoo(Object o) {
                foos.add(o);
            }

            public List<Object> getFoos() {
                return foos;
            }
        }

        TestBean bean = new TestBean();

        // A mock Context is sufficient – PropertySetter only needs it for logging.
        Context mockContext = Mockito.mock(Context.class);

        // --------------------------------------------------------------
        // PropertySetter's constructor in the version used by the test
        // expects a BeanDescriptionCache as the first argument and the
        // target bean as the second argument.
        // --------------------------------------------------------------
        BeanDescriptionCache cache = new BeanDescriptionCache();
        PropertySetter setter = new PropertySetter(cache, bean);
        // The context is not required for the core logic of addComplexProperty,
        // but we set it explicitly to keep the original intent of the test.
        setter.setContext(mockContext);

        // --------------------------------------------------------------
        // Act: add a complex property named "Foo"
        // --------------------------------------------------------------
        String expectedValue = "bar";
        setter.addComplexProperty("Foo", expectedValue);

        // --------------------------------------------------------------
        // Assert: the bean's addFoo method was invoked and the value is stored.
        // --------------------------------------------------------------
        assertThat(bean.getFoos(), contains(expectedValue));
    }
}
