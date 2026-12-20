package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link TokenConverter}.
 *
 * <p>Because {@link TokenConverter} has a {@code protected} constructor,
 * the tests create a minimal concrete subclass {@code DummyTokenConverter}
 * inside the test class.  This allows us to instantiate objects without
 * relying on any external library code or mocking frameworks.</p>
 *
 * <p>The suite covers:</p>
 * <ul>
 *   <li>Construction and initial {@code type} value.</li>
 *   <li>Getter / setter for {@code type} – including typical values,
 *       edge values and arbitrary integers.</li>
 *   <li>Getter / setter for {@code next} – including {@code null},
 *       chaining multiple converters, and overwriting the link.</li>
 *   <li>Verification of the internal “chain” behaviour by walking the
 *       linked list.</li>
 * </ul>
 */
public class TokenConverterTest {

    /**
     * Simple concrete implementation used only for testing.  No extra
     * behaviour is added – we merely expose the protected constructor.
     */
    private static class DummyTokenConverter extends TokenConverter {
        DummyTokenConverter(int type) {
            super(type);
        }
    }

    // -----------------------------------------------------------------
    //  Tests for constructor & getType()
    // -----------------------------------------------------------------

    @Test
    public void constructorShouldInitializeType() {
        DummyTokenConverter tc = new DummyTokenConverter(TokenConverter.IDENTITY);
        assertEquals("Type should be the value passed to the constructor",
                TokenConverter.IDENTITY, tc.getType());
    }

    // -----------------------------------------------------------------
    //  Tests for setType() / getType()
    // -----------------------------------------------------------------

    @Test
    public void setTypeShouldUpdateTypeToIdentity() {
        DummyTokenConverter tc = new DummyTokenConverter(TokenConverter.INTEGER);
        tc.setType(TokenConverter.IDENTITY);
        assertEquals(TokenConverter.IDENTITY, tc.getType());
    }

    @Test
    public void setTypeShouldAcceptIntegerConstant() {
        DummyTokenConverter tc = new DummyTokenConverter(TokenConverter.IDENTITY);
        tc.setType(TokenConverter.INTEGER);
        assertEquals(TokenConverter.INTEGER, tc.getType());
    }

    @Test
    public void setTypeShouldAcceptDateConstantEvenIfDuplicate() {
        DummyTokenConverter tc = new DummyTokenConverter(TokenConverter.IDENTITY);
        tc.setType(TokenConverter.DATE);
        // DATE is defined with the same value as INTEGER (1) – the getter
        // simply returns the stored int, so we expect 1.
        assertEquals(TokenConverter.DATE, tc.getType());
        assertEquals(1, tc.getType());
    }

    @Test
    public void setTypeShouldAllowArbitraryIntegerValues() {
        DummyTokenConverter tc = new DummyTokenConverter(0);
        int arbitrary = 42;
        tc.setType(arbitrary);
        assertEquals(arbitrary, tc.getType());
    }

    // -----------------------------------------------------------------
    //  Tests for setNext() / getNext()
    // -----------------------------------------------------------------

    @Test
    public void setNextShouldLinkAnotherConverter() {
        DummyTokenConverter first = new DummyTokenConverter(TokenConverter.IDENTITY);
        DummyTokenConverter second = new DummyTokenConverter(TokenConverter.INTEGER);
        first.setNext(second);
        assertSame("getNext should return the exact instance set via setNext",
                second, first.getNext());
    }

    @Test
    public void setNextShouldAcceptNull() {
        DummyTokenConverter tc = new DummyTokenConverter(TokenConverter.IDENTITY);
        tc.setNext(null);
        assertNull("getNext should return null after setting null", tc.getNext());
    }

    @Test
    public void chainingMultipleConvertersShouldPreserveOrder() {
        DummyTokenConverter a = new DummyTokenConverter(TokenConverter.IDENTITY);
        DummyTokenConverter b = new DummyTokenConverter(TokenConverter.INTEGER);
        DummyTokenConverter c = new DummyTokenConverter(TokenConverter.DATE);

        a.setNext(b);
        b.setNext(c);

        // Walk the chain and collect types
        TokenConverter current = a;
        int[] expectedTypes = {
                TokenConverter.IDENTITY,
                TokenConverter.INTEGER,
                TokenConverter.DATE
        };
        int index = 0;
        while (current != null) {
            assertEquals("Type at position " + index + " should match", expectedTypes[index], current.getType());
            current = current.getNext();
            index++;
        }
        assertEquals("Chain length should be 3", expectedTypes.length, index);
    }

    @Test
    public void overwritingNextShouldReplacePreviousLink() {
        DummyTokenConverter first = new DummyTokenConverter(TokenConverter.IDENTITY);
        DummyTokenConverter oldNext = new DummyTokenConverter(TokenConverter.INTEGER);
        DummyTokenConverter newNext = new DummyTokenConverter(TokenConverter.DATE);

        first.setNext(oldNext);
        assertSame(oldNext, first.getNext());

        first.setNext(newNext);
        assertSame("The new link should replace the old one", newNext, first.getNext());
        assertNotSame("Old link should no longer be reachable via getNext", oldNext, first.getNext());
    }

    // -----------------------------------------------------------------
    //  Miscellaneous sanity checks
    // -----------------------------------------------------------------

    @Test
    public void tokenConverterInstancesShouldBeIndependent() {
        DummyTokenConverter first = new DummyTokenConverter(TokenConverter.IDENTITY);
        DummyTokenConverter second = new DummyTokenConverter(TokenConverter.INTEGER);

        // Mutate first, ensure second stays unchanged
        first.setType(TokenConverter.DATE);
        first.setNext(second);

        assertEquals(TokenConverter.DATE, first.getType());
        assertEquals(TokenConverter.INTEGER, second.getType());
        assertSame(second, first.getNext());
    }

    @Test
    public void getNextOnTailShouldReturnNull() {
        DummyTokenConverter tail = new DummyTokenConverter(TokenConverter.INTEGER);
        assertNull("Tail of a chain (or a solitary instance) should return null for getNext()", tail.getNext());
    }
}
