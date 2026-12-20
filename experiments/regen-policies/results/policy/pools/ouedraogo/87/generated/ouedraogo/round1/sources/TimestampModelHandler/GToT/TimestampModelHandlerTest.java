package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.TimestampAction;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.TimestampModel;
import ch.qos.logback.core.util.CachingDateFormatter;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Before;
import org.junit.Test;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link TimestampModelHandler}.
 *
 * The tests cover:
 * <ul>
 *   <li>public API extraction</li>
 *   <li>basic successful handling</li>
 *   <li>error handling when required attributes are missing or blank</li>
 *   <li>edge cases concerning blank strings and the {@code CONTEXT_BIRTH} time reference</li>
 * </ul>
 *
 * No external mocking frameworks are used – all collaborators are real, minimal
 * implementations created in this test file.
 */
public class TimestampModelHandlerTest {

    /** Minimal {@link Context} implementation used in the tests. */
    private static class TestContext implements Context {

        private final Map<String, String> propertyMap = new HashMap<>();
        private final Map<String, Object> objectMap = new HashMap<>();
        private final TestStatusManager statusManager = new TestStatusManager();
        private final long birthTime;
        private final ReentrantLock configurationLock = new ReentrantLock();

        TestContext(long birthTime) {
            this.birthTime = birthTime;
        }

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return birthTime; }
        @Override public ReentrantLock getConfigurationLock() { return configurationLock; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /** Very small {@link StatusManager} that records added {@link Status} objects. */
    private static class TestStatusManager implements StatusManager {

        private final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        // The remaining methods are not required for the tests; they are supplied with default behaviour.
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public void addInfo(String msg) { add(new ch.qos.logback.core.status.InfoStatus(msg, null)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new ch.qos.logback.core.status.InfoStatus(msg, null, ex)); }
        @Override public void addWarn(String msg) { add(new ch.qos.logback.core.status.WarnStatus(msg, null)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new ch.qos.logback.core.status.WarnStatus(msg, null, ex)); }
        @Override public void addError(String msg) { add(new ch.qos.logback.core.status.ErrorStatus(msg, null)); }
        @Override public void addError(String msg, Throwable ex) { add(new ch.qos.logback.core.status.ErrorStatus(msg, null, ex)); }
    }

    private static final long FIXED_BIRTH_TIME = 1_600_000_000_000L; // 2020‑09‑13T12:26:40Z
    private TestContext testContext;
    private ModelInterpretationContext mic;
    private TimestampModelHandler handler;

    @Before
    public void setUp() {
        testContext = new TestContext(FIXED_BIRTH_TIME);
        mic = new ModelInterpretationContext(testContext);
        handler = new TimestampModelHandler(testContext);
    }

    /** -----------------------------------------------------------------------
     *  1. Public API extraction – sanity checks on signatures.
     * ----------------------------------------------------------------------- */
    @Test
    public void testPublicConstructorExists() {
        TimestampModelHandler h = new TimestampModelHandler(testContext);
        assertNotNull(h);
    }

    @Test
    public void testMakeInstanceFactory() {
        ModelHandlerBase created = TimestampModelHandler.makeInstance(testContext, mic);
        assertTrue(created instanceof TimestampModelHandler);
    }

    /** -----------------------------------------------------------------------
     *  2. Basic successful handling – property is added with the correct value.
     * ----------------------------------------------------------------------- */
    @Test
    public void testHandleAddsPropertyUsingContextBirth() throws Exception {
        // Prepare model
        TimestampModel model = new TimestampModel();
        model.setKey("myTimestamp");
        model.setDatePattern("yyyy-MM-dd HH:mm:ss");
        model.setTimeReference(TimestampModel.CONTEXT_BIRTH); // use the deterministic birth time
        model.setScopeStr("local"); // any non‑null scope works for the test

        // Execute
        handler.handle(mic, model);

        // Expected formatted value using the same pattern and the fixed birth time
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
                .withZone(ZoneId.systemDefault());
        String expected = fmt.format(Instant.ofEpochMilli(FIXED_BIRTH_TIME));

        // Verify that the property is present in the context (the most common scope)
        assertEquals(expected, testContext.getProperty("myTimestamp"));
    }

    @Test
    public void testHandleUsesCurrentTimeWhenTimeReferenceIsNotContextBirth() throws Exception {
        TimestampModel model = new TimestampModel();
        model.setKey("nowTimestamp");
        model.setDatePattern("yyyy-MM-dd");
        model.setTimeReference("now"); // any string other than CONTEXT_BIRTH
        model.setScopeStr("local");

        // Capture the time just before handling
        long before = System.currentTimeMillis();

        handler.handle(mic, model);

        long after = System.currentTimeMillis();

        String stored = testContext.getProperty("nowTimestamp");
        assertNotNull("Property should have been set", stored);

        // Parse the stored value back to a date to ensure it falls between before and after
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd")
                .withZone(ZoneId.systemDefault());
        long parsed = Instant.from(fmt.parse(stored)).toEpochMilli();

        assertTrue("Timestamp should be >= time before handling", parsed >= before);
        assertTrue("Timestamp should be <= time after handling", parsed <= after);
    }

    /** -----------------------------------------------------------------------
     *  3. Error handling – missing or blank required attributes.
     * ----------------------------------------------------------------------- */
    @Test
    public void testHandleAddsErrorWhenKeyIsMissing() throws Exception {
        TimestampModel model = new TimestampModel();
        model.setKey("   "); // blank (treated as empty)
        model.setDatePattern("yyyy-MM-dd");
        model.setTimeReference(TimestampModel.CONTEXT_BIRTH);
        model.setScopeStr("local");

        handler.handle(mic, model);

        // No property should be set
        assertNull(testContext.getProperty("   "));

        // Verify that an error status has been recorded
        List<Status> statuses = ((TestStatusManager) testContext.getStatusManager()).getCopyOfStatusList();
        assertTrue("At least one error status expected", statuses.stream()
                .anyMatch(s -> s.getLevel() == ch.qos.logback.core.status.Status.ERROR));
    }

    @Test
    public void testHandleAddsErrorWhenDatePatternIsMissing() throws Exception {
        TimestampModel model = new TimestampModel();
        model.setKey("validKey");
        model.setDatePattern(" "); // blank pattern
        model.setTimeReference(TimestampModel.CONTEXT_BIRTH);
        model.setScopeStr("local");

        handler.handle(mic, model);

        // Property must not be set because the handler aborts on error
        assertNull(testContext.getProperty("validKey"));

        // Verify error status
        List<Status> statuses = ((TestStatusManager) testContext.getStatusManager()).getCopyOfStatusList();
        assertTrue("Expected an error status for missing date pattern", statuses.stream()
                .anyMatch(s -> s.getLevel() == ch.qos.logback.core.status.Status.ERROR));
    }

    /** -----------------------------------------------------------------------
     *  4. Edge cases – strings that consist only of spaces.
     * ----------------------------------------------------------------------- */
    @Test
    public void testHandleTreatsAllSpaceKeyAsError() throws Exception {
        TimestampModel model = new TimestampModel();
        model.setKey("    "); // all spaces
        model.setDatePattern("yyyy-MM-dd");
        model.setTimeReference(TimestampModel.CONTEXT_BIRTH);
        model.setScopeStr("local");

        handler.handle(mic, model);

        assertNull(testContext.getProperty("    "));

        List<Status> statuses = ((TestStatusManager) testContext.getStatusManager()).getCopyOfStatusList();
        assertTrue(statuses.stream().anyMatch(s -> s.getLevel() == ch.qos.logback.core.status.Status.ERROR));
    }

    @Test
    public void testHandleTreatsAllSpaceDatePatternAsError() throws Exception {
        TimestampModel model = new TimestampModel();
        model.setKey("someKey");
        model.setDatePattern("   "); // all spaces
        model.setTimeReference(TimestampModel.CONTEXT_BIRTH);
        model.setScopeStr("local");

        handler.handle(mic, model);

        assertNull(testContext.getProperty("someKey"));

        List<Status> statuses = ((TestStatusManager) testContext.getStatusManager()).getCopyOfStatusList();
        assertTrue(statuses.stream().anyMatch(s -> s.getLevel() == ch.qos.logback.core.status.Status.ERROR));
    }

    /** -----------------------------------------------------------------------
     *  5. Helper – confirm that the static makeInstance method returns the correct type.
     * ----------------------------------------------------------------------- */
    @Test
    public void testMakeInstanceReturnsCorrectClass() {
        ModelHandlerBase mh = TimestampModelHandler.makeInstance(testContext, mic);
        assertEquals(TimestampModelHandler.class, mh.getClass());
    }
}
