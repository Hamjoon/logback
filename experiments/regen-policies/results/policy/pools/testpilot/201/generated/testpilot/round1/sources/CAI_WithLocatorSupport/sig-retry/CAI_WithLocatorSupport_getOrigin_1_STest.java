package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Fixed test for {@link CAI_WithLocatorSupport#getOrigin()}.
 *
 * <p>The original test failed because {@code CAI_WithLocatorSupport} does not provide a
 * no‑argument constructor – it requires a {@code Context} and a {@code SaxEventInterpreter}.
 * The test class now supplies a constructor that forwards {@code null} for both arguments,
 * which is sufficient for exercising the {@code setOrigin}/{@code getOrigin} methods.
 *
 * <p>Both {@code setOrigin} and {@code getOrigin} are {@code protected} in the superclass,
 * so the concrete subclass simply exposes them as public methods for the test.
 */
public class CAI_WithLocatorSupport_getOrigin_1_STest {

    /**
     * Concrete subclass that makes the protected {@code setOrigin} and {@code getOrigin}
     * methods visible for testing. It forwards a {@code null} {@code Context} and
     * {@code SaxEventInterpreter} to the superclass constructor – the locator support
     * functionality is not needed for this particular test.
     */
    private static class TestableCAI extends CAI_WithLocatorSupport {

        /** Calls the superclass constructor with {@code null} arguments. */
        TestableCAI() {
            super(null, null);
        }

        /** Exposes the protected {@code setOrigin} method. */
        public void setOriginPublic(Object origin) {
            super.setOrigin(origin);
        }

        /** Exposes the protected {@code getOrigin} method. */
        public Object getOriginPublic() {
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
        assertSame(
                "Origin returned by getOrigin() should be the same object that was set",
                expectedOrigin,
                actualOrigin);
    }
}
