package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.xml.sax.Locator;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventInterpreter_setDocumentLocator_9_SBTest {

    @Test
    public void testSetDocumentLocator() throws Exception {
        // Arrange: mock the required collaborators
        Context mockContext = Mockito.mock(Context.class);
        RuleStore mockRuleStore = Mockito.mock(RuleStore.class);
        ElementPath mockElementPath = Mockito.mock(ElementPath.class);
        List<SaxEvent> emptyEventList = new ArrayList<>();

        // SaxEventInterpreter has a constructor that takes Context, RuleStore, ElementPath, List<SaxEvent>
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                mockContext,
                mockRuleStore,
                mockElementPath,
                emptyEventList
        );

        Locator mockLocator1 = Mockito.mock(Locator.class);
        Locator mockLocator2 = Mockito.mock(Locator.class);

        // Act: set the locator the first time
        interpreter.setDocumentLocator(mockLocator1);

        // Use reflection to read the private 'locator' field
        Field locatorField = SaxEventInterpreter.class.getDeclaredField("locator");
        locatorField.setAccessible(true);
        Object storedLocator1 = locatorField.get(interpreter);

        // Assert: the stored locator should be the one we set
        assertSame("Locator should be stored after first call", mockLocator1, storedLocator1);

        // Act: set a different locator
        interpreter.setDocumentLocator(mockLocator2);
        Object storedLocator2 = locatorField.get(interpreter);

        // Assert: the stored locator should now be the new instance
        assertSame("Locator should be replaced after second call", mockLocator2, storedLocator2);
    }
}
