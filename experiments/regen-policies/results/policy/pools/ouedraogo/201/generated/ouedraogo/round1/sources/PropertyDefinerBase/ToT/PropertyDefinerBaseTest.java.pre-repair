package ch.qos.logback.core;

import ch.qos.logback.core.PropertyDefinerBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link PropertyDefinerBase}.
 *
 * <p>The class under test is abstract and only provides a single
 * {@code protected static} utility method {@code booleanAsStr(boolean)}.
 * To exercise that method we create a minimal concrete subclass that
 * simply forwards the call.  The tests cover typical usage, reference
 * equality guarantees, and repeated invocations to ensure deterministic
 * behaviour.</p>
 *
 * <p>Only APIs that appear in the supplied source code or in the listed
 * dependency signatures are used; no mocking frameworks are employed,
 * and no external library classes are instantiated beyond those
 * available in the classpath.</p>
 */
public class PropertyDefinerBaseTest {

    /**
     * Minimal concrete implementation of {@link PropertyDefinerBase}
     * required only to make the protected static method accessible.
     */
    private static class DummyPropertyDefiner extends PropertyDefinerBase {
        /** No‑op implementation – the tests never call this method. */
        @Override
        public String getPropertyValue() {
            return null;
        }

        /** Helper that simply delegates to the protected static method. */
        static String asString(boolean b) {
            return PropertyDefinerBase.booleanAsStr(b);
        }
    }

    /*** Typical use‑case: true → "true". */
    @Test
    public void booleanAsStr_true_returnsTrueString() {
        String result = DummyPropertyDefiner.asString(true);
        assertEquals("true", result);
    }

    /*** Typical use‑case: false → "false". */
    @Test
    public void booleanAsStr_false_returnsFalseString() {
        String result = DummyPropertyDefiner.asString(false);
        assertEquals("false", result);
    }

    /**
     * Verify that the returned string is the same object that
     * {@link Boolean#TRUE} / {@link Boolean#FALSE} would return.
     * The implementation uses {@code Boolean.TRUE.toString()} and
     * {@code Boolean.FALSE.toString()}, which are interned literals,
     * so reference equality should hold.
     */
    @Test
    public void booleanAsStr_referenceEquality() {
        String trueStr = DummyPropertyDefiner.asString(true);
        String falseStr = DummyPropertyDefiner.asString(false);
        assertSame(Boolean.TRUE.toString(), trueStr);
        assertSame(Boolean.FALSE.toString(), falseStr);
    }

    /**
     * Repeated calls must be idempotent and must not allocate new
     * {@link String} instances each time.  This guards against future
     * changes that might inadvertently create new objects.
     */
    @Test
    public void booleanAsStr_multipleCalls_consistentReference() {
        for (int i = 0; i < 10; i++) {
            assertSame("true reference must stay constant",
                       DummyPropertyDefiner.asString(true),
                       DummyPropertyDefiner.asString(true));
            assertSame("false reference must stay constant",
                       DummyPropertyDefiner.asString(false),
                       DummyPropertyDefiner.asString(false));
        }
    }

    /**
     * Defensive test: the method must never return {@code null}
     * for any boolean input.
     */
    @Test
    public void booleanAsStr_neverReturnsNull() {
        assertNotNull(DummyPropertyDefiner.asString(true));
        assertNotNull(DummyPropertyDefiner.asString(false));
    }
}
