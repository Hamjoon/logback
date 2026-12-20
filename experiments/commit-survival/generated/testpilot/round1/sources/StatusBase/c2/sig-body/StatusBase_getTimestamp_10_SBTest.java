package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link StatusBase#getTimestamp()}.
 */
public class StatusBase_getTimestamp_10_SBTest {

    @Test
    public void testGetTimestamp() {
        // Capture the time just before the object is created
        long before = System.currentTimeMillis();

        // StatusBase is abstract, so we instantiate an anonymous subclass
        StatusBase status = new StatusBase() {
            // no additional behaviour needed
        };

        // Capture the time just after the object is created
        long after = System.currentTimeMillis();

        long timestamp = status.getTimestamp();

        // The timestamp set by the constructor should be between the two captured moments
        assertThat("Timestamp should be set to the creation time",
                timestamp, Matchers.allOf(
                        Matchers.greaterThanOrEqualTo(before),
                        Matchers.lessThanOrEqualTo(after)));
    }
}
