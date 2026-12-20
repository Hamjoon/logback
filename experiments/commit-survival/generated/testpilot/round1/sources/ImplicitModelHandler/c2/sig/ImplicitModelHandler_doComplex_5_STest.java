package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ImplicitModelDataForComplexProperty;
import ch.qos.logback.core.joran.spi.NoAutoStartUtil;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.ComponentModel;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ImplicitModelHandler_doComplex_5_STest {

    /**
     * Simple bean used by the test.  It has a single writable property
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
    public void testDoComplex() {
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

        // c) a mock of the action data that supplies the class name and the
        //    attribute map for the complex property.
        ImplicitModelDataForComplexProperty actionData = Mockito.mock(ImplicitModelDataForComplexProperty.class);
        Map<String, String> attributes = new HashMap<>();
        attributes.put("value", "hello‑world");
        Mockito.when(actionData.getClassName()).thenReturn(TestBean.class.getName());
        Mockito.when(actionData.getAttributes()).thenReturn(attributes);

        // -----------------------------------------------------------------
        // 2. Invoke the method under test
        // -----------------------------------------------------------------
        ImplicitModelHandler handler = new ImplicitModelHandler();
        handler.doComplex(mic, parentComponent, actionData);

        // -----------------------------------------------------------------
        // 3. Verify the side‑effects
        // -----------------------------------------------------------------
        // The parent component must now contain an implicit model.
        ImplicitModel implicit = parentComponent.getImplicitModel();
        assertNotNull("Implicit model should have been added to the parent component", implicit);

        // The implicit model wraps a child component model.
        ComponentModel childComponent = implicit.getComponentModel();
        assertNotNull("Child component model should be present inside the implicit model", childComponent);

        // The child component model must hold an instance of TestBean.
        Object bean = childComponent.getObject();
        assertNotNull("The child component's object should have been instantiated", bean);
        assertTrue("The instantiated object should be of type TestBean", bean instanceof TestBean);

        // The property setter must have applied the attribute map.
        TestBean testBean = (TestBean) bean;
        assertEquals("The 'value' property should have been set by PropertySetter",
                "hello‑world", testBean.getValue());
    }
}
