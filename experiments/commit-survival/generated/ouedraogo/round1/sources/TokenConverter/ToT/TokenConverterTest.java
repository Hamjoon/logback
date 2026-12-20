package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit4 test suite for {@link TokenConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction with each defined constant.</li>
 *   <li>Getter and setter for {@code type} including typical, edge and unusual values.</li>
 *   <li>Getter and setter for {@code next} including null handling, chaining, and self‑reference.</li>
 *   <li>Behaviour of the static constants (especially the intentional duplicate {@code DATE} value).</li>
 * </ul>
 *
 * No external libraries (apart from JUnit) are used; a simple concrete subclass
 * {@code DummyTokenConverter} is defined inside the test file to access the
 * protected constructor.
 */
public class TokenConverterTest {

    /**
     * Minimal concrete subclass that simply exposes the protected constructor.
     */
    private static class DummyTokenConverter extends TokenConverter {
        DummyTokenConverter(int t) {
            super(t);
        }
    }

    /* --------------------------------------------------------------------- */
    /*  Constructor & getType / setType tests                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void constructor_ShouldInitializeType_WithIdentity() {
        TokenConverter tc = new DummyTokenConverter(TokenConverter.IDENTITY);
        assertEquals("Type should be IDENTITY (0) after construction", TokenConverter.IDENTITY, tc.getType());
    }

    @Test
    public void constructor_ShouldInitializeType_WithInteger() {
        TokenConverter tc = new DummyTokenConverter(TokenConverter.INTEGER);
        assertEquals("Type should be INTEGER (1) after construction", TokenConverter.INTEGER, tc.getType());
    }

    @Test
    public void constructor_ShouldInitializeType_WithDateConstant() {
        // DATE is deliberately the same value as INTEGER.
        TokenConverter tc = new DummyTokenConverter(TokenConverter.DATE);
        assertEquals("Type should be DATE (1) after construction", TokenConverter.DATE, tc.getType());
        // Also verify that INTEGER and DATE are interchangeable.
        assertEquals("INTEGER and DATE constants should be equal", TokenConverter.INTEGER, TokenConverter.DATE);
    }

    @Test
    public void setType_ShouldOverwriteExistingValue() {
        TokenConverter tc = new DummyTokenConverter(TokenConverter.IDENTITY);
        assertEquals(TokenConverter.IDENTITY, tc.getType());

        tc.setType(TokenConverter.INTEGER);
        assertEquals(TokenConverter.INTEGER, tc.getType());

        tc.setType(999); // an arbitrary, unsupported value
        assertEquals(999, tc.getType());
    }

    @Test
    public void setType_NegativeValue_ShouldBeStoredAsIs() {
        TokenConverter tc = new DummyTokenConverter(0);
        tc.setType(-42);
        assertEquals(-42, tc.getType());
    }

    /* --------------------------------------------------------------------- */
    /*  getNext / setNext tests                                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void getNext_ShouldReturnNull_WhenNeverSet() {
        TokenConverter tc = new DummyTokenConverter(TokenConverter.IDENTITY);
        assertNull("Next should be null before any setNext call", tc.getNext());
    }

    @Test
    public void setNext_ShouldStoreAndReturnSameInstance() {
        TokenConverter first = new DummyTokenConverter(TokenConverter.IDENTITY);
        TokenConverter second = new DummyTokenConverter(TokenConverter.INTEGER);

        first.setNext(second);
        assertSame("getNext should return the exact instance that was set", second, first.getNext());
    }

    @Test
    public void setNext_Null_ShouldResetNextToNull() {
        TokenConverter first = new DummyTokenConverter(TokenConverter.IDENTITY);
        TokenConverter second = new DummyTokenConverter(TokenConverter.INTEGER);

        first.setNext(second);
        assertNotNull(first.getNext());

        first.setNext(null);
        assertNull("After setting null, getNext should return null", first.getNext());
    }

    @Test
    public void chainingMultipleConverters_ShouldMaintainOrder() {
        TokenConverter a = new DummyTokenConverter(1);
        TokenConverter b = new DummyTokenConverter(2);
        TokenConverter c = new DummyTokenConverter(3);

        a.setNext(b);
        b.setNext(c);

        assertSame(b, a.getNext());
        assertSame(c, b.getNext());
        assertNull(c.getNext());
    }

    @Test
    public void setNext_SelfReference_ShouldAllowCircularLink() {
        TokenConverter tc = new DummyTokenConverter(TokenConverter.IDENTITY);
        tc.setNext(tc); // create a self‑reference

        assertSame("Self‑reference should be stored correctly", tc, tc.getNext());
        // Traversing once more should still give the same object (no stack overflow)
        assertSame("Second hop should also return the same instance", tc, tc.getNext().getNext());
    }

    /* --------------------------------------------------------------------- */
    /*  Miscellaneous sanity checks                                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void constants_ShouldBeImmutableAndCorrect() {
        assertEquals("IDENTITY constant should be 0", 0, TokenConverter.IDENTITY);
        assertEquals("INTEGER constant should be 1", 1, TokenConverter.INTEGER);
        assertEquals("DATE constant should be 1 (same as INTEGER)", TokenConverter.INTEGER, TokenConverter.DATE);
    }

    @Test
    public void multipleInstances_ShouldBeIndependent() {
        TokenConverter first = new DummyTokenConverter(TokenConverter.IDENTITY);
        TokenConverter second = new DummyTokenConverter(TokenConverter.INTEGER);

        // Change state of first
        first.setType(10);
        first.setNext(second);

        // Verify second remains unaffected by first's mutations
        assertEquals(TokenConverter.INTEGER, second.getType());
        assertNull("Second's next should still be null", second.getNext());

        // Now mutate second and ensure first stays unchanged
        second.setType(20);
        second.setNext(null);
        assertEquals(10, first.getType());
        assertSame(second, first.getNext());
    }
}
