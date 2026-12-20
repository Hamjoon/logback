package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class StatusBase_getThrowable_9_STest {

    @Test
    public void testGetThrowable() {
        // Create a throwable and verify it is returned by getThrowable()
        Throwable firstThrowable = new RuntimeException("first");
        StatusBase statusWithThrowable = new StatusBase(StatusBase.INFO, "message", firstThrowable);
        assertSame("The throwable returned should be the one supplied to the constructor",
                firstThrowable, statusWithThrowable.getThrowable());

        // Verify that a StatusBase created with a null throwable returns null
        StatusBase statusWithNull = new StatusBase(StatusBase.WARN, "no throwable", null);
        assertNull("When constructed with null, getThrowable() should return null",
                statusWithNull.getThrowable());

        // Set a new throwable via the setter and verify it is returned
        Throwable secondThrowable = new IllegalArgumentException("second");
        statusWithNull.setThrowable(secondThrowable);
        assertSame("After calling setThrowable, getThrowable() should return the new throwable",
                secondThrowable, statusWithNull.getThrowable());

        // Additional Hamcrest style assertion for completeness
        assertThat("Hamcrest matcher should also confirm the same instance",
                statusWithThrowable.getThrowable(), Matchers.sameInstance(firstThrowable));
    }
}
