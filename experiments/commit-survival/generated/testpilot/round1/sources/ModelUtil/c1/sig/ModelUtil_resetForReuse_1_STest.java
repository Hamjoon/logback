package ch.qos.logback.core.model;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.ModelUtil;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import static org.junit.Assert.*;

public class ModelUtil_resetForReuse_1_STest {

    @Test
    public void testResetForReuse() throws Exception {
        // ------------------------------------------------------------
        // Prepare a Model instance with a non‑trivial internal state
        // ------------------------------------------------------------
        Model model = new Model();               // the object under test
        Model parent = new Model();               // a dummy parent
        Model child = new Model();                // a dummy child

        // set private field 'parent'  (Model parent)
        Field parentField = Model.class.getDeclaredField("parent");
        parentField.setAccessible(true);
        parentField.set(model, parent);

        // set private field 'children' (List<Model> children)
        Field childrenField = Model.class.getDeclaredField("children");
        childrenField.setAccessible(true);
        List<Model> children = new ArrayList<>(Collections.singletonList(child));
        childrenField.set(model, children);

        // set private field 'context' (Context context)
        Context mockContext = org.mockito.Mockito.mock(Context.class);
        Field contextField = Model.class.getDeclaredField("context");
        contextField.setAccessible(true);
        contextField.set(model, mockContext);

        // ------------------------------------------------------------
        // Invoke the method under test
        // ------------------------------------------------------------
        ModelUtil.resetForReuse(model);

        // ------------------------------------------------------------
        // Verify that the internal state has been cleared
        // ------------------------------------------------------------
        // parent must be cleared
        assertNull("Parent should be null after resetForReuse", parentField.get(model));

        // children list must be cleared (not null and empty)
        Object childrenObj = childrenField.get(model);
        assertNotNull("Children collection should not be null after resetForReuse", childrenObj);
        assertTrue("Children collection should be empty after resetForReuse",
                ((List<?>) childrenObj).isEmpty());

        // context must be cleared
        assertNull("Context should be null after resetForReuse", contextField.get(model));
    }
}
