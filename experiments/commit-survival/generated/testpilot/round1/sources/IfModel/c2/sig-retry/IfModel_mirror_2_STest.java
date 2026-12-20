package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

/**
 * Tests the protected {@code mirror(Model)} method of {@link IfModel}.
 * The test creates two {@code IfModel} instances, populates the source
 * with private state via reflection, invokes {@code mirror} on the target,
 * and then verifies that the internal state has been copied correctly.
 */
public class IfModel_mirror_2_STest {

    @Test
    public void testMirror() throws Exception {
        // Create source and target IfModel instances
        IfModel source = new IfModel();
        IfModel target = new IfModel();

        // ---- Populate source's private fields via reflection ----
        // 1. condition (String)
        Field conditionField = IfModel.class.getDeclaredField("condition");
        conditionField.setAccessible(true);
        conditionField.set(source, "myCondition");

        // 2. thenModel (Model)
        Model thenMock = Mockito.mock(Model.class);
        Field thenField = IfModel.class.getDeclaredField("thenModel");
        thenField.setAccessible(true);
        thenField.set(source, thenMock);

        // 3. elseModel (Model)
        Model elseMock = Mockito.mock(Model.class);
        Field elseField = IfModel.class.getDeclaredField("elseModel");
        elseField.setAccessible(true);
        elseField.set(source, elseMock);

        // ---- Invoke the protected mirror method on the target ----
        Method mirrorMethod = IfModel.class.getDeclaredMethod("mirror", Model.class);
        mirrorMethod.setAccessible(true);
        mirrorMethod.invoke(target, source);

        // ---- Verify that the target now contains the same state as the source ----
        assertEquals("Condition should be copied", "myCondition", conditionField.get(target));
        assertSame("thenModel should be copied", thenMock, thenField.get(target));
        assertSame("elseModel should be copied", elseMock, elseField.get(target));
    }
}
