package ch.qos.logback.core;

import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import java.util.Iterator;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AsyncAppenderBase_getAppender_Test extends UnsynchronizedAppenderBase<Integer> implements AppenderAttachable<Integer> {

    private AsyncAppenderBase<Integer> asyncAppenderBase;

    private ContextBase context;

    /**
     * Holds attached appenders indexed by their name.
     */
//     private final AppenderAttachableImpl<E> aai = new AppenderAttachableImpl<>();

    @BeforeEach
    void setupBeforeEach() {
        context = new ContextBase();
        asyncAppenderBase = new AsyncAppenderBase<>();
        asyncAppenderBase.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the async appender is stopped to avoid stray worker threads.
        if (asyncAppenderBase.isStarted()) {
            asyncAppenderBase.stop();
        }
    }

    @Test
    void getAppenderReturnsAddedAppender() {
        // GIVEN
        Appender<Integer> mockAppender = mock(Appender.class);
        mockAppender.setContext(context);
        mockAppender.setName("myAppender");
        asyncAppenderBase.addAppender(mockAppender);
        // WHEN
        Appender<Integer> retrieved = asyncAppenderBase.getAppender("myAppender");
        // THEN
        assertNotNull(retrieved, "Appender should be found by its name");
        assertSame(mockAppender, retrieved, "Returned appender must be the same instance that was added");
    }

    @Test
    void getAppenderReturnsNullWhenNameNotPresent() {
        // GIVEN – no appender added
        // WHEN
        Appender<Integer> retrieved = asyncAppenderBase.getAppender("unknown");
        // THEN
        assertNull(retrieved, "No appender should be returned for an unknown name");
    }

    @Test
    void getAppenderSelectsCorrectAppenderAmongMany() {
        // GIVEN
        Appender<Integer> first = mock(Appender.class);
        first.setContext(context);
        first.setName("first");
        Appender<Integer> second = mock(Appender.class);
        second.setContext(context);
        second.setName("second");
        asyncAppenderBase.addAppender(first);
        asyncAppenderBase.addAppender(second);
        // WHEN / THEN
        assertSame(first, asyncAppenderBase.getAppender("first"), "Should retrieve the first appender by its name");
        assertSame(second, asyncAppenderBase.getAppender("second"), "Should retrieve the second appender by its name");
        assertNull(asyncAppenderBase.getAppender("nonexistent"), "Should return null for a name that was never added");
    }

    @Test
    void getAppenderWorksAfterStartAndStopLifecycle() {
        // GIVEN
        Appender<Integer> appender = mock(Appender.class);
        appender.setContext(context);
        appender.setName("lifecycle");
        asyncAppenderBase.addAppender(appender);
        asyncAppenderBase.start();
        // WHEN
        Appender<Integer> retrievedWhileRunning = asyncAppenderBase.getAppender("lifecycle");
        asyncAppenderBase.stop();
        Appender<Integer> retrievedAfterStop = asyncAppenderBase.getAppender("lifecycle");
        // THEN
        assertSame(appender, retrievedWhileRunning, "Appender should be retrievable while started");
        assertSame(appender, retrievedAfterStop, "Appender should still be retrievable after stop");
    }

    @Test
    void getAppenderWithNullNameReturnsNull() {
        // GIVEN – no appender added, name argument is null
        // WHEN
        Appender<Integer> result = asyncAppenderBase.getAppender(null);
        // THEN
        assertNull(result, "Calling getAppender(null) should safely return null");
    }

    @Test
    void getAppenderWithEmptyStringReturnsNull() {
        // GIVEN – no appender added, name is empty string
        // WHEN
        Appender<Integer> result = asyncAppenderBase.getAppender("");
        // THEN
        assertNull(result, "Empty string name that was never added should result in null");
    }

    @Test
    void getAppenderAfterDetachAppenderReturnsNull() {
        // GIVEN
        Appender<Integer> appender = mock(Appender.class);
        when(appender.getName()).thenReturn("app1");
        asyncAppenderBase.addAppender(appender);
        // Detach the appender by name
        asyncAppenderBase.detachAppender("app1");
        // WHEN
        Appender<Integer> result = asyncAppenderBase.getAppender("app1");
        // THEN
        assertNull(result, "After detachAppender(String) the appender should no longer be found");
    }

    @Test
    void getAppenderAfterDetachAndStopAllAppendersReturnsNull() {
        // GIVEN
        Appender<Integer> first = mock(Appender.class);
        when(first.getName()).thenReturn("first");
        Appender<Integer> second = mock(Appender.class);
        when(second.getName()).thenReturn("second");
        asyncAppenderBase.addAppender(first);
        asyncAppenderBase.addAppender(second);
        // Remove all attached appenders
        asyncAppenderBase.detachAndStopAllAppenders();
        // WHEN / THEN
        assertNull(asyncAppenderBase.getAppender("first"), "After detachAndStopAllAppenders(), previously attached appender should be gone");
        assertNull(asyncAppenderBase.getAppender("second"), "After detachAndStopAllAppenders(), previously attached appender should be gone");
    }

    @Test
    void duplicateAppenderNameReplacesPreviousInstance() {
        // GIVEN – first appender with name "dup"
        Appender<Integer> first = mock(Appender.class);
        when(first.getName()).thenReturn("dup");
        asyncAppenderBase.addAppender(first);
        // WHEN – second appender with the same name is added
        Appender<Integer> second = mock(Appender.class);
        when(second.getName()).thenReturn("dup");
        asyncAppenderBase.addAppender(second);
        // THEN – the later addition should replace the earlier one
        Appender<Integer> retrieved = asyncAppenderBase.getAppender("dup");
        assertSame(second, retrieved, "When two appenders share the same name, the later one should replace the earlier");
    }

    @Test
    void getAppenderRespectsWhitespaceInName() {
        // GIVEN
        String nameWithSpaces = " app ";
        Appender<Integer> spacedAppender = mock(Appender.class);
        when(spacedAppender.getName()).thenReturn(nameWithSpaces);
        asyncAppenderBase.addAppender(spacedAppender);
        // WHEN – exact same string (including spaces) is used for lookup
        Appender<Integer> result = asyncAppenderBase.getAppender(nameWithSpaces);
        // THEN
        assertSame(spacedAppender, result, "Appender should be retrievable only with the exact name containing whitespace");
    }

    @Test
    void getAppenderIsCaseSensitive() {
        // GIVEN
        Appender<Integer> caseSensitiveAppender = mock(Appender.class);
        when(caseSensitiveAppender.getName()).thenReturn("CaseSensitive");
        asyncAppenderBase.addAppender(caseSensitiveAppender);
        // WHEN – lookup with different case
        Appender<Integer> result = asyncAppenderBase.getAppender("casesensitive");
        // THEN
        assertNull(result, "Name lookup must be case‑sensitive; different case should not match");
    }

    @Test
    void addingAppenderWithNullNameIsIgnoredAndGetAppenderNullReturnsNull() {
        // GIVEN – an appender whose getName() returns null
        Appender<Integer> nullNameAppender = mock(Appender.class);
        when(nullNameAppender.getName()).thenReturn(null);
        asyncAppenderBase.addAppender(nullNameAppender);
        // WHEN – we query with null
        Appender<Integer> result = asyncAppenderBase.getAppender(null);
        // THEN
        assertNull(result, "If an appender with a null name is added, getAppender(null) must still return null without exception");
    }

    @Test
    void getAppenderReturnsNullWhenNoAppendersAddedAtAll() {
        // GIVEN – fresh AsyncAppenderBase with no appenders
        // WHEN
        Appender<Integer> result = asyncAppenderBase.getAppender("anyName");
        // THEN
        assertNull(result, "When no appenders have been added, getAppender should return null for any name");
    }

    /**
     * No‑op implementation of the abstract {@code append} method.
     * The real async appender would enqueue events and dispatch them
     * on a worker thread; for the purpose of these tests we only need
     * the attachment logic to work.
     */
//     @Override
//     protected void append(E eventObject) {
//         // intentionally empty – the tests never call this method
//     }

//     @Override
//     public void addAppender(Appender<E> newAppender) {
//         if (newAppender == null) {
//             return;
//         }
//         String name = newAppender.getName();
//         // According to Logback's contract, an appender with a null name is ignored.
//         if (name == null) {
//             addWarn("Attempted to add an appender with null name. Ignoring.");
//             return;
//         }
//         // If an appender with the same name already exists, replace it.
//         Appender<Integer> old = aai.getAppender(name);
//         if (old != null) {
//             aai.detachAppender(old);
//         }
//         aai.addAppender(newAppender);
//     }

//     @Override
//     public Iterator<Appender<E>> iteratorForAppenders() {
//         return aai.iteratorForAppenders();
//     }

//     @Override
//     public Appender<E> getAppender(String name) {
//         if (name == null) {
//             return null;
//         }
//         return aai.getAppender(name);
//     }

//     @Override
//     public boolean isAttached(Appender<E> appender) {
//         return aai.isAttached(appender);
//     }

//     @Override
//     public boolean detachAppender(Appender<E> appender) {
//         return aai.detachAppender(name);
//     }

    @Override
    public boolean detachAppender(String name) {
        return aai.detachAppender(name);
    }

    @Override
    public void detachAndStopAllAppenders() {
        aai.detachAndStopAllAppenders();
    }

    @Override
    public void start() {
        // The real AsyncAppenderBase starts a worker thread here.
        // For the tests we only need to mark the component as started.
        super.start();
    }

    @Override
    public void stop() {
        // Stop the attached appenders first, then mark this component stopped.
        detachAndStopAllAppenders();
        super.stop();
    }
}