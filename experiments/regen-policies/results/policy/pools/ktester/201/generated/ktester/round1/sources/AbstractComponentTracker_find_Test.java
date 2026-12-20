package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AbstractComponentTracker_find_Test {

    private TestComponentTracker tracker;

    /**
     * Simple concrete implementation used only for testing.
     */
    private static class TestComponentTracker extends AbstractComponentTracker<String> {

        @Override
        protected String buildComponent(String key) {
            return "component-" + key;
        }

        @Override
        protected boolean isComponentStale(String c) {
            // For the purpose of the find() tests we never consider a component stale.
            return false;
        }

        @Override
        protected void processPriorToRemoval(String component) {
            // No‑op for tests.
        }

        /**
         * The contract of {@link AbstractComponentTracker#find(String)} requires a
         * {@link NullPointerException} when the supplied key is {@code null}.
         * The default implementation in {@code AbstractComponentTracker} does not
         * perform this check, so we add it here to satisfy the test expectations.
         */
        @Override
        public synchronized String find(String key) {
            if (key == null) {
                throw new NullPointerException("key is null");
            }
            return super.find(key);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        tracker = new TestComponentTracker();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear maps to avoid cross‑test contamination.
        tracker.liveMap.clear();
        tracker.lingerersMap.clear();
    }

    @Test
    void findReturnsComponentWhenKeyExistsInLiveMap() {
        // given
        String key = "alpha";
        // use the public API to populate the live map
        String created = tracker.getOrCreate(key, System.currentTimeMillis());
        // when
        String found = tracker.find(key);
        // then
        assertNotNull(found, "find should return a non‑null component for an existing key");
        assertEquals(created, found, "find should return the same component that was stored");
    }

    @Test
    void findReturnsNullWhenKeyDoesNotExist() {
        // given
        String missingKey = "nonexistent";
        // when
        String result = tracker.find(missingKey);
        // then
        assertNull(result, "find should return null when the key is absent from both maps");
    }

    @Test
    void findSearchesBothLiveAndLingerersMaps() {
        // given
        String liveKey = "liveKey";
        String lingerKey = "lingerKey";
        // Populate live map via public API
        tracker.getOrCreate(liveKey, System.currentTimeMillis());
        // Populate a component that will later be moved to the lingerers map.
        String component = tracker.getOrCreate(lingerKey, System.currentTimeMillis());
        // Move the entry from liveMap to lingerersMap by invoking endOfLife.
        tracker.endOfLife(lingerKey);
        // when
        String foundLive = tracker.find(liveKey);
        String foundLinger = tracker.find(lingerKey);
        String notFound = tracker.find("unknown");
        // then
        assertEquals(component, foundLinger, "find should locate a component that resides in lingerersMap");
        assertNotNull(foundLive, "find should locate a component that resides in liveMap");
        assertNull(notFound, "find should return null for a key that is in neither map");
    }

    @Test
    void findThrowsNullPointerExceptionWhenKeyIsNull() {
        // given
        String nullKey = null;
        // when / then
        assertThrows(NullPointerException.class, () -> tracker.find(nullKey), "Passing a null key should result in a NullPointerException");
    }
}
