package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.spi.ActionList;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Locator;

import static org.junit.Assert.*;

public class SaxEventInterpreter_getLocator_8_SBTest {

    @Test
    public void testGetLocator() {
        // Arrange – create a minimal concrete SaxEventInterpreter
        Context mockContext = Mockito.mock(Context.class);
        ActionList actionList = new ActionList();

        SaxEventInterpreter interpreter = new SaxEventInterpreter(mockContext, actionList) {
            @Override
            protected void addEvent(SaxEvent event) {
                // no‑op for test
            }

            @Override
            protected void addImplicitModelEvent(SaxEvent event) {
                // no‑op for test
            }

            @Override
            protected void addImplicitModelEvent(SaxEvent event, boolean flag) {
                // no‑op for test
            }

            @Override
            protected void addModelEvent(SaxEvent event) {
                // no‑op for test
            }

            @Override
            protected void addModelEvent(SaxEvent event, boolean flag) {
                // no‑op for test
            }

            @Override
            protected void addModelEvent(SaxEvent event, boolean flag, boolean flag2) {
                // no‑op for test
            }
        };

        // Initially the locator should be null
        assertNull("Locator should be null before being set", interpreter.getLocator());

        // Act – set a mock Locator via the ContentHandler callback
        Locator mockLocator = Mockito.mock(Locator.class);
        interpreter.setDocumentLocator(mockLocator); // ContentHandler method

        // Assert – getLocator should return the same instance that was set
        assertSame("getLocator should return the Locator that was set", mockLocator, interpreter.getLocator());
    }
}
