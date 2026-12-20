import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.security.Permission;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ContextBase_reset_Test {

    /**
     * Instrumented manager that records calls to {@code reset()} and {@code register(...)}.
     */
    private InstrumentedLifeCycleManager lifeCycleManager;

    /**
     * Context instance that uses the instrumented manager.
     */
    private InstrumentedContextBase context;

    /**
     * Subclass of {@link ContextBase} that returns a pre‑configured
     * {@link LifeCycleManager}. This allows us to observe interactions without
     * touching private members of {@code ContextBase}.
     */
//     private static class InstrumentedContextBase extends ContextBase {

//         private final LifeCycleManager lifeCycleManager;

//         InstrumentedContextBase(LifeCycleManager lifeCycleManager) {
            this.lifeCycleManager = lifeCycleManager;
        }

//         @Override
//         protected LifeCycleManager getLifeCycleManager() {
//             return lifeCycleManager;
//         }

        /**
         * Expose the internal {@code objectMap} for test verification.
         * The original {@code ContextBase} does not provide a public accessor,
         * so we obtain it via reflection.
         */
//         @SuppressWarnings("unchecked")
//         Map<String, Object> getObjectMap() {
//             try {
//                 Field f = ContextBase.class.getDeclaredField("objectMap");
//                 f.setAccessible(true);
//                 return (Map<String, Object>) f.get(this);
//             } catch (Exception e) {
//                 throw new RuntimeException(e);
//             }
//         }
    }

    /**
     * Extension of {@link LifeCycleManager} that records whether {@code reset()}
     * has been called and which component was last registered.
     */
//     private static class InstrumentedLifeCycleManager extends LifeCycleManager {

//         private LifeCycle lastComponent;

        /* package‑private so the test can reset it */
        boolean resetCalled;

//         @Override
//         public void register(LifeCycle component) {
//             lastComponent = component;
//             super.register(component);
//         }

//         @Override
//         public void reset() {
//             resetCalled = true;
//             super.reset();
//         }

//         LifeCycle getLastComponent() {
//             return lastComponent;
//         }

        boolean isReset() {
            return resetCalled;
        }
    }

    /**
     * Minimal {@link LifeCycle} implementation used to verify that
     * {@link ContextBase#register(LifeCycle)} forwards the component to the
     * {@code LifeCycleManager}.
     */
//     private static class MockLifeCycleComponent implements LifeCycle {

//         @Override
//         public void start() {
//             // no‑op
//         }

//         @Override
//         public void stop() {
//             // no‑op
//         }

//         @Override
//         public boolean isStarted() {
//             return false;
//         }
    }

    /**
     * Context that deliberately throws an {@link IllegalStateException} from
     * {@code reset()} – used in one of the tests.
     */
    class IllegalStateContext extends InstrumentedContextBase {

//         IllegalStateContext(LifeCycleManager mgr) {
            super(mgr);
        }

//         @Override
//         public void reset() {
//             throw new IllegalStateException("illegal state in hook");
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create fresh instances for every test to guarantee isolation.
        lifeCycleManager = new InstrumentedLifeCycleManager();
        context = new InstrumentedContextBase(lifeCycleManager);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release references – helps the garbage collector and makes
        // the intent of the test clearer.
        context = null;
        lifeCycleManager = null;
    }

//     @Test
//     void reset_clearsPropertiesObjectsAndInvokesLifeCycleManagerReset() {
//         // given – a context with a name, a property and an object
//         context.setName("hello");
//         context.putProperty("keyA", "valA");
//         context.putObject("keyA", "valA");
//         assertEquals("valA", context.getProperty("keyA"));
//         assertEquals("valA", context.getObject("keyA"));
//         // and – a component registered with the context
//         MockLifeCycleComponent component = new MockLifeCycleComponent();
//         context.register(component);
//         assertSame(component, lifeCycleManager.getLastComponent(), "LifeCycleManager should have received the registered component");
//         // when – reset is invoked
//         context.reset();
//         // then – properties and objects are cleared
//         assertNull(context.getProperty("keyA"), "Property map should be cleared after reset");
//         assertNull(context.getObject("keyA"), "Object map should be cleared after reset");
//         // and – LifeCycleManager#reset() must have been called
//         assertTrue(lifeCycleManager.isReset(), "LifeCycleManager.reset() should be invoked by ContextBase.reset()");
//     }

//     @Test
//     void reset_onEmptyMaps_doesNotThrowAndStillInvokesManager() {
//         assertTrue(context.getCopyOfPropertyMap().isEmpty());
//         assertTrue(context.getObjectMap().isEmpty());
//         context.reset();
//         assertTrue(context.getCopyOfPropertyMap().isEmpty());
//         assertTrue(context.getObjectMap().isEmpty());
//         assertTrue(lifeCycleManager.isReset());
//     }

//     @Test
//     void reset_clearsMapsEvenIfLifeCycleManagerThrowsRuntimeException() {
//         InstrumentedLifeCycleManager throwingManager = new InstrumentedLifeCycleManager() {
// 
//             @Override
//             public void reset() {
//                 super.reset();
//                 throw new RuntimeException("boom");
//             }
//         };
//         context = new InstrumentedContextBase(throwingManager);
//         context.putProperty("k", "v");
//         context.putObject("k", "v");
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> context.reset());
//         assertEquals("boom", ex.getMessage());
//         assertTrue(context.getCopyOfPropertyMap().isEmpty());
//         assertTrue(context.getObjectMap().isEmpty());
//         assertTrue(throwingManager.isReset());
//     }

