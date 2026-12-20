package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TokenConverterTest {

    /**
     * Simple concrete subclass used only for testing the protected constructor.
     */
    private static class ConcreteTokenConverter extends TokenConverter {
        public ConcreteTokenConverter(int type) {
            super(type);
        }
    }

    /*** 1. Test that the protected constructor correctly initialises the type field ***/
    @Test
    public void testConstructorInitialisesType() {
        ConcreteTokenConverter tcIdentity = new ConcreteTokenConverter(TokenConverter.IDENTITY);
        assertThat(tcIdentity.getType(), is(TokenConverter.IDENTITY));

        ConcreteTokenConverter tcInteger = new ConcreteTokenConverter(TokenConverter.INTEGER);
        assertThat(tcInteger.getType(), is(TokenConverter.INTEGER));

        // DATE constant has the same value as INTEGER; test that it is accepted as well
        ConcreteTokenConverter tcDate = new ConcreteTokenConverter(TokenConverter.DATE);
        assertThat(tcDate.getType(), is(TokenConverter.DATE));
    }

    /*** 2. Test basic getNext / setNext behaviour with a non‑null next token ***/
    @Test
    public void testSetAndGetNext() {
        ConcreteTokenConverter first = new ConcreteTokenConverter(TokenConverter.IDENTITY);
        ConcreteTokenConverter second = new ConcreteTokenConverter(TokenConverter.INTEGER);

        // initially next should be null
        assertNull(first.getNext());

        // set next and verify
        first.setNext(second);
        assertSame(second, first.getNext());
    }

    /*** 3. Test that setNext accepts null (clearing the link) ***/
    @Test
    public void testSetNextToNull() {
        ConcreteTokenConverter first = new ConcreteTokenConverter(TokenConverter.IDENTITY);
        ConcreteTokenConverter second = new ConcreteTokenConverter(TokenConverter.INTEGER);

        first.setNext(second);
        assertNotNull(first.getNext());

        // clear the link
        first.setNext(null);
        assertNull(first.getNext());
    }

    /*** 4. Test circular reference (a token set as its own next) ***/
    @Test
    public void testCircularNextReference() {
        ConcreteTokenConverter token = new ConcreteTokenConverter(TokenConverter.IDENTITY);
        token.setNext(token); // self‑reference
        assertSame(token, token.getNext());
    }

    /*** 5. Test chaining of three tokens and traversing the chain ***/
    @Test
    public void testMultipleChaining() {
        ConcreteTokenConverter first = new ConcreteTokenConverter(TokenConverter.IDENTITY);
        ConcreteTokenConverter second = new ConcreteTokenConverter(TokenConverter.INTEGER);
        ConcreteTokenConverter third = new ConcreteTokenConverter(TokenConverter.DATE);

        first.setNext(second);
        second.setNext(third);

        // verify the chain
        assertSame(second, first.getNext());
        assertSame(third, first.getNext().getNext());
        assertNull(third.getNext());
    }

    /*** 6. Test getType / setType normal usage ***/
    @Test
    public void testGetAndSetType() {
        ConcreteTokenConverter token = new ConcreteTokenConverter(TokenConverter.IDENTITY);
        assertThat(token.getType(), is(TokenConverter.IDENTITY));

        token.setType(TokenConverter.INTEGER);
        assertThat(token.getType(), is(TokenConverter.INTEGER));
    }

    /*** 7. Test setType with edge‑case integer values (negative, zero, large) ***/
    @Test
    public void testSetTypeEdgeValues() {
        ConcreteTokenConverter token = new ConcreteTokenConverter(0);

        // negative value
        token.setType(-1);
        assertThat(token.getType(), is(-1));

        // zero (already used for IDENTITY)
        token.setType(0);
        assertThat(token.getType(), is(0));

        // large positive value
        int large = Integer.MAX_VALUE;
        token.setType(large);
        assertThat(token.getType(), is(large));

        // another large negative value
        int veryNegative = Integer.MIN_VALUE;
        token.setType(veryNegative);
        assertThat(token.getType(), is(veryNegative));
    }
}
