import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ContextBase_initCollisionMaps_Test {

//     private ContextBase context;

//     class LocalFaultyContext extends ContextBase {

//         @Override
//         public void putObject(String key, Object value) {
//             if (CoreConstants.FA_FILENAME_COLLISION_MAP.equals(key)) {
//                 throw new NullPointerException("forced NPE for testing");
//             }
//             super.putObject(key, value);
//         }
    }

    /**
     * A faulty subclass that throws a {@link NullPointerException}
     * when the FA filename‑collision map key is used.
     */
//     class FaultyContext extends ContextBase {

//         @Override
//         public void putObject(String key, Object value) {
//             if (CoreConstants.FA_FILENAME_COLLISION_MAP.equals(key)) {
//                 throw new NullPointerException("forced NPE for testing");
//             }
//             super.putObject(key, value);
//         }
    }

//     class LocalFaultyContext extends ContextBase {

        @Override
        public void putObject(String key, Object value) {
            if (CoreConstants.FA_FILENAME_COLLISION_MAP.equals(key)) {
                throw new NullPointerException("forced NPE for testing");
            }
            super.putObject(key, value);
        }
    }

    /**
     * A faulty subclass that throws a {@link NullPointerException}
     * when the FA filename‑collision map key is used.
     */
    @BeforeEach
    void setupBeforeEach() {
        // The constructor of ContextBase calls initCollisionMaps().
//         context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // ContextBase does not hold external resources that need explicit cleanup.
        context = null;
    }

//     @Test
//     void initCollisionMapsCreatesFAFilenameCollisionMap() {
//         Object obj = context.getObject(CoreConstants.FA_FILENAME_COLLISION_MAP);
//         assertNotNull(obj, "FA_FILENAME_COLLISION_MAP should be present after initCollisionMaps()");
//         assertTrue(obj instanceof Map, "FA_FILENAME_COLLISION_MAP should be a Map");
//         @SuppressWarnings("unchecked")
//         Map<String, String> map = ((Map<String, String>) obj);
//         assertTrue(map.isEmpty(), "FA_FILENAME_COLLISION_MAP should be initially empty");
//     }

//     @Test
//     void initCollisionMapsCreatesRFAFilenamePatternCollisionMap() {
//         Object obj = context.getObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP);
//         assertNotNull(obj, "RFA_FILENAME_PATTERN_COLLISION_MAP should be present after initCollisionMaps()");
//         assertTrue(obj instanceof Map, "RFA_FILENAME_PATTERN_COLLISION_MAP should be a Map");
//         @SuppressWarnings("unchecked")
//         Map<String, FileNamePattern> map = ((Map<String, FileNamePattern>) obj);
//         assertTrue(map.isEmpty(), "RFA_FILENAME_PATTERN_COLLISION_MAP should be initially empty");
//     }

//     @Test
//     void initCollisionMapsIsIdempotent() throws Exception {
//         // Populate the maps with dummy data.
//         @SuppressWarnings("unchecked")
//         Map<String, String> faMap = ((Map<String, String>) context.getObject(CoreConstants.FA_FILENAME_COLLISION_MAP));
//         faMap.put("key1", "value1");
//         @SuppressWarnings("unchecked")
//         Map<String, FileNamePattern> rfaMap = ((Map<String, FileNamePattern>) context.getObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP));
//         rfaMap.put("patternKey", new FileNamePattern("%d{yyyy-MM-dd}.log", null));
//         // Invoke initCollisionMaps() a second time via reflection.
//         Method init = ContextBase.class.getDeclaredMethod("initCollisionMaps");
//         init.setAccessible(true);
//         init.invoke(context);
//         // After the second call both maps must be empty (new instances were put).
//         Object faObj = context.getObject(CoreConstants.FA_FILENAME_COLLISION_MAP);
//         Object rfaObj = context.getObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP);
//         assertNotNull(faObj);
//         assertNotNull(rfaObj);
//         assertTrue(faObj instanceof Map);
//         assertTrue(rfaObj instanceof Map);
//         @SuppressWarnings("unchecked")
//         Map<String, String> newFaMap = ((Map<String, String>) faObj);
//         @SuppressWarnings("unchecked")
//         Map<String, FileNamePattern> newRfaMap = ((Map<String, FileNamePattern>) rfaObj);
//         assertTrue(newFaMap.isEmpty(), "FA map should be reset to empty");
//         assertTrue(newRfaMap.isEmpty(), "RFA map should be reset to empty");
//     }

//     @Test
//     void initCollisionMapsOverridesExistingEntries() throws Exception {
//         // Insert non‑empty maps manually.
//         context.putObject(CoreConstants.FA_FILENAME_COLLISION_MAP, new ConcurrentHashMap<String, String>() {
// 
//             {
//                 put("oldKey", "oldValue");
//             }
//         });
//         context.putObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP, new ConcurrentHashMap<String, FileNamePattern>() {
// 
//             {
//                 put("oldPattern", new FileNamePattern("%d{HH}.log", null));
//             }
//         });
//         // Call initCollisionMaps() again.
//         Method init = ContextBase.class.getDeclaredMethod("initCollisionMaps");
//         init.setAccessible(true);
//         init.invoke(context);
//         // Verify that new empty maps are present.
//         @SuppressWarnings("unchecked")
//         Map<String, String> faMap = ((Map<String, String>) context.getObject(CoreConstants.FA_FILENAME_COLLISION_MAP));
//         @SuppressWarnings("unchecked")
//         Map<String, FileNamePattern> rfaMap = ((Map<String, FileNamePattern>) context.getObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP));
//         assertTrue(faMap.isEmpty(), "FA map should be replaced with a fresh empty map");
//         assertTrue(rfaMap.isEmpty(), "RFA map should be replaced with a fresh empty map");
//     }

