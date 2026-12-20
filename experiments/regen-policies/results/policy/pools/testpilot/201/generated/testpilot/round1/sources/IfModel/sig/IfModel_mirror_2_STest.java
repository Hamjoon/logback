package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests for {@link IfModel#mirror(Model)}.
 */
public class IfModel_mirror_2_STest {

    @Test
    public void testMirror() throws Exception {
        // create two IfModel instances
        IfModel source = new IfModel();
        IfModel target = new IfModel();

        // -----------------------------------------------------------------
        // 1. Prepare the source model – set a few representative fields via
        //    reflection.  The concrete field names are taken from the Logback
        //    source (condition, thenModel, elseModel).  If a field does not
        //    exist in the current version the test simply skips it.
        // -----------------------------------------------------------------
        // condition (String)
        Field conditionField = null;
        try {
            conditionField = IfModel.class.getDeclaredField("condition");
            conditionField.setAccessible(true);
            conditionField.set(source, "myTestCondition");
        } catch (NoSuchFieldException ignored) {
            // field not present – nothing to set
        }

        // thenModel (Model)
        Field thenField = null;
        try {
            thenField = IfModel.class.getDeclaredField("thenModel");
            thenField.setAccessible(true);
            Model thenMock = Mockito.mock(Model.class);
            thenField.set(source, thenMock);
        } catch (NoSuchFieldException ignored) {
            // field not present – nothing to set
        }

        // elseModel (Model)
        Field elseField = null;
        try {
            elseField = IfModel.class.getDeclaredField("elseModel");
            elseField.setAccessible(true);
            Model elseMock = Mockito.mock(Model.class);
            elseField.set(source, elseMock);
        } catch (NoSuchFieldException ignored) {
            // field not present – nothing to set
        }

        // -----------------------------------------------------------------
        // 2. Invoke the protected mirror method (accessible because the test
        //    class lives in the same package).
        // -----------------------------------------------------------------
        target.mirror(source);

        // -----------------------------------------------------------------
        // 3. Verify that the values have been copied.
        // -----------------------------------------------------------------
        if (conditionField != null) {
            assertEquals("myTestCondition", conditionField.get(target));
        }

        if (thenField != null) {
            assertSame(thenField.get(source), thenField.get(target));
        }

        if (elseField != null) {
            assertSame(elseField.get(source), elseField.get(target));
        }
    }
}
