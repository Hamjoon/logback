package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.action.ImplicitModelAction;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

@ExtendWith(MockitoExtension.class)
class JoranConfiguratorBase_setImplicitRuleSupplier_Test {

    /**
     * Minimal concrete implementation of {@link JoranConfiguratorBase} that
     * provides empty bodies for the abstract members and a public wrapper
     * around {@code setImplicitRuleSupplier}.
     */
    static class TestConfigurator extends JoranConfiguratorBase<Object> {

//         @Override
//         protected void addElementSelectorAndActionAssociations(RuleStore rs) {
//             // No‑op for the purpose of this test
//         }

        @Override
        protected void addModelHandlerAssociations(DefaultProcessor defaultProcessor) {
            // No‑op for the purpose of this test
        }

        @Override
        public void buildModelInterpretationContext() {
            // No‑op for the purpose of this test
        }

//         @Override
//         public SaxEventInterpretationContext getInterpretationContext() {
//             // Not needed for this test
//             return null;
//         }

        /**
         * Public wrapper that simply forwards to the protected method under test.
         */
//         void invokeSetImplicitRuleSupplier(SaxEventInterpreter interpreter) {
//             super.setImplicitRuleSupplier(interpreter);
//         }
    }

    /**
     * A lightweight implementation of {@link SaxEventInterpreter} that stores the
     * supplied {@link Supplier} so that the test can retrieve and invoke it.
     */
//     static class TestSaxEventInterpreter extends SaxEventInterpreter {

//         private Supplier<Action> implicitActionSupplier;

        /**
         * Constructor matching the superclass requirements.
         */
        public TestSaxEventInterpreter() {
            super(// Context – not needed for this test
            null, // RuleStore – not needed for this test
            null, // ElementPath – not needed for this test
            null, // List<SaxEvent>
            Collections.emptyList());
        }

//         @Override
//         public void setImplicitActionSupplier(Supplier<Action> supplier) {
//             this.implicitActionSupplier = supplier;
//         }

//         Supplier<Action> getImplicitActionSupplier() {
//             return implicitActionSupplier;
//         }

        // -----------------------------------------------------------------
        // The remaining methods of the interface are irrelevant for this test
        // and are therefore left with empty bodies.
        // -----------------------------------------------------------------
//         @Override
//         public void startElement(String uri, String localName, String qName, org.xml.sax.Attributes atts) {
//         }

//         @Override
//         public void endElement(String uri, String localName, String qName) {
//         }

//         @Override
//         public void characters(char[] ch, int start, int length) {
//         }

//         @Override
//         public void endDocument() {
//         }

//         @Override
//         public void setInterpretationContext(SaxEventInterpretationContext ctx) {
//         }

//         @Override
//         public SaxEventInterpretationContext getInterpretationContext() {
//             return null;
//         }

//         @Override
//         public void setErrorHandler(org.xml.sax.ErrorHandler eh) {
//         }

//         @Override
//         public void setEntityResolver(org.xml.sax.EntityResolver er) {
//         }

//         @Override
//         public void startDocument() {
//         }

//         @Override
//         public void setDocumentLocator(org.xml.sax.Locator locator) {
//         }
    }

    /**
     * Variant of {@link SaxEventInterpreter} that throws an {@link IllegalStateException}
     * from {@code setImplicitActionSupplier}. Used to verify exception propagation.
     */
//     static class ThrowingSaxEventInterpreter extends SaxEventInterpreter {

        public ThrowingSaxEventInterpreter() {
            super(null, null, null, Collections.emptyList());
        }

//         @Override
//         public void setImplicitActionSupplier(Supplier<Action> supplier) {
//             throw new IllegalStateException("forced failure");
//         }

        // Stub implementations for the rest of the interface
//         @Override
//         public void startElement(String uri, String localName, String qName, org.xml.sax.Attributes atts) {
//         }

//         @Override
//         public void endElement(String uri, String localName, String qName) {
//         }

//         @Override
//         public void characters(char[] ch, int start, int length) {
//         }

//         @Override
//         public void endDocument() {
//         }

//         @Override
//         public void setInterpretationContext(SaxEventInterpretationContext ctx) {
//         }

//         @Override
//         public SaxEventInterpretationContext getInterpretationContext() {
//             return null;
//         }

//         @Override
//         public void setErrorHandler(org.xml.sax.ErrorHandler eh) {
//         }

//         @Override
//         public void setEntityResolver(org.xml.sax.EntityResolver er) {
//         }

//         @Override
//         public void startDocument() {
//         }

//         @Override
//         public void setDocumentLocator(org.xml.sax.Locator locator) {
//         }
    }

    // -----------------------------------------------------------------
//     @Test
//     void setImplicitRuleSupplier_assignsImplicitModelActionSupplier() {
//         // GIVEN – a mocked SaxEventInterpreter
//         SaxEventInterpreter interpreter = mock(SaxEventInterpreter.class);
//         TestConfigurator configurator = new TestConfigurator();
//         // WHEN – the protected method is invoked via the wrapper
//         configurator.invokeSetImplicitRuleSupplier(interpreter);
//         // THEN – the interpreter receives a supplier that creates an
//         //        ImplicitModelAction instance
//         @SuppressWarnings("unchecked")
//         ArgumentCaptor<Supplier<Action>> supplierCaptor = ArgumentCaptor.forClass((Class) Supplier.class);
//         verify(interpreter, times(1)).setImplicitActionSupplier(supplierCaptor.capture());
//         Supplier<Action> capturedSupplier = supplierCaptor.getValue();
//         assertNotNull(capturedSupplier, "Supplier should not be null");
//         Action createdAction = capturedSupplier.get();
//         assertTrue(createdAction instanceof ImplicitModelAction, "Supplier must produce an ImplicitModelAction instance");
//     }

    @Test
    void setImplicitRuleSupplier_nullInterpreter_throwsNullPointerException() {
        // GIVEN – a null interpreter reference
        TestConfigurator configurator = new TestConfigurator();
        // WHEN / THEN – invoking the method should raise NPE
        assertThrows(NullPointerException.class, () -> configurator.invokeSetImplicitRuleSupplier(null), "Calling with null should result in NullPointerException");
    }

    @Test
    void setImplicitRuleSupplier_interpreterThrows_propagatesException() {
        // GIVEN – an interpreter that throws IllegalStateException on registration
        ThrowingSaxEventInterpreter interpreter = new ThrowingSaxEventInterpreter();
        TestConfigurator configurator = new TestConfigurator();
        // WHEN / THEN – the IllegalStateException must be propagated unchanged
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> configurator.invokeSetImplicitRuleSupplier(interpreter), "Exception from interpreter should be propagated");
        assertEquals("forced failure", ex.getMessage(), "Exception message should match the one thrown by the interpreter");
    }
}