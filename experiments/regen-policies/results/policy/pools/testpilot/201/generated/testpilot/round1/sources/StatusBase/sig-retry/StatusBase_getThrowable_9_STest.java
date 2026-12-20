package ch.qos.logback.core.status;

import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Method;

/**
 * Fixed test for {@link StatusBase#getThrowable()}.
 *
 * <p>The original test tried to instantiate {@code StatusBase} directly, which is
 * abstract, and also called the protected {@code setThrowable} method. This version
 * uses concrete subclasses ({@code InfoStatus} and {@code WarnStatus}) and accesses
 * the protected setter via reflection.</p>
 */
public class StatusBase_getThrowable_9_STest {

    @Test
    public void testGetThrowable() throws Exception {
        // Create a throwable and verify it is returned by getThrowable()
        Throwable firstThrowable = new RuntimeException("first");
        StatusBase statusWithThrowable = new InfoStatus("message", firstThrowable);
        assertSame(
                "The throwable returned should be the one supplied to the constructor",
                firstThrowable,
                statusWithThrowable.getThrowable()
        );

        // Verify that a StatusBase created with a null throwable returns null
        StatusBase statusWithNull = new WarnStatus("no throwable", null);
        assertNull(
                "When constructed with null, getThrowable() should return null",
                statusWithNull.getThrowable()
        );

        // Set a new throwable via the protected setter (using reflection) and verify it is returned
        Throwable secondThrowable = new IllegalArgumentException("second");
        Method setThrowableMethod = StatusBase.class.getDeclaredMethod("setThrowable", Throwable.class);
        setThrowableMethod.setAccessible(true);
        setThrowableMethod.invoke(statusWithNull, secondThrowable);
        assertSame(
                "After calling setThrowable, getThrowable() should return the new throwable",
                secondThrowable,
                statusWithNull.getThrowable()
        );

        // Additional Hamcrest style assertion for completeness
        assertThat(
                "Hamcrest matcher should also confirm the same instance",
                statusWithThrowable.getThrowable(),
                Matchers.sameInstance(firstThrowable)
        );
    }
}
