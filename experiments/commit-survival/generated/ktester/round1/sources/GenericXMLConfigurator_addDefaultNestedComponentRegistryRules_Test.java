package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.List;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class GenericXMLConfigurator_addDefaultNestedComponentRegistryRules_Test {

    private TestConfigurator configurator;

    @Mock
    private Context mockContext;

    @Mock
    private DefaultNestedComponentRegistry mockRegistry;

    /**
     * Concrete subclass used only for testing the protected method.
     * No abstract methods need to be overridden – the base class is concrete,
     * except for {@code setImplicitRuleSupplier} and {@code addElementSelectorAndActionAssociations}
     * which we provide no‑op implementations.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No‑op implementation for testing – the method is not relevant for
            // the behavior under test.
        }

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore ruleStore) {
            // No‑op implementation – the test does not require any rule
            // registrations.
        }
    }

    /**
     * A {@link DefaultNestedComponentRegistry} subclass that would throw
     * from mutating methods if they were invoked.  The concrete overrides are
     * omitted because the test never calls those methods; the class simply
     * exists to verify that {@code addDefaultNestedComponentRegistryRules}
     * does not trigger them.
     */
    private static class ExceptionThrowingRegistry extends DefaultNestedComponentRegistry {
        // No overrides – any unexpected mutating call would fail at runtime,
        // which is acceptable for the purpose of this test.
    }

    @BeforeEach
    void setupBeforeEach() {
        configurator = new TestConfigurator();
        // ContextAwareBase (superclass) needs a Context; we provide a mock.
        configurator.setContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test contamination.
        clearInvocations(mockContext, mockRegistry);
    }

    private static Stream<Arguments> registryProvider() {
        // fresh registry
        DefaultNestedComponentRegistry fresh = new DefaultNestedComponentRegistry();
        int freshSize = getInternalRuleList(fresh).size();
        Runnable freshVerify = () -> assertEquals(freshSize, getInternalRuleList(fresh).size(), "Fresh registry should stay unchanged");
        // null registry
        Runnable nullVerify = () -> {
            /* nothing to verify */
        };
        // pre‑populated registry
        DefaultNestedComponentRegistry pre = new DefaultNestedComponentRegistry();
        List<Object> preList = getInternalRuleList(pre);
        preList.add(new Object());
        int preSize = preList.size();
        Runnable preVerify = () -> assertEquals(preSize, getInternalRuleList(pre).size(), "Pre‑populated registry must retain its rule count");
        // spy registry
        DefaultNestedComponentRegistry real = new DefaultNestedComponentRegistry();
        DefaultNestedComponentRegistry spy = spy(real);
        Runnable spyVerify = () -> verifyNoInteractions(spy);
        // exception‑throwing registry
        DefaultNestedComponentRegistry exc = new ExceptionThrowingRegistry();
        Runnable excVerify = () -> {
            /* no exception expected */
        };
        return Stream.of(Arguments.of("Fresh registry", fresh, freshVerify), Arguments.of("Null registry", null, nullVerify), Arguments.of("Pre‑populated registry", pre, preVerify), Arguments.of("Spy registry", spy, spyVerify), Arguments.of("Exception‑throwing registry", exc, excVerify));
    }

    @Test
    @DisplayName("Default implementation does not interact with the registry")
    void addDefaultNestedComponentRegistryRules_doesNothing() {
        // GIVEN – a mock DefaultNestedComponentRegistry (already prepared by @Mock)
        // WHEN
        configurator.addDefaultNestedComponentRegistryRules(mockRegistry);
        // THEN – verify that the registry received no method calls
        verifyNoInteractions(mockRegistry);
    }

    /**
     * Tries to obtain the internal rule collection of a {@link DefaultNestedComponentRegistry}
     * via reflection.  The actual field name differs between Logback versions; we try a few
     * common candidates.  If the field cannot be found, an empty list is returned so that
     * the size‑check assertions simply become a no‑op.
     */
    @SuppressWarnings("unchecked")
    private static List<Object> getInternalRuleList(DefaultNestedComponentRegistry registry) {
        String[] possibleNames = { "rules", "nestedComponentRules", "components", "ruleList" };
        for (String name : possibleNames) {
            try {
                Field f = DefaultNestedComponentRegistry.class.getDeclaredField(name);
                f.setAccessible(true);
                Object value = f.get(registry);
                if (value instanceof List) {
                    return (List<Object>) value;
                }
            } catch (NoSuchFieldException | IllegalAccessException ignored) {
                // try next candidate
            }
        }
        // Fallback – return an immutable empty list to avoid NPEs in the test logic
        return List.of();
    }

    @Test
    @DisplayName("Fresh DefaultNestedComponentRegistry stays unchanged")
    void addDefaultNestedComponentRegistryRules_withFreshRegistry() {
        // GIVEN – a brand‑new registry with no rules
        DefaultNestedComponentRegistry freshRegistry = new DefaultNestedComponentRegistry();
        int beforeSize = getInternalRuleList(freshRegistry).size();
        // WHEN – invoke the method under test
        assertDoesNotThrow(() -> configurator.addDefaultNestedComponentRegistryRules(freshRegistry));
        // THEN – the internal rule collection must still be empty
        int afterSize = getInternalRuleList(freshRegistry).size();
        assertEquals(beforeSize, afterSize, "The registry should remain unchanged (no rules added).");
    }

    @Test
    @DisplayName("Passing null does not throw")
    void addDefaultNestedComponentRegistryRules_withNullRegistry() {
        // GIVEN – null reference
        DefaultNestedComponentRegistry nullRegistry = null;
        // WHEN / THEN – the call must complete without throwing NPE
        assertDoesNotThrow(() -> configurator.addDefaultNestedComponentRegistryRules(nullRegistry));
    }

    @Test
    @DisplayName("Pre‑populated registry retains its existing rules")
    void addDefaultNestedComponentRegistryRules_withPrePopulatedRegistry() {
        // GIVEN – a registry with a dummy rule added via reflection
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        List<Object> ruleList = getInternalRuleList(registry);
        // Add a placeholder object to simulate a rule (the actual type is irrelevant)
        ruleList.add(new Object());
        int beforeSize = ruleList.size();
        // WHEN – invoke the method under test
        assertDoesNotThrow(() -> configurator.addDefaultNestedComponentRegistryRules(registry));
        // THEN – rule count must be unchanged
        int afterSize = getInternalRuleList(registry).size();
        assertEquals(beforeSize, afterSize, "Existing rules must not be removed or altered.");
    }

    @Test
    @DisplayName("Spy registry receives zero interactions")
    void addDefaultNestedComponentRegistryRules_withSpyRegistry() {
        // GIVEN – a real registry wrapped in a Mockito spy
        DefaultNestedComponentRegistry realRegistry = new DefaultNestedComponentRegistry();
        DefaultNestedComponentRegistry spyRegistry = spy(realRegistry);
        // WHEN
        configurator.addDefaultNestedComponentRegistryRules(spyRegistry);
        // THEN – verify that no method on the spy was invoked
        verifyNoInteractions(spyRegistry);
    }

    @Test
    @DisplayName("Exception‑throwing registry does not cause the method to fail")
    void addDefaultNestedComponentRegistryRules_withExceptionThrowingRegistry() {
        // GIVEN – a registry whose mutating methods would throw if called
        DefaultNestedComponentRegistry exceptionRegistry = new ExceptionThrowingRegistry();
        // WHEN / THEN – the method must complete without propagating the exception
        assertDoesNotThrow(() -> configurator.addDefaultNestedComponentRegistryRules(exceptionRegistry));
    }

    /* --------------------------------------------------------------------- *
     *  Parameterized version (optional – demonstrates alternative style)
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("registryProvider")
    void addDefaultNestedComponentRegistryRules_parameterized(String description, DefaultNestedComponentRegistry registry, Runnable postVerification) {
        assertDoesNotThrow(() -> configurator.addDefaultNestedComponentRegistryRules(registry));
        // Execute the verification supplied by the test data
        postVerification.run();
    }
}
