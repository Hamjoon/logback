package ch.qos.logback.core.rolling.helper;

// ---------------------------------------------------------------------------
//  JUnit 4 test suite for {@link TokenConverter}
// ---------------------------------------------------------------------------

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TokenConverterTest {

    /**
     * Simple concrete implementation of the protected {@link TokenConverter}
     * constructor.  The class under test does not contain any abstract behaviour,
     * so a minimal subclass is enough to instantiate objects for the tests.
     */
    private static final class ConcreteTokenConverter extends TokenConverter {
        ConcreteTokenConverter(int t) {
            super(t);
        }
    }

    // -----------------------------------------------------------------------
    //  Expert A – tests related to the constructor and the {@code type} field
    // -----------------------------------------------------------------------

    /**
     * Verify that the protected constructor correctly stores the supplied type.
     * The test also checks that the default value of {@code next} is {@code null}.
     */
    @Test
    public void expertA_constructorInitialisesTypeAndNext() {
        // typical use case: a known constant
        ConcreteTokenConverter converter = new ConcreteTokenConverter(TokenConverter.IDENTITY);
        assertEquals("type must be set by constructor", TokenConverter.IDENTITY, converter.getType());
        assertNull("next must be null after construction", converter.getNext());

        // edge case: using an arbitrary (even negative) integer as type
        ConcreteTokenConverter weird = new ConcreteTokenConverter(-42);
        assertEquals("type can be any integer", -42, weird.getType());
    }

    // -----------------------------------------------------------------------
    //  Expert B – tests for {@code getNext()} / {@code setNext()}
    // -----------------------------------------------------------------------

    /**
     * Ensure that the getter and setter for the {@code next} reference work as
     * expected, also covering null handling and chaining of multiple converters.
     */
    @Test
    public void expertB_setAndGetNextHandlesNullAndChaining() {
        ConcreteTokenConverter head = new ConcreteTokenConverter(TokenConverter.INTEGER);
        ConcreteTokenConverter middle = new ConcreteTokenConverter(TokenConverter.DATE);
        ConcreteTokenConverter tail = new ConcreteTokenConverter(TokenConverter.IDENTITY);

        // link head -> middle -> tail
        head.setNext(middle);
        middle.setNext(tail);

        // verify the chain
        assertSame("head.next should be middle", middle, head.getNext());
        assertSame("middle.next should be tail", tail, middle.getNext());
        assertNull("tail.next should be null", tail.getNext());

        // break the chain by setting a null reference
        middle.setNext(null);
        assertNull("middle.next should be null after reset", middle.getNext());
    }

    // -----------------------------------------------------------------------
    //  Expert C – tests for {@code getType()} / {@code setType()}
    // -----------------------------------------------------------------------

    /**
     * Test that the type accessor and mutator work correctly, including
     * overwriting the existing type with a new value.
     */
    @Test
    public void expertC_setAndGetTypeUpdatesValue() {
        ConcreteTokenConverter converter = new ConcreteTokenConverter(TokenConverter.INTEGER);
        assertEquals("initial type must be INTEGER", TokenConverter.INTEGER, converter.getType());

        // change to a different constant
        converter.setType(TokenConverter.IDENTITY);
        assertEquals("type should be updated to IDENTITY", TokenConverter.IDENTITY, converter.getType());

        // edge case: set to an arbitrary value (e.g., 999)
        converter.setType(999);
        assertEquals("type should accept any int value", 999, converter.getType());
    }

    // -----------------------------------------------------------------------
    //  Additional sanity checks for the public static constants
    // -----------------------------------------------------------------------

    /**
     * Although the constants are simple ints, we verify their declared values
     * to guard against accidental modifications in the source.
     */
    @Test
    public void constants_haveExpectedValues() {
        assertThat("IDENTITY should be 0", TokenConverter.IDENTITY, is(0));
        // NOTE: INTEGER and DATE intentionally share the same value (1)
        assertThat("INTEGER should be 1", TokenConverter.INTEGER, is(1));
        assertThat("DATE should also be 1", TokenConverter.DATE, is(1));
    }

    /**
     * Demonstrates that the two distinct constant names that share the same value
     * are indeed equal, which may be relevant for client code that relies on the
     * numeric value rather than the symbolic name.
     */
    @Test
    public void integerAndDateConstantsAreEqual() {
        assertEquals("INTEGER and DATE must be equal numeric constants", TokenConverter.INTEGER, TokenConverter.DATE);
    }
}
