package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class OptionHelper_instantiateByClassName_1_SBTest {

    /**
     * Simple class used for the successful instantiation test.
     * It implements {@link ContextAware} so that it can be passed as the
     * {@code superClass} argument to {@link OptionHelper#instantiateByClassName}.
     */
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
        public void addInfo(String msg) { }

        @Override
        public void addInfo(String msg, Throwable ex) { }

        @Override
        public void addWarn(String msg) { }

        @Override
        public void addWarn(String msg, Throwable ex) { }

        @Override
        public void addError(String msg) { }

        @Override
        public void addError(String msg, Throwable ex) { }

        // New method added in recent Logback versions
        @Override
        public void addStatus(Status status) { }
    }

    @Test
    public void testInstantiateByClassName() throws Exception {
        // Arrange
        Context mockContext = Mockito.mock(Context.class);
        String className = Dummy.class.getName();

        // Act – successful instantiation
        Object instance = OptionHelper.instantiateByClassName(className,
                                                             ContextAware.class,
                                                             mockContext);

        // Assert – the returned object is a non‑null Dummy and implements ContextAware
        assertNotNull("Instance should not be null", instance);
        assertTrue("Instance should be of type Dummy", instance instanceof Dummy);
        assertTrue("Instance should implement ContextAware", instance instanceof ContextAware);

        // Additionally verify that the context was injected (OptionHelper sets it when possible)
        if (instance instanceof ContextAware) {
            ContextAware ca = (ContextAware) instance;
            assertEquals("Context should be the mock passed in", mockContext, ca.getContext());
        }

        // Act – request an incompatible super class, expecting an exception
        try {
            OptionHelper.instantiateByClassName(className,
                                                PropertyContainer.class,
                                                mockContext);
            fail("Expected an exception because Dummy does not implement PropertyContainer");
        } catch (Exception e) {
            // The exact exception type may vary between Logback versions.
            // We only assert that the message indicates an assignability problem.
            assertTrue("Exception message should mention assignability",
                       e.getMessage() != null && e.getMessage().contains("is not assignable to"));
        }
    }
}
