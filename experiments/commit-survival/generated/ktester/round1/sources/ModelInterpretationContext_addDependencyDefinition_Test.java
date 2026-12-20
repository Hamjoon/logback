package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_addDependencyDefinition_Test {

    @Mock
    Context // mock Context – no real behaviour required
    mockContext;

    @Mock
    Model // mock Model used to build a DependencyDefinition
    mockDepender;

    // instance under test
    ModelInterpretationContext mic;

    @Mock
    Model // mock Model used to build DependencyDefinition objects
    mockModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh MIC for each test case
        mic = new ModelInterpretationContext(mockContext);
    }

    @Test
    void addDependencyDefinition_shouldStoreDefinitionInList() {
        // GIVEN
        String dependee = "someDependee";
        DependencyDefinition dd = new DependencyDefinition(mockDepender, dependee);
        // WHEN
        mic.addDependencyDefinition(dd);
        // THEN
        List<DependencyDefinition> defs = mic.getDependencyDefinitions();
        assertNotNull(defs, "The dependency definition list must not be null");
        assertEquals(1, defs.size(), "Exactly one definition should have been added");
        assertSame(dd, defs.get(0), "The stored definition should be the same instance that was added");
    }

    @Test
    void addDependencyDefinition_multipleCalls_accumulateDefinitions() {
        // GIVEN
        DependencyDefinition dd1 = new DependencyDefinition(mockDepender, "first");
        DependencyDefinition dd2 = new DependencyDefinition(mockDepender, "second");
        DependencyDefinition dd3 = new DependencyDefinition(mockDepender, "third");
        // WHEN
        mic.addDependencyDefinition(dd1);
        mic.addDependencyDefinition(dd2);
        mic.addDependencyDefinition(dd3);
        // THEN
        List<DependencyDefinition> defs = mic.getDependencyDefinitions();
        assertEquals(3, defs.size(), "Three definitions should be present after three additions");
        assertTrue(defs.contains(dd1), "List should contain the first definition");
        assertTrue(defs.contains(dd2), "List should contain the second definition");
        assertTrue(defs.contains(dd3), "List should contain the third definition");
    }

    @Test
    void addDependencyDefinition_nullArgument_shouldAllowNullEntry() {
        // GIVEN
        DependencyDefinition nullDef = null;
        // WHEN
        mic.addDependencyDefinition(nullDef);
        // THEN
        List<DependencyDefinition> defs = mic.getDependencyDefinitions();
        assertEquals(1, defs.size(), "List should contain one element even if it is null");
        assertNull(defs.get(0), "The stored element should be null");
    }

    @Test
    void addDependencyDefinition_duplicateContent_createsSeparateEntries() {
        // GIVEN: two distinct objects with identical content
        DependencyDefinition dd1 = new DependencyDefinition(mockModel, "dup");
        DependencyDefinition dd2 = new DependencyDefinition(mockModel, "dup");
        // WHEN
        mic.addDependencyDefinition(dd1);
        mic.addDependencyDefinition(dd2);
        // THEN
        List<DependencyDefinition> defs = mic.getDependencyDefinitions();
        assertEquals(2, defs.size(), "Both definitions should be stored");
        assertEquals(dd1, defs.get(0), "First entry should equal the first object");
        assertEquals(dd2, defs.get(1), "Second entry should equal the second object");
        assertNotSame(dd1, dd2, "The two stored objects must be different instances");
    }

    @Test
    void addDependencyDefinition_sameReference_twice_storesTwoReferences() {
        // GIVEN: the exact same object reference added twice
        DependencyDefinition shared = new DependencyDefinition(mockModel, "shared");
        // WHEN
        mic.addDependencyDefinition(shared);
        mic.addDependencyDefinition(shared);
        // THEN
        List<DependencyDefinition> defs = mic.getDependencyDefinitions();
        assertEquals(2, defs.size(), "Two entries should be present");
        assertSame(shared, defs.get(0), "First entry should be the shared instance");
        assertSame(shared, defs.get(1), "Second entry should also be the shared instance");
    }

    @Test
    void addDependencyDefinition_largeNumberOfDefinitions_noException() {
        // GIVEN: generate 1,000 definitions
        final int COUNT = 1000;
        List<DependencyDefinition> generated = new ArrayList<>(COUNT);
        for (int i = 0; i < COUNT; i++) {
            generated.add(new DependencyDefinition(mockModel, "id" + i));
        }
        // WHEN: add them all
        generated.forEach(mic::addDependencyDefinition);
        // THEN
        List<DependencyDefinition> defs = mic.getDependencyDefinitions();
        assertEquals(COUNT, defs.size(), "The internal list should contain exactly 1000 entries");
        // Spot‑check a few positions to ensure ordering is preserved
        assertEquals(generated.get(0), defs.get(0), "First element should match the first generated definition");
        assertEquals(generated.get(COUNT - 1), defs.get(COUNT - 1), "Last element should match the last generated definition");
    }

    @Test
    void addDependencyDefinition_getterReturnsLiveList_mutatingItAffectsState() {
        // GIVEN: add an initial definition
        DependencyDefinition first = new DependencyDefinition(mockModel, "first");
        mic.addDependencyDefinition(first);
        // WHEN: obtain the list via the getter and mutate it
        List<DependencyDefinition> liveList = mic.getDependencyDefinitions();
        DependencyDefinition second = new DependencyDefinition(mockModel, "second");
        // mutating the returned list
        liveList.add(second);
        // THEN: the internal state of MIC must reflect the mutation
        List<DependencyDefinition> defs = mic.getDependencyDefinitions();
        assertEquals(2, defs.size(), "Internal list size should reflect the added element");
        assertSame(second, defs.get(1), "The second element should be the one added via the getter list");
    }

    @Test
    void addDependencyDefinition_internalListIsNull_throwsNullPointerException() throws Exception {
        // GIVEN: force the private field 'dependencyDefinitionList' to null via reflection
        Field listField = ModelInterpretationContext.class.getDeclaredField("dependencyDefinitionList");
        listField.setAccessible(true);
        listField.set(mic, null);
        DependencyDefinition dd = new DependencyDefinition(mockModel, "nonNull");
        // WHEN / THEN: NPE is expected because the method tries to call .add on a null list
        assertThrows(NullPointerException.class, () -> mic.addDependencyDefinition(dd), "Adding a definition when the internal list is null should throw NPE");
    }

    @Test
    void addDependencyDefinition_internalListUnmodifiable_throwsUnsupportedOperationException() throws Exception {
        // GIVEN: replace the internal list with an unmodifiable wrapper
        Field listField = ModelInterpretationContext.class.getDeclaredField("dependencyDefinitionList");
        listField.setAccessible(true);
        List<DependencyDefinition> unmodifiable = Collections.unmodifiableList(new ArrayList<>());
        listField.set(mic, unmodifiable);
        DependencyDefinition dd = new DependencyDefinition(mockModel, "any");
        // WHEN / THEN: UnsupportedOperationException is expected
        assertThrows(UnsupportedOperationException.class, () -> mic.addDependencyDefinition(dd), "Adding a definition to an unmodifiable internal list should throw UnsupportedOperationException");
    }
}
