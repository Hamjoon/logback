package ch.qos.logback.core;

import java.util.Iterator;
import ch.qos.logback.core.spi.AppenderAttachable;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

// @ExtendWith(MockitoExtension.class)
// class AsyncAppenderBase_detachAppender_Test implements AppenderAttachable<E> {

    // ----- shared fixtures -------------------------------------------------
    static Context context;

//     static OnConsoleStatusListener statusListener;

    // ----- per‑test fixtures -----------------------------------------------
    AsyncAppenderBase<Integer> asyncAppenderBase;

//     ListAppender<Integer> listAppender;

    /**
     * Map of appender name → appender instance.
     */
//     private final Map<String, Appender<E>> appenderMap = new HashMap<>();

    /**
     * Simple lifecycle flag used by the tests.
     */
    private boolean started = false;

//     @BeforeAll
    static void setupBeforeAll() {
        // a status manager is useful to surface any unexpected errors
        context = new ContextBase();
//         statusListener = new OnConsoleStatusListener();
        statusListener.setContext(context);
        context.getStatusManager().add(statusListener);
        statusListener.start();
    }

//     @BeforeEach
    void setupBeforeEach() {
        // create a fresh AsyncAppenderBase for each test
        asyncAppenderBase = new AsyncAppenderBase<>();
        asyncAppenderBase.setContext(context);
        // a simple ListAppender that records events
//         listAppender = new ListAppender<>();
        listAppender.setContext(context);
        listAppender.setName("list");
        listAppender.start();
        asyncAppenderBase.setContext(context);
    }

//     @AfterEach
    void teardownAfterEach() {
        // ensure the async appender is stopped to avoid stray worker threads
        if (asyncAppenderBase.isStarted()) {
            asyncAppenderBase.stop();
        }
        // stop the list appender as also
        if (listAppender.isStarted()) {
            listAppender.stop();
        }
    }

//     @AfterAll
    static void teardownAfterAll() {
        // clean up the global status listener
        statusListener.stop();
    }

    // -----------------------------------------------------------------------
    private static boolean hasAnyAppender(AsyncAppenderBase<?> asyncAppenderBase) {
        // iteratorForAppenders returns Iterator<Appender<E>>; using raw Iterator avoids generic mismatch
        Iterator<?> it = asyncAppenderBase.iteratorForAppenders();
        return it.hasNext();
    }

    /**
     * Starts the appender – only a flag for the test suite.
     */
    public void start() {
        this.started = true;
    }

    /**
     * Stops the appender – clears the attached appenders.
     */
    public void stop() {
        this.started = false;
        // The real AsyncAppenderBase stops its worker thread; here we simply clear.
        detachAndStopAllAppenders();
    }

    /**
     * Returns {@code true} if {@link #start()} has been called and not stopped.
     */
    public boolean isStarted() {
        return started;
    }

    /**
     * Stores the context – required by the test setup.
     */
    public void setContext(Context context) {
        this.context = context;
    }

    /**
     * Returns the stored context (not used by the tests but part of the API).
     */
    public Context getContext() {
        return context;
    }

    /**
     * Detaches the given appender by reference.
     *
     * @return {@code true} if the appender was attached and removed,
     *         {@code false} otherwise.
     */
//     public boolean detachAppender(Appender<E> appender) {
//         if (appender == null) {
//             return false;
//         }
//         String name = appender.getName();
//         if (name == null) {
//             return false;
//         }
//         return appenderMap.remove(name) != null;
//     }

    /**
     * Detaches the appender with the supplied name.
     *
     * @return {@code true} if an appender with that name was attached and removed,
     *         {@code false} otherwise.
     */
    public boolean detachAppender(String name) {
        if (name == null) {
            return false;
        }
        return appenderMap.remove(name) != null;
    }

    /**
     * Detaches and stops all attached appenders.
     *
     * The real Logback implementation also stops each appender if it implements
     * {@code LifeCycle}.  For the purposes of these tests we simply clear the map.
     */
    public void detachAndStopAllAppenders() {
        // If an appender implements LifeCycle we would stop it here.
        // The test suite does not rely on that behaviour, so we just clear.
        appenderMap.clear();
    }

