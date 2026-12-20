package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class OnPrintStreamStatusListenerBase_setRetrospective_5_SBTest {

    // Minimal concrete implementation of the abstract base class
    private static class TestListener extends OnPrintStreamStatusListenerBase {
        @Override
        protected java.io.PrintStream getPrintStream() {
            // Use a harmless PrintStream; the test does not depend on its output
            return System.out;
        }
    }

    @Test
    public void testSetRetrospective() throws Exception {
        TestListener listener = new TestListener();

        // Verify the default value (the library defines it as 300L)
        Field field = OnPrintStreamStatusListenerBase.class
                .getDeclaredField("retrospectiveThresold");
        field.setAccessible(true);
        assertEquals("Default retrospective threshold should be 300", 300L, field.getLong(listener));

        // Set a new retrospective value
        long newRetrospective = 123456789L;
        listener.setRetrospective(newRetrospective);

        // Verify that the internal field was updated accordingly
        long actual = field.getLong(listener);
        assertEquals("Retrospective threshold should be updated by setRetrospective",
                newRetrospective, actual);
    }
}
