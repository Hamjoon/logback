import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.concurrent.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.mockito.InOrder;

@ExtendWith(MockitoExtension.class)
class JoranConfiguratorBase_buildModelInterpretationContext_Test {

    private TestConfigurator configurator;

    @Mock
    private ModelInterpretationContext mockModelInterpretationContext;

    /**
     * Simulates a super implementation that throws an error.
     */
    class SuperErrorConfigurator extends TestConfigurator {

//         @Override
//         public void buildModelInterpretationContext() {
//             throw new AssertionError("simulated error from super");
//         }
    }

    /**
     * Simulates a super implementation that nullifies the field.
     */
    class SuperNullifiesConfigurator extends TestConfigurator {

//         @Override
//         public void buildModelInterpretationContext() {
//             // Simulate super logic that nullifies the field.
//             try {
//                 Field micField = JoranConfiguratorBase.class.getDeclaredField("modelInterpretationContext");
//                 micField.setAccessible(true);
//                 micField.set(this, null);
//             } catch (Exception e) {
//                 throw new RuntimeException(e);
//             }
//             // The original JoranConfiguratorBase implementation would then
//             // attempt to call createAppenderBags() on a null reference.
//             // This call will now hit the overridden method again → avoid recursion
//             super.buildModelInterpretationContext();
//         }
    }

