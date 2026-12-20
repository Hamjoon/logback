package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test for {@link TokenConverter#getNext()}.
 *
 * The original test passed {@code null} to the {@link TokenConverter} constructor,
 * but the constructor expects an {@code int} token type. Supplying {@code null}
 * caused a compilation error. The test is updated to use a valid dummy token
 * value (e.g., {@code 0}) which is sufficient for exercising the linking logic.
 */
public class TokenConverter_getNext_1_STest {

    /**
     * Verify that {@link TokenConverter#getNext()} returns the {@link TokenConverter}
     * that was previously linked via {@link TokenConverter#setNext(TokenConverter)}.
     */
    @Test
    public void testGetNext() {
        // TokenConverter expects an int token type; using 0 as a dummy value.
        TokenConverter first = new TokenConverter(0);
        TokenConverter second = new TokenConverter(0);

        // Link the first converter to the second.
        first.setNext(second);

        // The getNext() method should return the exact instance we linked.
        assertSame("getNext() should return the linked TokenConverter", second, first.getNext());

        // Also verify that a converter with no next returns null.
        TokenConverter third = new TokenConverter(0);
        assertNull("A newly created TokenConverter should have no next element", third.getNext());
    }
}
