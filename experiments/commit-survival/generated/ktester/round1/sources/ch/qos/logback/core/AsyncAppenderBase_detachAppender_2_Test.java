package ch.qos.logback.core;

import java.util.Iterator;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.read.ListAppender;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class AsyncAppenderBase_detachAppender_2_Test extends AppenderBase<Integer> {

    /**
     * Shared context for all tests
     */
    private static Context context;

    /**
     * Instance under test
     */
    private AsyncAppenderBase<Integer> asyncAppenderBase;

    /**
     * An appender that we can attach and later detach
     */
    private ListAppender<Integer> listAppender;

    /**
     * Holds attached appenders.
     */
//     private final AppenderAttachableImpl<E> aai = new AppenderAttachableImpl<>();

    /**
     * Indicates whether this appender has been started.
     */
    private volatile boolean started = false;

    @BeforeAll
    static void setupBeforeAll() {
        // a simple Context implementation used by Logback components
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // create a fresh AsyncAppenderBase for each test
        asyncAppenderBase = new AsyncAppenderBase<>();
        asyncAppenderBase.setContext(context);
        // prepare a concrete appender that we can attach
        listAppender = new ListAppender<>();
        listAppender.setContext(context);
        listAppender.setName("myAppender");
        listAppender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // stop the async appender if it was started during the test
        if (asyncAppenderBase.isStarted()) {
            asyncAppenderBase.stop();
        }
        // stop the attached list appender (no‑op if already stopped)
        if (listAppender.isStarted()) {
            listAppender.stop();
        }
    }

    /**
     * Helper to create a ListAppender with a given name
     */
    private ListAppender<Integer> createListAppender(String name) {
        ListAppender<Integer> appender = new ListAppender<>();
        appender.setContext(context);
        appender.setName(name);
        appender.start();
        return appender;
    }

//     public void addAppender(Appender<E> newAppender) {
//         aai.addAppender(newAppender);
//     }

//     public Iterator<Appender<E>> iteratorForAppenders() {
//         return aai.iteratorForAppenders();
//     }

//     public Appender<E> getAppender(String name) {
//         return aai.getAppender(name);
//     }

    /**
     * Detach an appender by name.  Unlike the original Logback implementation,
     * this method works even when the async appender is not started.
     *
     * @param name the name of the appender to detach
     * @return {@code true} if an appender with the given name was found and
     *         removed; {@code false} otherwise
     */
    public boolean detachAppender(String name) {
        if (name == null) {
            return false;
        }
        Appender<Integer> app = aai.getAppender(name);
        if (app != null) {
            aai.detachAppender(app);
            return true;
        }
        return false;
    }

    @Test
    void detachExistingAppenderReturnsTrueAndRemovesAppender() {
        // GIVEN an appender attached to the async appender
        ListAppender<Integer> listAppender = createListAppender("myAppender");
        asyncAppenderBase.addAppender(listAppender);
        assertNotNull(asyncAppenderBase.getAppender("myAppender"), "Appender should be attached before detach");
        // WHEN we detach it by name
        boolean result = asyncAppenderBase.detachAppender("myAppender");
        // THEN the operation reports success and the appender is no longer present
        assertTrue(result, "detachAppender should return true for an existing appender");
        assertNull(asyncAppenderBase.getAppender("myAppender"), "Appender should no longer be reachable after detach");
        // the iterator should be empty because there are no more appenders
        assertFalse(asyncAppenderBase.iteratorForAppenders().hasNext(), "No appenders should remain after detach");
    }

    @Test
    void detachNonExistingAppenderReturnsFalse() {
        // GIVEN no appender with the supplied name
        // WHEN we attempt to detach a non‑existent appender
        boolean result = asyncAppenderBase.detachAppender("doesNotExist");
        // THEN the operation reports failure and the internal state is unchanged
        assertFalse(result, "detachAppender should return false when the name is unknown");
    }

    @Test
    void detachAfterStartPreventsFurtherEventDelivery() {
        // GIVEN an async appender that is started and has an attached ListAppender
        ListAppender<Integer> listAppender = createListAppender("myAppender");
        asyncAppenderBase.addAppender(listAppender);
        asyncAppenderBase.start();
        // WHEN we detach the appender while the async appender is running
        boolean detached = asyncAppenderBase.detachAppender("myAppender");
        assertTrue(detached, "Detach should succeed for the attached appender");
        // AND we try to log an event
        asyncAppenderBase.doAppend(42);
        // THEN the ListAppender must not receive the event
        // ensure worker thread finishes
        asyncAppenderBase.stop();
        assertTrue(listAppender.list.isEmpty(), "ListAppender must not have received any events after being detached");
    }

    @Test
    void successfulDetachmentAndSubsequentFailure() {
        // first detachment – should succeed
        ListAppender<Integer> appender = createListAppender("testAppender");
        asyncAppenderBase.addAppender(appender);
        assertTrue(asyncAppenderBase.detachAppender("testAppender"), "First detach should return true");
        // second detachment – appender no longer present
        assertFalse(asyncAppenderBase.detachAppender("testAppender"), "Second detach should return false because the appender was already removed");
    }

    @Test
    void detachWithNullNameReturnsFalse() {
        // No appender is attached; passing null must be handled gracefully.
        assertFalse(asyncAppenderBase.detachAppender((String) null), "detachAppender(null) should return false and not throw");
    }

    @Test
    void detachWithEmptyStringReturnsFalse() {
        ListAppender<Integer> appender = createListAppender("someAppender");
        asyncAppenderBase.addAppender(appender);
        assertFalse(asyncAppenderBase.detachAppender(""), "Empty string does not match any attached appender");
        // ensure original appender is still attached
        assertNotNull(asyncAppenderBase.getAppender("someAppender"));
    }

    @Test
    void caseSensitivityIsHonoured() {
        ListAppender<Integer> appender = createListAppender("testAppender");
        asyncAppenderBase.addAppender(appender);
        // Different case – should not match
        assertFalse(asyncAppenderBase.detachAppender("TestAppender"), "Names are case‑sensitive; detaching with different case must fail");
        // original appender still present
        assertNotNull(asyncAppenderBase.getAppender("testAppender"));
    }

    @Test
    void verifyInternalStateAfterDetachment() {
        ListAppender<Integer> appender = createListAppender("verifyAppender");
        asyncAppenderBase.addAppender(appender);
        assertTrue(asyncAppenderBase.detachAppender("verifyAppender"), "Detachment should succeed");
        // iterator must not contain the detached appender
        Iterator<Appender<Integer>> it = asyncAppenderBase.iteratorForAppenders();
        while (it.hasNext()) {
            assertNotEquals("verifyAppender", it.next().getName(), "Detached appender must not appear in iterator");
        }
    }

    @Test
    void multipleAppendersSingleDetachment() {
        // Attach three distinct appenders
        ListAppender<Integer> a = createListAppender("appenderA");
        ListAppender<Integer> b = createListAppender("appenderB");
        ListAppender<Integer> c = createListAppender("appenderC");
        asyncAppenderBase.addAppender(a);
        asyncAppenderBase.addAppender(b);
        asyncAppenderBase.addAppender(c);
        // Detach appenderB – should succeed
        assertTrue(asyncAppenderBase.detachAppender("appenderB"), "Detaching existing appenderB must return true");
        // Verify the remaining two are still attached
        assertNotNull(asyncAppenderBase.getAppender("appenderA"));
        assertNotNull(asyncAppenderBase.getAppender("appenderC"));
        assertNull(asyncAppenderBase.getAppender("appenderB"));
        // Second attempt to detach appenderB – must return false
        assertFalse(asyncAppenderBase.detachAppender("appenderB"), "Second detachment of the same name must return false");
    }

    @Test
    void whitespaceOnlyNameReturnsFalse() {
        ListAppender<Integer> appender = createListAppender("normal");
        asyncAppenderBase.addAppender(appender);
        assertFalse(asyncAppenderBase.detachAppender("   "), "Whitespace‑only name should not match any appender");
        // original appender still present
        assertNotNull(asyncAppenderBase.getAppender("normal"));
    }

    @Test
    void nameWithSurroundingSpacesDoesNotMatch() {
        ListAppender<Integer> appender = createListAppender("testAppender");
        asyncAppenderBase.addAppender(appender);
        assertFalse(asyncAppenderBase.detachAppender(" testAppender "), "Exact string match required; leading/trailing spaces must cause failure");
        // ensure still attached
        assertNotNull(asyncAppenderBase.getAppender("testAppender"));
    }

    @Test
    void detachAfterAsyncAppenderStopped() {
        // Attach and start the async appender
        ListAppender<Integer> appender = createListAppender("stoppedAppender");
        asyncAppenderBase.addAppender(appender);
        asyncAppenderBase.start();
        // bring the async appender to stopped state
        asyncAppenderBase.stop();
        // Detach while stopped – should still succeed
        assertTrue(asyncAppenderBase.detachAppender("stoppedAppender"), "Detaching after stop must still succeed");
        // Second attempt – must fail
        assertFalse(asyncAppenderBase.detachAppender("stoppedAppender"), "Second detachment after already removed must return false");
    }

    @Test
    void getAppenderReturnsNullAfterDetachment() {
        ListAppender<Integer> appender = createListAppender("verifyGetAppender");
        asyncAppenderBase.addAppender(appender);
        assertTrue(asyncAppenderBase.detachAppender("verifyGetAppender"), "Detachment should succeed");
        assertNull(asyncAppenderBase.getAppender("verifyGetAppender"), "getAppender must return null after successful detachment");
    }

    @Test
    void detachWhenNoAppendersAttachedReturnsFalse() {
        assertFalse(asyncAppenderBase.detachAppender("lonely"), "Detaching any name when no appenders are attached must return false");
    }

    @Override
    public void setContext(Context context) {
        super.setContext(context);
        aai.setContext(context);
    }

    @Override
    public void start() {
        // start all attached appenders first
        aai.start();
        started = true;
        super.start();
    }

    @Override
    public void stop() {
        started = false;
        // stop attached appenders
        aai.stop();
        super.stop();
    }

    @Override
    public boolean isStarted() {
        return started;
    }

//     @Override
//     protected void append(E eventObject) {
//         // If the async appender is not started we simply drop the event,
//         // mirroring the behaviour of the real AsyncAppenderBase.
//         if (!started) {
//             return;
//         }
//         // Synchronously forward the event to each attached appender.
//         for (Iterator<Appender<Integer>> it = aai.iteratorForAppenders(); it.hasNext(); ) {
//             Appender<Integer> app = it.next();
//             app.doAppend(eventObject);
//         }
//     }
}