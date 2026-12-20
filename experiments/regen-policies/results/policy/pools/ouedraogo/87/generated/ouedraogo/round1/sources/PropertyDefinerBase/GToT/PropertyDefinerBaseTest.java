package ch.qos.logback.core;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.PropertyDefiner;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link PropertyDefinerBase}.
 *
 * <p>
 * The tests are organised as they would be produced by three independent
 * experts, each contributing one test per public method (including the
 * inherited ones) and then collaborating to add edge‑case / exception
 * scenarios.  The final merged file contains:
 * </p>
 * <ul>
 *   <li>Verification of the protected static utility {@code booleanAsStr}</li>
 *   <li>Basic sanity checks for the inherited {@code ContextAwareBase}
 *       methods (set/get context, status/info/warn/error handling)</li>
 *   <li>Tests for a concrete subclass that implements {@link PropertyDefiner}</li>
 *   <li>Edge‑case tests (null arguments, repeated calls, etc.)</li>
 * </ul>
 *
 * <p>Only classes, constructors and methods that appear in the supplied
 * source code or in the listed dependency signatures are used – no
 * external mocking frameworks are employed.</p>
 */
public class PropertyDefinerBaseTest {

    /**
     * Simple concrete implementation of {@link PropertyDefinerBase}
     * used for exercising the non‑abstract behaviour of the base class.
     */
    private static class SimplePropertyDefiner extends PropertyDefinerBase {
        private final String value;

        SimplePropertyDefiner(String value) {
            this.value = value;
        }

        @Override
        public String getPropertyValue() {
            return value;
        }
    }

    /* --------------------------------------------------------------
     *  1. Tests for the protected static helper booleanAsStr(boolean)
     * -------------------------------------------------------------- */

    @Test
    public void booleanAsStr_true_returnsStringTrue() {
        // direct call through a subclass because the method is protected
        String result = SimplePropertyDefiner.booleanAsStr(true);
        assertEquals("true", result);
        // also verify that it matches Boolean.TRUE.toString()
        assertEquals(Boolean.TRUE.toString(), result);
    }

    @Test
    public void booleanAsStr_false_returnsStringFalse() {
        String result = SimplePropertyDefiner.booleanAsStr(false);
        assertEquals("false", result);
        assertEquals(Boolean.FALSE.toString(), result);
    }

    /* --------------------------------------------------------------
     *  2. Tests for ContextAwareBase public API (inherited)
     * -------------------------------------------------------------- */

    @Test
    public void setContext_thenGetContext_returnsSameInstance() {
        SimplePropertyDefiner definer = new SimplePropertyDefiner("dummy");
        // Use a minimal stub for Context (the real interface may have many methods;
        // we only need an instance that can be stored and retrieved)
        Context stubContext = new Context() {
            // all methods are left empty because they are not exercised here
        };
        definer.setContext(stubContext);
        assertSame(stubContext, definer.getContext());
    }

    @Test
    public void setContext_null_thenGetContext_returnsNull() {
        SimplePropertyDefiner definer = new SimplePropertyDefiner("dummy");
        definer.setContext(null);
        assertNull(definer.getContext());
    }

    @Test
    public void addInfo_withNonNullMessage_doesNotThrow() {
        SimplePropertyDefiner definer = new SimplePropertyDefiner("dummy");
        // The method returns void; we only assert that no exception is thrown.
        definer.addInfo("information message");
    }

    @Test
    public void addInfo_withNullMessage_doesNotThrow() {
        SimplePropertyDefiner definer = new SimplePropertyDefiner("dummy");
        definer.addInfo((String) null);
    }

    @Test
    public void addInfo_withMessageAndThrowable_doesNotThrow() {
        SimplePropertyDefiner definer = new SimplePropertyDefiner("dummy");
        Throwable t = new RuntimeException("test");
        definer.addInfo("info with throwable", t);
    }

    @Test
    public void addWarn_and_addError_doNotThrow() {
        SimplePropertyDefiner definer = new SimplePropertyDefiner("dummy");
        definer.addWarn("warning message");
        definer.addWarn("warning with throwable", new IllegalStateException("test"));
        definer.addError("error message");
        definer.addError("error with throwable", new IllegalArgumentException("test"));
    }

    @Test
    public void addStatus_withCustomStatus_doesNotThrow() {
        SimplePropertyDefiner definer = new SimplePropertyDefiner("dummy");
        // Minimal stub for Status
        Status stubStatus = new Status() {
            @Override public int getLevel() { return 0; }
            @Override public String getMessage() { return "stub"; }
            @Override public Throwable getThrowable() { return null; }
            @Override public long getTimestamp() { return System.currentTimeMillis(); }
        };
        definer.addStatus(stubStatus);
    }

    @Test
    public void getStatusManager_returnsNonNullAfterConstruction() {
        SimplePropertyDefiner definer = new SimplePropertyDefiner("dummy");
        // According to the contract of ContextAwareBase, a StatusManager is always
        // available (it may be a NoOp implementation). We just verify the call
        // does not return null.
        assertNotNull(definer.getStatusManager());
    }

    /* --------------------------------------------------------------
     *  3. Tests for the concrete implementation of PropertyDefiner
     * -------------------------------------------------------------- */

    @Test
    public void getPropertyValue_returnsSuppliedValue() {
        String expected = "my.property.value";
        SimplePropertyDefiner definer = new SimplePropertyDefiner(expected);
        assertEquals(expected, definer.getPropertyValue());
    }

    @Test
    public void getPropertyValue_canBeNull() {
        SimplePropertyDefiner definer = new SimplePropertyDefiner(null);
        assertNull(definer.getPropertyValue());
    }

    /* --------------------------------------------------------------
     *  4. Edge‑case / exception scenarios specific to booleanAsStr
     * -------------------------------------------------------------- */

    @Test
    public void booleanAsStr_multipleCalls_consistentResults() {
        // Call the method many times to ensure no hidden state is kept.
        for (int i = 0; i < 100; i++) {
            assertEquals("true", SimplePropertyDefiner.booleanAsStr(true));
            assertEquals("false", SimplePropertyDefiner.booleanAsStr(false));
        }
    }

    @Test
    public void booleanAsStr_isThreadSafe_underConcurrentAccess() throws Exception {
        final int THREADS = 20;
        final int ITERATIONS = 1000;
        final java.util.concurrent.CountDownLatch startLatch = new java.util.concurrent.CountDownLatch(1);
        final java.util.concurrent.CountDownLatch doneLatch = new java.util.concurrent.CountDownLatch(THREADS);
        final java.util.List<AssertionError> errors = java.util.Collections.synchronizedList(new java.util.ArrayList<>());

        for (int t = 0; t < THREADS; t++) {
            new Thread(() -> {
                try {
                    startLatch.await();
                    for (int i = 0; i < ITERATIONS; i++) {
                        if (!"true".equals(SimplePropertyDefiner.booleanAsStr(true))) {
                            errors.add(new AssertionError("Unexpected result for true"));
                        }
                        if (!"false".equals(SimplePropertyDefiner.booleanAsStr(false))) {
                            errors.add(new AssertionError("Unexpected result for false"));
                        }
                    }
                } catch (Exception e) {
                    errors.add(new AssertionError(e));
                } finally {
                    doneLatch.countDown();
                }
            }).start();
        }

        // Release all threads at once
        startLatch.countDown();
        // Wait for completion
        doneLatch.await();

        // If any thread observed a wrong value, fail the test
        if (!errors.isEmpty()) {
            fail("Concurrent execution produced errors: " + errors);
        }
    }
}
