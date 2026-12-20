package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Field;

/**
 * Tests for {@link OnPrintStreamStatusListenerBase#setRetrospective(long)}.
 */
public class OnPrintStreamStatusListenerBase_setRetrospective_5_STest {

    /**
     * Simple concrete implementation of the abstract {@link OnPrintStreamStatusListenerBase}
     * that supplies a dummy {@link PrintStream}. The test verifies that the
     * {@code retrospective} field is correctly updated when {@code setRetrospective}
     * is invoked.
     */
    private static class DummyListener extends OnPrintStreamStatusListenerBase {
        private final PrintStream ps;

        DummyListener() {
            // Use a ByteArrayOutputStream so that no real I/O occurs.
            this.ps = new PrintStream(new ByteArrayOutputStream());
        }

        @Override
        protected PrintStream getPrintStream() {
            return ps;
        }
    }

    @Test
    public void testSetRetrospective() throws Exception {
        DummyListener listener = new DummyListener();

        // Verify the default value (Logback defaults to 0L)
        Field retrospectiveField = OnPrintStreamStatusListenerBase.class
                .getDeclaredField("retrospective");
        retrospectiveField.setAccessible(true);
        assertEquals(0L, retrospectiveField.getLong(listener));

        // Set a new retrospective value
        long newRetrospective = 42L;
        listener.setRetrospective(newRetrospective);

        // Ensure the private field was updated accordingly
        long actual = retrospectiveField.getLong(listener);
        assertEquals(newRetrospective, actual);
    }
}
