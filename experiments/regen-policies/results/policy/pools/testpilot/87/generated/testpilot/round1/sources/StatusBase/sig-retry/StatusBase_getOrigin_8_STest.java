package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_getOrigin_8_STest {

    /**
     * Minimal concrete implementation of {@link StatusBase} required for testing.
     * The {@code getLevel()} method is the only abstract method in {@code StatusBase},
     * so we simply return a dummy level (e.g. {@code 0}).
     */
    private static class TestStatus extends StatusBase {
        TestStatus() {
            super();
        }

        TestStatus(Object origin, String message, Throwable throwable) {
            super(origin, message, throwable);
        }

        @Override
        public int getLevel() {
            // Dummy level – the actual value is irrelevant for the getOrigin tests.
            return 0;
        }
    }

    @Test
    public void testGetOrigin() {
        // Arrange: create a distinct origin object
        Object expectedOrigin = new Object();

        // Act: construct a StatusBase with the origin
        StatusBase statusWithOrigin = new TestStatus(expectedOrigin, "test message", null);

        // Assert: getOrigin should return the same instance that was supplied
        assertSame(
                "The origin returned should be the same instance passed to the constructor",
                expectedOrigin,
                statusWithOrigin.getOrigin()
        );

        // Act: construct a StatusBase without specifying an origin
        StatusBase statusWithoutOrigin = new TestStatus();

        // Assert: getOrigin should return null when no origin was set
        assertNull(
                "The origin should be null when not provided to the constructor",
                statusWithoutOrigin.getOrigin()
        );
    }
}
