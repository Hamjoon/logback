package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.CAI_WithLocatorSupport;
import org.junit.Test;
import static org.junit.Assert.*;

public class CAI_WithLocatorSupport_getOrigin_1_STest {

    /**
     * A concrete subclass that exposes the protected {@code setOrigin} and {@code getOrigin}
     * methods of {@link CAI_WithLocatorSupport} for testing purposes.
     */
    private static class TestableCAI extends CAI_WithLocatorSupport {
        public void setOriginPublic(Object origin) {
            // protected method in the superclass
            super.setOrigin(origin);
        }

        public Object getOriginPublic() {
            // protected method in the superclass
            return super.getOrigin();
        }
    }

    @Test
    public void testGetOrigin() {
        TestableCAI cai = new TestableCAI();

        // By default the origin should be null
        assertNull("Origin should be null before it is set", cai.getOriginPublic());

        // Set a known origin object and verify that getOrigin returns the same instance
        String expectedOrigin = "myOriginObject";
        cai.setOriginPublic(expectedOrigin);

        Object actualOrigin = cai.getOriginPublic();
        assertSame("Origin returned by getOrigin() should be the same object that was set",
                expectedOrigin, actualOrigin);
    }
}
