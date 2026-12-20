package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link Model#duplicate(Model)}.
 */
public class Model_duplicate_1_SBTest {

    @Test
    public void testDuplicate() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock the root model (original)
        Model original = Mockito.mock(Model.class);
        // Mock the copy that will be returned by makeNewInstance()
        Model copy = Mockito.mock(Model.class);
        // Mock a child model and its duplicate
        Model child = Mockito.mock(Model.class);
        Model childCopy = Mockito.mock(Model.class);

        // Prepare sub‑model lists
        List<Model> originalSubModels = new ArrayList<>();
        originalSubModels.add(child);
        List<Model> copySubModels = new ArrayList<>();
        List<Model> childCopySubModels = new ArrayList<>();

        // Use reflection to inject the subModels field (package‑private) into the mocks
        Field subModelsField = Model.class.getDeclaredField("subModels");
        subModelsField.setAccessible(true);
        subModelsField.set(original, originalSubModels);
        subModelsField.set(copy, copySubModels);
        subModelsField.set(child, Collections.emptyList());
        subModelsField.set(childCopy, childCopySubModels);

        // Stub makeNewInstance() to return the appropriate copies
        Mockito.when(original.makeNewInstance()).thenReturn(copy);
        Mockito.when(child.makeNewInstance()).thenReturn(childCopy);

        // Stub mirror() – we only need to verify that it is invoked
        Mockito.doNothing().when(copy).mirror(original);
        Mockito.doNothing().when(childCopy).mirror(child);

        // ----- Act -----------------------------------------------------------
        Model result = Model.duplicate(original);

        // ----- Assert ---------------------------------------------------------
        // The returned model should be the copy created by makeNewInstance()
        assertSame("duplicate should return the copy created by makeNewInstance()", copy, result);

        // The copy should contain exactly one sub‑model, which is the duplicate of the child
        assertEquals("copy should have one sub‑model", 1, copySubModels.size());
        assertSame("the sub‑model should be the duplicated child", childCopy, copySubModels.get(0));

        // Verify that mirror was called on both copy and childCopy
        Mockito.verify(copy, Mockito.times(1)).mirror(original);
        Mockito.verify(childCopy, Mockito.times(1)).mirror(child);

        // Verify that makeNewInstance was called exactly once on each original model
        Mockito.verify(original, Mockito.times(1)).makeNewInstance();
        Mockito.verify(child, Mockito.times(1)).makeNewInstance();
    }
}
