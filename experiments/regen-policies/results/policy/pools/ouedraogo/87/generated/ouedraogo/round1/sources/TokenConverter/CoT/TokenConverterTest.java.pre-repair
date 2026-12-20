package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test suite for {@link TokenConverter}.
 *
 * Public methods extracted from {@code TokenConverter}:
 * <ul>
 *   <li>TokenConverter getNext()</li>
 *   <li>void setNext(TokenConverter next)</li>
 *   <li>int getType()</li>
 *   <li>void setType(int i)</li>
 * </ul>
 *
 * The tests cover normal behaviour, edge‑cases and simple exception‑free
 * scenarios (the class does not throw checked exceptions).
 */
public class TokenConverterTest {

    /**
     * Simple concrete subclass that exposes the protected constructor.
     */
    private static class DummyTokenConverter extends TokenConverter {
        DummyTokenConverter(int t) {
            super(t);
        }
    }

    // -----------------------------------------------------------------
    // Basic functionality tests
    // -----------------------------------------------------------------

    @Test
    public void constructorShouldSetInitialType() {
        DummyTokenConverter tc = new DummyTokenConverter(TokenConverter.IDENTITY);
        assertEquals("Initial type should match the value passed to constructor",
                TokenConverter.IDENTITY, tc.getType());

        DummyTokenConverter tc2 = new DummyTokenConverter(TokenConverter.INTEGER);
        assertEquals("Initial type should match the value passed to constructor",
                TokenConverter.INTEGER, tc2.getType());
    }

    @Test
    public void getAndSetTypeShouldWorkForVariousIntegers() {
        DummyTokenConverter tc = new DummyTokenConverter(0);

        tc.setType(42);
        assertEquals(42, tc.getType());

        tc.setType(-17);
        assertEquals(-17, tc.getType());

        tc.setType(Integer.MAX_VALUE);
        assertEquals(Integer.MAX_VALUE, tc.getType());

        tc.setType(Integer.MIN_VALUE);
        assertEquals(Integer.MIN_VALUE, tc.getType());
    }

    @Test
    public void getNextShouldReturnNullWhenNotSet() {
        DummyTokenConverter tc = new DummyTokenConverter(TokenConverter.IDENTITY);
        assertNull("getNext() must return null if no next token is attached", tc.getNext());
    }

    @Test
    public void setNextAndGetNextShouldMaintainReference() {
        DummyTokenConverter first = new DummyTokenConverter(TokenConverter.IDENTITY);
        DummyTokenConverter second = new DummyTokenConverter(TokenConverter.INTEGER);

        first.setNext(second);
        assertSame("getNext() should return the same instance passed to setNext()", second, first.getNext());
    }

    // -----------------------------------------------------------------
    // Edge‑case tests
    // -----------------------------------------------------------------

    @Test
    public void setNextShouldAcceptNull() {
        DummyTokenConverter tc = new DummyTokenConverter(TokenConverter.IDENTITY);
        tc.setNext(null);
        assertNull("After setting null, getNext() must return null", tc.getNext());
    }

    @Test
    public void setNextSelfReferenceShouldBeAllowed() {
        DummyTokenConverter tc = new DummyTokenConverter(TokenConverter.IDENTITY);
        tc.setNext(tc);
        assertSame("Self‑reference should be stored correctly", tc, tc.getNext());
    }

    @Test
    public void chainMultipleElementsAndTraverse() {
        DummyTokenConverter first = new DummyTokenConverter(1);
        DummyTokenConverter second = new DummyTokenConverter(2);
        DummyTokenConverter third = new DummyTokenConverter(3);

        first.setNext(second);
        second.setNext(third);

        // Verify the chain
        assertSame(second, first.getNext());
        assertSame(third, second.getNext());
        assertNull(third.getNext());
    }

    @Test
    public void staticConstantsShouldHaveExpectedValues() {
        assertEquals("IDENTITY constant must be 0", 0, TokenConverter.IDENTITY);
        assertEquals("INTEGER constant must be 1", 1, TokenConverter.INTEGER);
        assertEquals("DATE constant must be 1 (same as INTEGER)", 1, TokenConverter.DATE);
    }

    // -----------------------------------------------------------------
    // Additional sanity checks (no exceptions expected)
    // -----------------------------------------------------------------

    @Test
    public void repeatedSetTypeCallsShouldOverwritePreviousValue() {
        DummyTokenConverter tc = new DummyTokenConverter(0);
        tc.setType(5);
        assertEquals(5, tc.getType());

        tc.setType(10);
        assertEquals(10, tc.getType());

        tc.setType(-3);
        assertEquals(-3, tc.getType());
    }

    @Test
    public void repeatedSetNextCallsShouldOverwritePreviousReference() {
        DummyTokenConverter first = new DummyTokenConverter(0);
        DummyTokenConverter second = new DummyTokenConverter(1);
        DummyTokenConverter third = new DummyTokenConverter(2);

        first.setNext(second);
        assertSame(second, first.getNext());

        first.setNext(third);
        assertSame(third, first.getNext());
    }
}
