package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TokenConverterTest {

    /** 
     * Test the protected constructor together with {@link #getType()}.
     * Verifies that the type supplied to the constructor is stored correctly.
     */
    @Test
    public void testConstructorAndGetType() {
        TokenConverter tcIdentity = new TokenConverter(TokenConverter.IDENTITY);
        assertEquals("Constructor should store IDENTITY type", TokenConverter.IDENTITY, tcIdentity.getType());

        TokenConverter tcInteger = new TokenConverter(TokenConverter.INTEGER);
        assertEquals("Constructor should store INTEGER type", TokenConverter.INTEGER, tcInteger.getType());

        TokenConverter tcCustom = new TokenConverter(42);
        assertEquals("Constructor should store arbitrary type", 42, tcCustom.getType());
    }

    /**
     * Test {@link #setType(int)} and {@link #getType()} for typical and edge values.
     */
    @Test
    public void testSetAndGetType() {
        TokenConverter tc = new TokenConverter(0);

        // typical values
        tc.setType(TokenConverter.INTEGER);
        assertEquals(TokenConverter.INTEGER, tc.getType());

        tc.setType(-1);
        assertEquals(-1, tc.getType());

        tc.setType(Integer.MAX_VALUE);
        assertEquals(Integer.MAX_VALUE, tc.getType());

        tc.setType(Integer.MIN_VALUE);
        assertEquals(Integer.MIN_VALUE, tc.getType());
    }

    /**
     * Test {@link #setNext(TokenConverter)} and {@link #getNext()} with a normal
     * chaining scenario and with null.
     */
    @Test
    public void testSetAndGetNext_NormalAndNull() {
        TokenConverter first = new TokenConverter(0);
        TokenConverter second = new TokenConverter(1);

        // chain first -> second
        first.setNext(second);
        assertSame("getNext should return the object set via setNext", second, first.getNext());

        // set next to null
        first.setNext(null);
        assertNull("getNext should return null after setting null", first.getNext());
    }

    /**
     * Test a longer chain (first -> second -> third) and verify each link.
     */
    @Test
    public void testChainingMultipleConverters() {
        TokenConverter first = new TokenConverter(0);
        TokenConverter second = new TokenConverter(1);
        TokenConverter third = new TokenConverter(2);

        first.setNext(second);
        second.setNext(third);

        assertSame("first.next should be second", second, first.getNext());
        assertSame("second.next should be third", third, second.getNext());
        assertNull("third.next should be null by default", third.getNext());
    }

    /**
     * Edge case: setNext to the same instance (self‑reference). The class does
     * not forbid this, so the test ensures the getter returns the same instance
     * without causing a stack overflow or other side effects.
     */
    @Test
    public void testSetNextToSelf() {
        TokenConverter self = new TokenConverter(0);
        self.setNext(self);
        assertSame("getNext should return the same instance when set to self", self, self.getNext());
    }

    /**
     * Verify the values of the static constants defined in the class.
     * Although they are package‑private, the test class resides in the same
     * package and can access them directly.
     */
    @Test
    public void testStaticConstantsValues() {
        assertEquals("IDENTITY constant should be 0", 0, TokenConverter.IDENTITY);
        assertEquals("INTEGER constant should be 1", 1, TokenConverter.INTEGER);
        assertEquals("DATE constant should be 1 (same as INTEGER)", TokenConverter.INTEGER, TokenConverter.DATE);
    }
}
