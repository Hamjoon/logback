package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TokenConverterTest {

    @Test
    public void testConstantValues() {
        // Verify that the public static constants have the expected values
        assertThat(TokenConverter.IDENTITY, is(0));
        assertThat(TokenConverter.INTEGER, is(1));
        // NOTE: DATE is intentionally the same as INTEGER in the source
        assertThat(TokenConverter.DATE, is(1));
    }

    @Test
    public void testConstructionAndInitialType() {
        TokenConverter tcIdentity = new TokenConverter(TokenConverter.IDENTITY);
        TokenConverter tcInteger = new TokenConverter(TokenConverter.INTEGER);
        TokenConverter tcCustom = new TokenConverter(42);

        assertEquals(TokenConverter.IDENTITY, tcIdentity.getType());
        assertEquals(TokenConverter.INTEGER, tcInteger.getType());
        assertEquals(42, tcCustom.getType());
    }

    @Test
    public void testSetAndGetType() {
        TokenConverter tc = new TokenConverter(TokenConverter.IDENTITY);
        assertEquals(TokenConverter.IDENTITY, tc.getType());

        tc.setType(TokenConverter.INTEGER);
        assertEquals(TokenConverter.INTEGER, tc.getType());

        tc.setType(-5);
        assertEquals(-5, tc.getType());
    }

    @Test
    public void testSetAndGetNext() {
        TokenConverter first = new TokenConverter(TokenConverter.IDENTITY);
        TokenConverter second = new TokenConverter(TokenConverter.INTEGER);
        TokenConverter third = new TokenConverter(TokenConverter.DATE);

        // initially next should be null
        assertNull(first.getNext());

        // link first -> second
        first.setNext(second);
        assertSame(second, first.getNext());

        // link second -> third
        second.setNext(third);
        assertSame(third, second.getNext());

        // ensure the chain is intact
        assertSame(third, first.getNext().getNext());
    }

    @Test
    public void testSetNextToNull() {
        TokenConverter tc = new TokenConverter(TokenConverter.IDENTITY);
        TokenConverter next = new TokenConverter(TokenConverter.INTEGER);
        tc.setNext(next);
        assertNotNull(tc.getNext());

        // now remove the link
        tc.setNext(null);
        assertNull(tc.getNext());
    }

    @Test
    public void testSelfReferenceDoesNotCauseInfiniteLoopInGetter() {
        TokenConverter tc = new TokenConverter(TokenConverter.IDENTITY);
        tc.setNext(tc); // self‑reference

        // getNext should simply return the same instance without recursion
        assertSame(tc, tc.getNext());
    }

    @Test
    public void testMultipleInstancesIndependence() {
        TokenConverter a = new TokenConverter(TokenConverter.IDENTITY);
        TokenConverter b = new TokenConverter(TokenConverter.INTEGER);
        TokenConverter c = new TokenConverter(TokenConverter.DATE);

        a.setNext(b);
        b.setNext(c);

        // Change type of b and ensure it does not affect a or c
        b.setType(99);
        assertEquals(TokenConverter.IDENTITY, a.getType());
        assertEquals(99, b.getType());
        assertEquals(TokenConverter.DATE, c.getType());

        // Break the chain at b and verify a's next becomes null, c remains unchanged
        a.setNext(null);
        assertNull(a.getNext());
        assertSame(c, b.getNext());
    }

    @Test
    public void testChainModificationDoesNotAffectPreviousLinks() {
        TokenConverter first = new TokenConverter(TokenConverter.IDENTITY);
        TokenConverter second = new TokenConverter(TokenConverter.INTEGER);
        TokenConverter third = new TokenConverter(TokenConverter.DATE);

        first.setNext(second);
        second.setNext(third);

        // Insert a new node between first and second
        TokenConverter middle = new TokenConverter(7);
        first.setNext(middle);
        middle.setNext(second);

        // Verify the new ordering
        assertSame(middle, first.getNext());
        assertSame(second, middle.getNext());
        assertSame(third, second.getNext());
    }
}
