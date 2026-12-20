package ch.qos.logback.core.joran.event;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Locator;
import org.xml.sax.helpers.LocatorImpl;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SaxEvent_getQName_Test {

    // ----- fields used by the tests -------------------------------------------------
    private SaxEvent saxEvent;

    private String namespaceURI;

    private String localName;

    private String qName;

    private Locator locator;

    @BeforeEach
    void setupBeforeEach() {
        // initialise a realistic Locator – the concrete class used by SaxEvent
        LocatorImpl locImpl = new LocatorImpl();
        locImpl.setLineNumber(10);
        locImpl.setColumnNumber(20);
        this.locator = locImpl;

        // typical values for the constructor arguments
        this.namespaceURI = "http://example.com/ns";
        this.localName = "localElement";
        this.qName = "ex:localElement";

        // create the object under test
        this.saxEvent = new SaxEvent(namespaceURI, localName, qName, locator);
    }

    @AfterEach
    void teardownAfterEach() {
        // clear references – not strictly required but keeps the pattern consistent
        saxEvent = null;
        locator = null;
    }

    /**
     * Provides arguments for the "typical values" group.
     *
     * Each {@link Arguments} instance contains:
     *   1. namespaceURI (String)
     *   2. localName    (String)
     *   3. qName        (String, may be null)
     *   4. locator      (Locator, may be null)
     *   5. expected     (String, may be null)
     */
    static Stream<Arguments> typicalValuesProvider() {
        return Stream.of(
                // case 1 – normal qName
                Arguments.of("http://example.com/ns", "element", "ex:element", new LocatorImpl(), "ex:element"),
                // case 2 – empty qName, non‑null locator
                Arguments.of("", "empty", "", new LocatorImpl(), ""),
                // case 3 – null qName, null locator
                Arguments.of("http://example.com/ns", "nullQName", null, null, null)
        );
    }

    /**
     * Provides arguments for the "independence from other fields" group.
     *
     * The purpose is to ensure that changes to namespaceURI, localName or locator
     * do not influence the value returned by {@code getQName()}.
     */
    static Stream<Arguments> independenceProvider() {
        return Stream.of(
                Arguments.of("http://different.com/ns", "differentLocal", "diff:qName", new LocatorImpl(), "diff:qName")
        );
    }

    // ----- tests --------------------------------------------------------------------
    @Test
    @DisplayName("getQName() should return the qName supplied to the constructor")
    void getQName_returnsSuppliedValue() {
        assertEquals(qName, saxEvent.getQName(),
                "The QName returned by getQName() must match the value passed to the constructor");
    }

    @Test
    @DisplayName("getQName() should correctly handle a null qName")
    void getQName_returnsNullWhenQNameIsNull() {
        // create a SaxEvent with a null qName
        SaxEvent eventWithNullQName = new SaxEvent(namespaceURI, localName, null, locator);
        assertNull(eventWithNullQName.getQName(),
                "When the constructor receives a null qName, getQName() must return null");
    }

    @ParameterizedTest(name = "[{index}] namespaceURI=''{0}'', localName=''{1}'', qName=''{2}'', locator={3}")
    @MethodSource("typicalValuesProvider")
    @DisplayName("getQName - typical values")
    void getQName_typicalValues(String ns, String local, String q, Locator loc, String expected) {
        SaxEvent event = new SaxEvent(ns, local, q, loc);
        assertEquals(expected, event.getQName(),
                () -> String.format("Expected getQName() to return %s for q='%s'", expected, q));
    }

    @ParameterizedTest(name = "[{index}] namespaceURI=''{0}'', localName=''{1}'', qName=''{2}'', locator={3}")
    @MethodSource("independenceProvider")
    @DisplayName("getQName - independence from other fields")
    void getQName_independenceFromOtherFields(String ns, String local, String q, Locator loc, String expected) {
        SaxEvent event = new SaxEvent(ns, local, q, loc);
        assertEquals(expected, event.getQName(),
                "The value of qName must be returned unchanged regardless of other constructor arguments");
    }
}