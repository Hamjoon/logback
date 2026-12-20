package ch.qos.logback.core.joran.spi;

import java.util.function.Supplier;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
// import ch.qos.logback.core.joran.action.NopAction;

@ExtendWith(MockitoExtension.class)
class SimpleRuleStore_addRule_Test {

    private SimpleRuleStore srs;

    /**
     * Simple Action implementation used for verification.
     */
    static class XAction extends Action {

//         @Override
//         public void begin(InterpretationContext ec, String name, Attributes attributes) {
//             // no‑op
//         }

//         @Override
//         public void end(InterpretationContext ec, String name) {
//             // no‑op
//         }

//         @Override
//         public void finish(InterpretationContext ec) {
//             // no‑op
//         }
    }

    /**
     * Another Action implementation to differentiate from XAction.
     */
    static class YAction extends Action {

//         @Override
//         public void begin(InterpretationContext ec, String name, Attributes attributes) {
//             // no‑op
//         }

//         @Override
//         public void end(InterpretationContext ec, String name) {
//             // no‑op
//         }

//         @Override
//         public void finish(InterpretationContext ec) {
//             // no‑op
//         }
    }

    /**
     * Simple custom Action used for verification (not used in the current tests but kept for extensibility).
     */
    static class DummyAction extends Action {

//         @Override
//         public void begin(InterpretationContext ec, String name, Attributes attributes) {
//             // no‑op
//         }

//         @Override
//         public void end(InterpretationContext ec, String name) {
//             // no‑op
//         }

//         @Override
//         public void finish(InterpretationContext ec) {
//             // no‑op
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // each test gets a fresh SimpleRuleStore bound to a dummy context
        srs = new SimpleRuleStore(new ContextBase());
    }

    /**
     * Data for the successful‑addition test group.
     */
//     static Stream<Arguments> successfulAdditionProvider() {
//         return Stream.of(Arguments.of(new ElementSelector("/configuration/appender"), (Supplier<Action>) () -> new NopAction()), Arguments.of(new ElementSelector("/configuration/logger"), (Supplier<Action>) () -> new NopAction()));
//     }

    /**
     * Data for the duplicate‑selector test group.
     */
//     static Stream<Arguments> duplicateSelectorProvider() {
//         return Stream.of(Arguments.of(new ElementSelector("/configuration/appender"), (Supplier<Action>) () -> new NopAction(), (Supplier<Action>) () -> new NopAction()));
//     }

//     @Test
//     @DisplayName("addRule stores a supplier that can be retrieved via matchActions")
//     void addRuleStoresSupplier() {
//         // given
//         ElementSelector selector = new ElementSelector("a/b");
//         Supplier<Action> supplier = () -> new XAction();
//         // when
//         srs.addRule(selector, supplier);
//         Supplier<Action> retrieved = srs.matchActions(new ElementPath("a/b"));
//         // then
//         assertNotNull(retrieved, "The supplier should be retrievable after adding the rule");
//         Action action = retrieved.get();
//         assertTrue(action instanceof XAction, "The retrieved action should be an instance of XAction");
//     }

//     @Test
//     @DisplayName("addRule throws IllegalStateException when the same selector is added twice")
//     void addRuleRejectsDuplicate() {
//         // given
//         ElementSelector selector = new ElementSelector("a/b");
//         srs.addRule(selector, () -> new XAction());
//         // when / then
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> srs.addRule(selector, () -> new YAction()), "Adding a rule with an already‑used selector must fail");
//         // The selector's toString() yields a bracketed representation, e.g. "[a][b]"
//         assertEquals("[a][b] already has an associated action supplier", ex.getMessage(), "Exception message should contain the selector description");
//     }

//     @ParameterizedTest(name = "addRule stores supplier for selector \"{0}\"")
//     @MethodSource("successfulAdditionProvider")
//     @DisplayName("addRule – successful addition when selector is new")
//     void addRule_successfulAddition(ElementSelector selector, Supplier<Action> supplier) throws Exception {
//         // when: add a new rule
//         srs.addRule(selector, supplier);
//         // then: the internal map must contain the mapping
//         Field rulesField = SimpleRuleStore.class.getDeclaredField("rules");
//         rulesField.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         Map<ElementSelector, Supplier<Action>> rulesMap = (Map<ElementSelector, Supplier<Action>>) rulesField.get(srs);
//         assertTrue(rulesMap.containsKey(selector), "Internal rules map should contain the newly added selector");
//         assertSame(supplier, rulesMap.get(selector), "The stored supplier must be the exact instance supplied to addRule");
//         // additionally verify that matchActions can retrieve the same supplier
//         Field patternField = ElementSelector.class.getDeclaredField("pattern");
//         patternField.setAccessible(true);
//         String pattern = (String) patternField.get(selector);
//         Supplier<Action> retrieved = srs.matchActions(new ElementPath(pattern));
//         assertNotNull(retrieved, "matchActions should return a non‑null supplier for the added selector");
//         assertSame(supplier, retrieved, "Supplier returned by matchActions must be the same instance that was added");
//     }

//     @ParameterizedTest(name = "addRule throws for duplicate selector \"{0}\"")
//     @MethodSource("duplicateSelectorProvider")
//     @DisplayName("addRule – duplicate selector throws IllegalStateException")
//     void addRule_duplicateSelectorThrows(ElementSelector selector, Supplier<Action> firstSupplier, Supplier<Action> secondSupplier) {
//         // given: a rule already present for the selector
//         srs.addRule(selector, firstSupplier);
//         // when / then: adding another rule with the same selector must fail
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> srs.addRule(selector, secondSupplier), "Adding a rule with an already‑used selector must throw IllegalStateException");
//         // The selector's toString() yields a bracketed representation, e.g. "[/configuration][appender]"
//         String expectedMessageFragment = selector.toString() + " already has an associated action supplier";
//         assertTrue(ex.getMessage().contains(expectedMessageFragment), () -> "Exception message should contain: \"" + expectedMessageFragment + "\" but was: \"" + ex.getMessage() + "\"");
//     }
}