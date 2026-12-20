package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link OptionHelper#instantiateByClassNameAndParameter(String, Class, Context, Class, Object)}.
 */
public class OptionHelper_instantiateByClassNameAndParameter_2_SBTest {

    /**
     * Simple {@link ContextAware} implementation that has a single‑argument constructor.
     */
    public static class Dummy implements ContextAware {
        private final String value;
        private Context context;

        public Dummy(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }

        // ----- ContextAware contract (no‑op implementations) -----------------
        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return this.context; }
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addStatus(Status status) {}
    }

    @Test
    public void testInstantiateByClassNameAndParameter() throws Exception {
        // Arrange
        Context mockContext = Mockito.mock(Context.class);
        String className = Dummy.class.getName(); // fully‑qualified name of the class to load
        String constructorArg = "expectedValue";

        // Act
        Object instance = OptionHelper.instantiateByClassNameAndParameter(
                className,
                ContextAware.class,          // superClass that Dummy must extend/implement
                mockContext,
                String.class,                // type of the constructor argument
                constructorArg);

        // Assert
        assertTrue("Instance should be of type Dummy", instance instanceof Dummy);
        Dummy dummy = (Dummy) instance;
        assertEquals("Constructor argument should be stored", constructorArg, dummy.getValue());
    }
}
