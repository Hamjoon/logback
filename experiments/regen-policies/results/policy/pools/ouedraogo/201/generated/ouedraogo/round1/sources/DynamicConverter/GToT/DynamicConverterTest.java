package ch.qos.logback.core.pattern;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ReentrantLock;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link DynamicConverter}.
 *
 * Because {@code DynamicConverter} is abstract we use a minimal concrete
 * implementation (TestDynamicConverter) that simply returns a constant string
 * from {@code convert(E)}.  All tests focus on the public behaviour defined in
 * {@code DynamicConverter} itself.
 */
public class DynamicConverterTest {

    /**
     * Minimal concrete subclass of {@link DynamicConverter} used only for testing.
     */
    private static class TestDynamicConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            return "converted";
        }
    }

    /**
     * Very small {@link Context} implementation – only the methods required by
     * {@code ContextAwareBase} are needed for the tests.
     */
    private static class SimpleContext implements Context {
        private Object storedObject;
        private String name;

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return storedObject; }
        @Override public void putObject(String key, Object value) { this.storedObject = value; }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return 0L; }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
    }

    /**
     * Simple {@link Status} implementation – only getters are required for the
     * test that adds a status object to the converter.
     */
    private static class SimpleStatus implements Status {
        private final String message;
        private final Throwable throwable;

        SimpleStatus(String message, Throwable throwable) {
            this.message = message;
            this.throwable = throwable;
        }

        @Override public int getLevel() { return 0; }
        @Override public int getEffectiveLevel() { return 0; }
        @Override public Object getOrigin() { return null; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public Long getDate() { return null; }
        @Override public long getTimestamp() { return 0L; }
        @Override public boolean hasChildren() { return false; }
        @Override public void add(Status child) { }
        @Override public boolean remove(Status child) { return false; }
        @Override public java.util.Iterator<Status> iterator() { return Collections.emptyIterator(); }
    }

    /**
     * ----------------------------------------------------------------------
     *  Public method list extracted from DynamicConverter<E>
     * ----------------------------------------------------------------------
     *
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
     *
     * ----------------------------------------------------------------------
     */

    /*** 1. start / stop / isStarted ***/
    @Test
    public void testLifecycleStartStop() {
        TestDynamicConverter conv = new TestDynamicConverter();

        // initially not started
        assertFalse(conv.isStarted());

        conv.start();
        assertTrue("Converter should be started after start()", conv.isStarted());

        conv.stop();
        assertFalse("Converter should not be started after stop()", conv.isStarted());
    }

    /*** 2. setOptionList / getOptionList ***/
    @Test
    public void testOptionListSetAndGet() {
        TestDynamicConverter conv = new TestDynamicConverter();
        List<String> opts = new ArrayList<>();
        opts.add("first");
        opts.add("second");

        conv.setOptionList(opts);
        assertSame("Returned option list should be the same instance that was set",
                opts, conv.getOptionList());
    }

    /*** 3. getFirstOption – normal case ***/
    @Test
    public void testGetFirstOptionNormal() {
        TestDynamicConverter conv = new TestDynamicConverter();
        conv.setOptionList(java.util.Arrays.asList("alpha", "beta"));
        assertEquals("alpha", conv.getFirstOption());
    }

    /*** 4. getFirstOption – edge cases ***/
    @Test
    public void testGetFirstOptionWhenNullOrEmpty() {
        TestDynamicConverter conv = new TestDynamicConverter();

        // option list never set (null)
        assertNull("First option should be null when option list is null", conv.getFirstOption());

        // empty list
        conv.setOptionList(Collections.emptyList());
        assertNull("First option should be null when option list is empty", conv.getFirstOption());
    }

    /*** 5. setContext / getContext ***/
    @Test
    public void testContextAwareSetAndGet() {
        TestDynamicConverter conv = new TestDynamicConverter();
        SimpleContext ctx = new SimpleContext();

        conv.setContext(ctx);
        assertSame("Context retrieved should be the same as the one set", ctx, conv.getContext());
    }

    /*** 6. setContext – null handling ***/
    @Test
    public void testSetContextWithNull() {
        TestDynamicConverter conv = new TestDynamicConverter();

        // According to ContextAwareBase, passing null is allowed and should simply set a null context.
        conv.setContext(null);
        assertNull("Context should be null after setting null", conv.getContext());
    }

    /*** 7. addStatus – basic forwarding ***/
    @Test
    public void testAddStatusForwarding() {
        TestDynamicConverter conv = new TestDynamicConverter();
        SimpleStatus status = new SimpleStatus("test status", null);

        // No exception should be thrown; we cannot inspect the internal StatusManager without a full implementation.
        conv.addStatus(status);
    }

    /*** 8. addInfo (String) – null message ***/
    @Test
    public void testAddInfoWithNullMessage() {
        TestDynamicConverter conv = new TestDynamicConverter();
        // Ensure that passing null does not throw NPE.
        conv.addInfo(null);
    }

    /*** 9. addInfo (String, Throwable) – null message and throwable ***/
    @Test
    public void testAddInfoWithNullMessageAndThrowable() {
        TestDynamicConverter conv = new TestDynamicConverter();
        conv.addInfo(null, null);
    }

    /*** 10. addWarn (String) – typical usage ***/
    @Test
    public void testAddWarn() {
        TestDynamicConverter conv = new TestDynamicConverter();
        conv.addWarn("warning message");
    }

    /*** 11. addWarn (String, Throwable) – with exception ***/
    @Test
    public void testAddWarnWithException() {
        TestDynamicConverter conv = new TestDynamicConverter();
        RuntimeException ex = new RuntimeException("boom");
        conv.addWarn("warning with exception", ex);
    }

    /*** 12. addError (String) – typical usage ***/
    @Test
    public void testAddError() {
        TestDynamicConverter conv = new TestDynamicConverter();
        conv.addError("error message");
    }

    /*** 13. addError (String, Throwable) – with exception ***/
    @Test
    public void testAddErrorWithException() {
        TestDynamicConverter conv = new TestDynamicConverter();
        IllegalArgumentException ex = new IllegalArgumentException("illegal");
        conv.addError("error with exception", ex);
    }

    /*** 14. Integration: start, set options, context and logging ***/
    @Test
    public void testIntegrationScenario() {
        TestDynamicConverter conv = new TestDynamicConverter();

        // start the component
        conv.start();
        assertTrue(conv.isStarted());

        // configure options
        conv.setOptionList(java.util.Collections.singletonList("opt"));
        assertEquals("opt", conv.getFirstOption());

        // set a context and verify round‑trip
        SimpleContext ctx = new SimpleContext();
        ctx.setName("testCtx");
        conv.setContext(ctx);
        assertSame(ctx, conv.getContext());
        assertEquals("testCtx", conv.getContext().getName());

        // log a few messages – we only verify that no exception is thrown
        conv.addInfo("info");
        conv.addWarn("warn");
        conv.addError("error");
    }

    /**
     * Note: The methods inherited from {@link FormattingConverter} (e.g.
     * {@code getFormattingInfo()}, {@code setFormattingInfo(...)} and {@code write(...)})
     * are not exercised directly because they delegate to functionality not
     * exposed in this abstract class.  The focus of this test suite is the
     * behaviour that {@code DynamicConverter} itself defines.
     */
}