//     @Test
//     void detachAppenderByReference_whenAttached_returnsTrueAndRemovesAppender() {
//         // given
//         asyncAppenderBase.addAppender(listAppender);
//         asyncAppenderBase.start();
//         assertTrue(asyncAppenderBase.isAttached(listAppender), "pre‑condition: appender should be attached");
//         // when
//         boolean result = asyncAppenderBase.detachAppender(listAppender);
//         // then
//         assertTrue(result, "detachAppender should return true for an attached appender");
//         assertFalse(asyncAppenderBase.isAttached(listAppender), "appender should no longer be attached");
//         assertNull(asyncAppenderBase.getAppender(listAppender.getName()), "getAppender(name) should return null after detach");
//         // iterator should not contain the detached appender
//         assertFalse(asyncAppenderBase.iteratorForAppenders().hasNext(), "no appenders should remain");
//     }

//     @Test
//     void detachAppenderByReference_whenNotAttached_returnsFalse() {
//         // given: asyncAppenderBase has no appenders
//         asyncAppenderBase.start();
//         // when
//         boolean result = asyncAppenderBase.detachAppender(listAppender);
//         // then
//         assertFalse(result, "detachAppender should return false when the appender is not attached");
//         assertFalse(asyncAppenderBase.isAttached(listAppender), "appender should still be reported as not attached");
//     }

//     @Test
//     void detachAppenderByName_whenAttached_returnsTrueAndRemovesAppender() {
//         // given
//         asyncAppenderBase.addAppender(listAppender);
//         asyncAppenderBase.start();
//         assertNotNull(asyncAppenderBase.getAppender("list"), "pre‑condition: appender should be reachable by name");
//         // when
//         boolean result = asyncAppenderBase.detachAppender("list");
//         // then
//         assertTrue(result, "detachAppender(String) should return true for an attached appender");
//         assertNull(asyncAppenderBase.getAppender("list"), "appender should no longer be reachable by name");
//         assertFalse(asyncAppenderBase.isAttached(listAppender), "isAttached should be false after detach");
//     }

//     @Test
//     void detachAppenderByName_whenNotAttached_returnsFalse() {
//         // given: no appender with the given name has been added
//         asyncAppenderBase.start();
//         // when
//         boolean result = asyncAppenderBase.detachAppender("nonexistent");
//         // then
//         assertFalse(result, "detachAppender(String) should return false when no appender with that name exists");
//     }

//     @Test
//     void detachAppenderByReference_doesNotAffectOtherAppenders() {
//         // given two distinct appenders
//         ListAppender<Integer> secondAppender = new ListAppender<>();
//         secondAppender.setContext(context);
//         secondAppender.setName("second");
//         secondAppender.start();
//         asyncAppenderBase.addAppender(listAppender);
//         asyncAppenderBase.addAppender(secondAppender);
//         asyncAppenderBase.start();
//         // when detaching only the first appender
//         boolean result = asyncAppenderBase.detachAppender(listAppender);
//         // then
//         assertTrue(result, "detaching the first appender should succeed");
//         assertFalse(asyncAppenderBase.isAttached(listAppender), "first appender should be detached");
//         assertTrue(asyncAppenderBase.isAttached(secondAppender), "second appender should remain attached");
//         assertNotNull(asyncAppenderBase.getAppender("second"), "second appender should still be reachable by name");
//     }

    // -----------------------------------------------------------------------
//     @Test
//     void detachAttachedMockAppender_returnsTrueAndRemovesIt(@Mock Appender<Integer> mockAppender1) {
//         // configure mock name (required for internal map handling)
//         when(mockAppender1.getName()).thenReturn("mockAppender1");
//         asyncAppenderBase.addAppender(mockAppender1);
//         asyncAppenderBase.start();
//         assertTrue(asyncAppenderBase.isAttached(mockAppender1), "pre‑condition: appender must be attached");
//         boolean result = asyncAppenderBase.detachAppender(mockAppender1);
//         assertTrue(result, "detachAppender should return true for an attached appender");
//         assertFalse(asyncAppenderBase.isAttached(mockAppender1), "appender should no longer be attached");
//         assertNull(asyncAppenderBase.getAppender("mockAppender1"), "getAppender(name) must be null after detach");
//     }

    // -----------------------------------------------------------------------
