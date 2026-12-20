package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConsoleAppender_isWithJansi_4_SDTest {

    /**
     * Verifies the behaviour of {@link ConsoleAppender#isWithJansi()} in relation to the
     * {@code withJansi} flag and the presence of the JANSI library on the classpath.
     *
     * <p>The method returns {@code true} only when both conditions are satisfied:
     * <ul>
     *   <li>the {@code withJansi} flag has been set to {@code true}, and</li>
     *   <li>the JANSI classes are available at runtime.</li>
     * </ul>
     *
     * <p>This test adapts its expectations dynamically depending on whether the JANSI
     * library is actually present in the test environment, making it robust both when
     * JANSI is on the classpath and when it is not.</p>
     */
    @Test
    public void testIsWithJansi() {
        // Create a ConsoleAppender instance (type parameter is irrelevant for this test)
        ConsoleAppender<Object> appender = new ConsoleAppender<>();

        // By default the withJansi flag is false, so isWithJansi() must return false
        assertFalse("Default isWithJansi() should be false", appender.isWithJansi());

        // Detect whether JANSI is available on the test classpath
        boolean jansiPresent;
        try {
            Class.forName("org.fusesource.jansi.Ansi");
            jansiPresent = true;
        } catch (ClassNotFoundException e) {
            jansiPresent = false;
        }

        // Enable the withJansi flag
        appender.setWithJansi(true);

        // Expected result: true only if JANSI is present
        boolean expectedWhenFlagTrue = jansiPresent;
        assertEquals(
                "isWithJansi() should be " + expectedWhenFlagTrue +
                " when JANSI is " + (jansiPresent ? "present" : "absent") + " and flag is true",
                expectedWhenFlagTrue,
                appender.isWithJansi()
        );

        // Disable the flag again and verify the result stays false regardless of JANSI presence
        appender.setWithJansi(false);
        assertFalse("isWithJansi() should be false after disabling the flag", appender.isWithJansi());
    }
}