//     @Test
//     void initCollisionMapsPreservesUnrelatedObjects() throws Exception {
//         // Store an unrelated entry.
//         String otherKey = "my.custom.object";
//         String otherValue = "customValue";
//         context.putObject(otherKey, otherValue);
//         // Invoke initCollisionMaps() again.
//         Method init = ContextBase.class.getDeclaredMethod("initCollisionMaps");
//         init.setAccessible(true);
//         init.invoke(context);
//         // Unrelated entry must still be present.
//         Object retrieved = context.getObject(otherKey);
//         assertEquals(otherValue, retrieved, "Unrelated objects must remain unchanged");
//     }

//     @Test
//     void initCollisionMapsIsThreadSafe() throws Exception {
//         final int THREAD_COUNT = 10;
//         ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
//         Method init = ContextBase.class.getDeclaredMethod("initCollisionMaps");
//         init.setAccessible(true);
//         CountDownLatch startLatch = new CountDownLatch(1);
//         CountDownLatch doneLatch = new CountDownLatch(THREAD_COUNT);
//         AtomicReference<Exception> exceptionRef = new AtomicReference<>();
//         for (int i = 0; i < THREAD_COUNT; i++) {
//             executor.submit(() -> {
//                 try {
//                     startLatch.await();
//                     init.invoke(context);
//                 } catch (Exception e) {
//                     exceptionRef.compareAndSet(null, e);
//                 } finally {
//                     doneLatch.countDown();
//                 }
//             });
//         }
//         // Release all threads simultaneously.
//         startLatch.countDown();
//         // Wait for completion.
//         assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "All threads should finish in time");
//         executor.shutdownNow();
//         // No exception should have been captured.
//         assertNull(exceptionRef.get(), "Concurrent initCollisionMaps() must not throw");
//         // Final state must contain the two empty maps.
//         Object faObj = context.getObject(CoreConstants.FA_FILENAME_COLLISION_MAP);
//         Object rfaObj = context.getObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP);
//         assertNotNull(faObj);
//         assertNotNull(rfaObj);
//         assertTrue(faObj instanceof Map);
//         assertTrue(rfaObj instanceof Map);
//         @SuppressWarnings("unchecked")
//         Map<String, String> faMap = ((Map<String, String>) faObj);
//         @SuppressWarnings("unchecked")
//         Map<String, FileNamePattern> rfaMap = ((Map<String, FileNamePattern>) rfaObj);
//         assertTrue(faMap.isEmpty(), "FA map should be empty after concurrent calls");
//         assertTrue(rfaMap.isEmpty(), "RFA map should be empty after concurrent calls");
//     }

//     @Test
//     void initCollisionMapsAfterResetRecreatesMaps() throws Exception {
//         // Ensure maps exist.
//         assertNotNull(context.getObject(CoreConstants.FA_FILENAME_COLLISION_MAP));
//         assertNotNull(context.getObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP));
//         // Reset the context (clears objectMap).
//         context.reset();
//         // After reset the maps are gone.
//         assertNull(context.getObject(CoreConstants.FA_FILENAME_COLLISION_MAP));
//         assertNull(context.getObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP));
//         // Re‑initialise via reflection.
//         Method init = ContextBase.class.getDeclaredMethod("initCollisionMaps");
//         init.setAccessible(true);
//         init.invoke(context);
//         // Verify that the two maps are present again and empty.
//         Object faObj = context.getObject(CoreConstants.FA_FILENAME_COLLISION_MAP);
//         Object rfaObj = context.getObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP);
//         assertNotNull(faObj);
//         assertNotNull(rfaObj);
//         @SuppressWarnings("unchecked")
//         Map<String, String> faMap = ((Map<String, String>) faObj);
//         @SuppressWarnings("unchecked")
//         Map<String, FileNamePattern> rfaMap = ((Map<String, FileNamePattern>) rfaObj);
//         assertTrue(faMap.isEmpty(), "FA map should be empty after reset + init");
//         assertTrue(rfaMap.isEmpty(), "RFA map should be empty after reset + init");
//     }

//     @Test
//     void initCollisionMapsPropagatesNullPointerExceptionFromPutObject() {
//         // Subclass that throws NPE when the FA_FILENAME_COLLISION_MAP key is used.
//         class LocalFaultyContext extends ContextBase {
// 
//             @Override
//             public void putObject(String key, Object value) {
//                 if (CoreConstants.FA_FILENAME_COLLISION_MAP.equals(key)) {
//                     throw new NullPointerException("forced NPE for testing");
//                 }
//                 super.putObject(key, value);
//             }
//         }
//         NullPointerException thrown = assertThrows(NullPointerException.class, LocalFaultyContext::new, "initCollisionMaps() should propagate NullPointerException from overridden putObject");
//         assertEquals("forced NPE for testing", thrown.getMessage());
//     }
}