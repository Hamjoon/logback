package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import org.junit.Test;
import org.mockito.InOrder;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class DefaultProcessor_analyseDependencies_6_SBTest {

    @Test
    public void testAnalyseDependencies() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock context required by DefaultProcessor constructor
        Context mockContext = mock(Context.class);
        ModelInterpretationContext mockMic = mock(ModelInterpretationContext.class);

        // create the processor instance
        DefaultProcessor processor = new DefaultProcessor(mockContext, mockMic);

        // mock models
        Model root = mock(Model.class);
        Model child = mock(Model.class);

        // root has one sub‑model (child)
        when(root.getSubModels()).thenReturn(Collections.singletonList(child));
        // child has no sub‑models
        when(child.getSubModels()).thenReturn(Collections.emptyList());

        // both models are *not* skipped, except we will make the child skipped to test the guard
        when(root.isSkipped()).thenReturn(false);
        when(child.isSkipped()).thenReturn(true); // child should be ignored by the analyser

        // mock analyser and its supplier
        ModelHandlerBase analyser = mock(ModelHandlerBase.class);
        Supplier<ModelHandlerBase> supplier = () -> analyser;

        // inject a map that maps the concrete mock class to the supplier
        // both mocks share the same runtime class (the Mockito proxy class)
        Class<? extends Model> mockModelClass = root.getClass();
        Map<Class<? extends Model>, Supplier<ModelHandlerBase>> map = new HashMap<>();
        map.put(mockModelClass, supplier);

        // reflectively set the private field modelClassToDependencyAnalyserMap
        Field mapField = DefaultProcessor.class.getDeclaredField("modelClassToDependencyAnalyserMap");
        mapField.setAccessible(true);
        mapField.set(processor, map);

        // ----- act -----------------------------------------------------------
        // invoke the protected method analyseDependencies(Model)
        Method analyseMethod = DefaultProcessor.class.getDeclaredMethod("analyseDependencies", Model.class);
        analyseMethod.setAccessible(true);
        analyseMethod.invoke(processor, root);

        // ----- assert --------------------------------------------------------
        // verify order of calls on the analyser for the root model only
        InOrder inOrder = inOrder(analyser);
        // handle should be called before any recursion
        inOrder.verify(analyser).handle(mockMic, root);
        // because child is skipped, no handle/postHandle for child
        // postHandle should be called after recursion finishes
        inOrder.verify(analyser).postHandle(mockMic, root);
        // no further interactions
        verifyNoMoreInteractions(analyser);
    }
}
