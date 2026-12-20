package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import java.io.PrintStream;
import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class OnPrintStreamStatusListenerBase_setRetrospective_5_STest {

    // Minimal concrete implementation of the abstract base class
    private static class DummyListener extends OnPrintStreamStatusListenerBase {
        private final PrintStream printStream;

        DummyListener(PrintStream ps) {
            this.printStream = ps;
        }

        @Override
        protected PrintStream getPrintStream() {
            return printStream;
        }
    }

    @Test
    public void testSetRetrospective() throws Exception {
        // Arrange: create a listener with a dummy PrintStream
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        DummyListener listener = new DummyListener(new PrintStream(baos));

        // Verify the default retrospective value (should be 0)
        assertEquals(0L, getRetrospectiveField(listener));

        // Act: set a new retrospective value
        long newRetrospective = 12345L;
        listener.setRetrospective(newRetrospective);

        // Assert: the internal field reflects the new value
        assertEquals(newRetrospective, getRetrospectiveField(listener));
    }

    // Helper that uses reflection to read the private 'retrospective' field
    private long getRetrospectiveField(OnPrintStreamStatusListenerBase listener) throws Exception {
        Field field = OnPrintStreamStatusListenerBase.class.getDeclaredField("retrospective");
        field.setAccessible(true);
        return (Long) field.get(listener);
    }
}
