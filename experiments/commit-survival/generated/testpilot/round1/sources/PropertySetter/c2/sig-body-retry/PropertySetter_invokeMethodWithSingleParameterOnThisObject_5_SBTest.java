package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.spi.BeanDescriptionCache;
import ch.qos.logback.core.joran.spi.DefaultClass;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;

public class PropertySetter_invokeMethodWithSingleParameterOnThisObject_5_SBTest {

    /**
     * Verify that {@link PropertySetter#invokeMethodWithSingleParameterOnThisObject(java.lang.reflect.Method, Object)}
     * correctly invokes a method with a matching parameter type and records an error when the
     * underlying method throws an exception.
     */
    @Test
    public void testInvokeMethodWithSingleParameterOnThisObject() throws Exception {
        // ----- happy path ----------------------------------------------------
        TestBean bean = new TestBean();

        // PropertySetter now requires a BeanDescriptionCache instance together with the target object.
        PropertySetter setter = new PropertySetter(new BeanDescriptionCache(), bean);

        Method setValueMethod = TestBean.class.getMethod("setValue", String.class);
        setter.invokeMethodWithSingleParameterOnThisObject(setValueMethod, "hello");
        assertEquals("hello", bean.getValue());

        // ----- error path ----------------------------------------------------
        Method badMethod = TestBean.class.getMethod("badMethod", String.class);
        setter.invokeMethodWithSingleParameterOnThisObject(badMethod, "trigger");

        // The error should have been recorded in the StatusManager of the setter.
        StatusManager sm = setter.getStatusManager();
        assertNotNull("StatusManager should not be null", sm);
        List<Status> statusList = sm.getCopyOfStatusList();
        assertFalse("There should be at least one status entry", statusList.isEmpty());

        // Find an error status that mentions the method name.
        boolean found = false;
        for (Status s : statusList) {
            if (s.getLevel() == Status.ERROR && s.getMessage().contains("badMethod")) {
                found = true;
                break;
            }
        }
        assertTrue("An error status for the failed method invocation should be present", found);
    }

    // Simple bean used for the test.
    public static class TestBean {
        private String value;

        public void setValue(String v) {
            this.value = v;
        }

        public String getValue() {
            return value;
        }

        // This method deliberately throws an exception to exercise the catch block.
        public void badMethod(String ignored) {
            throw new IllegalStateException("forced failure");
        }
    }
}
