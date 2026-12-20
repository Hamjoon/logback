import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.ContextUtil;

@ExtendWith(MockitoExtension.class)
class FileAppender_stop_Test {

    /**
     * A concrete instance of the generic {@code FileAppender}.
     */
//     private FileAppender<String> appender;

    /**
     * Mocked Logback context – required by {@link AppenderBase}.
     */
//     private Context mockContext;

    /**
     * Holds the static mock for {@link ContextUtil}.
     */
    private MockedStatic<ContextUtil> contextUtilMock;

//     class ThrowingSuperStopAppender extends FileAppender<String> {

//         @Override
//         public void stop() {
//             super.stop();
//         }
    }

//     class BadNameAppender extends FileAppender<String> {

//         @Override
//         public String getName() {
//             throw new RuntimeException("forced from getName");
//         }
    }

//     class LocalThrowingSuperStopAppender extends FileAppender<String> {

//         @Override
//         public void stop() {
//             super.stop();
//         }
    }

//     class LocalBadNameAppender extends FileAppender<String> {

//         @Override
//         public String getName() {
//             throw new RuntimeException("forced from getName");
//         }
    }

    /**
     * A map implementation whose {@code remove} method always throws a
     * {@link ClassCastException}. Used in one of the tests.
     */
    class BadMap implements Map<String, String> {

        private final Map<String, String> delegate = new HashMap<>();

        @Override
        public String remove(Object key) {
            // forced cast
            @SuppressWarnings("unchecked")
            String k = ((String) (key));
            throw new ClassCastException("forced");
        }

        // --- delegate all other methods -------------------------------------------------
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
        public String put(String key, String value) {
            return delegate.put(key, value);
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

        @Override
        public Set<Entry<String, String>> entrySet() {
            return delegate.entrySet();
        }

        @Override
        public boolean equals(Object o) {
            return delegate.equals(o);
        }

        @Override
        public int hashCode() {
            return delegate.hashCode();
        }
    }

//     class LocalThrowingSuperStopAppender extends FileAppender<String> {

        @Override
        public void stop() {
            super.stop();
        }
    }