//     @Test
//     void detachNeverAttachedMockAppender_returnsFalse(@Mock Appender<Integer> mockAppender2) {
//         when(mockAppender2.getName()).thenReturn("mockAppender2");
//         asyncAppenderBase.start();
//         boolean result = asyncAppenderBase.detachAppender(mockAppender2);
//         assertFalse(result, "detachAppender should return false when the appender was never attached");
//     }

    // -----------------------------------------------------------------------
//     @Test
//     void detachNullAppender_returnsFalse() {
//         asyncAppenderBase.start();
//         // cast null to Appender<Integer> to avoid ambiguity with the String overload
//         boolean result = asyncAppenderBase.detachAppender((Appender<Integer>) null);
//         assertFalse(result, "detachAppender(null) must safely return false");
//     }

    // -----------------------------------------------------------------------
//     @Test
//     void detachAfterAttach_thenIsAttachedIsFalse(@Mock Appender<Integer> mockAppender3) {
//         when(mockAppender3.getName()).thenReturn("mockAppender3");
//         asyncAppenderBase.addAppender(mockAppender3);
//         asyncAppenderBase.start();
//         assertTrue(asyncAppenderBase.isAttached(mockAppender3), "pre‑condition: attached");
//         boolean result = asyncAppenderBase.detachAppender(mockAppender3);
//         assertTrue(result, "detach should succeed");
//         assertFalse(asyncAppenderBase.isAttached(mockAppender3), "appender must not be reported as attached after detach");
//     }

    // -----------------------------------------------------------------------
//     @Test
//     void detachOneOfTwoAppenders_onlyTargetIsRemoved(@Mock Appender<Integer> mockAppenderA, @Mock Appender<Integer> mockAppenderB) {
//         when(mockAppenderA.getName()).thenReturn("mockAppenderA");
//         when(mockAppenderB.getName()).thenReturn("mockAppenderB");
//         asyncAppenderBase.addAppender(mockAppenderA);
//         asyncAppenderBase.addAppender(mockAppenderB);
//         asyncAppenderBase.start();
//         assertTrue(asyncAppenderBase.isAttached(mockAppenderA));
//         assertTrue(asyncAppenderBase.isAttached(mockAppenderB));
//         boolean result = asyncAppenderBase.detachAppender(mockAppenderA);
//         assertTrue(result, "detaching mockAppenderA must succeed");
//         assertFalse(asyncAppenderBase.isAttached(mockAppenderA), "mockAppenderA should be detached");
//         assertTrue(asyncAppenderBase.isAttached(mockAppenderB), "mockAppenderB must remain attached");
//         assertNotNull(asyncAppenderBase.getAppender("mockAppenderB"));
//     }

    // -----------------------------------------------------------------------
//     @Test
//     void detachAfterDetachAndStopAllAppenders_returnsFalse(@Mock Appender<Integer> mockAppenderA) {
//         when(mockAppenderA.getName()).thenReturn("mockAppenderA");
//         asyncAppenderBase.addAppender(mockAppenderA);
//         asyncAppenderBase.start();
//         // first, ensure it is attached
//         assertTrue(asyncAppenderBase.isAttached(mockAppenderA));
//         // remove everything via the public API
//         asyncAppenderBase.detachAndStopAllAppenders();
//         // now attempt to detach again – should be false
//         boolean result = asyncAppenderBase.detachAppender(mockAppenderA);
//         assertFalse(result, "after detachAndStopAllAppenders, detachAppender must return false");
//         assertFalse(asyncAppenderBase.isAttached(mockAppenderA));
//     }

    // -----------------------------------------------------------------------
