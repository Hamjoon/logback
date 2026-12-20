package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.IncompatibleClassException;
import ch.qos.logback.core.spi.DynamicClassLoadingException;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link OptionHelper#instantiateByClassName(String, Class, Context)}.
 */
public class OptionHelper_instantiateByClassName_1_STest {

    /**
     * Verifies that a class can be instantiated by name, that the returned
     * object is of the expected type, and that a {@link Context} is injected
     * when the instantiated class implements {@link ContextAware}. Also checks
     * that an {@link IncompatibleClassException} is thrown when the supplied
     * super‑class is not compatible with the target class.
     */
    @Test
    public void testInstantiateByClassName() throws Exception {
        // ----- successful instantiation & context injection -----
        Context mockContext = Mockito.mock(Context.class);

        Object obj = OptionHelper.instantiateByClassName(
                DummyContextAware.class.getName(),
                ContextAware.class,
                mockContext);

        assertNotNull("Object should not be null", obj);
        assertTrue("Returned object should be a DummyContextAware",
                obj instanceof DummyContextAware);
        DummyContextAware dummy = (DummyContextAware) obj;
        assertThat("Context should have been injected", dummy.getContext(), sameInstance(mockContext));

        // ----- incompatible super‑class should raise IncompatibleClassException -----
        try {
            OptionHelper.instantiateByClassName(
                    DummyContextAware.class.getName(),
                    String.class,               // String is not a super‑class of DummyContextAware
                    mockContext);
            fail("Expected IncompatibleClassException was not thrown");
        } catch (IncompatibleClassException e) {
            // expected – verify the message contains the class names for easier debugging
            assertThat(e.getMessage(), allOf(containsString(DummyContextAware.class.getName()),
                                            containsString(String.class.getName())));
        }
    }

    /**
     * Simple {@link ContextAware} implementation used for testing.
     */
    public static class DummyContextAware implements ContextAware {
        private Context context;

        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return this.context;
        }

        // The remaining ContextAware methods are not needed for this test;
        // they are implemented as no‑ops.
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addStatus(ch.qos.logback.core.spi.Status status) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
    }
}
