package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class StatusBase_hashCode_13_SBTest {

    @Test
    public void testHashCode() {
        // two instances with identical state must have identical hash codes
        StatusBase statusA = new StatusBase(Status.ERROR, "same message", null) {};
        StatusBase statusB = new StatusBase(Status.ERROR, "same message", null) {};

        assertThat(statusA.hashCode(), is(statusB.hashCode()));

        // different message → different hash code
        StatusBase statusC = new StatusBase(Status.ERROR, "different message", null) {};
        assertThat(statusA.hashCode(), not(is(statusC.hashCode())));

        // different level → different hash code
        StatusBase statusD = new StatusBase(Status.WARN, "same message", null) {};
        assertThat(statusA.hashCode(), not(is(statusD.hashCode())));

        // different origin (object) → different hash code
        Object origin = new Object();
        StatusBase statusE = new StatusBase(Status.ERROR, "same message", origin) {};
        assertThat(statusA.hashCode(), not(is(statusE.hashCode())));
    }
}