    /**
     * Minimal concrete configurator used for the tests.
     */
//     private static class TestConfigurator extends JoranConfiguratorBase<Object> {

//         @Override
//         protected void addElementSelectorAndActionAssociations(RuleStore rs) {
//             // No‑op for tests
//         }

//         @Override
//         protected void addModelHandlerAssociations(DefaultProcessor defaultProcessor) {
//             // No‑op for tests
//         }

//         @Override
//         protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
//             // No‑op for tests
//         }
    }

    /**
     * Simulates a super implementation that throws a RuntimeException before bag creation.
     */
    class SuperThrowingConfigurator extends TestConfigurator {

//         @Override
//         public void buildModelInterpretationContext() {
//             throw new RuntimeException("simulated super failure");
//         }
    }

    // this call will now hit the overridden method again → avoid recursion
    @BeforeEach
    void setupBeforeEach() throws Exception {
        configurator = new TestConfigurator();
        // Replace the protected field `modelInterpretationContext` with a mock.
//         Field micField = JoranConfiguratorBase.class.getDeclaredField("modelInterpretationContext");
        micField.setAccessible(true);
        micField.set(configurator, mockModelInterpretationContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference.
        reset(mockModelInterpretationContext);
    }

//     @Test
//     void buildModelInterpretationContext_callsCreateAppenderBags() {
//         // When
//         configurator.buildModelInterpretationContext();
//         // Then
//         verify(mockModelInterpretationContext, times(1)).createAppenderBags();
//         verifyNoMoreInteractions(mockModelInterpretationContext);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void buildModelInterpretationContext_normalFlow_callsCreateAppenderBags() {
//         configurator.buildModelInterpretationContext();
//         verify(mockModelInterpretationContext, times(1)).createAppenderBags();
//         verifyNoMoreInteractions(mockModelInterpretationContext);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void buildModelInterpretationContext_superThrowsRuntimeException_propagates() throws Exception {
//         SuperThrowingConfigurator cfg = new SuperThrowingConfigurator();
//         Field micField = JoranConfiguratorBase.class.getDeclaredField("modelInterpretationContext");
//         micField.setAccessible(true);
//         micField.set(cfg, mockModelInterpretationContext);
//         RuntimeException ex = assertThrows(RuntimeException.class, cfg::buildModelInterpretationContext, "Exception from super should propagate");
//         assertEquals("simulated super failure", ex.getMessage());
//         verifyNoInteractions(mockModelInterpretationContext);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void buildModelInterpretationContext_createAppenderBagsThrowsRuntimeException_propagates() {
//         doThrow(new RuntimeException("bag creation failed")).when(mockModelInterpretationContext).createAppenderBags();
//         RuntimeException ex = assertThrows(RuntimeException.class, configurator::buildModelInterpretationContext, "Exception from createAppenderBags should propagate");
//         assertEquals("bag creation failed", ex.getMessage());
//         verify(mockModelInterpretationContext, times(1)).createAppenderBags();
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void buildModelInterpretationContext_nullModelInterpretationContext_throwsNPE() throws Exception {
//         Field micField = JoranConfiguratorBase.class.getDeclaredField("modelInterpretationContext");
//         micField.setAccessible(true);
//         micField.set(configurator, null);
//         assertThrows(NullPointerException.class, configurator::buildModelInterpretationContext, "Calling with a null ModelInterpretationContext should throw NPE");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void buildModelInterpretationContext_multipleInvocations_eachCallsCreateAppenderBags() {
//         configurator.buildModelInterpretationContext();
//         configurator.buildModelInterpretationContext();
//         verify(mockModelInterpretationContext, times(2)).createAppenderBags();
//         verifyNoMoreInteractions(mockModelInterpretationContext);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void buildModelInterpretationContext_order_superBeforeCreateAppenderBags() throws Exception {
//         TestConfigurator spyConfigurator = spy(configurator);
//         InOrder inOrder = inOrder(spyConfigurator, mockModelInterpretationContext);
//         spyConfigurator.buildModelInterpretationContext();
//         // Verify that the configurator's method was invoked (which includes the super call)
//         inOrder.verify(spyConfigurator).buildModelInterpretationContext();
//         // Verify that createAppenderBags was called after the configurator logic.
//         inOrder.verify(mockModelInterpretationContext).createAppenderBags();
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void buildModelInterpretationContext_superThrowsError_propagates() throws Exception {
//         SuperErrorConfigurator cfg = new SuperErrorConfigurator();
//         Field micField = JoranConfiguratorBase.class.getDeclaredField("modelInterpretationContext");
//         micField.setAccessible(true);
//         micField.set(cfg, mockModelInterpretationContext);
//         AssertionError err = assertThrows(AssertionError.class, cfg::buildModelInterpretationContext, "Error from super should propagate");
//         assertEquals("simulated error from super", err.getMessage());
//         verifyNoInteractions(mockModelInterpretationContext);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void buildModelInterpretationContext_superNullifiesContext_throwsNPE() throws Exception {
//         SuperNullifiesConfigurator cfg = new SuperNullifiesConfigurator();
//         Field micField = JoranConfiguratorBase.class.getDeclaredField("modelInterpretationContext");
//         micField.setAccessible(true);
//         micField.set(cfg, mockModelInterpretationContext);
//         assertThrows(NullPointerException.class, cfg::buildModelInterpretationContext, "NullPointerException expected after super nullifies the context");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void buildModelInterpretationContext_createAppenderBagsThrowsNPE_propagates() {
//         doThrow(new NullPointerException("null inside bag creation")).when(mockModelInterpretationContext).createAppenderBags();
//         NullPointerException ex = assertThrows(NullPointerException.class, configurator::buildModelInterpretationContext, "NullPointerException from createAppenderBags should propagate");
//         assertEquals("null inside bag creation", ex.getMessage());
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void buildModelInterpretationContext_createAppenderBagsThrowsIllegalArgumentException_propagates() {
//         doThrow(new IllegalArgumentException("illegal argument")).when(mockModelInterpretationContext).createAppenderBags();
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, configurator::buildModelInterpretationContext, "IllegalArgumentException from createAppenderBags should propagate");
//         assertEquals("illegal argument", ex.getMessage());
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void buildModelInterpretationContext_concurrentInvocations_noDeadlockOrInconsistentState() throws Exception {
//         // Synchronisation primitives
//         CountDownLatch startLatch = new CountDownLatch(1);
//         CountDownLatch secondThreadReady = new CountDownLatch(1);
//         // Fresh configurator instance for this test
//         TestConfigurator cfg = new TestConfigurator();
//         Field micField = JoranConfiguratorBase.class.getDeclaredField("modelInterpretationContext");
//         micField.setAccessible(true);
//         micField.set(cfg, mockModelInterpretationContext);
//         // Thread 1 – normal execution, then nullifies the context
//         Runnable task1 = () -> {
//             try {
//                 startLatch.await();
//                 cfg.buildModelInterpretationContext();
//                 micField.set(cfg, null);
//                 secondThreadReady.countDown();
//             } catch (Exception e) {
//                 throw new RuntimeException(e);
//             }
//         };
//         // Thread 2 – may run before or after nullification
//         Runnable task2 = () -> {
//             try {
//                 // signal that we are about to call
//                 startLatch.countDown();
//                 secondThreadReady.await(500, TimeUnit.MILLISECONDS);
//                 cfg.buildModelInterpretationContext();
//             } catch (Exception e) {
//                 throw new RuntimeException(e);
//             }
//         };
//         ExecutorService executor = Executors.newFixedThreadPool(2);
//         Future<?> f1 = executor.submit(task1);
//         Future<?> f2 = executor.submit(task2);
//         // Wait for both tasks
//         f1.get(2, TimeUnit.SECONDS);
//         try {
//             f2.get(2, TimeUnit.SECONDS);
//             // Both succeeded – verify two successful bag creations
//             verify(mockModelInterpretationContext, times(2)).createAppenderBags();
//         } catch (ExecutionException ee) {
//             Throwable cause = ee.getCause();
//             assertTrue(cause instanceof NullPointerException, "Expected NullPointerException or successful execution, but got: " + cause);
//         } finally {
//             executor.shutdownNow();
//         }
//     }
}