package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import org.mockito.Mockito;

/**
 * Tests the protected {@code isSupportedModelType(Model)} method of
 * {@link RefContainerDependencyAnalyser}.
 *
 * The method is expected to return {@code true} only for model instances that
 * represent a ref‑container (i.e. {@code ch.qos.logback.core.model.RefContainerModel}).
 * For any other {@link Model} implementation it should return {@code false}.
 */
public class RefContainerDependencyAnalyser_isSupportedModelType_1_STest {

    @Test
    public void testIsSupportedModelType() throws Exception {
        // Create a concrete instance of the analyser (the class is not abstract in the current Logback version)
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser();

        // Obtain the protected method via reflection and make it accessible
        Method isSupportedMethod = RefContainerDependencyAnalyser.class
                .getDeclaredMethod("isSupportedModelType", Model.class);
        isSupportedMethod.setAccessible(true);

        // --------------------------------------------------------------------
        // 1. Pass a generic Model mock – the method should return false
        // --------------------------------------------------------------------
        Model genericModel = Mockito.mock(Model.class);
        boolean resultForGeneric = (Boolean) isSupportedMethod.invoke(analyser, genericModel);
        assertFalse("isSupportedModelType should return false for a generic Model", resultForGeneric);

        // --------------------------------------------------------------------
        // 2. Pass a RefContainerModel mock – the method should return true
        // --------------------------------------------------------------------
        // Load the concrete RefContainerModel class (it exists in Logback core)
        Class<?> refContainerModelClass = Class.forName("ch.qos.logback.core.model.RefContainerModel");
        // Create a mock that is assignable to RefContainerModel
        Model refContainerModel = (Model) Mockito.mock(refContainerModelClass);
        boolean resultForRefContainer = (Boolean) isSupportedMethod.invoke(analyser, refContainerModel);
        assertTrue("isSupportedModelType should return true for RefContainerModel instances", resultForRefContainer);
    }
}
