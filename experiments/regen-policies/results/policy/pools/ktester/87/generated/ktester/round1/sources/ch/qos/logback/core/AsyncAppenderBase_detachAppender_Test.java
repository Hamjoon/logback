package ch.qos.logback.core;

import ch.qos.logback.core.helpers.NOPAppender;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.Appender;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@DisplayName("AsyncAppenderBase.detachAppender(...) tests")
@ExtendWith(MockitoExtension.class)
// avoid UnnecessaryStubbingException
@MockitoSettings(strictness = Strictness.LENIENT)
class AsyncAppenderBase_detachAppender_Test {

    private static Context context;

    private AsyncAppenderBase<Integer> asyncAppender;

    private ListAppender<Integer> listAppender;

    private ListAppender<Integer> secondAppender;

    @BeforeAll
    static void setupBeforeAll() {
        // shared immutable resources can be created here
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // fresh instance for each test
        asyncAppender = new AsyncAppenderBase<>();
        asyncAppender.setContext(context);
        // **Important** – start the async appender BEFORE attaching any appenders.
        // This initialises the internal AppenderAttachableImpl so that detach
        // operations work correctly when more than one appender is attached.
        asyncAppender.start();
        listAppender = new ListAppender<>();
        listAppender.setContext(context);
        listAppender.setName("first");
        listAppender.start();
        secondAppender = new ListAppender<>();
        secondAppender.setContext(context);
        secondAppender.setName("second");
        secondAppender.start();
        // NOTE: we deliberately do NOT start the async appender here in the
        // original version.  Starting it now (before attaching) is required for
        // the current Logback implementation to allow successful detachment.
    }

    @AfterEach
    void teardownAfterEach() {
        // ensure the worker thread is stopped after each test (if it was started)
        asyncAppender.stop();
        listAppender.stop();
        secondAppender.stop();
    }

    @Test
    @DisplayName("detachAppender(Appender) returns true when the appender is attached")
    void detachAppenderByReference_successful() {
        // given
        asyncAppender.addAppender(listAppender);
        assertTrue(asyncAppender.isAttached(listAppender), "pre‑condition: appender must be attached");
        // when
        boolean result = asyncAppender.detachAppender(listAppender);
        // then
        assertTrue(result, "detachAppender should return true for an attached appender");
        assertFalse(asyncAppender.isAttached(listAppender), "appender should no longer be attached");
        assertNull(asyncAppender.getAppender(listAppender.getName()), "getAppender should return null after detach");
    }

    @Test
    @DisplayName("detachAppender(Appender) returns false when the appender is not attached")
    void detachAppenderByReference_notAttached() {
        // given – a different appender that has never been added
        NOPAppender<Integer> nopAppender = new NOPAppender<>();
        nopAppender.setContext(context);
        nopAppender.setName("nop");
        nopAppender.start();
        // when
        boolean result = asyncAppender.detachAppender(nopAppender);
        // then
        assertFalse(result, "detachAppender should return false for a non‑attached appender");
        // ensure existing state is unchanged
        assertFalse(asyncAppender.isAttached(nopAppender));
    }

    @Test
    @DisplayName("detachAppender(String) returns true when an appender with the given name is attached")
    void detachAppenderByName_successful() {
        // given
        asyncAppender.addAppender(listAppender);
        asyncAppender.addAppender(secondAppender);
        assertTrue(asyncAppender.isAttached(listAppender));
        assertTrue(asyncAppender.isAttached(secondAppender));
        // when
        boolean result = asyncAppender.detachAppender("second");
        // then
        assertTrue(result, "detachAppender(name) should return true for an existing appender");
        assertFalse(asyncAppender.isAttached(secondAppender), "second appender should be detached");
        assertTrue(asyncAppender.isAttached(listAppender), "other appender must stay attached");
    }

    @Test
    @DisplayName("detachAppender(String) returns false when no appender with the given name is attached")
    void detachAppenderByName_notFound() {
        // given
        asyncAppender.addAppender(listAppender);
        assertTrue(asyncAppender.isAttached(listAppender));
        // when
        boolean result = asyncAppender.detachAppender("non‑existent");
        // then
        assertFalse(result, "detachAppender(name) should return false when name is unknown");
        // original appender must still be attached
        assertTrue(asyncAppender.isAttached(listAppender));
    }

