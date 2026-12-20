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

    /**
     * Reads the private (or protected) {@code retrospective} field from the given listener.
     * The field may be declared in a superclass, so we walk the class hierarchy until we find it.
     */
    private long getRetrospectiveField(OnPrintStreamStatusListenerBase listener) throws Exception {
        Class<?> clazz = OnPrintStreamStatusListenerBase.class;
        Field field = null;
        while (clazz != null) {
            try {
                field = clazz.getDeclaredField("retrospective");
                break;
            } catch (NoSuchFieldException e) {
                clazz = clazz.getSuperclass();
            }
        }
        if (field == null) {
            throw new NoSuchFieldException("Field 'retrospective' not found in class hierarchy.");
        }
        field.setAccessible(true);
        return (Long) field.get(listener);
    }
}
