package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ImplicitModelDataForComplexProperty;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.ComponentModel;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.ModelInterpretationContext;
import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class ImplicitModelHandler_doComplex_5_STest {

    /**
     * Simple bean used by the test. It has a single writable property
     * {@code value} that will be set via the {@link PropertySetter}
     * invoked inside {@link ImplicitModelHandler#doComplex}.
     */
    public static class TestBean {
        private String value;

        public void setValue(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }
    }

    @Test
    public void testDoComplex() throws Exception {
        // -----------------------------------------------------------------
        // 1. Set‑up the objects required by the method under test
        // -----------------------------------------------------------------
        // a) a (real) parent component model – this is the model that will
        //    receive the newly created implicit model.
        ComponentModel parentComponent = new ComponentModel();

        // b) a (real) ModelInterpretationContext – the constructor only needs a
        //    Context; a mock is sufficient because the test does not depend on
        //    any real logging behaviour.
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // c) a concrete instance of the action data that supplies the class name
        //    and the attribute map for the complex property.
        ImplicitModelDataForComplexProperty actionData = new ImplicitModelDataForComplexProperty();
        Map<String, String> attributes = new HashMap<>();
        attributes.put("value", "hello‑world");
        // The action data class provides public setters for the needed fields.
        actionData.setClassName(TestBean.class.getName());
        actionData.setAttributes(attributes);

        // -----------------------------------------------------------------
        // 2. Invoke the method under test
        // -----------------------------------------------------------------
        BeanDescriptionCache cache = new BeanDescriptionCache();
        ImplicitModelHandler handler = new ImplicitModelHandler(mockContext, cache);
        handler.doComplex(mic, parentComponent, actionData);

        // -----------------------------------------------------------------
        // 3. Verify the side‑effects
        // -----------------------------------------------------------------
        // The parent component should now contain a child component that wraps
        // an instance of TestBean.  The public API of ComponentModel does not
        // expose the implicit model directly, therefore we reach into the
        // internal state via reflection.
        Field childrenField = ComponentModel.class.getDeclaredField("children");
        childrenField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<ComponentModel> children = (List<ComponentModel>) childrenField.get(parentComponent);
        assertNotNull("Parent component should have a children list", children);
        assertEquals("Exactly one child component should have been added", 1, children.size());

        ComponentModel childComponent = children.get(0);

        // Retrieve the object stored inside the child component (again via reflection)
        Field objectField = ComponentModel.class.getDeclaredField("object");
        objectField.setAccessible(true);
        Object bean = objectField.get(childComponent);
        assertNotNull("The child component's object should have been instantiated", bean);
        assertTrue("The instantiated object should be of type TestBean", bean instanceof TestBean);

        // Verify that the PropertySetter applied the attribute map.
        TestBean testBean = (TestBean) bean;
        assertEquals("The 'value' property should have been set by PropertySetter",
                "hello‑world", testBean.getValue());
    }
}
