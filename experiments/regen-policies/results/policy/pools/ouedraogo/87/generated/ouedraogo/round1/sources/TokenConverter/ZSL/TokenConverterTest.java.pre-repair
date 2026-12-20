package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.TokenConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TokenConverterTest {

    /**
     * Helper subclass to expose the protected constructor of TokenConverter.
     */
    private static class ConcreteTokenConverter extends TokenConverter {
        ConcreteTokenConverter(int t) {
            super(t);
        }
    }

    @Test
    public void testConstructorInitializesType() {
        ConcreteTokenConverter tc = new ConcreteTokenConverter(TokenConverter.IDENTITY);
        assertEquals("Constructor should set the type field", TokenConverter.IDENTITY, tc.getType());

        ConcreteTokenConverter tc2 = new ConcreteTokenConverter(TokenConverter.INTEGER);
        assertEquals("Constructor should set the type field", TokenConverter.INTEGER, tc2.getType());
    }

    @Test
    public void testGetSetType() {
        ConcreteTokenConverter tc = new ConcreteTokenConverter(0);
        // initial type
        assertEquals(0, tc.getType());

        // change to a positive value
        tc.setType(42);
        assertEquals(42, tc.getType());

        // change to a negative value
        tc.setType(-7);
        assertEquals(-7, tc.getType());

        // change to one of the defined constants
        tc.setType(TokenConverter.DATE);
        assertEquals(TokenConverter.DATE, tc.getType());
    }

    @Test
    public void testGetSetNext() {
        ConcreteTokenConverter head = new ConcreteTokenConverter(TokenConverter.IDENTITY);
        ConcreteTokenConverter tail = new ConcreteTokenConverter(TokenConverter.INTEGER);

        // initially, next should be null
        assertNull("Next should be null before it is set", head.getNext());

        // set next and verify
        head.setNext(tail);
        assertSame("getNext should return the object set via setNext", tail, head.getNext());

        // replace next with another instance
        ConcreteTokenConverter another = new ConcreteTokenConverter(TokenConverter.DATE);
        head.setNext(another);
        assertSame(another, head.getNext());
    }

    @Test
    public void testChainMultipleConverters() {
        ConcreteTokenConverter first = new ConcreteTokenConverter(TokenConverter.IDENTITY);
        ConcreteTokenConverter second = new ConcreteTokenConverter(TokenConverter.INTEGER);
        ConcreteTokenConverter third = new ConcreteTokenConverter(TokenConverter.DATE);

        // Build a chain: first -> second -> third
        first.setNext(second);
        second.setNext(third);

        // Verify the chain integrity
        assertSame(second, first.getNext());
        assertSame(third, first.getNext().getNext());

        // Verify that the last element's next is null
        assertNull(third.getNext());

        // Ensure that traversing the chain does not affect the type values
        assertEquals(TokenConverter.IDENTITY, first.getType());
        assertEquals(TokenConverter.INTEGER, first.getNext().getType());
        assertEquals(TokenConverter.DATE, first.getNext().getNext().getType());
    }

    @Test
    public void testStaticConstantValues() {
        // Verify that the constants have the expected numeric values
        assertThat("IDENTITY should be 0", TokenConverter.IDENTITY, is(0));
        assertThat("INTEGER should be 1", TokenConverter.INTEGER, is(1));
        assertThat("DATE should be 1 (same as INTEGER)", TokenConverter.DATE, is(1));

        // Verify that DATE and INTEGER are equal
        assertEquals("DATE and INTEGER constants must be equal", TokenConverter.INTEGER, TokenConverter.DATE);
    }

    @Test
    public void testIndependentInstances() {
        ConcreteTokenConverter a = new ConcreteTokenConverter(TokenConverter.IDENTITY);
        ConcreteTokenConverter b = new ConcreteTokenConverter(TokenConverter.INTEGER);

        // Change state of one instance and ensure the other remains unchanged
        a.setType(99);
        b.setType(100);

        assertEquals(99, a.getType());
        assertEquals(100, b.getType());

        // Set next on one instance only
        a.setNext(b);
        assertSame(b, a.getNext());
        assertNull("b should not have a next set", b.getNext());
    }
}
