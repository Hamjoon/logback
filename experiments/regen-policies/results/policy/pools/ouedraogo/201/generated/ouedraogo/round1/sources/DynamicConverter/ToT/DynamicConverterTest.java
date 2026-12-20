package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class DynamicConverterTest {

    /** 
     * Minimal concrete implementation of the abstract {@link DynamicConverter}
     * so that we can instantiate it in the tests.
     */
    private static class TestDynamicConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            // Simple deterministic conversion – the actual value is not important for the tests.
            return event == null ? "null" : event.toString();
        }
    }

    /** Helper to create a fresh instance for each test. */
    private TestDynamicConverter newConverter() {
        return new TestDynamicConverter();
    }

    /* -----------------------------------------------------------
     *  Life‑cycle tests (start / stop / isStarted)
     * ----------------------------------------------------------- */

    @Test
    public void start_setsStartedTrue_andIsStartedReturnsTrue() {
        TestDynamicConverter c = newConverter();
        assertFalse("Initially not started", c.isStarted());
        c.start();
        assertTrue("After start() should be started", c.isStarted());
    }

    @Test
    public void stop_resetsStartedToFalse_andIsStartedReturnsFalse() {
        TestDynamicConverter c = newConverter();
        c.start();                     // put it into the started state first
        assertTrue(c.isStarted());
        c.stop();
        assertFalse("After stop() should not be started", c.isStarted());
    }

    /* -----------------------------------------------------------
     *  Option list handling
     * ----------------------------------------------------------- */

    @Test
    public void getFirstOption_returnsNullWhenOptionListIsNull() {
        TestDynamicConverter c = newConverter();
        c.setOptionList(null);
        assertNull("First option should be null when option list is null", c.getFirstOption());
    }

    @Test
    public void getFirstOption_returnsNullWhenOptionListIsEmpty() {
        TestDynamicConverter c = newConverter();
        c.setOptionList(Collections.emptyList());
        assertNull("First option should be null when option list is empty", c.getFirstOption());
    }

    @Test
    public void getFirstOption_returnsFirstElementWhenListHasElements() {
        TestDynamicConverter c = newConverter();
        List<String> opts = Arrays.asList("first", "second", "third");
        c.setOptionList(opts);
        assertEquals("Should return the first element of the list", "first", c.getFirstOption());
    }

    @Test
    public void getFirstOption_returnsNullIfFirstElementIsExplicitlyNull() {
        TestDynamicConverter c = newConverter();
        List<String> opts = Arrays.asList(null, "second");
        c.setOptionList(opts);
        assertNull("Should return null when the first element itself is null", c.getFirstOption());
    }

    @Test
    public void setOptionList_preservesReferenceAndGetOptionListReflectsChanges() {
        TestDynamicConverter c = newConverter();
        List<String> mutable = new ArrayList<>();
        mutable.add("alpha");
        c.setOptionList(mutable);

        // The getter must return the same list instance
        assertSame("Getter should return the exact list that was set", mutable, c.getOptionList());

        // Modifying the original list should be reflected in the converter
        mutable.add("beta");
        assertEquals("List size should reflect external modification", 2, c.getOptionList().size());
        assertEquals("Second element should be 'beta'", "beta", c.getOptionList().get(1));
    }

    /* -----------------------------------------------------------
     *  ContextAware delegation (null handling & no‑exception guarantee)
     * ----------------------------------------------------------- */

    @Test
    public void setContext_withNull_thenGetContextReturnsNull() {
        TestDynamicConverter c = newConverter();
        c.setContext(null);
        assertNull("getContext() should return null after setting null context", c.getContext());
    }

    @Test
    public void addInfo_addWarn_addError_doNotThrowWhenContextIsNull() {
        TestDynamicConverter c = newConverter();
        // No context has been set – the internal ContextAwareBase should tolerate null.
        c.setContext(null);
        // The following calls are exercised simply to ensure they do not raise exceptions.
        c.addInfo("info message");
        c.addInfo("info with exception", new RuntimeException("test"));
        c.addWarn("warn message");
        c.addWarn("warn with exception", new IllegalStateException("test"));
        c.addError("error message");
        c.addError("error with exception", new NullPointerException("test"));
        // If we reach this line, none of the above threw.
        assertTrue(true);
    }

    @Test
    public void addStatus_doNotThrowWhenStatusIsNull() {
        TestDynamicConverter c = newConverter();
        // Passing null is legal for the delegate; we only verify no NPE is thrown.
        c.addStatus(null);
        assertTrue(true);
    }
}
