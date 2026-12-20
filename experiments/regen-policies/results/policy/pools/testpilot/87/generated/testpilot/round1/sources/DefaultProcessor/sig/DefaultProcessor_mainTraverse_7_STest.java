package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class DefaultProcessor_mainTraverse_7_STest {

    @Test
    public void testMainTraverse() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock the Context required by DefaultProcessor
        Context mockContext = Mockito.mock(Context.class);

        // Create a DefaultProcessor instance and inject the mock context
        DefaultProcessor processor = new DefaultProcessor();
        processor.setContext(mockContext);

        // Build a small model tree:
        // root
        // ├─ childAccept (name = "accept")
        // │   └─ grandChildAccept (name = "accept")
        // └─ childReject (name = "reject")
        Model root = Mockito.mock(Model.class);
        Model childAccept = Mockito.mock(Model.class);
        Model childReject = Mockito.mock(Model.class);
        Model grandChildAccept = Mockito.mock(Model.class);

        // Define names for the filter logic
        Mockito.when(root.getModelName()).thenReturn("root");
        Mockito.when(childAccept.getModelName()).thenReturn("accept");
        Mockito.when(childReject.getModelName()).thenReturn("reject");
        Mockito.when(grandChildAccept.getModelName()).thenReturn("accept");

        // Wire the hierarchy
        List<Model> rootChildren = Arrays.asList(childAccept, childReject);
        List<Model> childAcceptChildren = Arrays.asList(grandChildAccept);
        Mockito.when(root.getChildren()).thenReturn(rootChildren);
        Mockito.when(childAccept.getChildren()).thenReturn(childAcceptChildren);
        Mockito.when(childReject.getChildren()).thenReturn(null);
        Mockito.when(grandChildAccept.getChildren()).thenReturn(null);

        // Define a ModelFilter that accepts only models whose name equals "accept"
        ModelFilter acceptOnlyFilter = model -> "accept".equals(model.getModelName());

        // ----- Act -----------------------------------------------------------
        // mainTraverse is protected; invoke it via reflection
        Method mainTraverseMethod = DefaultProcessor.class
                .getDeclaredMethod("mainTraverse", Model.class, ModelFilter.class);
        mainTraverseMethod.setAccessible(true);
        int processedCount = (Integer) mainTraverseMethod.invoke(processor, root, acceptOnlyFilter);

        // ----- Assert ---------------------------------------------------------
        // Expected: childAccept and grandChildAccept are accepted → count = 2
        assertEquals("The number of accepted models should be 2", 2, processedCount);
    }
}
