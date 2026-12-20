package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

public class TokenConverterTest {

    /**
     * Simple concrete subclass to be able to instantiate the protected constructor.
     */
    private static class DummyTokenConverter extends TokenConverter {
        DummyTokenConverter(int t) {
            super(t);
        }
    }

    @Test
    public void constants_haveExpectedValues() {
        // Verify the static final constants
        assertEquals(0, TokenConverter.IDENTITY);
        assertEquals(1, TokenConverter.INTEGER);
        // DATE is defined with the same value as INTEGER
        assertEquals(TokenConverter.INTEGER, TokenConverter.DATE);
    }

    @Test
    public void constructor_initialisesTypeCorrectly() {
        DummyTokenConverter tcIdentity = new DummyTokenConverter(TokenConverter.IDENTITY);
        assertEquals(TokenConverter.IDENTITY, tcIdentity.getType());

        DummyTokenConverter tcInteger = new DummyTokenConverter(TokenConverter.INTEGER);
        assertEquals(TokenConverter.INTEGER, tcInteger.getType());

        // Use an arbitrary value to ensure the constructor does not enforce any range
        DummyTokenConverter tcCustom = new DummyTokenConverter(42);
        assertEquals(42, tcCustom.getType());
    }

    @Test
    public void setType_updatesInternalState() {
        DummyTokenConverter tc = new DummyTokenConverter(TokenConverter.IDENTITY);
        assertEquals(TokenConverter.IDENTITY, tc.getType());

        tc.setType(TokenConverter.INTEGER);
        assertEquals(TokenConverter.INTEGER, tc.getType());

        // Change to a negative number – the class does not validate the value
        tc.setType(-5);
        assertEquals(-5, tc.getType());

        // Change to a large number
        tc.setType(Integer.MAX_VALUE);
        assertEquals(Integer.MAX_VALUE, tc.getType());
    }

    @Test
    public void getNext_and_setNext_handleNullCorrectly() {
        DummyTokenConverter tc = new DummyTokenConverter(TokenConverter.IDENTITY);
        assertNull("Initially next should be null", tc.getNext());

        tc.setNext(null);
        assertNull("Setting next to null should keep it null", tc.getNext());
    }

    @Test
    public void getNext_and_setNext_linkTwoInstances() {
        DummyTokenConverter first = new DummyTokenConverter(TokenConverter.IDENTITY);
        DummyTokenConverter second = new DummyTokenConverter(TokenConverter.INTEGER);

        // Link first -> second
        first.setNext(second);
        assertSame("getNext should return the exact object that was set", second, first.getNext());

        // Ensure the second's next is still null
        assertNull("Second node's next should be null by default", second.getNext());
    }

    @Test
    public void chainingMultipleTokens_preservesOrderAndIndependence() {
        DummyTokenConverter first = new DummyTokenConverter(1);
        DummyTokenConverter second = new DummyTokenConverter(2);
        DummyTokenConverter third = new DummyTokenConverter(3);

        // Build a chain: first -> second -> third
        first.setNext(second);
        second.setNext(third);

        // Verify each link
        assertSame(second, first.getNext());
        assertSame(third, second.getNext());
        assertNull(third.getNext());

        // Changing the type of one element must not affect the others
        second.setType(99);
        assertEquals(1, first.getType());
        assertEquals(99, second.getType());
        assertEquals(3, third.getType());
    }

    @Test
    public void setNext_canReplaceExistingLink() {
        DummyTokenConverter first = new DummyTokenConverter(10);
        DummyTokenConverter oldNext = new DummyTokenConverter(20);
        DummyTokenConverter newNext = new DummyTokenConverter(30);

        first.setNext(oldNext);
        assertSame(oldNext, first.getNext());

        // Replace with a new node
        first.setNext(newNext);
        assertSame(newNext, first.getNext());
    }

    @Test
    public void multipleInstances_doNotShareState() {
        DummyTokenConverter a = new DummyTokenConverter(5);
        DummyTokenConverter b = new DummyTokenConverter(5);

        // Initially both have the same type but are independent objects
        assertEquals(5, a.getType());
        assertEquals(5, b.getType());

        a.setType(7);
        assertEquals(7, a.getType());
        // b's type should remain unchanged
        assertEquals(5, b.getType());

        // Link a to b and ensure they remain distinct objects
        a.setNext(b);
        assertSame(b, a.getNext());
        assertNotSame(a, b);
    }
}
