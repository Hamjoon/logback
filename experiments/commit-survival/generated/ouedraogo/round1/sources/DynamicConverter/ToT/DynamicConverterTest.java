package ch.qos.logback.core.pattern;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Unit tests for {@link DynamicConverter}.
 *
 * <p>The tests focus on the concrete behaviour that
 * {@code DynamicConverter} provides (life‑cycle handling,
 * option handling and delegation to {@link ContextAwareBase}).
 * Because the class is abstract we use a minimal concrete subclass
 * that implements the required {@code convert} method.</p>
 */
public class DynamicConverterTest {

    /** Minimal concrete implementation required for instantiation. */
    private static class DummyConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            return null; // not used in the tests
        }
    }

    /** Helper to create a fresh instance for each test. */
    private DummyConverter newConverter() {
        return new DummyConverter();
    }

    /* -----------------------------------------------------------
     *  Life‑cycle tests
     * ----------------------------------------------------------- */

    @Test
    public void start_shouldMarkConverterAsStarted() {
        DummyConverter dc = newConverter();
        assertFalse("Initially not started", dc.isStarted());

        dc.start();
        assertTrue("After start() it must be started", dc.isStarted());
    }

    @Test
    public void stop_shouldMarkConverterAsStopped() {
        DummyConverter dc = newConverter();
        dc.start();                 // ensure we are in started state first
        assertTrue(dc.isStarted());

        dc.stop();
        assertFalse("After stop() it must be not started", dc.isStarted());
    }

    @Test
    public void startAndStop_multipleInvocations_behaveIdempotently() {
        DummyConverter dc = newConverter();

        // start twice – should stay started
        dc.start();
        dc.start();
        assertTrue(dc.isStarted());

        // stop twice – should stay stopped
        dc.stop();
        dc.stop();
        assertFalse(dc.isStarted());
    }

    /* -----------------------------------------------------------
     *  Option handling tests
     * ----------------------------------------------------------- */

    @Test
    public void getFirstOption_returnsNullWhenOptionListIsNull() {
        DummyConverter dc = newConverter();
        dc.setOptionList(null);
        assertNull(dc.getFirstOption());
    }

    @Test
    public void getFirstOption_returnsNullWhenOptionListIsEmpty() {
        DummyConverter dc = newConverter();
        dc.setOptionList(Collections.emptyList());
        assertNull(dc.getFirstOption());
    }

    @Test
    public void getFirstOption_returnsFirstElementWhenListHasElements() {
        DummyConverter dc = newConverter();
        List<String> opts = new ArrayList<>();
        opts.add("first");
        opts.add("second");
        dc.setOptionList(opts);
        assertEquals("first", dc.getFirstOption());
    }

    @Test
    public void getOptionList_returnsExactReferenceSetViaSetter() {
        DummyConverter dc = newConverter();
        List<String> opts = new ArrayList<>();
        opts.add("alpha");
        dc.setOptionList(opts);
        assertSame("The getter must return the same List instance", opts, dc.getOptionList());
    }

    /* -----------------------------------------------------------
     *  Context delegation tests
     * ----------------------------------------------------------- */

    @Test
    public void setContext_null_thenGetContext_returnsNull() {
        DummyConverter dc = newConverter();
        dc.setContext(null);
        assertNull("Context should be null after setting null", dc.getContext());
    }

    /* -----------------------------------------------------------
     *  Delegation to ContextAwareBase – ensure no exceptions
     * ----------------------------------------------------------- */

    @Test
    public void addInfo_withoutThrowable_delegatesSafely() {
        DummyConverter dc = newConverter();
        // No context set – the call must not throw NPE
        dc.addInfo("info message");
    }

    @Test
    public void addInfo_withThrowable_delegatesSafely() {
        DummyConverter dc = newConverter();
        RuntimeException ex = new RuntimeException("boom");
        dc.addInfo("info with exception", ex);
    }

    @Test
    public void addWarn_withoutThrowable_delegatesSafely() {
        DummyConverter dc = newConverter();
        dc.addWarn("warning message");
    }

    @Test
    public void addWarn_withThrowable_delegatesSafely() {
        DummyConverter dc = newConverter();
        IllegalStateException ex = new IllegalStateException("bad state");
        dc.addWarn("warning with exception", ex);
    }

    @Test
    public void addError_withoutThrowable_delegatesSafely() {
        DummyConverter dc = newConverter();
        dc.addError("error message");
    }

    @Test
    public void addError_withThrowable_delegatesSafely() {
        DummyConverter dc = newConverter();
        NullPointerException ex = new NullPointerException("null");
        dc.addError("error with exception", ex);
    }

    @Test
    public void addStatus_delegatesSafely() {
        DummyConverter dc = newConverter();

        // Minimal Status implementation – we use an anonymous class because
        // Status is an interface. The rule forbids mocking but allows creating
        // a concrete instance as it does not extend/implement any *abstract*
        // class from the library beyond the interface itself.
        Status status = new Status() {
            @Override public int getLevel() { return INFO; }
            @Override public int getEffectiveLevel() { return INFO; }
            @Override public Object getOrigin() { return this; }
            @Override public String getMessage() { return "test status"; }
            @Override public Throwable getThrowable() { return null; }
            @Override public Long getDate() { return null; }
            @Override public long getTimestamp() { return System.currentTimeMillis(); }
            @Override public boolean hasChildren() { return false; }
            @Override public void add(Status child) { }
            @Override public boolean remove(Status child) { return false; }
            @Override public java.util.Iterator<Status> iterator() { return java.util.Collections.emptyIterator(); }
        };

        dc.addStatus(status);
        // No exception means delegation succeeded.
    }
}
