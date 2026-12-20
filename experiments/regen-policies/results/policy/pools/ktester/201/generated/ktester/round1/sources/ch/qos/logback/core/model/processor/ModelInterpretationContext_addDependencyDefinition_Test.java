package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mockito;

class ModelInterpretationContext_addDependencyDefinition_Test {

    private ModelInterpretationContext mic;

    private Model mockDepender;

    @BeforeEach
    void setupBeforeEach() {
        // Use a concrete Context implementation provided by Logback
        ContextBase context = new ContextBase();
        mic = new ModelInterpretationContext(context);
        // Create a Mockito mock for the Model interface – only identity is needed
        mockDepender = Mockito.mock(Model.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the instance to help GC; not strictly necessary
        mic = null;
        mockDepender = null;
    }

    @Test
    void addDependencyDefinition_shouldStoreDefinitionInList() {
        // given
        String dependee = "myDependee";
        DependencyDefinition dd = new DependencyDefinition(mockDepender, dependee);
        // when
        mic.addDependencyDefinition(dd);
        // then
        assertEquals(1, mic.getDependencyDefinitions().size(), "Dependency list should contain exactly one element after a single add");
        assertSame(dd, mic.getDependencyDefinitions().get(0), "The stored DependencyDefinition should be the same instance that was added");
    }

    @Test
    void addDependencyDefinition_multipleCalls_shouldAppendInOrder() {
        // given
        DependencyDefinition dd1 = new DependencyDefinition(mockDepender, "first");
        DependencyDefinition dd2 = new DependencyDefinition(mockDepender, "second");
        DependencyDefinition dd3 = new DependencyDefinition(mockDepender, "third");
        // when
        mic.addDependencyDefinition(dd1);
        mic.addDependencyDefinition(dd2);
        mic.addDependencyDefinition(dd3);
        // then
        assertEquals(3, mic.getDependencyDefinitions().size(), "Dependency list should contain three elements after three adds");
        assertSame(dd1, mic.getDependencyDefinitions().get(0));
        assertSame(dd2, mic.getDependencyDefinitions().get(1));
        assertSame(dd3, mic.getDependencyDefinitions().get(2));
    }

    @Test
    void addDependencyDefinition_nullArgument_shouldAllowNullEntry() {
        // This behavior is not explicitly documented, but the current implementation
        // simply adds the argument to the list, so a null should be accepted.
        // given
        DependencyDefinition nullDd = null;
        // when
        mic.addDependencyDefinition(nullDd);
        // then
        assertEquals(1, mic.getDependencyDefinitions().size(), "Dependency list should contain one element even if the added definition is null");
        assertNull(mic.getDependencyDefinitions().get(0), "The stored element should be null as it was added");
    }

    /**
     * Ensure that the method does not deduplicate entries; adding the same instance twice
     * results in two list elements that reference the identical object.
     */
    @Test
    void addDependencyDefinition_duplicateInstance_shouldStoreBothReferences() {
        // given
        DependencyDefinition duplicate = new DependencyDefinition(mockDepender, "duplicate");
        // when
        mic.addDependencyDefinition(duplicate);
        // add the same instance again
        mic.addDependencyDefinition(duplicate);
        // then
        assertEquals(2, mic.getDependencyDefinitions().size(), "Dependency list should contain two elements after adding the same instance twice");
        assertSame(duplicate, mic.getDependencyDefinitions().get(0), "First element should be the original instance");
        assertSame(duplicate, mic.getDependencyDefinitions().get(1), "Second element should be the same instance (no deduplication)");
    }
}