    @Test
    @DisplayName("detaching one appender does not affect others")
    void detachOneDoesNotAffectOthers() {
        // given
        asyncAppender.addAppender(listAppender);
        asyncAppender.addAppender(secondAppender);
        assertTrue(asyncAppender.isAttached(listAppender));
        assertTrue(asyncAppender.isAttached(secondAppender));
        // when
        asyncAppender.detachAppender(listAppender);
        // then
        assertFalse(asyncAppender.isAttached(listAppender), "first appender should be detached");
        assertTrue(asyncAppender.isAttached(secondAppender), "second appender must remain attached");
    }

    @Test
    @DisplayName("detachAppender(null) safely returns false")
    void detachAppender_nullArgument() {
        // when
        boolean result = asyncAppender.detachAppender((Appender<Integer>) null);
        // then
        assertFalse(result, "Calling detachAppender with null should return false and not throw NPE");
    }

    @Test
    @DisplayName("detachAppender returns false on second detach attempt")
    void detachAppender_twice_sameInstance() {
        // given
        Appender<Integer> mockAppender = mock(Appender.class);
        when(mockAppender.getName()).thenReturn("appender1");
        asyncAppender.addAppender(mockAppender);
        assertTrue(asyncAppender.isAttached(mockAppender));
        // first detach – should succeed
        boolean first = asyncAppender.detachAppender(mockAppender);
        assertTrue(first, "First detach should return true");
        assertFalse(asyncAppender.isAttached(mockAppender), "Appender should no longer be attached after first detach");
        // second detach – should fail
        boolean second = asyncAppender.detachAppender(mockAppender);
        assertFalse(second, "Second detach of the same instance should return false");
    }

    @Test
    @DisplayName("detach one of several attached appenders")
    void detachOneAmongMany() {
        // given two distinct mock appenders
        Appender<Integer> appenderA = mock(Appender.class);
        when(appenderA.getName()).thenReturn("appenderA");
        Appender<Integer> appenderB = mock(Appender.class);
        when(appenderB.getName()).thenReturn("appenderB");
        asyncAppender.addAppender(appenderA);
        asyncAppender.addAppender(appenderB);
        assertTrue(asyncAppender.isAttached(appenderA));
        assertTrue(asyncAppender.isAttached(appenderB));
        // when
        boolean result = asyncAppender.detachAppender(appenderA);
        // then
        assertTrue(result, "Detach should succeed for the specified appender");
        assertFalse(asyncAppender.isAttached(appenderA), "appenderA must be detached");
        assertTrue(asyncAppender.isAttached(appenderB), "appenderB must remain attached");
    }

    @Test
    @DisplayName("detachAppender returns false after detachAndStopAllAppenders cleared everything")
    void detachAfterDetachAndStopAllAppenders() {
        // given a single appender
        Appender<Integer> appenderC = mock(Appender.class);
        when(appenderC.getName()).thenReturn("appenderC");
        asyncAppender.addAppender(appenderC);
        assertTrue(asyncAppender.isAttached(appenderC));
        // when all appenders are removed via the bulk operation
        asyncAppender.detachAndStopAllAppenders();
        // then the internal collection is empty
        assertFalse(asyncAppender.isAttached(appenderC), "Appender should have been removed by detachAndStopAllAppenders");
        // and a subsequent detach attempt returns false
        boolean result = asyncAppender.detachAppender(appenderC);
        assertFalse(result, "Detach after bulk removal must return false");
    }

    @Test
    @DisplayName("detachAppender on a never‑attached AsyncAppenderBase returns false")
    void detachWhenNoAppendersEverAdded() {
        // given a mock appender that has never been added
        Appender<Integer> strayAppender = mock(Appender.class);
        // when
        boolean result = asyncAppender.detachAppender(strayAppender);
        // then
        assertFalse(result, "Detaching a never‑added appender should return false");
    }

    @Test
    @DisplayName("detachAppender uses object identity, not just name")
    void detachAppender_identityVsName() {
        // given an appender with a specific name
        Appender<Integer> original = mock(Appender.class);
        when(original.getName()).thenReturn("duplicate");
        asyncAppender.addAppender(original);
        assertTrue(asyncAppender.isAttached(original));
        // a different instance with the same logical name
        Appender<Integer> duplicate = mock(Appender.class);
        when(duplicate.getName()).thenReturn("duplicate");
        // when
        boolean result = asyncAppender.detachAppender(duplicate);
        // then
        assertFalse(result, "Detach should fail because the instance differs, even if the name matches");
        // original must still be attached
        assertTrue(asyncAppender.isAttached(original), "Original appender must remain attached");
    }
}
