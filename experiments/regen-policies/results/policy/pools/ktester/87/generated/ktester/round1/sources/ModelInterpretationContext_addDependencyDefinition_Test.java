package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.mock;
import ch.qos.logback.core.model.Model;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_addDependencyDefinition_Test {

    /**
     * The class under test.
     */
    private ModelInterpretationContext mic;

    /**
     * Mocked Logback context – it is not used directly by the method under test,
     *  but the {@link ModelInterpretationContext} constructor requires it.
     */
    @Mock
    private Context mockContext;

    /**
     * Container for a single test scenario.
     */
    private static class AddDepDefScenario {

        final String description;

        // array allows 1 or 2 elements
        final DependencyDefinition[] toAdd;

        final int expectedSize;

        // may contain nulls
        final Object[] expectedElements;

        AddDepDefScenario(String description, DependencyDefinition[] toAdd, int expectedSize, Object[] expectedElements) {
            this.description = description;
            this.toAdd = toAdd;
            this.expectedSize = expectedSize;
            this.expectedElements = expectedElements;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh MIC for each test method.
        mic = new ModelInterpretationContext(mockContext);
    }

    /**
     * Supplies the different scenarios required by the JSON specification.
     */
    private static Stream<AddDepDefScenario> addDepDefScenarios() {
        // shared mock for simplicity
        Model mockModel = mock(Model.class);
        // 1. single non‑null definition
        DependencyDefinition ddSingle = new DependencyDefinition(mockModel, "dep1");
        AddDepDefScenario s1 = new AddDepDefScenario("single non‑null DependencyDefinition", new DependencyDefinition[] { ddSingle }, 1, new Object[] { ddSingle });
        // 2. null entry
        AddDepDefScenario s2 = new AddDepDefScenario("null DependencyDefinition should be accepted", new DependencyDefinition[] { null }, 1, new Object[] { null });
        // 3. two distinct definitions, order preserved
        DependencyDefinition ddFirst = new DependencyDefinition(mockModel, "first");
        DependencyDefinition ddSecond = new DependencyDefinition(mockModel, "second");
        AddDepDefScenario s3 = new AddDepDefScenario("two distinct definitions – order must be preserved", new DependencyDefinition[] { ddFirst, ddSecond }, 2, new Object[] { ddFirst, ddSecond });
        // 4. duplicate‑by‑content definitions (different instances)
        DependencyDefinition dup1 = new DependencyDefinition(mockModel, "duplicate");
        DependencyDefinition dup2 = new DependencyDefinition(mockModel, "duplicate");
        AddDepDefScenario s4 = new AddDepDefScenario("duplicate content – both instances must be stored", new DependencyDefinition[] { dup1, dup2 }, 2, new Object[] { dup1, dup2 });
        return Stream.of(s1, s2, s3, s4);
    }

    @Test
    void addDependencyDefinition_shouldStoreDefinition() {
        // GIVEN – a fresh MIC and a simple DependencyDefinition
        Model mockModel = mock(Model.class);
        String dependee = "someDependee";
        DependencyDefinition dd = new DependencyDefinition(mockModel, dependee);
        // WHEN – the definition is added
        mic.addDependencyDefinition(dd);
        // THEN – the internal list contains exactly that definition
        List<DependencyDefinition> defs = mic.getDependencyDefinitions();
        assertNotNull(defs, "Dependency definition list must not be null");
        assertEquals(1, defs.size(), "Exactly one definition should be stored");
        assertSame(dd, defs.get(0), "Stored definition should be the same instance that was added");
    }

    @Test
    void addDependencyDefinition_multipleCalls_accumulateInOrder() {
        // GIVEN – two distinct definitions
        Model mockModel1 = mock(Model.class);
        Model mockModel2 = mock(Model.class);
        DependencyDefinition dd1 = new DependencyDefinition(mockModel1, "first");
        DependencyDefinition dd2 = new DependencyDefinition(mockModel2, "second");
        // WHEN – both are added sequentially
        mic.addDependencyDefinition(dd1);
        mic.addDependencyDefinition(dd2);
        // THEN – the list contains both definitions in the order they were added
        List<DependencyDefinition> defs = mic.getDependencyDefinitions();
        assertEquals(2, defs.size(), "Two definitions should be stored");
        assertSame(dd1, defs.get(0), "First definition should be at index 0");
        assertSame(dd2, defs.get(1), "Second definition should be at index 1");
    }

    @Test
    void addDependencyDefinition_whenListInitiallyEmpty_isEmptyBeforeAdd() {
        // GIVEN – a fresh MIC
        // WHEN – we query the list before any addition
        List<DependencyDefinition> before = mic.getDependencyDefinitions();
        // THEN – it should be empty but not null
        assertNotNull(before, "List should never be null");
        assertTrue(before.isEmpty(), "List must be empty before any add");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("addDepDefScenarios")
    void addDependencyDefinition_parameterised(AddDepDefScenario scenario) {
        // GIVEN – a fresh MIC (already provided by @BeforeEach)
        // WHEN – add each DependencyDefinition supplied by the scenario
        for (DependencyDefinition dd : scenario.toAdd) {
            mic.addDependencyDefinition(dd);
        }
        // THEN – verify size and exact contents (including possible nulls)
        List<DependencyDefinition> actual = mic.getDependencyDefinitions();
        assertEquals(scenario.expectedSize, actual.size(), "List size should match expected after adding definitions");
        for (int i = 0; i < scenario.expectedSize; i++) {
            Object expected = scenario.expectedElements[i];
            if (expected == null) {
                assertNull(actual.get(i), "Element at index " + i + " should be null");
            } else {
                assertSame(expected, actual.get(i), "Element at index " + i + " should be the exact instance added");
            }
        }
    }
}