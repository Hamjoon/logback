package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests the {@link TokenConverter#getType()} method.
 * <p>
 * The original test tried to instantiate {@code TokenConverter} directly,
 * which is impossible because the class is {@code abstract} and does not
 * provide a no‑arg constructor.  This fixed version introduces a minimal
 * concrete subclass that simply forwards the (int, String) constructor to
 * the superclass.  The test then verifies that {@code getType()} returns the
 * value supplied to the constructor.
 */
public class TokenConverter_getType_3_SBTest {

    /**
     * Minimal concrete implementation of {@link TokenConverter} used only for
     * testing the {@code getType()} method.
     */
    private static final class DummyTokenConverter extends TokenConverter {
        DummyTokenConverter(int type, String token) {
            super(type, token);
        }
    }

    @Test
    public void testGetType() {
        final int expected = 7;               // arbitrary test value
        TokenConverter converter = new DummyTokenConverter(expected, "dummyToken");

        // Verify that getType returns the value we supplied.
        assertEquals(
                "TokenConverter#getType() should return the value stored in the 'type' field",
                expected,
                converter.getType()
        );
    }
}
