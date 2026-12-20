package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TokenConverterTest {

    /**
     * Simple concrete subclass that exposes a public constructor so we can
     * instantiate {@link TokenConverter} (its constructor is protected).
     */
    private static class ConcreteTokenConverter extends TokenConverter {
        public ConcreteTokenConverter(int type) {
            super(type);
        }
    }

    /**
     * Verify the initial state of a newly created TokenConverter:
     * - {@code next} should be {@code null}
     * - {@code type} should be the value supplied to the constructor
     */
    @Test
    public void testInitialState() {
        ConcreteTokenConverter tc = new ConcreteTokenConverter(TokenConverter.IDENTITY);
        assertThat(tc.getNext(), is(nullValue()));
        assertEquals(TokenConverter.IDENTITY, tc.getType());
    }

    /**
     * Basic functionality test for {@code setNext} / {@code getNext}.
     * Checks that the reference is stored correctly and that assigning {@code null}
     * works without throwing an exception.
     */
    @Test
    public void testSetAndGetNext() {
        ConcreteTokenConverter first = new ConcreteTokenConverter(TokenConverter.INTEGER);
        ConcreteTokenConverter second = new ConcreteTokenConverter(TokenConverter.DATE);

        // set a non‑null next token
        first.setNext(second);
        assertThat(first.getNext(), is(sameInstance(second)));

        // replace with another token
        ConcreteTokenConverter third = new ConcreteTokenConverter(TokenConverter.IDENTITY);
        first.setNext(third);
        assertThat(first.getNext(), is(sameInstance(third)));

        // finally set to null – should simply clear the reference
        first.setNext(null);
        assertThat(first.getNext(), is(nullValue()));
    }

    /**
     * Verify that {@code setNext} can accept the same instance (self‑link) without
     * causing any immediate error. The class does not guard against cycles,
     * so the only expectation is that the reference is stored.
     */
    @Test
    public void testSetNextToSelf() {
        ConcreteTokenConverter tc = new ConcreteTokenConverter(TokenConverter.INTEGER);
        tc.setNext(tc);
        assertThat(tc.getNext(), is(sameInstance(tc)));
    }

    /**
     * Basic functionality test for {@code setType} / {@code getType}.
     * Covers typical values as well as edge integer values.
     */
    @Test
    public void testSetAndGetType() {
        ConcreteTokenConverter tc = new ConcreteTokenConverter(TokenConverter.IDENTITY);

        // normal values
        tc.setType(TokenConverter.INTEGER);
        assertEquals(TokenConverter.INTEGER, tc.getType());

        tc.setType(TokenConverter.DATE);
        assertEquals(TokenConverter.DATE, tc.getType());

        // edge integer values – the class does not validate, so they should be stored verbatim
        tc.setType(-1);
        assertEquals(-1, tc.getType());

        tc.setType(Integer.MAX_VALUE);
        assertEquals(Integer.MAX_VALUE, tc.getType());

        tc.setType(Integer.MIN_VALUE);
        assertEquals(Integer.MIN_VALUE, tc.getType());
    }

    /**
     * Ensure that the static constants are defined as expected.
     * This is not a behavior test of the instance but guards against accidental
     * changes to the public API.
     */
    @Test
    public void testStaticConstants() {
        assertEquals(0, TokenConverter.IDENTITY);
        assertEquals(1, TokenConverter.INTEGER);
        // DATE is intentionally the same as INTEGER in the source
        assertEquals(TokenConverter.INTEGER, TokenConverter.DATE);
    }
}
