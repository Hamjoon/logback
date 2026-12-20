package ch.qos.logback.core;

import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.util.FileSize;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FileAppender_checkForFileCollisionInPreviousFileAppenders_Test {

    /**
     * Mocked Logback context – the only external dependency used by the method under test.
     */
    @Mock
    Context mockContext;

    /**
     * The concrete appender used in the tests (spied to verify protected calls).
     */
    TestFileAppender appender;

    /**
     * A spy wrapper around {@code appender} so that we can verify protected method calls.
     */
    TestFileAppender spyAppender;

    /**
     * Helper concrete class – only {@code writeOut} needs an implementation.
     */
    static class TestFileAppender extends FileAppender<String> {

        @Override
        protected void writeOut(String event) {
            // No‑op – not needed for these tests.
        }
    }

    /**
     * Helper map that throws {@link ConcurrentModificationException} when a put
     * occurs after an iterator has been obtained from {@link #entrySet()}.
     */
    private static class ConcurrentModifyingMap implements Map<String, String> {

        private final Map<String, String> delegate = new HashMap<>();

        private boolean iterating = false;

        @Override
        public Set<Entry<String, String>> entrySet() {
            return new AbstractSet<>() {

                @Override
                public Iterator<Entry<String, String>> iterator() {
                    iterating = true;
                    Iterator<Entry<String, String>> it = delegate.entrySet().iterator();
                    return new Iterator<>() {

                        @Override
                        public boolean hasNext() {
                            return it.hasNext();
                        }

                        @Override
                        public Entry<String, String> next() {
                            return it.next();
                        }

                        @Override
                        public void remove() {
                            it.remove();
                        }
                    };
                }

                @Override
                public int size() {
                    return delegate.size();
                }
            };
        }

        @Override
        public String put(String key, String value) {
            if (iterating) {
                throw new ConcurrentModificationException("Simulated concurrent modification");
            }
            return delegate.put(key, value);
        }

        // ---- Boiler‑plate delegations (only the methods used by the test are fully implemented) ----
        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public boolean isEmpty() {
            return delegate.isEmpty();
        }

        @Override
        public boolean containsKey(Object key) {
            return delegate.containsKey(key);
        }

        @Override
        public boolean containsValue(Object value) {
            return delegate.containsValue(value);
        }

        @Override
        public String get(Object key) {
            return delegate.get(key);
        }

        @Override
        public String remove(Object key) {
            return delegate.remove(key);
        }

        @Override
        public void putAll(Map<? extends String, ? extends String> m) {
            delegate.putAll(m);
        }

        @Override
        public void clear() {
            delegate.clear();
        }

        @Override
        public Set<String> keySet() {
            return delegate.keySet();
        }

        @Override
        public Collection<String> values() {
            return delegate.values();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh appender for every test.
        appender = new TestFileAppender();
        appender.setContext(mockContext);
        // Wrap it in a Mockito spy to be able to verify protected method invocations.
        spyAppender = spy(appender);
        appender = new TestFileAppender();
        appender.setContext(mockContext);
        spyAppender = spy(appender);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference.
        clearInvocations(mockContext);
        clearInvocations(mockContext);
    }

    @Test
    void whenFileNameIsNull_thenReturnsFalseAndDoesNotTouchContext() {
        // GIVEN – fileName is not set (null)
        // (no call to setFile)
        // WHEN
        boolean result = spyAppender.checkForFileCollisionInPreviousFileAppenders();
        // THEN
        assertFalse(result, "Method should return false when fileName is null");
        // No interaction with the context should have happened.
        verifyNoInteractions(mockContext);
        // No error should be reported.
        verify(spyAppender, never()).addErrorForCollision(anyString(), anyString(), anyString());
    }

    @Test
    void whenCollisionMapIsNull_thenReturnsFalse() {
        // GIVEN – a file name is set but the context does NOT contain the collision map.
        spyAppender.setFile("log.txt");
        when(mockContext.getObject(CoreConstants.FA_FILENAME_COLLISION_MAP)).thenReturn(null);
        // WHEN
        boolean result = spyAppender.checkForFileCollisionInPreviousFileAppenders();
        // THEN
        assertFalse(result, "Method should return false when the collision map is null");
        verify(mockContext).getObject(CoreConstants.FA_FILENAME_COLLISION_MAP);
        verify(spyAppender, never()).addErrorForCollision(anyString(), anyString(), anyString());
    }

    @Test
    void whenNoCollisionDetected_thenReturnsFalseAndAddsEntryIfNameSet() {
        // GIVEN – a file name and a non‑null map that does NOT contain a collision.
        spyAppender.setFile("app.log");
        Map<String, String> map = new HashMap<>();
        when(mockContext.getObject(CoreConstants.FA_FILENAME_COLLISION_MAP)).thenReturn(map);
        // set a name so that the method stores the entry in the map
        spyAppender.setName("myAppender");
        // WHEN
        boolean result = spyAppender.checkForFileCollisionInPreviousFileAppenders();
        // THEN
        assertFalse(result, "Method should return false when no collision is present");
        assertEquals("app.log", map.get("myAppender"), "When a name is set the map must be updated with the current file name");
        verify(spyAppender, never()).addErrorForCollision(anyString(), anyString(), anyString());
    }

    @Test
    void whenCollisionDetected_thenReturnsTrueAndReportsError() {
        // GIVEN – a file name that already exists in the collision map under a different appender.
        spyAppender.setFile("shared.log");
        Map<String, String> map = new HashMap<>();
        // simulate previous appender using the same file
        map.put("otherAppender", "shared.log");
        when(mockContext.getObject(CoreConstants.FA_FILENAME_COLLISION_MAP)).thenReturn(map);
        spyAppender.setName("currentAppender");
        // WHEN
        boolean result = spyAppender.checkForFileCollisionInPreviousFileAppenders();
        // THEN
        assertTrue(result, "Method should return true when a collision is detected");
        // The map should still contain the previous entry; the current appender name is also stored.
        assertEquals("shared.log", map.get("currentAppender"));
        // Verify that the protected error‑reporting method was called exactly once with expected args.
        verify(spyAppender, times(1)).addErrorForCollision(eq("File"), eq("shared.log"), eq("otherAppender"));
    }

    @Test
    void whenNameIsNull_mapIsNotUpdated() {
        // GIVEN – name is null, map already contains a different entry
        spyAppender.setFile("log.txt");
        Map<String, String> map = new HashMap<>();
        map.put("appenderA", "other.log");
        when(mockContext.getObject(CoreConstants.FA_FILENAME_COLLISION_MAP)).thenReturn(map);
        // deliberately do NOT call setName (leaves name == null)
        // WHEN
        boolean result = spyAppender.checkForFileCollisionInPreviousFileAppenders();
        // THEN
        assertFalse(result, "No collision should be detected");
        assertFalse(map.containsKey(null), "Map must not be updated when appender name is null");
        verify(spyAppender, never()).addErrorForCollision(anyString(), anyString(), anyString());
    }

    @Test
    void whenMultipleEntriesOneCollision_thenReturnsTrueAndReportsCorrectAppender() {
        // GIVEN – several previous entries, only one collides
        spyAppender.setFile("common.log");
        Map<String, String> map = new HashMap<>();
        map.put("appenderA", "a.log");
        // colliding entry
        map.put("appenderB", "common.log");
        map.put("appenderD", "d.log");
        when(mockContext.getObject(CoreConstants.FA_FILENAME_COLLISION_MAP)).thenReturn(map);
        spyAppender.setName("appenderC");
        // WHEN
        boolean result = spyAppender.checkForFileCollisionInPreviousFileAppenders();
        // THEN
        assertTrue(result, "Collision should be detected");
        assertEquals("common.log", map.get("appenderC"));
        verify(spyAppender, times(1)).addErrorForCollision(eq("File"), eq("common.log"), eq("appenderB"));
    }

    @Test
    void whenContextIsNull_thenNPEIsThrown() {
        // GIVEN – explicitly set a null context
        spyAppender.setContext(null);
        spyAppender.setFile("log.txt");
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> spyAppender.checkForFileCollisionInPreviousFileAppenders(), "Calling the method with a null context should throw NPE");
    }

    @Test
    void whenCollisionMapContainsNullValue_thenNoExceptionAndNoCollision() {
        // GIVEN – map entry with a null value (file name)
        spyAppender.setFile("log.txt");
        Map<String, String> map = new HashMap<>();
        // null value
        map.put("appenderA", null);
        when(mockContext.getObject(CoreConstants.FA_FILENAME_COLLISION_MAP)).thenReturn(map);
        spyAppender.setName("appenderB");
        // WHEN
        boolean result = spyAppender.checkForFileCollisionInPreviousFileAppenders();
        // THEN
        // The implementation uses fileName.equals(entry.getValue()) which safely returns false.
        assertFalse(result, "No collision should be reported when map value is null");
        assertEquals("log.txt", map.get("appenderB"));
        verify(spyAppender, never()).addErrorForCollision(anyString(), anyString(), anyString());
    }

    @Test
    void whenContextReturnsNonMapObject_thenClassCastExceptionIsThrown() {
        // GIVEN – context returns an Integer instead of a Map
        spyAppender.setFile("log.txt");
        when(mockContext.getObject(CoreConstants.FA_FILENAME_COLLISION_MAP)).thenReturn(12345);
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> spyAppender.checkForFileCollisionInPreviousFileAppenders(), "A non‑Map object in the context should cause a ClassCastException");
    }

    @Test
    void whenPreviousFilesMapIsUnmodifiable_thenUnsupportedOperationExceptionIsThrown() {
        // GIVEN – an unmodifiable map and a non‑null name (causes a put)
        spyAppender.setFile("log.txt");
        Map<String, String> mutable = new HashMap<>();
        Map<String, String> unmodifiable = Collections.unmodifiableMap(mutable);
        when(mockContext.getObject(CoreConstants.FA_FILENAME_COLLISION_MAP)).thenReturn(unmodifiable);
        spyAppender.setName("appenderX");
        // WHEN / THEN
        assertThrows(UnsupportedOperationException.class, () -> spyAppender.checkForFileCollisionInPreviousFileAppenders(), "Attempting to put into an unmodifiable map must throw UnsupportedOperationException");
    }

    @Test
    void whenConcurrentModificationDuringIteration_thenConcurrentModificationExceptionIsThrown() {
        // GIVEN – map that throws CME on put after iteration started
        spyAppender.setFile("log.txt");
        ConcurrentModifyingMap map = new ConcurrentModifyingMap();
        // pre‑populate to ensure iteration has at least one entry
        map.put("existing", "log.txt");
        when(mockContext.getObject(CoreConstants.FA_FILENAME_COLLISION_MAP)).thenReturn(map);
        spyAppender.setName("newAppender");
        // WHEN / THEN
        assertThrows(ConcurrentModificationException.class, () -> spyAppender.checkForFileCollisionInPreviousFileAppenders(), "A concurrent modification during iteration should propagate as ConcurrentModificationException");
    }
}