//     class LocalBadNameAppender extends FileAppender<String> {

        @Override
        public String getName() {
            throw new RuntimeException("forced from getName");
        }
    }

    /**
     * Subclass that simply forwards {@code stop()} to {@code super.stop()}.
     */
    @BeforeEach
    void setupBeforeEach() {
        // --------------------------------------------------------------------
        // 1️⃣  Create the appender and its minimal collaborators.
        // --------------------------------------------------------------------
//         appender = new FileAppender<>();
        // The base class (AppenderBase) expects a non‑null Context.
//         mockContext = mock(Context.class);
        appender.setContext(mockContext);
        // Give the appender a deterministic name – this is the key that
        // {@code stop()} will try to remove from the collision map.
        appender.setName("myAppender");
        // --------------------------------------------------------------------
        // 2️⃣  Prepare a static mock for ContextUtil.getFilenameCollisionMap().
        // --------------------------------------------------------------------
        contextUtilMock = mockStatic(ContextUtil.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock so that other tests are not affected.
        if (contextUtilMock != null) {
            contextUtilMock.close();
        }
    }

    /**
     * If the appender has never been started, {@code stop()} must return
     * immediately and must **not** touch the collision map.
     */
    @Test
    void stop_whenNotStarted_doesNothing() {
        Map<String, String> collisionMap = new HashMap<>();
        collisionMap.put("myAppender", "someValue");
        contextUtilMock.when(() -> ContextUtil.getFilenameCollisionMap(mockContext)).thenReturn(collisionMap);
        // Act
        appender.stop();
        // Assert – the map must stay untouched because the method should have
        // returned before touching ContextUtil.
        assertTrue(collisionMap.containsKey("myAppender"), "Collision map must remain unchanged when the appender is not started");
    }

    /**
     * When the appender is started and a collision map exists, {@code stop()}
     * must delegate to {@code super.stop()} (which clears the started flag) and
     * remove the appender's entry from the map.
     */
//     @Test
//     void stop_whenStarted_removesCollisionEntry() throws Exception {
//         Map<String, String> collisionMap = new HashMap<>();
//         collisionMap.put("myAppender", "collisionInfo");
//         contextUtilMock.when(() -> ContextUtil.getFilenameCollisionMap(mockContext)).thenReturn(collisionMap);
//         // Mark the appender as started via reflection.
//         Field startedField = AppenderBase.class.getDeclaredField("started");
//         startedField.setAccessible(true);
//         startedField.setBoolean(appender, true);
//         // Call stop().
//         appender.stop();
//         // Verify that the entry has been removed.
//         assertFalse(collisionMap.containsKey("myAppender"), "The appender name must be removed from the collision map after stop()");
//         // Verify that the started flag was cleared by super.stop().
//         boolean stillStarted = startedField.getBoolean(appender);
//         assertFalse(stillStarted, "super.stop() should clear the started flag");
//     }

    /**
     * If the context does not contain a collision map (i.e. {@code null} is
     * returned), {@code stop()} must simply return without throwing an
     * exception.
     */
//     @Test
//     void stop_whenCollisionMapIsNull_doesNotFail() throws Exception {
//         contextUtilMock.when(() -> ContextUtil.getFilenameCollisionMap(mockContext)).thenReturn(null);
//         // Mark the appender as started.
//         Field startedField = AppenderBase.class.getDeclaredField("started");
//         startedField.setAccessible(true);
//         startedField.setBoolean(appender, true);
//         // Act & Assert – no exception should be thrown.
//         assertDoesNotThrow(() -> appender.stop(), "stop() must tolerate a null collision map");
//     }

//     @Test
//     void stop_whenNameIsNull_doesNotRemoveFromMap() throws Exception {
//         Map<String, String> collisionMap = new HashMap<>();
//         collisionMap.put("someOtherAppender", "value");
//         contextUtilMock.when(() -> ContextUtil.getFilenameCollisionMap(mockContext)).thenReturn(collisionMap);
//         // Set the appender name to null.
//         appender.setName(null);
//         // Mark the appender as started.
//         Field startedField = AppenderBase.class.getDeclaredField("started");
//         startedField.setAccessible(true);
//         startedField.setBoolean(appender, true);
//         // Invoke stop().
//         appender.stop();
//         // Verify that the map is untouched.
//         assertEquals(1, collisionMap.size(), "Map size must stay unchanged when appender name is null");
//         assertTrue(collisionMap.containsKey("someOtherAppender"));
//     }

//     @Test
//     void stop_whenMapDoesNotContainAppenderKey_mapUnchanged() throws Exception {
//         Map<String, String> collisionMap = new HashMap<>();
//         collisionMap.put("otherAppender", "value");
//         contextUtilMock.when(() -> ContextUtil.getFilenameCollisionMap(mockContext)).thenReturn(collisionMap);
//         // start the appender
//         Field startedField = AppenderBase.class.getDeclaredField("started");
//         startedField.setAccessible(true);
//         startedField.setBoolean(appender, true);
//         appender.stop();
//         assertEquals(1, collisionMap.size(), "Map should remain unchanged when the key is absent");
//         assertTrue(collisionMap.containsKey("otherAppender"));
//     }

//     @Test
//     void stop_whenMapHasMultipleEntries_onlyTargetRemoved() throws Exception {
//         Map<String, String> collisionMap = new HashMap<>();
//         collisionMap.put("appenderA", "A");
//         collisionMap.put("targetAppender", "TARGET");
//         collisionMap.put("appenderC", "C");
//         contextUtilMock.when(() -> ContextUtil.getFilenameCollisionMap(mockContext)).thenReturn(collisionMap);
//         // rename the appender to match the target key
//         appender.setName("targetAppender");
//         // mark as started
//         Field startedField = AppenderBase.class.getDeclaredField("started");
//         startedField.setAccessible(true);
//         startedField.setBoolean(appender, true);
//         appender.stop();
//         assertFalse(collisionMap.containsKey("targetAppender"), "Target entry must be removed");
//         assertTrue(collisionMap.containsKey("appenderA"));
//         assertTrue(collisionMap.containsKey("appenderC"));
//         assertEquals(2, collisionMap.size(), "Only the target entry should be removed");
//     }

//     @Test
//     void stop_whenContextIsNull_throwsNullPointerException() throws Exception {
//         // Prepare a non‑null map (it should never be touched because NPE occurs first)
//         Map<String, String> collisionMap = new HashMap<>();
//         collisionMap.put("myAppender", "value");
//         contextUtilMock.when(() -> ContextUtil.getFilenameCollisionMap(mockContext)).thenReturn(collisionMap);
//         // Mark as started
//         Field startedField = AppenderBase.class.getDeclaredField("started");
//         startedField.setAccessible(true);
//         startedField.setBoolean(appender, true);
//         // Set the internal context field to null via reflection
//         Field ctxField = ContextAwareBase.class.getDeclaredField("context");
//         ctxField.setAccessible(true);
//         ctxField.set(appender, null);
//         assertThrows(NullPointerException.class, () -> appender.stop(), "Calling stop() with a null context should throw NPE");
//     }

//     @Test
//     void stop_whenSuperStopThrows_exceptionPropagates() {
//         // Subclass that simply forwards to super.stop()
//         class LocalThrowingSuperStopAppender extends FileAppender<String> {
// 
//             @Override
//             public void stop() {
//                 super.stop();
//             }
//         }
//         LocalThrowingSuperStopAppender spyAppender = spy(new LocalThrowingSuperStopAppender());
//         spyAppender.setContext(mockContext);
//         spyAppender.setName("myAppender");
//         // Mock the stop() method to throw an exception.
//         doThrow(new IllegalStateException("forced")).when(spyAppender).stop();
//         // Mark as started (the flag lives in AppenderBase)
//         try {
//             Field startedField = AppenderBase.class.getDeclaredField("started");
//             startedField.setAccessible(true);
//             startedField.setBoolean(spyAppender, true);
//         } catch (Exception e) {
//             fail(e);
//         }
//         // The IllegalStateException should propagate.
//         assertThrows(IllegalStateException.class, () -> spyAppender.stop(), "Exception from super.stop() must propagate");
//     }

//     @Test
//     void stop_whenMapRemoveThrows_unsupportedOperationException() throws Exception {
//         // Create an unmodifiable map – remove() will throw UnsupportedOperationException.
//         Map<String, String> mutable = new HashMap<>();
//         mutable.put("myAppender", "value");
//         Map<String, String> unmodifiable = Collections.unmodifiableMap(mutable);
//         contextUtilMock.when(() -> ContextUtil.getFilenameCollisionMap(mockContext)).thenReturn(unmodifiable);
//         // Mark as started.
//         Field startedField = AppenderBase.class.getDeclaredField("started");
//         startedField.setAccessible(true);
//         startedField.setBoolean(appender, true);
//         // Expect the exception to bubble up.
//         assertThrows(UnsupportedOperationException.class, () -> appender.stop(), "remove() on an unmodifiable map should throw UnsupportedOperationException");
//     }

//     @Test
//     void stop_whenMapRemoveThrows_classCastException() throws Exception {
//         BadMap badMap = new BadMap();
//         badMap.put("myAppender", "value");
//         contextUtilMock.when(() -> ContextUtil.getFilenameCollisionMap(mockContext)).thenReturn(badMap);
//         // Mark as started.
//         Field startedField = AppenderBase.class.getDeclaredField("started");
//         startedField.setAccessible(true);
//         startedField.setBoolean(appender, true);
//         assertThrows(ClassCastException.class, () -> appender.stop(), "remove() that throws ClassCastException must propagate");
//     }

//     @Test
//     void stop_whenGetNameThrows_runtimeException() throws Exception {
//         // Subclass that throws from getName()
//         class LocalBadNameAppender extends FileAppender<String> {
// 
//             @Override
//             public String getName() {
//                 throw new RuntimeException("forced from getName");
//             }
//         }
//         LocalBadNameAppender badAppender = new LocalBadNameAppender();
//         badAppender.setContext(mockContext);
//         // start flag must be true to reach the getName() call
//         Field startedField = AppenderBase.class.getDeclaredField("started");
//         startedField.setAccessible(true);
//         startedField.setBoolean(badAppender, true);
//         // Provide a non‑null map so that the method proceeds to the getName() call.
//         Map<String, String> collisionMap = new HashMap<>();
//         collisionMap.put("any", "value");
//         contextUtilMock.when(() -> ContextUtil.getFilenameCollisionMap(mockContext)).thenReturn(collisionMap);
//         assertThrows(RuntimeException.class, () -> badAppender.stop(), "Exception from getName() must propagate");
//     }
}