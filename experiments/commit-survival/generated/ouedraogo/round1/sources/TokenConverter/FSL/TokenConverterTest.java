package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TokenConverterTest {

    @Test
    public void testStaticConstants() {
        // Verify that the symbolic constants have the expected values
        assertThat(TokenConverter.IDENTITY, is(0));
        assertThat(TokenConverter.INTEGER, is(1));
        // DATE is deliberately defined with the same value as INTEGER
        assertThat(TokenConverter.DATE, is(TokenConverter.INTEGER));
    }

    @Test
    public void testConstructorSetsInitialType() {
        TokenConverter tcIdentity = new TokenConverter(TokenConverter.IDENTITY);
        TokenConverter tcInteger = new TokenConverter(TokenConverter.INTEGER);
        TokenConverter tcDate = new TokenConverter(TokenConverter.DATE);

        assertEquals(TokenConverter.IDENTITY, tcIdentity.getType());
        assertEquals(TokenConverter.INTEGER, tcInteger.getType());
        // DATE shares the same numeric value as INTEGER
        assertEquals(TokenConverter.INTEGER, tcDate.getType());
    }

    @Test
    public void testSetAndGetType() {
        TokenConverter tc = new TokenConverter(TokenConverter.IDENTITY);
        // change to INTEGER
        tc.setType(TokenConverter.INTEGER);
        assertEquals(TokenConverter.INTEGER, tc.getType());

        // change to DATE (same numeric value as INTEGER)
        tc.setType(TokenConverter.DATE);
        assertEquals(TokenConverter.DATE, tc.getType());

        // change to a custom value
        int custom = 42;
        tc.setType(custom);
        assertEquals(custom, tc.getType());
    }

    @Test
    public void testNextLinkageSingleLevel() {
        TokenConverter first = new TokenConverter(TokenConverter.IDENTITY);
        TokenConverter second = new TokenConverter(TokenConverter.INTEGER);

        // initially no next
        assertNull(first.getNext());

        // link first -> second
        first.setNext(second);
        assertSame(second, first.getNext());

        // second's next should still be null
        assertNull(second.getNext());
    }

    @Test
    public void testNextLinkageMultipleLevels() {
        TokenConverter a = new TokenConverter(TokenConverter.IDENTITY);
        TokenConverter b = new TokenConverter(TokenConverter.INTEGER);
        TokenConverter c = new TokenConverter(TokenConverter.DATE);

        // Build chain a -> b -> c
        a.setNext(b);
        b.setNext(c);

        assertSame(b, a.getNext());
        assertSame(c, b.getNext());
        assertNull(c.getNext());

        // Verify transitive navigation manually
        assertSame(c, a.getNext().getNext());
    }

    @Test
    public void testSetNextToNull() {
        TokenConverter tc = new TokenConverter(TokenConverter.IDENTITY);
        TokenConverter other = new TokenConverter(TokenConverter.INTEGER);
        tc.setNext(other);
        assertNotNull(tc.getNext());

        // Reset to null
        tc.setNext(null);
        assertNull(tc.getNext());
    }

    @Test
    public void testSelfReferenceAsNext() {
        TokenConverter tc = new TokenConverter(TokenConverter.IDENTITY);
        // Setting the next pointer to itself is allowed by the API (no guard)
        tc.setNext(tc);
        assertSame(tc, tc.getNext());

        // Ensure that calling getNext repeatedly still returns the same instance
        assertSame(tc, tc.getNext().getNext().getNext());
    }

    @Test
    public void testChangingTypeDoesNotAffectNextReference() {
        TokenConverter first = new TokenConverter(TokenConverter.IDENTITY);
        TokenConverter second = new TokenConverter(TokenConverter.INTEGER);
        first.setNext(second);

        // Change type of first and second independently
        first.setType(99);
        second.setType(100);

        assertEquals(99, first.getType());
        assertEquals(100, second.getType());

        // The next reference should still be intact
        assertSame(second, first.getNext());
    }

    @Test
    public void testMultipleSetNextCallsOverridePrevious() {
        TokenConverter first = new TokenConverter(TokenConverter.IDENTITY);
        TokenConverter second = new TokenConverter(TokenConverter.INTEGER);
        TokenConverter third = new TokenConverter(TokenConverter.DATE);

        first.setNext(second);
        assertSame(second, first.getNext());

        // Override with third
        first.setNext(third);
        assertSame(third, first.getNext());
    }
}
