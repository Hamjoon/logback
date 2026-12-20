package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.SaxEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link SaxEventInterpreter#getTagName(String, String)}.
 */
public class SaxEventInterpreter_getTagName_10_STest {

    @Test
    public void testGetTagName() {
        // Arrange: create a SaxEventInterpreter with mocked dependencies
        Context mockContext = Mockito.mock(Context.class);
        RuleStore mockRuleStore = Mockito.mock(RuleStore.class);
        ElementPath mockElementPath = Mockito.mock(ElementPath.class);
        List<SaxEvent> emptyEventList = Collections.emptyList();

        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                mockContext,
                mockRuleStore,
                mockElementPath,
                emptyEventList
        );

        // Case 1: non‑empty localName should be returned, qName ignored
        String tag1 = interpreter.getTagName("localName", "qNameIgnored");
        assertEquals("When localName is non‑empty it should be returned", "localName", tag1);

        // Case 2: empty localName should cause qName to be returned
        String tag2 = interpreter.getTagName("", "qualifiedName");
        assertEquals("When localName is empty the qName should be returned", "qualifiedName", tag2);

        // Case 3: null localName should also cause qName to be returned
        String tag3 = interpreter.getTagName(null, "onlyQName");
        assertEquals("When localName is null the qName should be returned", "onlyQName", tag3);
    }
}
