package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_getLevel_5_STest {

    // Helper method to create a concrete instance of the abstract StatusBase
    private StatusBase createStatusBase() {
        return new StatusBase() {
            @Override
            public String getOrigin() {
                // For testing purposes the origin can be a simple constant string
                return "test-origin";
            }
        };
    }

    // Helper method to create a concrete instance with a specific level, message and optional throwable
    private StatusBase createStatusBase(int level, String message) {
        return new StatusBase(level, message) {
            @Override
            public String getOrigin() {
                return "test-origin";
            }
        };
    }

    private StatusBase createStatusBase(int level, String message, Throwable t) {
        return new StatusBase(level, message, t) {
            @Override
            public String getOrigin() {
                return "test-origin";
            }
        };
    }

    @Test
    public void testGetLevel() {
        // Default constructor should initialise the level to INFO (0)
        StatusBase defaultStatus = createStatusBase();
        assertEquals("Default level should be INFO", Status.INFO, defaultStatus.getLevel());

        // Constructor with explicit level WARN (1)
        StatusBase warnStatus = createStatusBase(Status.WARN, "A warning");
        assertEquals("Level should be WARN", Status.WARN, warnStatus.getLevel());

        // Constructor with explicit level ERROR (2)
        StatusBase errorStatus = createStatusBase(Status.ERROR, "An error", new RuntimeException("test"));
        assertEquals("Level should be ERROR", Status.ERROR, errorStatus.getLevel());
    }
}
