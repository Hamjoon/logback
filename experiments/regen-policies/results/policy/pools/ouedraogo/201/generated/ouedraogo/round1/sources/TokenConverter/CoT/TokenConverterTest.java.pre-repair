package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

public class TokenConverterTest {

    /**
     * List of public methods in {@link TokenConverter}:
     * <ul>
     *   <li>public TokenConverter getNext()</li>
     *   <li>public void setNext(TokenConverter next)</li>
     *   <li>public int getType()</li>
     *   <li>public void setType(int i)</li>
     * </ul>
     */

    // ------------------------------------------------------------------------
    // Basic functionality tests
    // ------------------------------------------------------------------------

    @Test
    public void testConstructorInitialType() {
        TokenConverter tc = new TokenConverter(TokenConverter.IDENTITY);
        assertEquals("Initial type should be IDENTITY (0)", TokenConverter.IDENTITY, tc.getType());
    }

    @Test
    public void testGetSetNext() {
        TokenConverter first = new TokenConverter(TokenConverter.INTEGER);
        TokenConverter second = new TokenConverter(TokenConverter.DATE);
        first.setNext(second);
        assertSame("getNext should return the exact instance set via setNext", second, first.getNext());
    }

    @Test
    public void testSetNextToNull() {
        TokenConverter tc = new TokenConverter(TokenConverter.IDENTITY);
        tc.setNext(null);
        assertNull("getNext should return null after setting next to null", tc.getNext());
    }

    @Test
    public void testGetSetType() {
        TokenConverter tc = new TokenConverter(TokenConverter.IDENTITY);
        tc.setType(TokenConverter.INTEGER);
        assertEquals("Type should be updated to INTEGER (1)", TokenConverter.INTEGER, tc.getType());

        tc.setType(TokenConverter.DATE);
        assertEquals("Type should be updated to DATE (also 1)", TokenConverter.DATE, tc.getType());

        tc.setType(Integer.MAX_VALUE);
        assertEquals("Type should accept Integer.MAX_VALUE", Integer.MAX_VALUE, tc.getType());

        tc.setType(Integer.MIN_VALUE);
        assertEquals("Type should accept Integer.MIN_VALUE", Integer.MIN_VALUE, tc.getType());
    }

    @Test
    public void testStaticConstantsValues() {
        assertEquals("IDENTITY constant should be 0", 0, TokenConverter.IDENTITY);
        assertEquals("INTEGER constant should be 1", 1, TokenConverter.INTEGER);
        assertEquals("DATE constant should also be 1", 1, TokenConverter.DATE);
    }

    // ------------------------------------------------------------------------
    // Edge‑case & robustness tests
    // ------------------------------------------------------------------------

    @Test
    public void testChainMultipleLinks() {
        TokenConverter a = new TokenConverter(0);
        TokenConverter b = new TokenConverter(1);
        TokenConverter c = new TokenConverter(2);

        a.setNext(b);
        b.setNext(c);

        assertSame("a.next should be b", b, a.getNext());
        assertSame("b.next should be c", c, b.getNext());
        assertNull("c.next should be null by default", c.getNext());
    }

    @Test
    public void testSelfReferenceInChain() {
        TokenConverter tc = new TokenConverter(5);
        tc.setNext(tc); // creating a self‑reference

        assertSame("getNext should return the same instance when self‑referenced", tc, tc.getNext());
    }

    @Test
    public void testChangingTypeDoesNotAffectNextReference() {
        TokenConverter parent = new TokenConverter(10);
        TokenConverter child = new TokenConverter(20);
        parent.setNext(child);

        // Change the parent's type after linking
        parent.setType(99);
        assertSame("Changing type must not change the next reference", child, parent.getNext());
        assertEquals("Child's type should remain unchanged", 20, child.getType());
    }

    @Test
    public void testMultipleSetNextCallsOverwritePrevious() {
        TokenConverter first = new TokenConverter(1);
        TokenConverter second = new TokenConverter(2);
        TokenConverter third = new TokenConverter(3);

        first.setNext(second);
        assertSame(second, first.getNext());

        // Overwrite with a different instance
        first.setNext(third);
        assertSame(third, first.getNext());
    }

    @Test
    public void testConstructorWithArbitraryTypeValues() {
        int[] arbitraryValues = { -100, -1, 0, 1, 42, Integer.MAX_VALUE, Integer.MIN_VALUE };
        for (int val : arbitraryValues) {
            TokenConverter tc = new TokenConverter(val);
            assertEquals("Constructor should store the provided type value", val, tc.getType());
        }
    }
}
