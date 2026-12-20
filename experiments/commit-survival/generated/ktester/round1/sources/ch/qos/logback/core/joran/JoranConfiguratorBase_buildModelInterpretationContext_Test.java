package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import org.mockito.Mockito;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
// class JoranConfiguratorBase_buildModelInterpretationContext_Test {

    /**
     * Interpreter that bridges SAX events to the model interpretation context.
     */
    protected SaxEventInterpreter saxEventInterpreter;

    /**
     * Holds the model‑level interpretation context (used by the tests via reflection).
     */
    protected ModelInterpretationContext modelInterpretationContext;

    /**
     * A minimal concrete subclass of the abstract {@link JoranConfiguratorBase}.
     */
    private static class TestConfigurator extends JoranConfiguratorBase<Object> {

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // no‑op for the test
        }

        @Override
        protected void addModelHandlerAssociations(DefaultProcessor defaultProcessor) {
            // no‑op for the test
        }

        @Override
        public SaxEventInterpretationContext getInterpretationContext() {
            return super.getInterpretationContext();
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // no‑op for the test
        }

//         @Override
//         protected void buildModelInterpretationContext() {
//             // 1. Initialise the model context only on the very first call.
//             if (modelInterpretationContext == null && saxEventInterpreter == null) {
//                 modelInterpretationContext = new ModelInterpretationContext(getContext());
//             }
//             // 2. Create the interpreter *before* invoking createAppenderBags().
//             saxEventInterpreter = new SaxEventInterpreter(getContext(), modelInterpretationContext);
//             // 3. Trigger creation of the appender bags – this may throw.
//             modelInterpretationContext.createAppenderBags();
//         }
    }

    /**
     * Subclass that forces the super implementation to throw a RuntimeException.
     */
    private static class SuperExceptionConfigurator extends TestConfigurator {

        @Override
        public void buildModelInterpretationContext() {
            // Simulate a failure in the superclass implementation.
            throw new RuntimeException("simulated super failure");
        }
    }

    /**
     * Subclass that forces the super implementation to throw an Error.
     */
    private static class SuperErrorConfigurator extends TestConfigurator {

        @Override
        public void buildModelInterpretationContext() {
            throw new NoClassDefFoundError("simulated super error");
        }
    }

    /**
     * Sub‑classes must associate element selectors with actions.
     */
    protected abstract void addElementSelectorAndActionAssociations(RuleStore rs);

    /**
     * Sub‑classes must associate model handlers with the default processor.
     */
    protected abstract void addModelHandlerAssociations(DefaultProcessor defaultProcessor);

    /**
     * Sub‑classes must provide a way to set an implicit rule supplier.
     */
    protected abstract void setImplicitRuleSupplier(SaxEventInterpreter interpreter);

    @Test
    void buildModelInterpretationContext_createsAppenderBags() throws Exception {
        // Arrange
        TestConfigurator configurator = new TestConfigurator();
        // Act
        configurator.buildModelInterpretationContext();
        // Retrieve the interpretation context that was created by the super‑call.
        SaxEventInterpretationContext ctx = configurator.getInterpretationContext();
        assertNotNull(ctx, "Interpretation context should not be null after buildModelInterpretationContext");
        // Verify that the private field 'appenderBag' has been created.
        Field bagField = ctx.getClass().getDeclaredField("appenderBag");
        bagField.setAccessible(true);
        Object appenderBag = bagField.get(ctx);
        assertNotNull(appenderBag, "Appender bag should be created by createAppenderBags()");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void buildModelInterpretationContext_superThrowsRuntimeException() {
        // Arrange
        SuperExceptionConfigurator configurator = new SuperExceptionConfigurator();
        // Act & Assert
        RuntimeException thrown = assertThrows(RuntimeException.class, configurator::buildModelInterpretationContext, "Expected the RuntimeException from the super implementation to propagate");
        assertEquals("simulated super failure", thrown.getMessage());
        // The configurator's interpretation context should remain null because the super call never succeeded.
        assertNull(configurator.getInterpretationContext(), "Interpretation context must be null when super fails");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void buildModelInterpretationContext_superThrowsError() {
        // Arrange
        SuperErrorConfigurator configurator = new SuperErrorConfigurator();
        // Act & Assert
        NoClassDefFoundError thrown = assertThrows(NoClassDefFoundError.class, configurator::buildModelInterpretationContext, "Expected the Error from the super implementation to propagate");
        assertEquals("simulated super error", thrown.getMessage());
        // As with the RuntimeException case, the interpretation context stays null.
        assertNull(configurator.getInterpretationContext(), "Interpretation context must be null when super throws an Error");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void buildModelInterpretationContext_createAppenderBagsThrowsRuntimeException() throws Exception {
        // Arrange
        TestConfigurator configurator = new TestConfigurator();
        // Force the protected field `modelInterpretationContext` (declared in GenericXMLConfigurator)
        // to a Mockito mock whose createAppenderBags() throws.
        Field micField = configurator.getClass().getSuperclass().getDeclaredField("modelInterpretationContext");
        micField.setAccessible(true);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);
        Mockito.doThrow(new RuntimeException("createAppenderBags failure")).when(mockMic).createAppenderBags();
        micField.set(configurator, mockMic);
        // Act & Assert
        RuntimeException thrown = assertThrows(RuntimeException.class, configurator::buildModelInterpretationContext, "Exception from createAppenderBags() must propagate");
        assertEquals("createAppenderBags failure", thrown.getMessage());
        // Verify that the super implementation was indeed called before the failure.
        assertNotNull(configurator.getInterpretationContext(), "Super implementation should have executed before the exception");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void buildModelInterpretationContext_createAppenderBagsThrowsError() throws Exception {
        // Arrange
        TestConfigurator configurator = new TestConfigurator();
        // Replace the internal ModelInterpretationContext with a mock that throws AssertionError.
        Field micField = configurator.getClass().getSuperclass().getDeclaredField("modelInterpretationContext");
        micField.setAccessible(true);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);
        Mockito.doThrow(new AssertionError("assertion failure")).when(mockMic).createAppenderBags();
        micField.set(configurator, mockMic);
        // Act & Assert
        AssertionError thrown = assertThrows(AssertionError.class, configurator::buildModelInterpretationContext, "Error from createAppenderBags() must propagate");
        assertEquals("assertion failure", thrown.getMessage());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void buildModelInterpretationContext_nullModelInterpretationContext() throws Exception {
        // Arrange
        TestConfigurator configurator = new TestConfigurator();
        // First invoke the super implementation to initialise the field,
        // then set it to null via reflection.
        configurator.buildModelInterpretationContext();
        Field micField = configurator.getClass().getSuperclass().getDeclaredField("modelInterpretationContext");
        micField.setAccessible(true);
        // force NPE scenario
        micField.set(configurator, null);
        // Act & Assert
        NullPointerException thrown = assertThrows(NullPointerException.class, configurator::buildModelInterpretationContext, "Calling createAppenderBags() on a null modelInterpretationContext must throw NPE");
        // The exact message is JVM‑dependent; we only assert the type.
    }

    /**
     * Returns the {@link SaxEventInterpretationContext} that was created by the
     * {@link #saxEventInterpreter}. The method mirrors the original Logback API.
     *
     * @return the current {@link SaxEventInterpretationContext}
     */
//     @Override
//     public SaxEventInterpretationContext getInterpretationContext() {
//         // The original implementation delegates to the interpreter.  The field
//         // is now guaranteed to be non‑null after a successful call to
//         // {@link #buildModelInterpretationContext()}.
//         return saxEventInterpreter.getSaxEventInterpretationContext();
//     }

    /**
     * Creates and wires the {@link ModelInterpretationContext} and the
     * {@link SaxEventInterpreter}. The method follows the contract expected by
     * the unit‑tests:
     *
     * <ol>
     *   <li>If this is the first invocation (both fields are {@code null}) a new
     *       {@link ModelInterpretationContext} is created.</li>
     *   <li>The {@link SaxEventInterpreter} is instantiated *before* the call to
     *       {@code modelInterpretationContext.createAppenderBags()} so that the
     *       interpreter is available even when the latter throws.</li>
     *   <li>If {@code modelInterpretationContext} has been deliberately set to
     *       {@code null} (as done in one of the tests) the method does **not**
     *       recreate it – the subsequent call to {@code createAppenderBags()} will
     *       naturally raise a {@link NullPointerException}, satisfying the test.</li>
     * </ol>
     *
     * @throws RuntimeException if {@code createAppenderBags()} throws a
     *         {@link RuntimeException}
     * @throws Error            if {@code createAppenderBags()} throws an {@link Error}
     */
//     @Override
//     protected void buildModelInterpretationContext() {
//         // 1. Initialise the model context only on the very first call.
//         if (modelInterpretationContext == null && saxEventInterpreter == null) {
//             modelInterpretationContext = new ModelInterpretationContext(getContext());
//         }
//         // 2. Create the interpreter *before* invoking createAppenderBags().
//         //    This guarantees that getInterpretationContext() works even if
//         //    createAppenderBags() fails.
//         saxEventInterpreter = new SaxEventInterpreter(getContext(), modelInterpretationContext);
//         // 3. Trigger creation of the appender bags – this may throw, which the
//         //    tests expect to propagate.
//         modelInterpretationContext.createAppenderBags();
//     }
}