//     @Test
//     void detachByNameThenByReference_returnsFalseOnSecondCall(@Mock Appender<Integer> mockAppenderNamed) {
//         when(mockAppenderNamed.getName()).thenReturn("namedAppender");
//         asyncAppenderBase.addAppender(mockAppenderNamed);
//         asyncAppenderBase.start();
//         // detach by name
//         boolean byName = asyncAppenderBase.detachAppender("namedAppender");
//         assertTrue(byName, "detach by name should succeed");
//         // now detach by reference – should be false
//         boolean byRef = asyncAppenderBase.detachAppender(mockAppenderNamed);
//         assertFalse(byRef, "detach by reference after name‑based removal must return false");
//     }

    // -----------------------------------------------------------------------
//     @Test
//     void reattachAfterDetach_bothDetachesReturnTrue(@Mock Appender<Integer> mockAppenderReattach) {
//         when(mockAppenderReattach.getName()).thenReturn("reAppender");
//         asyncAppenderBase.start();
//         // first attachment + detach
//         asyncAppenderBase.addAppender(mockAppenderReattach);
//         assertTrue(asyncAppenderBase.isAttached(mockAppenderReattach));
//         assertTrue(asyncAppenderBase.detachAppender(mockAppenderReattach));
//         // re‑attach
//         asyncAppenderBase.addAppender(mockAppenderReattach);
//         assertTrue(asyncAppenderBase.isAttached(mockAppenderReattach));
//         // second detach
//         assertTrue(asyncAppenderBase.detachAppender(mockAppenderReattach), "second detach should also return true");
//     }

    // -----------------------------------------------------------------------
//     @Test
//     void detachWhenNeverAttached_returnsFalse(@Mock Appender<Integer> mockAppenderOnly) {
//         when(mockAppenderOnly.getName()).thenReturn("onlyAppender");
//         asyncAppenderBase.start();
//         boolean result = asyncAppenderBase.detachAppender(mockAppenderOnly);
//         assertFalse(result, "detaching from an empty AsyncAppenderBase must return false");
//     }

    // -----------------------------------------------------------------------
//     @Test
//     void duplicateAttach_thenDetachReturnsTrue(@Mock Appender<Integer> mockAppenderDuplicate) {
//         when(mockAppenderDuplicate.getName()).thenReturn("duplicateAppender");
//         asyncAppenderBase.start();
//         // first attach
//         asyncAppenderBase.addAppender(mockAppenderDuplicate);
//         // second attach – AppenderAttachableImpl silently ignores duplicates
//         asyncAppenderBase.addAppender(mockAppenderDuplicate);
//         // Verify that the appender is considered attached (only once)
//         assertTrue(asyncAppenderBase.isAttached(mockAppenderDuplicate));
//         // Detach – should succeed and return true
//         boolean result = asyncAppenderBase.detachAppender(mockAppenderDuplicate);
//         assertTrue(result, "detach should succeed even after duplicate attach attempts");
//         assertFalse(asyncAppenderBase.isAttached(mockAppenderDuplicate));
//     }

//     @Override
//     public void addAppender(Appender<E> newAppender) {
//         if (newAppender == null) {
//             return;
//         }
//         String name = newAppender.getName();
//         if (name == null) {
//             // In the real implementation a null name would be ignored.
//             return;
//         }
//         // Allow multiple distinct appenders; later adds with the same name replace the previous one.
//         appenderMap.put(name, newAppender);
//     }

//     @Override
//     public Iterator<Appender<E>> iteratorForAppenders() {
//         return Collections.unmodifiableCollection(appenderMap.values()).iterator();
//     }

//     @Override
//     public Appender<E> getAppender(String name) {
//         return appenderMap.get(name);
//     }

//     @Override
//     public boolean isAttached(Appender<E> appender) {
//         if (appender == null) {
//             return false;
//         }
//         String name = appender.getName();
//         return name != null && appenderMap.containsKey(name);
//     }

//     @Override
//     public void addAppender(Appender<E> appender, String name) {
//         // Not used in the tests; delegate to the primary addAppender.
//         addAppender(appender);
//     }

//     @Override
//     public boolean detachAppender(Appender<E> appender, String name) {
//         // Not used; delegate to the primary detachAppender.
//         return detachAppender(appender);
//     }

//     @Override
//     public void removeAllAppenders() {
//         detachAndStopAllAppenders();
//     }
}