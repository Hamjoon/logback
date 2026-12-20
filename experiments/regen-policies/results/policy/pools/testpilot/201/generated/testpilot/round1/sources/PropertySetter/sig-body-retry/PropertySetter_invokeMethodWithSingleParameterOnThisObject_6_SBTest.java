package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.util.PropertySetterException;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;

/**
 * Fixed test for {@link PropertySetter#invokeMethodWithSingleParameterOnThisObject(Method, Object)}.
 *
 * The original test failed because {@link PropertySetter} does not have a constructor that
 * accepts only the target bean. The current Logback API requires a {@link BeanDescriptionCache}
 * instance to be supplied as the first argument. This test now creates the required cache
 * and passes it together with the bean.
 */
public class PropertySetter_invokeMethodWithSingleParameterOnThisObject_6_SBTest {

    // Simple bean used for the test
    public static class TestBean {
        private String value;

        public void setValue(String v) {
            this.value = v;
        }

        public String getValue() {
            return value;
        }

        // Method that deliberately throws an exception – used to trigger error handling
        public void problematicMethod(String s) {
            throw new IllegalStateException("boom");
        }
    }

    @Test
    public void testInvokeMethodWithSingleParameterOnThisObject() throws Exception {
        // --------------------------------------------------------------------
        // 1. Successful invocation – the bean's property must be set.
        // --------------------------------------------------------------------
        TestBean bean = new TestBean();

        // PropertySetter now requires a BeanDescriptionCache as the first argument.
        BeanDescriptionCache cache = new BeanDescriptionCache();
        PropertySetter setter = new PropertySetter(cache, bean);

        Method setValueMethod = TestBean.class.getMethod("setValue", String.class);
        setter.invokeMethodWithSingleParameterOnThisObject(setValueMethod, "hello");

        assertThat(
                "The bean's value should have been set by invokeMethodWithSingleParameterOnThisObject",
                bean.getValue(),
                is("hello")
        );

        // --------------------------------------------------------------------
        // 2. Invocation that throws an exception – addError should be called.
        // --------------------------------------------------------------------
        // Spy on the same PropertySetter instance so we can verify protected addError calls.
        PropertySetter spySetter = Mockito.spy(setter);

        Method problematicMethod = TestBean.class.getMethod("problematicMethod", String.class);
        spySetter.invokeMethodWithSingleParameterOnThisObject(problematicMethod, "trigger");

        // Verify that addError was invoked with a message containing the method name
        // and that the original exception (or a wrapper) was passed as the second argument.
        Mockito.verify(spySetter).addError(
                argThat(msg -> msg != null && msg.contains("problematicMethod")),
                any(Exception.class)
        );
    }
}
