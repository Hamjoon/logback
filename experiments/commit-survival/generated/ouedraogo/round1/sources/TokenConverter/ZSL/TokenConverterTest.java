package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TokenConverterTest {

    @Test
    public void testConstantsValues() {
        // Verify that the constants have the expected values
        assertEquals("IDENTITY should be 0", 0, TokenConverter.IDENTITY);
        assertEquals("INTEGER should be 1", 1, TokenConverter.INTEGER);
        assertEquals("DATE should be 1 (same as INTEGER)", TokenConverter.INTEGER, TokenConverter.DATE);
    }

    @Test
    public void testConstructorInitialisesType() {
        TokenConverter tc = new TokenConverter(TokenConverter.IDENTITY);
        assertEquals("Constructor should initialise type to IDENTITY", TokenConverter.IDENTITY, tc.getType());

        TokenConverter tc2 = new TokenConverter(TokenConverter.INTEGER);
        assertEquals("Constructor should initialise type to INTEGER", TokenConverter.INTEGER, tc2.getType());
    }

    @Test
    public void testSetAndGetType() {
        TokenConverter tc = new TokenConverter(TokenConverter.IDENTITY);
        // Change type to INTEGER and verify
        tc.setType(TokenConverter.INTEGER);
        assertEquals("setType should update the internal type", TokenConverter.INTEGER, tc.getType());

        // Change back to IDENTITY and verify again
        tc.setType(TokenConverter.IDENTITY);
        assertEquals("setType should allow resetting the type", TokenConverter.IDENTITY, tc.getType());
    }

    @Test
    public void testNextLinkSingleAssignment() {
        TokenConverter first = new TokenConverter(TokenConverter.IDENTITY);
        TokenConverter second = new TokenConverter(TokenConverter.INTEGER);

        first.setNext(second);
        assertSame("getNext should return the object assigned via setNext", second, first.getNext());
    }

    @Test
    public void testNextLinkChain() {
        TokenConverter first = new TokenConverter(TokenConverter.IDENTITY);
        TokenConverter second = new TokenConverter(TokenConverter.INTEGER);
        TokenConverter third = new TokenConverter(TokenConverter.DATE);

        // Build a chain: first -> second -> third
        first.setNext(second);
        second.setNext(third);

        // Verify the chain step by step
        assertSame("first.next should be second", second, first.getNext());
        assertSame("second.next should be third", third, second.getNext());
        assertNull("third.next should be null by default", third.getNext());
    }

    @Test
    public void testNextCanBeCleared() {
        TokenConverter first = new TokenConverter(TokenConverter.IDENTITY);
        TokenConverter second = new TokenConverter(TokenConverter.INTEGER);

        first.setNext(second);
        assertNotNull("next should be set", first.getNext());

        // Clear the link
        first.setNext(null);
        assertNull("next should be null after clearing", first.getNext());
    }

    @Test
    public void testTypeUnaffectedByNextManipulation() {
        TokenConverter tc = new TokenConverter(TokenConverter.INTEGER);
        TokenConverter other = new TokenConverter(TokenConverter.IDENTITY);

        // Record original type
        int originalType = tc.getType();

        // Change next reference multiple times
        tc.setNext(other);
        assertSame(other, tc.getNext());
        tc.setNext(null);
        assertNull(tc.getNext());
        tc.setNext(new TokenConverter(TokenConverter.DATE));
        assertNotNull(tc.getNext());

        // Verify type remains unchanged throughout
        assertEquals("Type should remain unchanged after next manipulations", originalType, tc.getType());
    }

    @Test
    public void testEqualityOfDateAndIntegerConstants() {
        // Even though DATE is declared separately, it should equal INTEGER
        assertThat("DATE constant should be equal to INTEGER constant", TokenConverter.DATE, is(TokenConverter.INTEGER));
    }
}