//     @Test
//     void reset_clearsMapsEvenIfLifeCycleManagerThrowsError() {
//         InstrumentedLifeCycleManager errorManager = new InstrumentedLifeCycleManager() {
// 
//             @Override
//             public void reset() {
//                 super.reset();
//                 throw new AssertionError("critical error");
//             }
//         };
//         context = new InstrumentedContextBase(errorManager);
//         context.putProperty("k", "v");
//         context.putObject("k", "v");
//         AssertionError err = assertThrows(AssertionError.class, () -> context.reset());
//         assertEquals("critical error", err.getMessage());
//         assertTrue(context.getCopyOfPropertyMap().isEmpty());
//         assertTrue(context.getObjectMap().isEmpty());
//         assertTrue(errorManager.isReset());
//     }

//     @Test
//     void reset_doesNotClearScheduledFutures() throws Exception {
//         ScheduledExecutorService ses = Executors.newSingleThreadScheduledExecutor();
//         ScheduledFuture<?> future = ses.schedule(() -> {
//         }, 10, TimeUnit.SECONDS);
//         context.addScheduledFuture(future);
//         assertEquals(1, context.getCopyOfScheduledFutures().size());
//         context.reset();
//         List<ScheduledFuture<?>> after = context.getCopyOfScheduledFutures();
//         assertEquals(1, after.size());
//         assertSame(future, after.get(0));
//         ses.shutdownNow();
//     }

//     @Test
//     void reset_leavesConfigurationLockUnlocked() {
//         context.getConfigurationLock().lock();
//         assertTrue(context.getConfigurationLock().isLocked());
//         context.getConfigurationLock().unlock();
//         context.reset();
//         assertFalse(context.getConfigurationLock().isLocked(), "Configuration lock must be unlocked after reset");
//     }

//     @Test
//     void reset_preservesContextName() throws Exception {
//         context.setName("myContext");
//         assertEquals("myContext", context.getName());
//         context.reset();
//         assertEquals("myContext", context.getName(), "Context name should survive a reset");
//     }

//     @Test
//     void reset_multipleSuccessiveCalls_behaveConsistently() {
//         context.putProperty("a", "1");
//         context.putObject("b", "2");
//         context.setName("ctx");
//         for (int i = 0; i < 3; i++) {
//             context.reset();
//             assertTrue(context.getCopyOfPropertyMap().isEmpty());
//             assertTrue(context.getObjectMap().isEmpty());
//             assertEquals("ctx", context.getName());
//             assertTrue(lifeCycleManager.isReset(), "LifeCycleManager.reset() must be called on each reset");
//             // reset the flag for the next iteration
//             lifeCycleManager.resetCalled = false;
//         }
//     }

//     @Test
//     void reset_whenLifeCycleManagerIsNull_throwsNullPointerException() throws Exception {
//         Field mgrField = ContextBase.class.getDeclaredField("lifeCycleManager");
//         mgrField.setAccessible(true);
//         mgrField.set(context, null);
//         NullPointerException npe = assertThrows(NullPointerException.class, () -> context.reset());
//         assertNotNull(npe.getMessage());
//     }

//     @Test
//     void reset_whenRemoveShutdownHookThrowsSecurityException_propagates() throws Exception {
//         SecurityManager original = System.getSecurityManager();
//         SecurityManager throwingSM = new SecurityManager() {
// 
//             @Override
//             public void checkPermission(Permission perm) {
//                 if ((perm instanceof RuntimePermission) && "shutdownHooks".equals(perm.getName())) {
//                     throw new SecurityException("simulated");
//                 }
//                 // allow everything else
//             }
// 
//             @Override
//             public void checkPermission(Permission perm, Object context) {
//                 checkPermission(perm);
//             }
//         };
//         System.setSecurityManager(throwingSM);
//         try {
//             context.reset();
//             fail("Expected SecurityException from removeShutdownHook()");
//         } catch (SecurityException se) {
//             assertEquals("simulated", se.getMessage());
//         } finally {
//             System.setSecurityManager(original);
//         }
//     }

//     @Test
//     void reset_whenRemoveShutdownHookThrowsIllegalStateException_propagates() throws Exception {
//         context = new IllegalStateContext(lifeCycleManager);
//         IllegalStateException ise = assertThrows(IllegalStateException.class, () -> context.reset());
//         assertEquals("illegal state in hook", ise.getMessage());
//         context.putProperty("k", "v");
//         assertEquals("v", context.getProperty("k"));
//     }

//     @Test
//     void reset_whenPropertyMapIsUnmodifiable_throwsUnsupportedOperationException() throws Exception {
//         Field propField = ContextBase.class.getDeclaredField("propertyMap");
//         propField.setAccessible(true);
//         Map<String, String> unmod = Collections.unmodifiableMap(context.getCopyOfPropertyMap());
//         propField.set(context, unmod);
//         UnsupportedOperationException uoe = assertThrows(UnsupportedOperationException.class, () -> context.reset());
//         assertNotNull(uoe);
//     }

//     @Test
//     void reset_whenObjectMapIsUnmodifiable_throwsUnsupportedOperationException() throws Exception {
//         Field objField = ContextBase.class.getDeclaredField("objectMap");
//         objField.setAccessible(true);
//         Map<String, Object> unmod = Collections.unmodifiableMap(context.getObjectMap());
//         objField.set(context, unmod);
//         UnsupportedOperationException uoe = assertThrows(UnsupportedOperationException.class, () -> context.reset());
//         assertNotNull(uoe);
//     }
}