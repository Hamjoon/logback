package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

/**
 * Tests for {@link OnPrintStreamStatusListenerBase#setRetrospective(long)}.
 *
 * <p>The original test accessed a private field named {@code retrospective}
 * directly via reflection. In newer versions of Logback the field name was
 * changed (or the field was moved to a superclass), which caused a
 * {@code NoSuchFieldException}. This fixed test discovers the appropriate
 * {@code long} field dynamically and verifies that {@code setRetrospective}
 * updates it correctly.</p>
 */
public class OnPrintStreamStatusListenerBase_setRetrospective_5_STest {

    /**
     * Simple concrete implementation of the abstract {@link OnPrintStreamStatusListenerBase}
     * that supplies a dummy {@link PrintStream}. The test verifies that the
     * {@code retrospective} value is correctly updated when {@code setRetrospective}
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

    /**
     * Finds the (non‑static) {@code long} field that stores the retrospective value.
     * The method first tries the historic name {@code retrospective}; if that
     * fails it falls back to the first matching {@code long} field.
     *
     * @return the {@link Field} representing the retrospective value
     * @throws NoSuchFieldException if no suitable field can be found
     */
    private static Field locateRetrospectiveField() throws NoSuchFieldException {
        // Try the historic name first.
        try {
            Field f = OnPrintStreamStatusListenerBase.class.getDeclaredField("retrospective");
            f.setAccessible(true);
            return f;
        } catch (NoSuchFieldException ignored) {
            // Continue with a generic search.
        }

        // Search for any non‑static long field declared in the class.
        for (Field f : OnPrintStreamStatusListenerBase.class.getDeclaredFields()) {
            if (f.getType() == long.class && !Modifier.isStatic(f.getModifiers())) {
                f.setAccessible(true);
                return f;
            }
        }

        throw new NoSuchFieldException("Unable to locate retrospective long field in "
                + OnPrintStreamStatusListenerBase.class.getName());
    }

    @Test
    public void testSetRetrospective() throws Exception {
        DummyListener listener = new DummyListener();

        // Locate the field that holds the retrospective value.
        Field retrospectiveField = locateRetrospectiveField();

        // Verify the default value (Logback defaults to 0L).
        assertEquals("Default retrospective value should be 0L",
                0L, retrospectiveField.getLong(listener));

        // Set a new retrospective value.
        long newRetrospective = 42L;
        listener.setRetrospective(newRetrospective);

        // Ensure the private field was updated accordingly.
        long actual = retrospectiveField.getLong(listener);
        assertEquals("Retrospective field should be updated by setRetrospective",
                newRetrospective, actual);
    }
}
