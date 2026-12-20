import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Assertions;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GenericXMLConfigurator_recallSafeConfiguration_Test {

    // mocked Context supplied to the configurator
    @Mock
    Context mockContext;

    // instance under test
    private TestConfigurator configurator;

    // model that will be returned from the context
    private Model expectedModel;

    /**
     * Simple concrete subclass of the abstract {@link GenericXMLConfigurator}
     * used only for exercising the protected API.
     */
//     private static class TestConfigurator extends GenericXMLConfigurator {

//         @Override
//         protected void addElementSelectorAndActionAssociations(RuleStore rs) {
//             // No‑op – not needed for these tests
//         }

//         @Override
//         protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
//             // No‑op – not needed for these tests
//         }
    }

    /**
     * Separate test class that verifies the behaviour when the configurator's
     * {@code context} field has never been set. The original test class verifies
     * that the context is queried exactly once, therefore we cannot reuse it here
     * because the verification would fail.
     */
    @Nested
    class GenericXMLConfigurator_recallSafeConfiguration_NoContext_Test {

        /**
         * Minimal concrete subclass – identical to the one used in the other test class.
         */
//         private static class NoContextConfigurator extends GenericXMLConfigurator {

//             @Override
//             protected void addElementSelectorAndActionAssociations(RuleStore rs) {
//                 // No‑op
//             }

//             @Override
//             protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
//                 // No‑op
//             }
        }

//         @Test
//         void recallSafeConfiguration_throwsNullPointerExceptionWhenContextIsNull() {
//             // GIVEN a configurator whose context has never been set
//             NoContextConfigurator configurator = new NoContextConfigurator();
//             // WHEN / THEN – a NullPointerException is expected because the method dereferences the null context.
//             assertThrows(NullPointerException.class, configurator::recallSafeConfiguration, "Calling recallSafeConfiguration without a Context should result in NullPointerException");
//         }
    }

    /**
     * Minimal concrete subclass – identical to the one used in the other test class.
     */
//     private static class NoContextConfigurator extends GenericXMLConfigurator {

//         @Override
//         protected void addElementSelectorAndActionAssociations(RuleStore rs) {
//             // No‑op
//         }

//         @Override
//         protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
//             // No‑op
//         }
    }

    /**
     * Minimal concrete subclass – identical to the one used in the other test class.
     */
//     private static class NoContextConfigurator extends GenericXMLConfigurator {

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // No‑op
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No‑op
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh configurator for each test and inject the mocked context.
        configurator = new TestConfigurator();
//         configurator.setContext(mockContext);
        // Prepare a dummy Model instance that the context will return.
        expectedModel = mock(Model.class);
        when(mockContext.getObject(CoreConstants.SAFE_JORAN_CONFIGURATION)).thenReturn(expectedModel);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that the configurator asked the context exactly once for the safe‑configuration key.
        verify(mockContext, times(1)).getObject(CoreConstants.SAFE_JORAN_CONFIGURATION);
        // No other interactions should have happened.
        verifyNoMoreInteractions(mockContext);
    }

//     @Test
//     void recallSafeConfiguration_returnsModelStoredInContext() {
//         // WHEN
//         Model actual = configurator.recallSafeConfiguration();
//         // THEN
//         assertSame(expectedModel, actual, "recallSafeConfiguration should return the Model stored under SAFE_JORAN_CONFIGURATION");
//     }

//     @Test
//     void recallSafeConfiguration_returnsNullWhenNoObjectStored() {
//         // Arrange – override the default stub so that the context returns null.
//         when(mockContext.getObject(CoreConstants.SAFE_JORAN_CONFIGURATION)).thenReturn(null);
//         // WHEN
//         Model actual = configurator.recallSafeConfiguration();
//         // THEN
//         assertNull(actual, "When the context does not contain a value for SAFE_JORAN_CONFIGURATION, recallSafeConfiguration should return null");
//     }

//     @Test
//     void recallSafeConfiguration_throwsClassCastExceptionWhenStoredObjectIsWrongType() {
//         // Arrange – the context returns a String instead of a Model.
//         when(mockContext.getObject(CoreConstants.SAFE_JORAN_CONFIGURATION)).thenReturn("I am not a Model");
//         // WHEN / THEN
//         assertThrows(ClassCastException.class, () -> configurator.recallSafeConfiguration(), "If the object stored under SAFE_JORAN_CONFIGURATION is not a Model, a ClassCastException must be thrown");
//     }
}