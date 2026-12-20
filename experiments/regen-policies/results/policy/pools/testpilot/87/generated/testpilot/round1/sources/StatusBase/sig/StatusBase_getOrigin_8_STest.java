package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StatusBase_getOrigin_8_STest {

    @Test
    public void testGetOrigin() {
        // Arrange: create a distinct origin object
        Object expectedOrigin = new Object();

        // Act: construct a StatusBase with the origin
        StatusBase statusWithOrigin = new StatusBase(expectedOrigin, "test message", null);

        // Assert: getOrigin should return the same instance that was supplied
        assertSame("The origin returned should be the same instance passed to the constructor",
                expectedOrigin, statusWithOrigin.getOrigin());

        // Act: construct a StatusBase without specifying an origin
        StatusBase statusWithoutOrigin = new StatusBase();

        // Assert: getOrigin should return null when no origin was set
        assertNull("The origin should be null when not provided to the constructor",
                statusWithoutOrigin.getOrigin());
    }
}
