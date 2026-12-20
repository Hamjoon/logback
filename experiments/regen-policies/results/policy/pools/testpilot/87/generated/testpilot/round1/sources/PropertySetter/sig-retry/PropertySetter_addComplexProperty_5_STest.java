package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.util.PropertySetterException;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class PropertySetter_addComplexProperty_5_STest {

    // Simple bean used for the test
    public static class TestBean {
        private List<String> items = new ArrayList<>();

        public List<String> getItems() {
            return items;
        }

        public void setItems(List<String> items) {
            this.items = items;
        }
    }

    @Test
    public void testAddComplexProperty() throws PropertySetterException {
        // Arrange – create a bean and a PropertySetter for it
        TestBean bean = new TestBean();

        // In newer Logback versions the PropertySetter constructor expects a
        // BeanDescriptionCache instead of a Context.  We mock the cache here.
        BeanDescriptionCache mockCache = Mockito.mock(BeanDescriptionCache.class);
        PropertySetter setter = new PropertySetter(bean, mockCache);

        // Act – add a complex property (an element) to the collection property "items"
        setter.addComplexProperty("items", "first");

        // Assert – the element should have been added to the list
        assertEquals(1, bean.getItems().size());
        assertEquals("first", bean.getItems().get(0));

        // Act – add another element
        setter.addComplexProperty("items", "second");

        // Assert – both elements are present in insertion order
        assertEquals(2, bean.getItems().size());
        assertEquals("first", bean.getItems().get(0));
        assertEquals("second", bean.getItems().get(1));

        // Act & Assert – trying to add to a non‑existent property must raise an exception
        try {
            setter.addComplexProperty("nonExistent", "value");
            fail("Expected PropertySetterException for unknown property");
        } catch (PropertySetterException e) {
            // expected path – verify the message mentions the missing property name
            assertTrue(e.getMessage().contains("nonExistent"));
        }
    }
}
