package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link PropertySetter#invokeMethodWithSingleParameterOnThisObject(Method, Object)}.
 */
public class PropertySetter_invokeMethodWithSingleParameterOnThisObject_6_SBTest {

    /**
     * Verifies that a correctly typed parameter is passed to the target method and that an
     * incompatible parameter type results in an error being recorded via {@code addError}.
     */
    @Test
    public void testInvokeMethodWithSingleParameterOnThisObject() throws Exception {
        // --------------------------------------------------------------------
        // Successful invocation
        // --------------------------------------------------------------------
        TestBean bean = new TestBean();
        Context mockContext = Mockito.mock(Context.class);

        // PropertySetter now expects a BeanDescriptionCache as the first argument.
        BeanDescriptionCache cache = new BeanDescriptionCache();
        PropertySetter setter = new PropertySetter(cache, bean, mockContext);

        Method setStringMethod = TestBean.class.getMethod("setValue", String.class);
        setter.invokeMethodWithSingleParameterOnThisObject(setStringMethod, "hello");

        assertEquals("hello", bean.getValue());

        // --------------------------------------------------------------------
        // Invocation with an incompatible argument type – should log an error
        // --------------------------------------------------------------------
        // Pass an Integer where a String is expected; this will cause
        // IllegalArgumentException inside Method.invoke and be caught by the
        // PropertySetter implementation.
        setter.invokeMethodWithSingleParameterOnThisObject(setStringMethod, Integer.valueOf(42));

        // Retrieve the statuses recorded by the ContextAwareBase machinery.
        StatusManager statusManager = setter.getStatusManager();
        List<Status> statusList = statusManager.getCopyOfStatusList();

        // At least one ERROR status must be present.
        assertThat(statusList, hasItem(hasProperty("level", equalTo(Status.ERROR))));

        // The error message should mention the method name.
        boolean messageMentionsMethod = statusList.stream()
                .anyMatch(s -> s.getMessage() != null && s.getMessage().contains("setValue"));
        assertTrue("Expected an error message mentioning the method name", messageMentionsMethod);
    }

    /**
     * Simple bean used for reflection‑based testing.
     */
    public static class TestBean {
        private String value;

        public void setValue(String v) {
            this.value = v;
        }

        public String getValue() {
            return value;
        }
    }
}
