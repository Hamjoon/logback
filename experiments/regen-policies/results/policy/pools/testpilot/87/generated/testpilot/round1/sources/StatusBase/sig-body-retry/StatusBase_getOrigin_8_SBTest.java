package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StatusBase_getOrigin_8_SBTest {

    @Test
    public void testGetOrigin() {
        // Scenario 1: origin supplied via constructor
        Object expectedOrigin = new String("myOrigin");
        StatusBase statusWithOrigin = new StatusBase(0, "testMessage", expectedOrigin) {
            // No additional implementation needed for the abstract class
        };
        assertThat("Origin should be the object supplied to the constructor",
                statusWithOrigin.getOrigin(), Matchers.is(expectedOrigin));

        // Scenario 2: no origin supplied (null origin)
        StatusBase statusWithoutOrigin = new StatusBase(0, "testMessage", null) {
            // No additional implementation needed for the abstract class
        };
        assertThat("Origin should be null when not supplied",
                statusWithoutOrigin.getOrigin(), Matchers.nullValue());
    }
}
