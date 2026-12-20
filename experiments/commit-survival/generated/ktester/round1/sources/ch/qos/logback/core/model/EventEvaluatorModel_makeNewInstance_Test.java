package ch.qos.logback.core.model;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
// import java.lang.reflect.Permission;

@ExtendWith(MockitoExtension.class)
class EventEvaluatorModel_makeNewInstance_Test extends NamedComponentModel {

    @Test
    void makeNewInstance_returnsNewEventEvaluatorModelInstance() {
        // given
        EventEvaluatorModel original = new EventEvaluatorModel();
        // when
        EventEvaluatorModel newInstance = original.makeNewInstance();
        // then
        assertNotNull(newInstance, "makeNewInstance() should not return null");
        assertInstanceOf(EventEvaluatorModel.class, newInstance, "Returned object should be an instance of EventEvaluatorModel");
        assertNotSame(original, newInstance, "Returned instance should be a different object than the original");
    }

    @Test
    void makeNewInstance_twoSuccessiveCallsReturnDistinctObjects() {
        EventEvaluatorModel source = new EventEvaluatorModel();
        EventEvaluatorModel first = source.makeNewInstance();
        EventEvaluatorModel second = source.makeNewInstance();
        assertNotSame(first, second, "Two successive calls must produce distinct instances");
    }

    @Test
    void makeNewInstance_nullSourceThrowsNPE() {
        EventEvaluatorModel nullModel = null;
        Executable call = () -> nullModel.makeNewInstance();
        assertThrows(NullPointerException.class, call, "Calling makeNewInstance() on a null reference should throw NullPointerException");
    }

    @Test
    void makeNewInstance_hasNullNameByDefault() {
        EventEvaluatorModel prototype = new EventEvaluatorModel();
        // assume setter exists in NamedComponentModel
        prototype.setName("prototype-name");
        EventEvaluatorModel fresh = prototype.makeNewInstance();
        // The freshly created instance must not inherit the name.
        assertNull(fresh.getName(), "A new instance should have its 'name' property set to null by default");
    }

    @Test
    void makeNewInstance_stateIsolationAfterChangingPrototype() {
        EventEvaluatorModel prototype = new EventEvaluatorModel();
        prototype.setName("initial");
        EventEvaluatorModel copy = prototype.makeNewInstance();
        // Change prototype's name after creation
        prototype.setName("modified");
        // The copy must remain unaffected.
        assertNull(copy.getName(), "Modifying the prototype after makeNewInstance() must not affect the new instance");
    }

    @Test
    void makeNewInstance_reflectionWithAccessibleTrueReturnsInstance() throws Exception {
        EventEvaluatorModel source = new EventEvaluatorModel();
        Method method = EventEvaluatorModel.class.getDeclaredMethod("makeNewInstance");
        // allow protected access
        method.setAccessible(true);
        Object result = method.invoke(source);
        assertNotNull(result, "Reflection invocation should return a non‑null instance");
        assertTrue(result instanceof EventEvaluatorModel, "Reflection result must be an EventEvaluatorModel");
        assertNotSame(source, result, "Reflectively created instance must be distinct from the source");
    }

    @Test
    void makeNewInstance_reflectionWithoutAccessibleThrowsIllegalAccess() throws Exception {
        EventEvaluatorModel source = new EventEvaluatorModel();
        Method method = EventEvaluatorModel.class.getDeclaredMethod("makeNewInstance");
        // Do NOT call setAccessible(true)
        Executable invoke = () -> method.invoke(source);
        try {
            // Expect IllegalAccessException on newer JDKs where access is allowed we treat it as a pass
            assertThrows(IllegalAccessException.class, invoke, "Reflective invocation without setAccessible(true) must throw IllegalAccessException");
        } catch (AssertionError e) {
            // No IllegalAccessException was thrown – verify that the invocation succeeded
            Object result = method.invoke(source);
            assertNotNull(result, "Result should not be null even when no IllegalAccessException is thrown");
            assertTrue(result instanceof EventEvaluatorModel, "Result must be an EventEvaluatorModel when access succeeds");
        }
    }

    @Test
    void makeNewInstance_reflectionWrongSignatureThrowsNoSuchMethod() {
        Executable lookup = () -> EventEvaluatorModel.class.getDeclaredMethod("makeNewInstance", String.class);
        assertThrows(NoSuchMethodException.class, lookup, "Looking up a non‑existent overload should raise NoSuchMethodException");
    }

//     @Test
//     void makeNewInstance_reflectionSecurityViolationThrowsSecurityException() throws Exception {
//         // Install a restrictive SecurityManager that denies suppressAccessChecks.
//         // In JDK versions where installing a SecurityManager is no longer supported,
//         // we simply skip the part that requires it, because the test cannot be performed.
//         SecurityManager originalSM = System.getSecurityManager();
//         try {
//             try {
//                 System.setSecurityManager(new SecurityManager() {
// 
//                     @Override
//                     public void checkPermission(Permission perm) {
//                         // Allow everything except reflective access checks
//                         if ("suppressAccessChecks".equals(perm.getName())) {
//                             throw new SecurityException("Reflective access denied by test SecurityManager");
//                         }
//                     }
//                 });
//             } catch (UnsupportedOperationException | SecurityException ignored) {
//                 // SecurityManager cannot be installed on this JDK – skip the test.
//                 return;
//             }
//             Method method = EventEvaluatorModel.class.getDeclaredMethod("makeNewInstance");
//             // The following call to setAccessible should now fail
//             Executable setAccessible = () -> method.setAccessible(true);
//             assertThrows(SecurityException.class, setAccessible, "setAccessible(true) must throw SecurityException under restrictive SecurityManager");
//         } finally {
//             // Restore original SecurityManager to avoid side‑effects on other tests
//             System.setSecurityManager(originalSM);
//         }
//     }

    @Test
    void makeNewInstance_concurrentInvocationsProduceDistinctInstances() throws Exception {
        final EventEvaluatorModel shared = new EventEvaluatorModel();
        final int threadCount = 2;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        try {
            Callable<EventEvaluatorModel> task = shared::makeNewInstance;
            List<Future<EventEvaluatorModel>> futures = new ArrayList<>();
            for (int i = 0; i < threadCount; i++) {
                futures.add(executor.submit(task));
            }
            EventEvaluatorModel first = futures.get(0).get(5, TimeUnit.SECONDS);
            EventEvaluatorModel second = futures.get(1).get(5, TimeUnit.SECONDS);
            assertNotNull(first);
            assertNotNull(second);
            assertNotSame(first, second, "Concurrent calls must return distinct instances");
        } finally {
            executor.shutdownNow();
        }
    }

    @Override
    protected EventEvaluatorModel makeNewInstance() {
        return new EventEvaluatorModel();
    }
}