package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.util.Collection;
import java.util.Set;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AbstractComponentTracker_getOrCreate_Test {

    /**
     * Spy of the concrete tracker so we can verify interactions.
     */
    private StringComponentTracker trackerSpy;

    /* --------------------------------------------------------------------- *
     *  Simple concrete tracker used for the majority of tests.
     * --------------------------------------------------------------------- */
    static class StringComponentTracker extends AbstractComponentTracker<String> {

        @Override
        protected String buildComponent(String key) {
            // Component is just a string that contains the key – easy to assert.
            return "Component-" + key;
        }

        @Override
        protected boolean isComponentStale(String c) {
            return false;
        }

        @Override
        protected void processPriorToRemoval(String component) {
            // No‑op for this test implementation.
        }
    }

    /* --------------------------------------------------------------------- *
     *  8. buildComponent exception propagation – IllegalStateException.
     * --------------------------------------------------------------------- */
    static class ExceptionThrowingTracker extends AbstractComponentTracker<String> {

        @Override
        protected String buildComponent(String key) {
            if ("exceptionKey".equals(key)) {
                throw new IllegalStateException("forced");
            }
            if ("runtimeErrorKey".equals(key)) {
                throw new RuntimeException("forced runtime");
            }
            return "Component-" + key;
        }

        @Override
        protected boolean isComponentStale(String c) {
            return false;
        }

        @Override
        protected void processPriorToRemoval(String component) {
        }
    }

    /* --------------------------------------------------------------------- *
     *  9. buildComponent returns null – getOrCreate should return null and
     *     store the entry without failing.
     * --------------------------------------------------------------------- */
    static class NullReturningTracker extends AbstractComponentTracker<String> {

        @Override
        protected String buildComponent(String key) {
            if ("nullComponentKey".equals(key)) {
                return null;
            }
            return "Component-" + key;
        }

        @Override
        protected boolean isComponentStale(String c) {
            return false;
        }

        @Override
        protected void processPriorToRemoval(String component) {
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh spy before each test to avoid cross‑test interference.
        StringComponentTracker realTracker = new StringComponentTracker();
        trackerSpy = Mockito.spy(realTracker);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy to release any retained state.
        trackerSpy = null;
    }

    @Test
    void getOrCreate_createsNewComponentWhenKeyAbsent() {
        // GIVEN
        String key = "alpha";
        long timestamp = System.currentTimeMillis();
        // WHEN
        String component = trackerSpy.getOrCreate(key, timestamp);
        // THEN
        assertNotNull(component, "Component should not be null");
        assertEquals("Component-" + key, component, "Component should be built using the key");
        // The tracker should now contain exactly one component.
        assertEquals(1, trackerSpy.getComponentCount(), "Component count should be 1 after first insertion");
        // The key should be present in the set of all keys.
        Set<String> keys = trackerSpy.allKeys();
        assertTrue(keys.contains(key), "Tracker should contain the inserted key");
        // Verify that buildComponent was invoked exactly once.
        verify(trackerSpy, times(1)).buildComponent(key);
    }

    @Test
    void getOrCreate_returnsExistingComponentAndUpdatesTimestampWhenKeyPresent() {
        // GIVEN
        String key = "beta";
        long firstTimestamp = System.currentTimeMillis();
        String firstComponent = trackerSpy.getOrCreate(key, firstTimestamp);
        assertNotNull(firstComponent);
        // Reset interactions so we can verify calls for the second invocation only.
        clearInvocations(trackerSpy);
        // WHEN – invoke again with the same key but a newer timestamp
        // 10 seconds later
        long secondTimestamp = firstTimestamp + 10_000L;
        String secondComponent = trackerSpy.getOrCreate(key, secondTimestamp);
        // THEN
        assertSame(firstComponent, secondComponent, "The same component instance should be returned for an existing key");
        // Component count must remain 1.
        assertEquals(1, trackerSpy.getComponentCount(), "Component count should stay at 1 when the same key is used again");
        // Verify that buildComponent was NOT called the second time.
        verify(trackerSpy, never()).buildComponent(key);
        // The timestamp update cannot be observed directly (it is private), but the
        // absence of a second buildComponent call confirms that the entry was reused.
    }

    @Test
    void getOrCreate_multipleDistinctKeysCreateSeparateComponents() {
        // GIVEN
        String key1 = "gamma";
        String key2 = "delta";
        long ts1 = System.currentTimeMillis();
        long ts2 = ts1 + 5_000L;
        // WHEN
        String comp1 = trackerSpy.getOrCreate(key1, ts1);
        String comp2 = trackerSpy.getOrCreate(key2, ts2);
        // THEN
        assertNotEquals(comp1, comp2, "Different keys must yield different component instances");
        assertEquals(2, trackerSpy.getComponentCount(), "Two distinct keys should result in a component count of 2");
        Set<String> keys = trackerSpy.allKeys();
        assertTrue(keys.contains(key1) && keys.contains(key2), "Both keys should be present in the tracker's key set");
        // Verify each key caused exactly one buildComponent call.
        verify(trackerSpy, times(1)).buildComponent(key1);
        verify(trackerSpy, times(1)).buildComponent(key2);
    }

    /* --------------------------------------------------------------------- *
     *  3. Null key handling – should propagate NullPointerException.
     * --------------------------------------------------------------------- */
    @Test
    void getOrCreate_nullKey_throwsNullPointerException() {
        // Arrange the spy to throw NPE when buildComponent receives a null key.
        doThrow(new NullPointerException("key is null")).when(trackerSpy).buildComponent(isNull());
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> trackerSpy.getOrCreate(null, 1234L));
        // Verify that buildComponent was indeed invoked (and threw).
        verify(trackerSpy, times(1)).buildComponent(null);
    }

    /* --------------------------------------------------------------------- *
     *  4. Timestamp edge cases – zero, negative, Long.MAX_VALUE.
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "key={0}, timestamp={1}")
    @CsvSource({ "edgeZero,0", "edgeNegative,-1", "edgeMax,9223372036854775807" })
    void getOrCreate_timestampEdgeCases(String key, long timestamp) {
        // First call creates the component.
        String comp = trackerSpy.getOrCreate(key, timestamp);
        assertNotNull(comp);
        assertEquals("Component-" + key, comp);
        assertEquals(1, trackerSpy.getComponentCount());
        // Second call with a different timestamp should not rebuild.
        clearInvocations(trackerSpy);
        String comp2 = trackerSpy.getOrCreate(key, timestamp + 10);
        assertSame(comp, comp2);
        verify(trackerSpy, never()).buildComponent(key);
    }

    /* --------------------------------------------------------------------- *
     *  5. Empty string key handling.
     * --------------------------------------------------------------------- */
    @Test
    void getOrCreate_emptyStringKey_createsAndReusesComponent() {
        String key = "";
        long ts1 = 1234L;
        String comp1 = trackerSpy.getOrCreate(key, ts1);
        assertNotNull(comp1);
        assertEquals("Component-", comp1);
        clearInvocations(trackerSpy);
        long ts2 = 5678L;
        String comp2 = trackerSpy.getOrCreate(key, ts2);
        assertSame(comp1, comp2);
        verify(trackerSpy, never()).buildComponent(key);
    }

    /* --------------------------------------------------------------------- *
     *  6. Entry present in lingerersMap – after endOfLife the entry should be
     *     found by getOrCreate without rebuilding.
     * --------------------------------------------------------------------- */
    @Test
    void getOrCreate_entryInLingerersMap_isReused() {
        String key = "lingerKey";
        long ts1 = 1000L;
        // First insertion goes into liveMap.
        String comp1 = trackerSpy.getOrCreate(key, ts1);
        assertNotNull(comp1);
        verify(trackerSpy, times(1)).buildComponent(key);
        // Move the entry to lingerersMap.
        trackerSpy.endOfLife(key);
        // liveMap is now empty
        assertEquals(0, trackerSpy.getComponentCount());
        clearInvocations(trackerSpy);
        long ts2 = 2000L;
        String comp2 = trackerSpy.getOrCreate(key, ts2);
        assertSame(comp1, comp2);
        // No second buildComponent call.
        verify(trackerSpy, never()).buildComponent(key);
        // After reuse the entry should be back in liveMap.
        assertEquals(1, trackerSpy.getComponentCount());
        assertTrue(trackerSpy.allKeys().contains(key));
    }

    /* --------------------------------------------------------------------- *
     *  7. Multiple rapid calls with same key and varying timestamps.
     * --------------------------------------------------------------------- */
    @Test
    void getOrCreate_multipleRapidCallsSameKey_updatesTimestampOnly() {
        String key = "rapidKey";
        String first = trackerSpy.getOrCreate(key, 10L);
        assertNotNull(first);
        clearInvocations(trackerSpy);
        String second = trackerSpy.getOrCreate(key, 20L);
        assertSame(first, second);
        verify(trackerSpy, never()).buildComponent(key);
        clearInvocations(trackerSpy);
        String third = trackerSpy.getOrCreate(key, 30L);
        assertSame(first, third);
        verify(trackerSpy, never()).buildComponent(key);
    }

    @Test
    void getOrCreate_buildComponentThrowsIllegalStateException_propagates() {
        ExceptionThrowingTracker tracker = new ExceptionThrowingTracker();
        assertThrows(IllegalStateException.class, () -> tracker.getOrCreate("exceptionKey", 12345L));
    }

    @Test
    void getOrCreate_buildComponentThrowsRuntimeException_propagates() {
        ExceptionThrowingTracker tracker = new ExceptionThrowingTracker();
        assertThrows(RuntimeException.class, () -> tracker.getOrCreate("runtimeErrorKey", 67890L));
    }

    @Test
    void getOrCreate_buildComponentReturnsNull_returnsNull() {
        NullReturningTracker tracker = new NullReturningTracker();
        String result = tracker.getOrCreate("nullComponentKey", 5555L);
        assertNull(result, "Expected null when buildComponent returns null");
        // The entry should still be stored; component count counts entries regardless of null value.
        assertEquals(1, tracker.getComponentCount());
        assertTrue(tracker.allKeys().contains("nullComponentKey"));
    }
}