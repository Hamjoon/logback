package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class OptionHelper_instantiateByClassName_1_SBTest {

    // Simple ContextAware implementation used for the successful instantiation test.
    public static class Dummy implements ContextAware {
        private Context context;

        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return this.context;
        }

        @Override
        public void addError(String msg) {
        }

        @Override
        public void addError(String msg, Throwable ex) {
        }

        @Override
        public void addInfo(String msg) {
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
        }

        @Override
        public void addWarn(String msg) {
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
        }

        @Override
        public void addStatus(Status status) {
        }
    }

    @Test
    public void testInstantiateByClassName() {
        // Mock a Context – the actual value is irrelevant for the class‑loading logic.
        Context mockContext = Mockito.mock(Context.class);

        // --------------------------------------------------------------------
        // 1. Successful instantiation: class name matches a concrete ContextAware.
        // --------------------------------------------------------------------
        String dummyClassName = Dummy.class.getName();
        Object instance = OptionHelper.instantiateByClassName(dummyClassName,
                                                             ContextAware.class,
                                                             mockContext);
        assertNotNull("Instance should not be null", instance);
        assertTrue("Instance should be of type Dummy", instance instanceof Dummy);

        // --------------------------------------------------------------------
        // 2. Incompatible class: String does not implement ContextAware.
        // --------------------------------------------------------------------
        try {
            OptionHelper.instantiateByClassName(String.class.getName(),
                                                ContextAware.class,
                                                mockContext);
            fail("Expected an exception for incompatible type");
        } catch (Exception e) {
            // Expected path – any exception indicates the incompatibility was detected.
        }

        // --------------------------------------------------------------------
        // 3. Non‑existent class: should raise an exception.
        // --------------------------------------------------------------------
        try {
            OptionHelper.instantiateByClassName("non.existent.Class",
                                                ContextAware.class,
                                                mockContext);
            fail("Expected an exception for missing class");
        } catch (Exception e) {
            // Expected path – any exception indicates the class could not be loaded.
        }
    }
}
