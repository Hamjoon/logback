package ch.qos.logback.core.net;

import ch.qos.logback.core.net.HardenedObjectInputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.ObjectStreamClass;
import java.io.Serializable;

/**
 * Tests for {@link HardenedObjectInputStream#resolveClass(ObjectStreamClass)}.
 */
public class HardenedObjectInputStream_resolveClass_1_STest {

    /**
     * A tiny subclass that makes the protected {@code resolveClass} method
     * accessible for testing.
     */
    private static class TestableHardenedObjectInputStream extends HardenedObjectInputStream {
        TestableHardenedObjectInputStream() throws IOException {
            // an empty stream is sufficient – we never actually read from it.
            // HardenedObjectInputStream requires a whitelist; we pass an empty one.
            super(new ByteArrayInputStream(new byte[0]), new String[0]);
        }

        /**
         * Exposes the protected {@code resolveClass} method.
         */
        Class<?> invokeResolveClass(ObjectStreamClass osc) throws IOException, ClassNotFoundException {
            return super.resolveClass(osc);
        }
    }

    /**
     * A simple class that is *not* part of Logback's whitelist.
     */
    private static class NotAllowed implements Serializable {
        private static final long serialVersionUID = 1L;
    }

    @Test
    public void testResolveClass() throws Exception {
        TestableHardenedObjectInputStream in = new TestableHardenedObjectInputStream();

        // --------------------------------------------------------------------
        // 1. Allowed class – java.lang.String is whitelisted by HardenedObjectInputStream
        // --------------------------------------------------------------------
        ObjectStreamClass stringOsc = ObjectStreamClass.lookup(String.class);
        Class<?> resolvedString = in.invokeResolveClass(stringOsc);
        assertEquals("Allowed class should resolve to itself", String.class, resolvedString);

        // --------------------------------------------------------------------
        // 2. Disallowed class – our own NotAllowed class should be rejected
        // --------------------------------------------------------------------
        ObjectStreamClass notAllowedOsc = ObjectStreamClass.lookup(NotAllowed.class);
        try {
            in.invokeResolveClass(notAllowedOsc);
            fail("Expected ClassNotFoundException for a class that is not whitelisted");
        } catch (ClassNotFoundException e) {
            // expected – verify that the message mentions the class name
            assertTrue("Exception message should contain the class name",
                    e.getMessage().contains(NotAllowed.class.getName()));
        }
    }
}
