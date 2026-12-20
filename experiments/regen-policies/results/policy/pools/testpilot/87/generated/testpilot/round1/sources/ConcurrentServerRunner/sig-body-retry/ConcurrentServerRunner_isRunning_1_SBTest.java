package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.ConcurrentServerRunner;
import org.junit.Test;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;
import sun.misc.Unsafe;

/**
 * Tests the {@link ConcurrentServerRunner#isRunning()} method.
 * The test manipulates the private {@code running} field via reflection
 * to verify that {@code isRunning()} returns the current state.
 */
public class ConcurrentServerRunner_isRunning_1_SBTest {

    @Test
    public void testIsRunning() throws Exception {
        // Obtain an instance of Unsafe
        Unsafe unsafe = getUnsafe();

        // Allocate an instance of the abstract class without invoking a constructor
        ConcurrentServerRunner runner = (ConcurrentServerRunner) unsafe.allocateInstance(ConcurrentServerRunner.class);

        // Access the private 'running' field
        Field runningField = ConcurrentServerRunner.class.getDeclaredField("running");
        runningField.setAccessible(true);

        // Scenario 1: running == true
        runningField.setBoolean(runner, true);
        assertThat("When running flag is true, isRunning() should return true",
                runner.isRunning(), Matchers.is(true));

        // Scenario 2: running == false
        runningField.setBoolean(runner, false);
        assertThat("When running flag is false, isRunning() should return false",
                runner.isRunning(), Matchers.is(false));
    }

    // Helper method to obtain the Unsafe instance via reflection
    private static Unsafe getUnsafe() throws Exception {
        Field f = Unsafe.class.getDeclaredField("theUnsafe");
        f.setAccessible(true);
        return (Unsafe) f.get(null);
    }
}
