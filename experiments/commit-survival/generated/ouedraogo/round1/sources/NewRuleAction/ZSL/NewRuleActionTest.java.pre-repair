package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Before;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link NewRuleAction}.
 * <p>
 * The tests cover:
 * <ul>
 *   <li>handling of missing {@code pattern} attribute</li>
 *   <li>handling of missing {@code actionClass} attribute</li>
 *   <li>successful rule registration</li>
 *   <li>exception handling during rule registration</li>
 *   <li>the {@code end} and {@code finish} methods (they are no‑ops)</li>
 * </ul>
 */
public class NewRuleActionTest {

    /** Simple {@link Attributes} implementation backed by a map. */
    private static class MapAttributes implements Attributes {
        private final Map<String, String> map = new HashMap<>();

        void put(String qName, String value) {
            map.put(qName, value);
        }

        @Override
        public int getLength() {
            return map.size();
        }

        @Override
        public String getURI(int index) {
            return "";
        }

        @Override
        public String getLocalName(int index) {
            return "";
        }

        @Override
        public String getQName(int index) {
            int i = 0;
            for (String qName : map.keySet()) {
                if (i == index) {
                    return qName;
                }
                i++;
            }
            return null;
        }

        @Override
        public String getType(int index) {
            return "CDATA";
        }

        @Override
        public String getValue(int index) {
            return getValue(getQName(index));
        }

        @Override
        public int getIndex(String uri, String localName) {
            return -1;
        }

        @Override
        public int getIndex(String qName) {
            int i = 0;
            for (String key : map.keySet()) {
                if (key.equals(qName)) {
                    return i;
                }
                i++;
            }
            return -1;
        }

        @Override
        public String getType(String uri, String localName) {
            return "CDATA";
        }

        @Override
        public String getType(String qName) {
            return "CDATA";
        }

        @Override
        public String getValue(String uri, String localName) {
            return null;
        }

        @Override
        public String getValue(String qName) {
            return map.get(qName);
        }
    }

    /** Subclass exposing the protected {@code inError} flag for assertions. */
    private static class TestableNewRuleAction extends NewRuleAction {
        boolean isInError() {
            return inError;
        }
    }

    private SaxEventInterpreter mockInterpreter;
    private RuleStore mockRuleStore;
    private SaxEventInterpretationContext ec;
    private TestableNewRuleAction action;

    @Before
    public void setUp() {
        // Mock the interpreter and its RuleStore
        mockInterpreter = mock(SaxEventInterpreter.class);
        mockRuleStore = mock(RuleStore.class);
        when(mockInterpreter.getRuleStore()).thenReturn(mockRuleStore);

        // The real SaxEventInterpretationContext expects a Context (can be null for our tests)
        ec = new SaxEventInterpretationContext(null, mockInterpreter);

        action = new TestableNewRuleAction();
    }

    @Test
    public void begin_MissingPattern_ShouldSetInErrorTrue() {
        MapAttributes attrs = new MapAttributes();
        // pattern missing, actionClass present
        attrs.put(Action.ACTION_CLASS_ATTRIBUTE, "some.ActionClass");

        action.begin(ec, "newRule", attrs);

        assertTrue("inError must be true when pattern attribute is missing", action.isInError());
        // No interaction with RuleStore should have happened
        verifyNoInteractions(mockRuleStore);
    }

    @Test
    public void begin_MissingActionClass_ShouldSetInErrorTrue() {
        MapAttributes attrs = new MapAttributes();
        // pattern present, actionClass missing
        attrs.put(Action.PATTERN_ATTRIBUTE, "some.pattern");

        action.begin(ec, "newRule", attrs);

        assertTrue("inError must be true when actionClass attribute is missing", action.isInError());
        verifyNoInteractions(mockRuleStore);
    }

    @Test
    public void begin_ValidAttributes_ShouldAddRuleAndKeepInErrorFalse() {
        MapAttributes attrs = new MapAttributes();
        String pattern = "logger.*";
        String actionClass = "ch.qos.logback.core.joran.action.LoggerAction";
        attrs.put(Action.PATTERN_ATTRIBUTE, pattern);
        attrs.put(Action.ACTION_CLASS_ATTRIBUTE, actionClass);

        action.begin(ec, "newRule", attrs);

        assertFalse("inError must be false when both attributes are valid", action.isInError());
        // Verify that addRule was called with a selector that contains the same pattern string
        verify(mockRuleStore, times(1)).addRule(argThat(selector -> selector.toString().contains(pattern)),
                                               eq(actionClass));
    }

    @Test
    public void begin_RuleStoreThrowsException_ShouldSetInErrorTrue() {
        MapAttributes attrs = new MapAttributes();
        String pattern = "appender.*";
        String actionClass = "ch.qos.logback.core.joran.action.AppenderAction";
        attrs.put(Action.PATTERN_ATTRIBUTE, pattern);
        attrs.put(Action.ACTION_CLASS_ATTRIBUTE, actionClass);

        // Simulate an exception when addRule is invoked
        doThrow(new RuntimeException("simulated failure")).when(mockRuleStore)
                .addRule(any(ElementSelector.class), eq(actionClass));

        action.begin(ec, "newRule", attrs);

        assertTrue("inError must be true when RuleStore.addRule throws", action.isInError());
        // The exception should have been caught; no further interaction needed
    }

    @Test
    public void end_DoesNothingAndDoesNotThrow() {
        // The end method is a no‑op; simply verify that it can be called without exception
        action.end(ec, "newRule");
    }

    @Test
    public void finish_DoesNothingAndDoesNotThrow() {
        // The finish method is a no‑op; simply verify that it can be called without exception
        action.finish(ec);
    }
}
