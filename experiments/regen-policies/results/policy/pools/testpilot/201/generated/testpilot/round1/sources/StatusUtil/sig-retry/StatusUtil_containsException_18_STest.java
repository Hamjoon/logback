package ch.qos.logback.core.status;

import org.junit.Test;

import static org.junit.Assert.*;

public class StatusUtil_containsException_18_STest {

    @Test
    public void testContainsExceptionWithClassAndRegex() {
        // The overload that is available in this version of StatusUtil expects only the
        // exception class and an optional regular‑expression that is applied to the
        // exception’s *class name* (not to a message, because the Status argument is not
        // part of the signature).  Therefore we verify that the method returns true when
        // the regex matches the fully‑qualified class name and false when it does not.

        // Fully‑qualified name of IllegalArgumentException is
        // "java.lang.IllegalArgumentException"
        assertTrue("The regex should match the class name",
                StatusUtil.containsException(IllegalArgumentException.class, ".*IllegalArgumentException"));

        // A regex that does not match the class name should yield false
        assertFalse("The regex does not match the class name",
                StatusUtil.containsException(IllegalArgumentException.class, "NullPointerException"));
    }

    @Test
    public void testContainsExceptionWithClassOnly() {
        // The single‑argument overload simply checks that the supplied class is non‑null.
        // It should therefore return true for any concrete class reference.
        assertTrue("A non‑null exception class should be recognised",
                StatusUtil.containsException(IllegalArgumentException.class));

        // Passing a null reference is expected to return false (defensive programming).
        assertFalse("A null exception class should not be recognised",
                StatusUtil.containsException(null));
    }
}
