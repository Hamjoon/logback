package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link TokenConverter}.
 * <p>
 * The tests cover:
 * <ul>
 *   <li>Public method signatures</li>
 *   <li>Basic functionality of getters/setters and constructor</li>
 *   <li>Edge‑case scenarios such as null next token, self‑reference, and extreme type values</li>
 * </ul>
 */
public class TokenConverterTest {

    // -------------------------------------------------------------------------
    // Helper method to create a TokenConverter instance (protected ctor is visible
    // because the test resides in the same package).
    // -------------------------------------------------------------------------
    private TokenConverter createTokenConverter(int type) {
        return new TokenConverter(type) { };
    }

    // -------------------------------------------------------------------------
    // 1. Test constructor and getType()
    // -------------------------------------------------------------------------
    @Test
    public void testConstructorSetsType() {
        TokenConverter tc = createTokenConverter(TokenConverter.IDENTITY);
        assertEquals("Constructor should set the type field", TokenConverter.IDENTITY, tc.getType());

        tc = createTokenConverter(TokenConverter.INTEGER);
        assertEquals("Constructor should set the type field to INTEGER", TokenConverter.INTEGER, tc.getType());
    }

    // -------------------------------------------------------------------------
    // 2. Test getNext() returns null before any setNext()
    // -------------------------------------------------------------------------
    @Test
    public void testGetNextInitiallyNull() {
        TokenConverter tc = createTokenConverter(0);
        assertNull("getNext() should return null before a next token is set", tc.getNext());
    }

    // -------------------------------------------------------------------------
    // 3. Test setNext() and getNext() normal usage
    // -------------------------------------------------------------------------
    @Test
    public void testSetAndGetNext() {
        TokenConverter first = createTokenConverter(0);
        TokenConverter second = createTokenConverter(1);

        first.setNext(second);
        assertSame("getNext() should return the token that was set via setNext()", second, first.getNext());
    }

    // -------------------------------------------------------------------------
    // 4. Test setNext(null) – should be allowed and result in getNext() returning null
    // -------------------------------------------------------------------------
    @Test
    public void testSetNextNull() {
        TokenConverter tc = createTokenConverter(0);
        tc.setNext(null);
        assertNull("After setting next to null, getNext() should return null", tc.getNext());
    }

    // -------------------------------------------------------------------------
    // 5. Test self‑reference (next points to itself) – no exception should be thrown
    // -------------------------------------------------------------------------
    @Test
    public void testSetNextSelfReference() {
        TokenConverter tc = createTokenConverter(0);
        tc.setNext(tc);
        assertSame("A token should be able to reference itself as next", tc, tc.getNext());
    }

    // -------------------------------------------------------------------------
    // 6. Test setType() and getType() with typical and edge values
    // -------------------------------------------------------------------------
    @Test
    public void testSetAndGetTypeTypical() {
        TokenConverter tc = createTokenConverter(0);
        tc.setType(TokenConverter.INTEGER);
        assertEquals("setType should update the internal type", TokenConverter.INTEGER, tc.getType());

        tc.setType(TokenConverter.DATE);
        assertEquals("setType should allow DATE (same constant as INTEGER)", TokenConverter.DATE, tc.getType());
    }

    @Test
    public void testSetAndGetTypeEdgeValues() {
        TokenConverter tc = createTokenConverter(0);

        // Minimum int value
        tc.setType(Integer.MIN_VALUE);
        assertEquals("setType should accept Integer.MIN_VALUE", Integer.MIN_VALUE, tc.getType());

        // Maximum int value
        tc.setType(Integer.MAX_VALUE);
        assertEquals("setType should accept Integer.MAX_VALUE", Integer.MAX_VALUE, tc.getType());

        // Negative arbitrary value
        tc.setType(-12345);
        assertEquals("setType should accept negative values", -12345, tc.getType());
    }

    // -------------------------------------------------------------------------
    // 7. Verify that the static constants have the expected values (sanity check)
    // -------------------------------------------------------------------------
    @Test
    public void testStaticConstants() {
        assertEquals("IDENTITY constant should be 0", 0, TokenConverter.IDENTITY);
        assertEquals("INTEGER constant should be 1", 1, TokenConverter.INTEGER);
        assertEquals("DATE constant should also be 1", 1, TokenConverter.DATE);
    }
}
