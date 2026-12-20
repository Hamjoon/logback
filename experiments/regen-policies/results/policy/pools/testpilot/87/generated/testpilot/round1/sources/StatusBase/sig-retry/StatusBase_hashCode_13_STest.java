package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_hashCode_13_STest {

    /**
     * Simple concrete implementation of the abstract {@link StatusBase}
     * that simply forwards the constructor and the {@code setOrigin} method.
     */
    private static class TestStatus extends StatusBase {

        public TestStatus(int level, String message, Throwable throwable) {
            super(level, message, throwable);
        }

        @Override
        public void setOrigin(Object origin) {
            super.setOrigin(origin);
        }

        @Override
        public Object getOrigin() {
            return super.getOrigin();
        }
    }

    @Test
    public void testHashCode() {
        // use the same throwable instance so that its hashCode contribution is identical
        RuntimeException sharedThrowable = new RuntimeException("shared");

        // two objects with identical state must have identical hash codes
        TestStatus sb1 = new TestStatus(Status.ERROR, "same message", sharedThrowable);
        sb1.setOrigin("origin");
        TestStatus sb2 = new TestStatus(Status.ERROR, "same message", sharedThrowable);
        sb2.setOrigin("origin");
        assertEquals("Hash codes must be equal for equal objects", sb1.hashCode(), sb2.hashCode());

        // changing the message should affect the hash code
        TestStatus sb3 = new TestStatus(Status.ERROR, "different message", sharedThrowable);
        sb3.setOrigin("origin");
        assertNotEquals("Hash codes should differ when message differs", sb1.hashCode(), sb3.hashCode());

        // changing the level should affect the hash code
        TestStatus sb4 = new TestStatus(Status.WARN, "same message", sharedThrowable);
        sb4.setOrigin("origin");
        assertNotEquals("Hash codes should differ when level differs", sb1.hashCode(), sb4.hashCode());

        // changing the origin should affect the hash code
        TestStatus sb5 = new TestStatus(Status.ERROR, "same message", sharedThrowable);
        sb5.setOrigin("different origin");
        assertNotEquals("Hash codes should differ when origin differs", sb1.hashCode(), sb5.hashCode());
    }
}
