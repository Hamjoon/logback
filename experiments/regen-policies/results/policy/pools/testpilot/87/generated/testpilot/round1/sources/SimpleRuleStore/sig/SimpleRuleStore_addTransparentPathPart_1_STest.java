package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class SimpleRuleStore_addTransparentPathPart_1_STest {

    @Test
    public void testAddTransparentPathPart() throws Exception {
        // Arrange – create a SimpleRuleStore with a mocked Context
        SimpleRuleStore store = new SimpleRuleStore();
        Context mockContext = Mockito.mock(Context.class);
        store.setContext(mockContext);

        // Access the private transparentPathParts list via reflection
        Field tpField = SimpleRuleStore.class.getDeclaredField("transparentPathParts");
        tpField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<String> transparentPathParts = (List<String>) tpField.get(store);

        int initialSize = transparentPathParts.size();

        // Act – add a valid transparent path part
        store.addTransparentPathPart("validPart");

        // Assert – the part is stored and the size increased by one
        assertThat(transparentPathParts, hasItem("validPart"));
        assertEquals(initialSize + 1, transparentPathParts.size());

        // Act – try to add an empty string (should be ignored)
        store.addTransparentPathPart("");
        // Act – try to add a null value (should be ignored)
        store.addTransparentPathPart(null);

        // Assert – size must remain unchanged after invalid inputs
        assertEquals(initialSize + 1, transparentPathParts.size());
    }
}
