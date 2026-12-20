package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.ContextAwareBase;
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
     * A minimal concrete implementation of {@link OnPrintStreamStatusListenerBase}
     * that supplies a dummy {@link PrintStream}. This allows us to instantiate the
     * abstract class and inspect its internal state.
     */
    private static class DummyListener extends OnPrintStreamStatusListenerBase {
        private final PrintStream ps;

        DummyListener(PrintStream ps) {
            this.ps = ps;
        }

        @Override
        protected PrintStream getPrintStream() {
            return ps;
        }

        // The abstract class does not require any additional abstract methods.
    }

    @Test
    public void testSetRetrospective() throws Exception {
        // Arrange: create a listener with a harmless PrintStream
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream dummyPrintStream = new PrintStream(baos);
        DummyListener listener = new DummyListener(dummyPrintStream);

        // Act: set the retrospective value
        long expectedRetrospective = 42L;
        listener.setRetrospective(expectedRetrospective);

        // Assert: the private/protected field "retrospective" now holds the expected value.
        // The field is declared in the superclass, so we obtain it via reflection.
        Field retrospectiveField = OnPrintStreamStatusListenerBase.class
                .getDeclaredField("retrospective");
        retrospectiveField.setAccessible(true);
        long actualRetrospective = retrospectiveField.getLong(listener);
        assertEquals("The retrospective field should be set to the value passed to setRetrospective",
                expectedRetrospective, actualRetrospective);
    }
}
