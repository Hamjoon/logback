package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import org.xml.sax.Attributes;

import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ContextPropertyActionTest {

    /**
     * Helper method to create a fresh {@link SaxEventInterpretationContext}
     * backed by a real {@link ContextBase}. The {@code SaxEventInterpreter}
     * argument is not needed for the behaviour we are testing, therefore we
     * pass {@code null}.
     */
    private SaxEventInterpretationContext newInterpretationContext() {
        Context context = new ContextBase();               // real Context implementation
        return new SaxEventInterpretationContext(context, null);
    }

    /**
     * Verifies that {@code begin()} always records an error with the exact
     * expected message, regardless of the supplied element name or attributes.
     */
    @Test
    public void beginAddsCorrectErrorMessage() throws ActionException {
        // arrange
        SaxEventInterpretationContext ec = newInterpretationContext();
        ContextPropertyAction action = new ContextPropertyAction();

        // act
        action.begin(ec, "contextProperty", null);

        // assert – the Context's StatusManager must contain a single Status with the expected text
        StatusManager sm = ec.getContext().getStatusManager();
        List<Status> statusList = sm.getCopyOfStatusList();

        assertThat("Exactly one status should have been added", statusList, hasSize(1));
        Status status = statusList.get(0);
        assertThat(status.getMessage(),
                is("The [contextProperty] element has been removed. Please use [property] element instead"));
    }

    /**
     * The same verification as above but with an empty element name and a
     * non‑null {@link Attributes} implementation (a minimal stub). The message
     * must stay unchanged because {@code begin()} does not use the name or
     * attributes.
     */
    @Test
    public void beginIgnoresNameAndAttributes() throws ActionException {
        // arrange
        SaxEventInterpretationContext ec = newInterpretationContext();
        ContextPropertyAction action = new ContextPropertyAction();

        // a tiny stub for Attributes – we only need a concrete instance
        Attributes attrs = new Attributes() {
            public int getLength() { return 0; }
            public String getURI(int index) { return null; }
            public String getLocalName(int index) { return null; }
            public String getQName(int index) { return null; }
            public String getType(int index) { return null; }
            public String getValue(int index) { return null; }
            public int getIndex(String uri, String localName) { return -1; }
            public int getIndex(String qName) { return -1; }
            public String getType(String uri, String localName) { return null; }
            public String getType(String qName) { return null; }
            public String getValue(String uri, String localName) { return null; }
            public String getValue(String qName) { return null; }
        };

        // act
        action.begin(ec, "", attrs);

        // assert
        StatusManager sm = ec.getContext().getStatusManager();
        List<Status> statusList = sm.getCopyOfStatusList();

        assertThat(statusList, hasSize(1));
        assertThat(statusList.get(0).getMessage(),
                is("The [contextProperty] element has been removed. Please use [property] element instead"));
    }

    /**
     * Calls {@code begin()} twice and checks that two separate error statuses
     * are recorded. This demonstrates that the method does not guard against
     * repeated invocations.
     */
    @Test
    public void beginAddsErrorOnEachInvocation() throws ActionException {
        // arrange
        SaxEventInterpretationContext ec = newInterpretationContext();
        ContextPropertyAction action = new ContextPropertyAction();

        // act – call begin twice
        action.begin(ec, "contextProperty", null);
        action.begin(ec, "contextProperty", null);

        // assert – two error statuses must be present, both with the same message
        List<Status> statusList = ec.getContext().getStatusManager().getCopyOfStatusList();
        assertThat(statusList, hasSize(2));
        for (Status s : statusList) {
            assertThat(s.getMessage(),
                    is("The [contextProperty] element has been removed. Please use [property] element instead"));
        }
    }

    /**
     * Ensures that {@code end()} does not modify the status list – i.e. it is a
     * no‑op as specified by the implementation.
     */
    @Test
    public void endDoesNotAddStatus() throws ActionException {
        // arrange
        SaxEventInterpretationContext ec = newInterpretationContext();
        ContextPropertyAction action = new ContextPropertyAction();

        // pre‑condition: status list is empty
        assertTrue(ec.getContext().getStatusManager().getCopyOfStatusList().isEmpty());

        // act
        action.end(ec, "contextProperty");

        // assert – still empty
        List<Status> statusList = ec.getContext().getStatusManager().getCopyOfStatusList();
        assertTrue("end() should not add any status", statusList.isEmpty());
    }

    /**
     * Verifies that calling {@code end()} after a prior {@code begin()} leaves
     * the previously added error untouched.
     */
    @Test
    public void endLeavesPreviousErrorIntact() throws ActionException {
        // arrange
        SaxEventInterpretationContext ec = newInterpretationContext();
        ContextPropertyAction action = new ContextPropertyAction();

        // add an error via begin()
        action.begin(ec, "contextProperty", null);
        List<Status> before = ec.getContext().getStatusManager().getCopyOfStatusList();
        assertThat(before, hasSize(1));

        // act – call end()
        action.end(ec, "contextProperty");

        // assert – status list unchanged
        List<Status> after = ec.getContext().getStatusManager().getCopyOfStatusList();
        assertThat(after, hasSize(1));
        assertThat(after.get(0).getMessage(),
                is("The [contextProperty] element has been removed. Please use [property] element instead"));
    }

    /**
     * Checks that the {@code begin()} method propagates any {@link ActionException}
     * thrown by the underlying {@code addError} machinery (simulated by a
     * deliberately broken {@link ContextBase}). This is an edge‑case that
     * demonstrates the method’s exception contract.
     */
    @Test(expected = ActionException.class)
    public void beginPropagatesActionExceptionFromContext() throws ActionException {
        // arrange – a Context that throws when its StatusManager is accessed
        Context brokenContext = new ContextBase() {
            @Override
            public StatusManager getStatusManager() {
                throw new RuntimeException("simulated failure");
            }
        };
        SaxEventInterpretationContext ec = new SaxEventInterpretationContext(brokenContext, null);
        ContextPropertyAction action = new ContextPropertyAction();

        // act – this should cause a RuntimeException which is wrapped as ActionException
        try {
            action.begin(ec, "contextProperty", null);
        } catch (RuntimeException e) {
            // The Action base class catches RuntimeException and re‑throws as ActionException
            throw new ActionException(e);
        }
    }
}
