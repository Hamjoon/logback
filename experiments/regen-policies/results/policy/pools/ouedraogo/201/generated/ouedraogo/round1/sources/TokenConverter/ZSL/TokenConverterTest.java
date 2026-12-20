package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TokenConverterTest {

    /**
     * Simple concrete subclass that exposes a public constructor.
     * This allows us to instantiate {@link TokenConverter} which only has a
     * protected constructor.
     */
    private static class ConcreteTokenConverter extends TokenConverter {
        public ConcreteTokenConverter(int type) {
            super(type);
        }
    }

    @Test
    public void testConstantsValues() {
        assertEquals("IDENTITY constant should be 0", 0, TokenConverter.IDENTITY);
        assertEquals("INTEGER constant should be 1", 1, TokenConverter.INTEGER);
        assertEquals("DATE constant should be same as INTEGER (1)", TokenConverter.INTEGER, TokenConverter.DATE);
    }

    @Test
    public void testInitialTypeIsSetByConstructor() {
        ConcreteTokenConverter converter = new ConcreteTokenConverter(TokenConverter.IDENTITY);
        assertEquals("Initial type must match the value passed to the constructor", TokenConverter.IDENTITY, converter.getType());

        ConcreteTokenConverter converter2 = new ConcreteTokenConverter(42);
        assertEquals("Initial type must reflect arbitrary integer value", 42, converter2.getType());
    }

    @Test
    public void testSetAndGetType() {
        ConcreteTokenConverter converter = new ConcreteTokenConverter(TokenConverter.INTEGER);
        assertEquals(TokenConverter.INTEGER, converter.getType());

        converter.setType(TokenConverter.IDENTITY);
        assertEquals("setType should update the internal type field", TokenConverter.IDENTITY, converter.getType());

        converter.setType(-5);
        assertEquals("setType should accept negative values as well", -5, converter.getType());
    }

    @Test
    public void testNextLinkageSingle() {
        ConcreteTokenConverter first = new ConcreteTokenConverter(1);
        ConcreteTokenConverter second = new ConcreteTokenConverter(2);

        // initially next is null
        assertNull("Initially, next should be null", first.getNext());

        // link and verify
        first.setNext(second);
        assertSame("getNext should return the exact instance that was set", second, first.getNext());
    }

    @Test
    public void testNextLinkageChain() {
        ConcreteTokenConverter head = new ConcreteTokenConverter(0);
        ConcreteTokenConverter middle = new ConcreteTokenConverter(1);
        ConcreteTokenConverter tail = new ConcreteTokenConverter(2);

        // Build a chain: head -> middle -> tail
        head.setNext(middle);
        middle.setNext(tail);

        // Verify each link
        assertSame("head.next should be middle", middle, head.getNext());
        assertSame("middle.next should be tail", tail, middle.getNext());

        // Traversal test
        TokenConverter current = head;
        int[] expectedTypes = {0, 1, 2};
        int index = 0;
        while (current != null) {
            assertEquals("Type at position " + index + " should match expected", expectedTypes[index], current.getType());
            current = current.getNext();
            index++;
        }
        assertEquals("Chain length should be 3", 3, index);
    }

    @Test
    public void testSetNextToNullBreaksChain() {
        ConcreteTokenConverter first = new ConcreteTokenConverter(10);
        ConcreteTokenConverter second = new ConcreteTokenConverter(20);
        first.setNext(second);
        assertNotNull("Link should exist before nulling", first.getNext());

        // Break the link
        first.setNext(null);
        assertNull("After setting to null, getNext should return null", first.getNext());
    }

    @Test
    public void testMultipleInstancesIndependence() {
        ConcreteTokenConverter a = new ConcreteTokenConverter(5);
        ConcreteTokenConverter b = new ConcreteTokenConverter(6);
        ConcreteTokenConverter c = new ConcreteTokenConverter(7);

        a.setNext(b);
        b.setNext(c);

        // Change type of middle and ensure others stay unchanged
        b.setType(99);
        assertEquals("Middle instance type should be updated", 99, b.getType());
        assertEquals("Head instance type should remain unchanged", 5, a.getType());
        assertEquals("Tail instance type should remain unchanged", 7, c.getType());

        // Ensure chain structure remains correct
        assertSame("a.next should still be b", b, a.getNext());
        assertSame("b.next should still be c", c, b.getNext());
    }
}
