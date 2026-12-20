package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.Status;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class DynamicConverterTest {

    /**
     * Minimal concrete implementation of {@link DynamicConverter}
     * required for instantiating the abstract class.
     */
    private static class TestDynamicConverter extends DynamicConverter<String> {
        @Override
        public String convert(String event) {
            // simple pass‑through conversion – not the focus of these tests
            return event;
        }
    }

    /** --------------------------------------------------------------------
     *  Public methods of DynamicConverter (extracted)
     *  --------------------------------------------------------------------
     *  void start()
     *  void stop()
     *  boolean isStarted()
     *  void setOptionList(List<String> optionList)
     *  String getFirstOption()
     *  List<String> getOptionList()
     *  void setContext(Context context)
     *  Context getContext()
     *  void addStatus(Status status)
     *  void addInfo(String msg)
     *  void addInfo(String msg, Throwable ex)
     *  void addWarn(String msg)
     *  void addWarn(String msg, Throwable ex)
     *  void addError(String msg)
     *  void addError(String msg, Throwable ex)
     * --------------------------------------------------------------------*/

    /** -------------------  Basic lifecycle tests  -------------------- */
    @Test
    public void testStartSetsStartedTrue() {
        TestDynamicConverter conv = new TestDynamicConverter();
        assertFalse("Initially not started", conv.isStarted());
        conv.start();
        assertTrue("After start() should be started", conv.isStarted());
    }

    @Test
    public void testStopSetsStartedFalse() {
        TestDynamicConverter conv = new TestDynamicConverter();
        conv.start();                     // make it started first
        assertTrue(conv.isStarted());
        conv.stop();
        assertFalse("After stop() should not be started", conv.isStarted());
    }

    @Test
    public void testStartStopIdempotent() {
        TestDynamicConverter conv = new TestDynamicConverter();
        conv.start();
        conv.start();                     // second start – should stay true
        assertTrue(conv.isStarted());

        conv.stop();
        conv.stop();                      // second stop – should stay false
        assertFalse(conv.isStarted());
    }

    /** -------------------  Option list handling tests  -------------------- */
    @Test
    public void testGetFirstOptionWithNullList() {
        TestDynamicConverter conv = new TestDynamicConverter();
        conv.setOptionList(null);
        assertNull("First option should be null when option list is null", conv.getFirstOption());
    }

    @Test
    public void testGetFirstOptionWithEmptyList() {
        TestDynamicConverter conv = new TestDynamicConverter();
        conv.setOptionList(Collections.emptyList());
        assertNull("First option should be null when option list is empty", conv.getFirstOption());
    }

    @Test
    public void testGetFirstOptionWithSingleElement() {
        TestDynamicConverter conv = new TestDynamicConverter();
        List<String> opts = new ArrayList<>();
        opts.add("first");
        conv.setOptionList(opts);
        assertEquals("first", conv.getFirstOption());
    }

    @Test
    public void testGetFirstOptionWithMultipleElements() {
        TestDynamicConverter conv = new TestDynamicConverter();
        List<String> opts = new ArrayList<>();
        opts.add("alpha");
        opts.add("beta");
        conv.setOptionList(opts);
        assertEquals("alpha", conv.getFirstOption());
    }

    @Test
    public void testGetFirstOptionWhenFirstElementIsNull() {
        TestDynamicConverter conv = new TestDynamicConverter();
        List<String> opts = new ArrayList<>();
        opts.add(null);
        opts.add("not-null");
        conv.setOptionList(opts);
        assertNull("Should return null if the first element itself is null", conv.getFirstOption());
    }

    @Test
    public void testGetOptionListReturnsSameReference() {
        TestDynamicConverter conv = new TestDynamicConverter();
        List<String> opts = new ArrayList<>();
        opts.add("one");
        conv.setOptionList(opts);
        assertSame("getOptionList should return the exact list instance supplied", opts, conv.getOptionList());
    }

    @Test
    public void testOptionListIsLiveReference() {
        TestDynamicConverter conv = new TestDynamicConverter();
        List<String> opts = new ArrayList<>();
        opts.add("initial");
        conv.setOptionList(opts);

        // mutate the original list after it has been set
        opts.add("addedLater");
        List<String> retrieved = conv.getOptionList();
        assertEquals(2, retrieved.size());
        assertEquals("addedLater", retrieved.get(1));
    }

    /** -------------------  Context handling tests  -------------------- */
    @Test
    public void testSetAndGetContextWithNull() {
        TestDynamicConverter conv = new TestDynamicConverter();
        conv.setContext(null);
        assertNull("getContext should return null when null context is set", conv.getContext());
    }

    /** -------------------  Status / Info / Warn / Error delegation tests  -------------------- */
    @Test
    public void testAddInfoDoesNotThrow() {
        TestDynamicConverter conv = new TestDynamicConverter();
        conv.addInfo("simple info");
        // no exception expected
    }

    @Test
    public void testAddInfoWithThrowableDoesNotThrow() {
        TestDynamicConverter conv = new TestDynamicConverter();
        conv.addInfo("info with exception", new RuntimeException("test"));
        // no exception expected
    }

    @Test
    public void testAddWarnDoesNotThrow() {
        TestDynamicConverter conv = new TestDynamicConverter();
        conv.addWarn("simple warn");
        // no exception expected
    }

    @Test
    public void testAddWarnWithThrowableDoesNotThrow() {
        TestDynamicConverter conv = new TestDynamicConverter();
        conv.addWarn("warn with exception", new IllegalStateException("test"));
        // no exception expected
    }

    @Test
    public void testAddErrorDoesNotThrow() {
        TestDynamicConverter conv = new TestDynamicConverter();
        conv.addError("simple error");
        // no exception expected
    }

    @Test
    public void testAddErrorWithThrowableDoesNotThrow() {
        TestDynamicConverter conv = new TestDynamicConverter();
        conv.addError("error with exception", new Exception("test"));
        // no exception expected
    }

    @Test
    public void testAddStatusDoesNotThrow() {
        TestDynamicConverter conv = new TestDynamicConverter();
        // Using an anonymous Status implementation sufficient for the test
        Status status = new Status() {
            @Override public int getLevel() { return 0; }
            @Override public int getEffectiveLevel() { return 0; }
            @Override public Object getOrigin() { return null; }
            @Override public String getMessage() { return "test status"; }
            @Override public Throwable getThrowable() { return null; }
            @Override public Long getDate() { return null; }
            @Override public long getTimestamp() { return System.currentTimeMillis(); }
            @Override public boolean hasChildren() { return false; }
            @Override public void add(Status child) {}
            @Override public boolean remove(Status child) { return false; }
            @Override public java.util.Iterator<Status> iterator() { return Collections.emptyIterator(); }
        };
        conv.addStatus(status);
        // No exception expected; behavior delegated to ContextAwareBase
    }
}
