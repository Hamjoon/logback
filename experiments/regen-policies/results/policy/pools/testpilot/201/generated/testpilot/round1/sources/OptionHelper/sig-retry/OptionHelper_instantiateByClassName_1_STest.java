package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class OptionHelper_instantiateByClassName_1_STest {

    /**
     * Simple {@link ContextAware} implementation used to verify that the
     * {@code Context} supplied to {@link OptionHelper#instantiateByClassName}
     * is correctly injected into the newly created instance.
     */
    public static class DummyComponent implements ContextAware {

        private Context context;

        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return this.context;
        }

        // -----------------------------------------------------------------
        // The remaining ContextAware methods are implemented as no‑ops for the
        // purpose of this test.
        // -----------------------------------------------------------------
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addStatus(Status status) {}
    }

    @Test
    public void testInstantiateByClassName() throws Exception {
        // ------------------------------------------------------------
        // 1. Successful instantiation and Context injection
        // ------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);

        Object instance = OptionHelper.instantiateByClassName(
                DummyComponent.class.getName(),
                ContextAware.class,
                mockContext);

        assertNotNull("The returned instance should not be null", instance);
        assertTrue("The instance should be of type DummyComponent",
                instance instanceof DummyComponent);

        DummyComponent component = (DummyComponent) instance;
        assertSame("The Context injected into the component must be the mock Context",
                mockContext, component.getContext());

        // ------------------------------------------------------------
        // 2. Incompatible class – should raise an exception
        // ------------------------------------------------------------
        String nonCompatibleClassName = String.class.getName(); // does NOT implement ContextAware
        try {
            OptionHelper.instantiateByClassName(
                    nonCompatibleClassName,
                    ContextAware.class,
                    mockContext);
            fail("Expected an exception because String does not implement ContextAware");
        } catch (Exception e) {
            // The exact exception type may differ between Logback versions;
            // we only need to ensure that an exception is thrown.
            assertNotNull("Exception should be thrown for incompatible class", e);
        }
    }
}
