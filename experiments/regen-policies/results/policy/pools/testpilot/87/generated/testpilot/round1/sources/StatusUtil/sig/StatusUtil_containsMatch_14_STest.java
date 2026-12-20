// Use this package and copy the imports your test needs.
package ch.qos.logback.core.status;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StatusUtil_containsMatch_14_STest {

    @Test
    public void testContainsMatch() {
        // Create an instance of the utility class.
        StatusUtil util = new StatusUtil();

        // When there are no status messages registered, any regular expression
        // should result in a negative match.
        assertFalse("Expected no match when no statuses are present",
                util.containsMatch(".*"));

        // Passing a null regular expression should be handled gracefully
        // and return false rather than throwing an exception.
        assertFalse("Expected false for a null regex argument",
                util.containsMatch(null));
    }
}
