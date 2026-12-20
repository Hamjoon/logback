package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class PropertySetter_addBasicProperty_6_SBTest {

    /**
     * Verify that {@code PropertySetter#addBasicProperty(String,String)} correctly
     * finds an adder method, converts the supplied string value and invokes the
     * method on the target object. The test also ensures that no error is
     * reported when the operation succeeds.
     */
    @Test
    public void testAddBasicProperty() {
        // ----- arrange -------------------------------------------------------
        // a simple bean with an "addItem(String)" adder method
        class TestBean {
            private final List<String> items = new ArrayList<>();

            public void addItem(String s) {
                items.add(s);
            }

            public List<String> getItems() {
                return items;
            }
        }

        TestBean bean = new TestBean();

        // mock a ContextAwareBase to capture any error messages
        ContextAwareBase mockContext = mock(ContextAwareBase.class);

        // PropertySetter that will operate on the bean.
        // The constructor in this version expects a BeanDescriptionCache,
        // so we create one and then set the context separately.
        BeanDescriptionCache cache = new BeanDescriptionCache();
        PropertySetter setter = new PropertySetter(bean, cache);
        setter.setContext(mockContext);

        // ----- act -----------------------------------------------------------
        // invoke the method under test
        setter.addBasicProperty("item", "firstValue");

        // ----- assert --------------------------------------------------------
        // the bean's adder should have been called and the value stored
        List<String> stored = bean.getItems();
        assertEquals("Exactly one value should have been added", 1, stored.size());
        assertEquals("The stored value should match the supplied string",
                "firstValue", stored.get(0));

        // no error should have been reported to the context
        verify(mockContext, never()).addError(anyString());
        verify(mockContext, never()).addError(anyString(), any(Throwable.class));
    }
}
