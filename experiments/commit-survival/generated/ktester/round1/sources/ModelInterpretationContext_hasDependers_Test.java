package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.List;
import java.util.stream.Stream;
// <-- added import for Model
import ch.qos.logback.core.model.Model;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_hasDependers_Test {

    private ModelInterpretationContext mic;

    private Context mockContext;

    @BeforeEach
    void setupBeforeEach() {
        // Create a mock Context – the real Context is not needed for hasDependers()
        mockContext = mock(Context.class);
        mic = new ModelInterpretationContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC (not strictly necessary)
        mic = null;
        mockContext = null;
    }

    private static Stream<Arguments> nullOrBlankProvider() {
        return Stream.of(Arguments.of((String) null), Arguments.of(""), Arguments.of("   "));
    }

    @Test
    void hasDependers_returnsTrue_whenDependeeIsPresent() {
        // given – a matching DependencyDefinition
        Model dependentMock = mock(Model.class);
        // Constructor order: (Model dependent, String dependee)
        DependencyDefinition dd = new DependencyDefinition(dependentMock, "serviceA");
        mic.addDependencyDefinition(dd);
        // when
        boolean result = mic.hasDependers("serviceA");
        // then
        assertTrue(result, "hasDependers should return true when the dependee name is present");
    }

    @Test
    void hasDependers_returnsFalse_whenDependeeIsAbsent() {
        // given – a different dependee in the list
        Model dependentMock = mock(Model.class);
        DependencyDefinition dd = new DependencyDefinition(dependentMock, "serviceA");
        mic.addDependencyDefinition(dd);
        // when
        boolean result = mic.hasDependers("serviceB");
        // then
        assertFalse(result, "hasDependers should return false when the dependee name is not present");
    }

    @Test
    void hasDependers_returnsFalse_forNullOrBlankNames() {
        // given – no dependency definitions added
        // when / then
        assertFalse(mic.hasDependers(null), "hasDependers should return false for null input");
        assertFalse(mic.hasDependers(""), "hasDependers should return false for empty string");
        assertFalse(mic.hasDependers("   "), "hasDependers should return false for whitespace‑only string");
    }

    @Test
    void hasDependers_returnsFalse_whenNameHasSurroundingSpaces() {
        // given – exact name without spaces in the list
        Model dependentMock = mock(Model.class);
        DependencyDefinition dd = new DependencyDefinition(dependentMock, "serviceA");
        mic.addDependencyDefinition(dd);
        // when – caller supplies the name with leading/trailing spaces
        boolean result = mic.hasDependers(" serviceA ");
        // then
        assertFalse(result, "hasDependers performs a strict equals check; surrounding spaces must cause a mismatch");
    }

    /* -------------------------------------------------------------
     *  NPE scenarios
     * ------------------------------------------------------------- */
    @Test
    void hasDependers_throwsNPE_whenDependencyDefinitionHasNullDependee() {
        // given – a DependencyDefinition whose 'dependee' field is null
        Model dependentMock = mock(Model.class);
        DependencyDefinition dd = new DependencyDefinition(dependentMock, null);
        mic.addDependencyDefinition(dd);
        // when / then
        assertThrows(NullPointerException.class, () -> mic.hasDependers("anyName"), "Calling hasDependers should throw NPE when a stored DependencyDefinition has a null dependee");
    }

    @Test
    void hasDependers_throwsNPE_whenDependencyDefinitionListContainsNullElement() {
        // given – a null element inserted directly into the internal list
        List<DependencyDefinition> list = mic.getDependencyDefinitions();
        // bypasses addDependencyDefinition validation
        list.add(null);
        // when / then
        assertThrows(NullPointerException.class, () -> mic.hasDependers("serviceX"), "Iterating over a null element in dependencyDefinitionList must cause NPE");
    }

    @Test
    void hasDependers_throwsNPE_whenDependencyDefinitionListIsNull() throws Exception {
        // given – use reflection to set the internal list to null
        Field listField = ModelInterpretationContext.class.getDeclaredField("dependencyDefinitionList");
        listField.setAccessible(true);
        listField.set(mic, null);
        // when / then
        assertThrows(NullPointerException.class, () -> mic.hasDependers("serviceY"), "If dependencyDefinitionList itself is null, hasDependers should throw NPE");
    }
}
