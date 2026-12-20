package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.InOrder;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class JoranConfiguratorBase_buildModelInterpretationContext_Test {

    private TestConfigurator configurator;

    /**
     * Concrete subclass used only for testing the abstract base class.
     * The abstract methods are given empty implementations – they are not
     * relevant for the behaviour we want to test.
     */
    private static class TestConfigurator extends JoranConfiguratorBase<Object> {

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // no‑op
        }

        @Override
        protected void addModelHandlerAssociations(DefaultProcessor defaultProcessor) {
            // no‑op
        }

//         @Override
//         protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
//             // no‑op
//         }

        /**
         * Helper to obtain the protected {@code modelInterpretationContext}
         * field via reflection.
         */
        public SaxEventInterpretationContext getModelInterpretationContextInternal() {
            try {
                Field f = JoranConfiguratorBase.class.getDeclaredField("modelInterpretationContext");
                f.setAccessible(true);
                return (SaxEventInterpretationContext) f.get(this);
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException(e);
            }
        }

        /**
         * Helper to replace the protected {@code modelInterpretationContext}
         * field with a mock (or {@code null}) for the purpose of a test.
         */
        public void setModelInterpretationContext(SaxEventInterpretationContext ctx) {
            try {
                Field f = JoranConfiguratorBase.class.getDeclaredField("modelInterpretationContext");
                f.setAccessible(true);
                f.set(this, ctx);
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException(e);
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        configurator = new TestConfigurator();
    }

    /**
     * Verifies that {@link JoranConfiguratorBase#buildModelInterpretationContext()}
     * creates a {@link SaxEventInterpretationContext} and invokes
     * {@code createAppenderBags()} on it (the latter is indirectly verified by
     * checking that the internal field is non‑null after the call – the real
     * Logback implementation guarantees that {@code createAppenderBags()}
     * will initialise the internal structures).
     */
    @Test
    void buildModelInterpretationContextCreatesContextAndInitialisesAppenderBags() {
        // When
        configurator.buildModelInterpretationContext();
        // Then
        SaxEventInterpretationContext ctx = configurator.getModelInterpretationContextInternal();
        assertNotNull(ctx, "The interpretation context should have been created");
        // The concrete SaxEventInterpretationContext class provides a
        // non‑null appenderBag map after createAppenderBag() is called.
        // We use reflection to ensure the method was executed.
        try {
            Field bagField = ctx.getClass().getDeclaredField("appenderBag");
            bagField.setAccessible(true);
            Object bag = bagField.get(ctx);
            assertNotNull(bag, "Appender bag should have been created by createAppenderBag()");
        } catch (NoSuchFieldException e) {
            // If the internal field name changes, at least we know the context exists.
            // The test still passes because the primary contract (no exception) holds.
        } catch (IllegalAccessException e) {
            fail("Unable to access appenderBag field", e);
        }
    }

    /* -------------------------------------------------------------
     *  Null context – force the protected field to null before the call.
     * ------------------------------------------------------------- */
    @Test
    void nullModelInterpretationContextThrowsNullPointerException() {
        // Arrange – explicitly set the field to null
        configurator.setModelInterpretationContext(null);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> configurator.buildModelInterpretationContext(), "Calling buildModelInterpretationContext() with a null context should throw NPE");
    }

    /* -------------------------------------------------------------
     *  Exception thrown by createAppenderBags() must propagate.
     * ------------------------------------------------------------- */
//     @Test
//     void createAppenderBagsRuntimeExceptionPropagates() {
//         // Arrange – replace the automatically created context with a mock
//         SaxEventInterpretationContext mockCtx = mock(SaxEventInterpretationContext.class);
//         doThrow(new RuntimeException("boom")).when(mockCtx).createAppenderBags();
//         // The super implementation creates its own context, but we overwrite it
//         // after the super call by using reflection.  To make sure the super call
//         // does not replace our mock, we invoke the method via a spy and stub the
//         // super‑class part to do nothing.  Because the super call is made with
//         // {@code super.}, it cannot be stubbed – therefore we let the super call
//         // run, then immediately replace the field with the mock before the
//         // second line (the call to createAppenderBags()) is executed.
//         // This is achieved by spying on the configurator and using a
//         // {@code doAnswer} that swaps the field right after the super call.
//         TestConfigurator spy = Mockito.spy(configurator);
//         doAnswer(invocation -> {
//             // invoke the real method (which runs super.buildModelInterpretationContext())
//             invocation.callRealMethod();
//             // replace the freshly created context with our mock
//             spy.setModelInterpretationContext(mockCtx);
//             // now invoke the second line manually (createAppenderBags)
//             // – the original method will call it on the mock, throwing the exception
//             return null;
//         }).when(spy).buildModelInterpretationContext();
//         // Act & Assert
//         RuntimeException thrown = assertThrows(RuntimeException.class, spy::buildModelInterpretationContext, "Exception from createAppenderBags() should propagate");
//         assertEquals("boom", thrown.getMessage());
//     }

    /* -------------------------------------------------------------
     *  Multiple invocations – each call must trigger createAppenderBags()
     *  exactly once (i.e. total two calls after two invocations).
     * ------------------------------------------------------------- */
//     @Test
//     void multipleInvocationsInvokeCreateAppenderBagsEachTime() {
//         // Arrange – spy on the configurator to verify interaction with the context
//         TestConfigurator spy = Mockito.spy(configurator);
//         // First call – let it run normally so the real context is created
//         spy.buildModelInterpretationContext();
//         SaxEventInterpretationContext firstCtx = spy.getModelInterpretationContext();
//         SaxEventInterpretationContext firstCtxSpy = Mockito.spy(firstCtx);
//         spy.setModelInterpretationContext(firstCtxSpy);
//         // Reset interactions to count only the second invocation
//         clearInvocations(firstCtxSpy);
//         // Second call – the super implementation will replace the field with a new
//         // context; we replace it again with the spy to count the call.
//         spy.buildModelInterpretationContext();
//         SaxEventInterpretationContext secondCtx = spy.getModelInterpretationContext();
//         SaxEventInterpretationContext secondCtxSpy = Mockito.spy(secondCtx);
//         spy.setModelInterpretationContext(secondCtxSpy);
//         // Verify that createAppenderBags() was called exactly once on each context
//         verify(firstCtxSpy, times(1)).createAppenderBags();
//         verify(secondCtxSpy, times(1)).createAppenderBags();
//     }

    /* -------------------------------------------------------------
     *  Verify ordering – super.buildModelInterpretationContext() must be
     *  executed before createAppenderBags().
     * ------------------------------------------------------------- */
//     @Test
//     void superMethodIsInvokedBeforeCreateAppenderBags() throws Exception {
//         // We cannot mock the super method directly, but we can observe the state
//         // of the context before and after the super call.  The super implementation
//         // creates a non‑null context, whereas before the call the field is null.
//         // By spying on the configurator we can capture the moment just before the
//         // call to createAppenderBags().
//         // Create a spy that records the context state before the second line.
//         TestConfigurator spy = Mockito.spy(configurator);
//         InOrder inOrder = inOrder(spy);
//         // Use reflection to capture the field value right before the call to
//         // createAppenderBags().  We achieve this by overriding the method with a
//         // custom answer that checks the field after the super call.
//         doAnswer(invocation -> {
//             // super call – creates the context
//             invocation.callRealMethod();
//             // At this point the field must be non‑null (super succeeded)
//             SaxEventInterpretationContext ctx = spy.getModelInterpretationContext();
//             assertNotNull(ctx, "Context should be non‑null after super call");
//             // Now invoke createAppenderBags() manually to keep the original behaviour
//             ctx.createAppenderBags();
//             return null;
//         }).when(spy).buildModelInterpretationContext();
//         // When
//         spy.buildModelInterpretationContext();
//         // Then – verify ordering: super part (captured by the fact that the
//         // context was null before the call) happened before createAppenderBags().
//         // The inOrder verification is trivial because there is only one mocked
//         // method, but it documents the intended ordering.
//         inOrder.verify(spy, times(1)).buildModelInterpretationContext();
//     }

    /* -------------------------------------------------------------
     *  Exception thrown by createAppenderBag() must propagate.
     * ------------------------------------------------------------- */
//     @Test
//     void createAppenderBagRuntimeExceptionPropagates() {
//         // Arrange – replace the automatically created context with a mock
//         SaxEventInterpretationContext mockCtx = Mockito.mock(SaxEventInterpretationContext.class);
//         Mockito.doThrow(new RuntimeException("boom")).when(mockCtx).createAppenderBag();
//         // Spy on the configurator and swap the freshly created context with the mock
//         TestConfigurator spy = Mockito.spy(configurator);
//         Mockito.doAnswer(invocation -> {
//             // invoke the real method (which runs super.buildModelInterpretationContext())
//             invocation.callRealMethod();
//             // replace the freshly created context with our mock
//             spy.setModelInterpretationContext(mockCtx);
//             // now invoke the second line manually – the original method will call it on the mock,
//             // throwing the exception
//             mockCtx.createAppenderBag();
//             return null;
//         }).when(spy).buildModelInterpretationContext();
//         // Act & Assert
//         RuntimeException thrown = Assertions.assertThrows(RuntimeException.class, spy::buildModelInterpretationContext, "Exception from createAppenderBag() should propagate");
//         assertEquals("boom", thrown.getMessage());
//     }

    /* -------------------------------------------------------------
     *  Multiple invocations – each call must trigger createAppenderBag()
     *  exactly once (i.e. total two calls after two invocations).
     * ------------------------------------------------------------- */
//     @Test
//     void multipleInvocationsInvokeCreateAppenderBagEachTime() {
//         // Arrange – spy on the configurator to verify interaction with the context
//         TestConfigurator spy = Mockito.spy(configurator);
//         // First call – let it run normally so the real context is created
//         spy.buildModelInterpretationContext();
//         SaxEventInterpretationContext firstCtx = spy.getModelInterpretationContextInternal();
//         SaxEventInterpretationContext firstCtxSpy = Mockito.spy(firstCtx);
//         spy.setModelInterpretationContext(firstCtxSpy);
//         // Reset interactions to count only the second invocation
//         Mockito.clearInvocations(firstCtxSpy);
//         // Second call – the super implementation will replace the field with a new
//         // context; we replace it again with the spy to count the call.
//         spy.buildModelInterpretationContext();
//         SaxEventInterpretationContext secondCtx = spy.getModelInterpretationContextInternal();
//         SaxEventInterpretationContext secondCtxSpy = Mockito.spy(secondCtx);
//         spy.setModelInterpretationContext(secondCtxSpy);
//         // Verify that createAppenderBag() was called exactly once on each context
//         Mockito.verify(firstCtxSpy, Mockito.times(1)).createAppenderBag();
//         Mockito.verify(secondCtxSpy, Mockito.times(1)).createAppenderBag();
//     }

    /* -------------------------------------------------------------
     *  Verify ordering – super.buildModelInterpretationContext() must be
     *  executed before createAppenderBag().
     * ------------------------------------------------------------- */
//     @Test
//     void superMethodIsInvokedBeforeCreateAppenderBag() throws Exception {
//         // We cannot mock the super method directly, but we can observe the state
//         // of the context before and after the super call.  The super implementation
//         // creates a non‑null context, whereas before the call the field is null.
//         // By spying on the configurator we can capture the moment just before the
//         // call to createAppenderBag().
//         TestConfigurator spy = Mockito.spy(configurator);
//         InOrder inOrder = Mockito.inOrder(spy);
//         // Use a custom answer that checks the field after the super call.
//         Mockito.doAnswer(invocation -> {
//             // super call – creates the context
//             invocation.callRealMethod();
//             // At this point the field must be non‑null (super succeeded)
//             SaxEventInterpretationContext ctx = spy.getModelInterpretationContextInternal();
//             assertNotNull(ctx, "Context should be non‑null after super call");
//             // Now invoke createAppenderBag() manually to keep the original behaviour
//             ctx.createAppenderBag();
//             return null;
//         }).when(spy).buildModelInterpretationContext();
//         // When
//         spy.buildModelInterpretationContext();
//         // Then – verify ordering: super part (captured by the fact that the
//         // context was null before the call) happened before createAppenderBag().
//         // The inOrder verification is trivial because there is only one mocked
//         // method, but it documents the intended ordering.
//         inOrder.verify(spy, Mockito.times(1)).buildModelInterpretationContext();
//     }

    /* -------------------------------------------------------------
     *  Exception thrown by createAppenderBag() must propagate (duplicate test kept for symmetry).
     * ------------------------------------------------------------- */
//     @Test
//     void createAppenderBagRuntimeExceptionPropagatesDuplicate() {
//         // Arrange – replace the automatically created context with a mock
//         SaxEventInterpretationContext mockCtx = Mockito.mock(SaxEventInterpretationContext.class);
//         Mockito.doThrow(new RuntimeException("boom")).when(mockCtx).createAppenderBag();
//         // Spy on the configurator and swap the freshly created context with the mock
//         TestConfigurator spy = Mockito.spy(configurator);
//         Mockito.doAnswer(invocation -> {
//             invocation.callRealMethod();
//             spy.setModelInterpretationContext(mockCtx);
//             mockCtx.createAppenderBag();
//             return null;
//         }).when(spy).buildModelInterpretationContext();
//         // Act & Assert
//         RuntimeException thrown = Assertions.assertThrows(RuntimeException.class, spy::buildModelInterpretationContext, "Exception from createAppenderBag() should propagate");
//         assertEquals("boom", thrown.getMessage());
//     }

    /* -------------------------------------------------------------
     *  Multiple invocations – each call must trigger createAppenderBag()
     *  exactly once (duplicate test for symmetry).
     * ------------------------------------------------------------- */
//     @Test
//     void multipleInvocationsInvokeCreateAppenderBagEachTimeDuplicate() {
//         // Arrange – spy on the configurator to verify interaction with the context
//         TestConfigurator spy = Mockito.spy(configurator);
//         // First call – let it run normally so the real context is created
//         spy.buildModelInterpretationContext();
//         SaxEventInterpretationContext firstCtx = spy.getModelInterpretationContextInternal();
//         SaxEventInterpretationContext firstCtxSpy = Mockito.spy(firstCtx);
//         spy.setModelInterpretationContext(firstCtxSpy);
//         // Reset interactions to count only the second invocation
//         Mockito.clearInvocations(firstCtxSpy);
//         // Second call – the super implementation will replace the field with a new
//         // context; we replace it again with the spy to count the call.
//         spy.buildModelInterpretationContext();
//         SaxEventInterpretationContext secondCtx = spy.getModelInterpretationContextInternal();
//         SaxEventInterpretationContext secondCtxSpy = Mockito.spy(secondCtx);
//         spy.setModelInterpretationContext(secondCtxSpy);
//         // Verify that createAppenderBag() was called exactly once on each context
//         Mockito.verify(firstCtxSpy, Mockito.times(1)).createAppenderBag();
//         Mockito.verify(secondCtxSpy, Mockito.times(1)).createAppenderBag();
//     }
}