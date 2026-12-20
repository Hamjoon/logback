// Use this package and copy the imports your test needs.
package ch.qos.logback.core.util;

// ch.qos.logback.core.util.Duration
// public long getMilliseconds()
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.concurrent.TimeUnit;

public class Duration_getMilliseconds_7_STest {

    @Test
    public void testGetMilliseconds() {
        // 1 second should be 1000 milliseconds
        Duration d1 = new Duration();
        d1.setValue(1);
        d1.setUnit(TimeUnit.SECONDS);
        assertEquals(1000L, d1.getMilliseconds());

        // 2 minutes should be 2 * 60 * 1000 milliseconds
        Duration d2 = new Duration();
        d2.setValue(2);
        d2.setUnit(TimeUnit.MINUTES);
        assertEquals(2L * 60 * 1000, d2.getMilliseconds());

        // 500 milliseconds should remain unchanged
        Duration d3 = new Duration();
        d3.setValue(500);
        d3.setUnit(TimeUnit.MILLISECONDS);
        assertEquals(500L, d3.getMilliseconds());
    }
}
