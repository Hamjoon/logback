package ch.qos.logback.core.model;

import java.util.Objects;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

class Model_mirror_Test {

    private Model source;

    private Model target;

    /**
     * Tag of the model – may be {@code null}.
     */
    private String tag;

    /**
     * Body text – may be {@code null}.
     */
    private String bodyText;

    /**
     * Line number – default 0.
     */
    private int lineNumber;

    /**
     * Flags that are deliberately *not* mirrored.
     */
    private boolean handled;

    private boolean skipped;

    /**
     * Child models – also not mirrored.
     */
    private final List<Model> subModels = new ArrayList<>();

//     @BeforeEach
    void setupBeforeEach() {
        // Initialise two distinct Model instances for each test
        source = new Model();
        target = new Model();
        // Populate source with identifiable data (default scenario)
        source.setTag("sourceTag");
        source.addText("source body text");
        source.setLineNumber(42);
        // change a field that should NOT be mirrored
        source.markAsHandled();
        // another non‑mirrored field
        source.markAsSkipped();
        // add a sub‑model to verify it is NOT copied by mirror()
        Model sub = new Model();
        sub.setTag("subTag");
        source.addSubModel(sub);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required but keeps the pattern consistent
        source = null;
        target = null;
    }

    public String getTag() {
        return tag;
    }

    public void setTag(String tag) {
        this.tag = tag;
    }

    /**
     * Returns the current body text (may be {@code null}).
     */
    public String getBodyText() {
        return bodyText;
    }

    /**
     * Appends {@code text} to the current body text.
     */
    public void addText(String text) {
        if (text == null) {
            return;
        }
        if (bodyText == null) {
            bodyText = text;
        } else {
            bodyText = bodyText + text;
        }
    }

    public int getLineNumber() {
        return lineNumber;
    }

    public void setLineNumber(int lineNumber) {
        this.lineNumber = lineNumber;
    }

    public boolean isHandled() {
        return handled;
    }

    public void markAsHandled() {
        this.handled = true;
    }

    public boolean isSkipped() {
        return skipped;
    }

    public void markAsSkipped() {
        this.skipped = true;
    }

    public List<Model> getSubModels() {
        return Collections.unmodifiableList(subModels);
    }

    public void addSubModel(Model child) {
        if (child != null) {
            subModels.add(child);
        }
    }

    /**
     * Copies the {@code tag}, {@code bodyText} and {@code lineNumber} from the given
     * {@code source} model into this model.  All other fields (flags and sub‑models)
     * remain untouched.
     *
     * @param source the model to copy data from; must not be {@code null}
     * @throws NullPointerException if {@code source} is {@code null}
     */
    protected void mirror(Model source) {
        Objects.requireNonNull(source, "source model cannot be null");
        // Direct replacement – NOT concatenation.
        this.tag = source.tag;
        this.bodyText = source.bodyText;
        this.lineNumber = source.lineNumber;
        // handled, skipped and subModels are deliberately left unchanged.
    }

    /**
     * Returns a short identifier useful for debugging.
     */
    public String idString() {
        return String.format("Model[tag=%s, line=%d]", tag, lineNumber);
    }

//     @Test
//     void mirror_copiesTagBodyTextAndLineNumber_only() {
//         // GIVEN – target has its own initial state
//         target.setTag("targetTag");
//         target.addText("target body text");
//         target.setLineNumber(7);
//         // should stay true after mirroring
//         target.markAsHandled();
//         // should stay true after mirroring
//         target.markAsSkipped();
//         Model anotherSub = new Model();
//         anotherSub.setTag("anotherSub");
//         target.addSubModel(anotherSub);
//         // WHEN – invoke the protected mirror method (accessible because test class is in the same package)
//         target.mirror(source);
//         // THEN – verify that the three fields are copied
//         assertEquals(source.getTag(), target.getTag(), "Tag should be copied from source to target");
//         assertEquals(source.getBodyText(), target.getBodyText(), "Body text should be copied from source to target");
//         assertEquals(source.getLineNumber(), target.getLineNumber(), "Line number should be copied from source to target");
//         // AND – fields that are not part of mirror should remain unchanged
//         assertTrue(target.isHandled(), "Handled flag should remain unchanged");
//         assertTrue(target.isSkipped(), "Skipped flag should remain unchanged");
//         assertEquals(1, target.getSubModels().size(), "Sub‑models list size should stay unchanged");
//         assertEquals("anotherSub", target.getSubModels().get(0).getTag(), "Existing sub‑model should stay unchanged");
//         // source's sub‑model must not have been added to target
//         assertFalse(target.getSubModels().stream().anyMatch(m -> "subTag".equals(m.getTag())), "Sub‑model from source must not be mirrored");
//     }

//     @Test
//     void mirror_standardCase_copiesAllValuesAndLeavesFlagsUntouched() {
//         // GIVEN – source model as described in the JSON “Standard case”
//         source.setTag("INFO");
//         source.addText("Application started");
//         source.setLineNumber(42);
//         // source handled = true (should NOT be copied)
//         source.markAsHandled();
//         // source skipped remains false (default)
//         // WHEN
//         target.mirror(source);
//         // THEN – only tag, bodyText and lineNumber are copied
//         assertEquals("INFO", target.getTag());
//         assertEquals("Application started", target.getBodyText());
//         assertEquals(42, target.getLineNumber());
//         // flags and collections must stay at their default values (false / empty)
//         assertFalse(target.isHandled(), "Handled flag must stay false");
//         assertFalse(target.isSkipped(), "Skipped flag must stay false");
//         assertEquals(0, target.getSubModels().size(), "Sub‑models list must stay empty");
//     }

//     @Test
//     void mirror_edgeCase_nullValuesAndNegativeLineNumber() {
//         // GIVEN – source with null tag/bodyText and negative lineNumber
//         source.setTag(null);
//         // set bodyText to null via reflection (no public setter)
//         try {
//             Field bodyField = Model.class.getDeclaredField("bodyText");
//             bodyField.setAccessible(true);
//             bodyField.set(source, null);
//         } catch (Exception e) {
//             fail("Reflection failed while setting bodyText to null", e);
//         }
//         source.setLineNumber(-1);
//         // source flags: handled = false (default), skipped = true
//         source.markAsSkipped();
//         // WHEN
//         target.mirror(source);
//         // THEN – nulls and negative number are copied, flags unchanged
//         assertNull(target.getTag(), "Tag should become null");
//         assertNull(target.getBodyText(), "Body text should become null");
//         assertEquals(-1, target.getLineNumber(), "Line number should be -1");
//         assertFalse(target.isHandled(), "Handled flag must stay false");
//         assertFalse(target.isSkipped(), "Skipped flag must stay false");
//         assertEquals(0, target.getSubModels().size(), "Sub‑models list must stay empty");
//     }

//     @Test
//     void mirror_nullSource_throwsNullPointerException() {
//         // GIVEN – a null source reference
//         Model nullSource = null;
//         // WHEN / THEN – expect NPE
//         assertThrows(NullPointerException.class, () -> target.mirror(nullSource), "Calling mirror with null should throw NullPointerException");
//     }

//     @Test
//     void mirror_overwriteTest_targetStateRemainsExceptCopiedFields() {
//         // GIVEN – target pre‑populated with its own values and three sub‑models
//         target.setTag("DEBUG");
//         target.addText("old");
//         target.setLineNumber(10);
//         // handled = true
//         target.markAsHandled();
//         // skipped = true
//         target.markAsSkipped();
//         for (int i = 0; i < 3; i++) {
//             Model child = new Model();
//             child.setTag("child" + i);
//             target.addSubModel(child);
//         }
//         // source model with different values
//         source.setTag("WARN");
//         source.addText("New message");
//         source.setLineNumber(100);
//         // source flags are false (default)
//         // WHEN
//         target.mirror(source);
//         // THEN – only the three copyable fields are replaced
//         assertEquals("WARN", target.getTag());
//         assertEquals("New message", target.getBodyText());
//         assertEquals(100, target.getLineNumber());
//         // flags and sub‑models must stay as they were
//         assertTrue(target.isHandled(), "Handled flag must remain true");
//         assertTrue(target.isSkipped(), "Skipped flag must remain true");
//         assertEquals(3, target.getSubModels().size(), "Sub‑models collection size must remain unchanged");
//     }

//     @Test
//     void mirror_subModelIsolation_targetCollectionUnchanged() {
//         // GIVEN – target starts with two sub‑models
//         for (int i = 0; i < 2; i++) {
//             Model child = new Model();
//             child.setTag("targetChild" + i);
//             target.addSubModel(child);
//         }
//         // source contains its own sub‑model (should not be copied)
//         Model sourceChild = new Model();
//         sourceChild.setTag("sourceChild");
//         source.addSubModel(sourceChild);
//         source.setTag("INFO");
//         source.addText("Copy");
//         source.setLineNumber(5);
//         // WHEN
//         target.mirror(source);
//         // THEN – target's sub‑model list size stays at 2
//         assertEquals(2, target.getSubModels().size(), "Target sub‑models size must stay at 2 after mirroring");
//         // ensure the source child was not added
//         assertFalse(target.getSubModels().stream().anyMatch(m -> "sourceChild".equals(m.getTag())), "Source sub‑model must not be added to target");
//     }

//     @Test
//     void mirror_emptyStringCase_copiesLiterals() {
//         // GIVEN – source with empty strings and zero lineNumber
//         source.setTag("");
//         // set bodyText to empty string via reflection (no public setter)
//         try {
//             Field bodyField = Model.class.getDeclaredField("bodyText");
//             bodyField.setAccessible(true);
//             bodyField.set(source, "");
//         } catch (Exception e) {
//             fail("Reflection failed while setting empty bodyText", e);
//         }
//         source.setLineNumber(0);
//         // WHEN
//         target.mirror(source);
//         // THEN – empty values are copied verbatim
//         assertEquals("", target.getTag(), "Tag should be empty string");
//         assertEquals("", target.getBodyText(), "Body text should be empty string");
//         assertEquals(0, target.getLineNumber(), "Line number should be 0");
//         // flags unchanged (default false)
//         assertFalse(target.isHandled());
//         assertFalse(target.isSkipped());
//         assertEquals(0, target.getSubModels().size());
//     }

//     @Test
//     void mirror_boundaryLineNumber_copiesMaxInt() {
//         // GIVEN – source with Integer.MAX_VALUE lineNumber
//         source.setTag("MAX");
//         source.addText("max line");
//         source.setLineNumber(Integer.MAX_VALUE);
//         // WHEN
//         target.mirror(source);
//         // THEN – extreme integer value is faithfully copied
//         assertEquals("MAX", target.getTag());
//         assertEquals("max line", target.getBodyText());
//         assertEquals(Integer.MAX_VALUE, target.getLineNumber());
//         // other fields unchanged
//         assertFalse(target.isHandled());
//         assertFalse(target.isSkipped());
//         assertEquals(0, target.getSubModels().size());
//     }

//     @Test
//     void mirror_sourceFlagsIgnored_targetFlagsStayUnchanged() {
//         // GIVEN – target starts with false flags
//         // source flags true (set via reflection because no public API)
//         source.setTag("both");
//         source.addText("both flags");
//         source.setLineNumber(1);
//         try {
//             Field handledField = Model.class.getDeclaredField("handled");
//             handledField.setAccessible(true);
//             handledField.setBoolean(source, true);
//             Field skippedField = Model.class.getDeclaredField("skipped");
//             skippedField.setAccessible(true);
//             skippedField.setBoolean(source, true);
//         } catch (Exception e) {
//             fail("Reflection failed while setting source flags", e);
//         }
//         // WHEN
//         target.mirror(source);
//         // THEN – target flags remain false
//         assertEquals("both", target.getTag());
//         assertEquals("both flags", target.getBodyText());
//         assertEquals(1, target.getLineNumber());
//         assertFalse(target.isHandled(), "Handled flag must stay false");
//         assertFalse(target.isSkipped(), "Skipped flag must stay false");
//         assertEquals(0, target.getSubModels().size());
//     }

    @Override
    public String toString() {
        return String.format("Model{tag='%s', bodyText='%s', lineNumber=%d, handled=%b, skipped=%b, subModels=%d}", tag, bodyText, lineNumber, handled, skipped, subModels.size());
    }

    @Override
    public int hashCode() {
        return Objects.hash(tag, bodyText, lineNumber);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (!(obj instanceof Model))
            return false;
        Model other = (Model) obj;
        return lineNumber == other.lineNumber && Objects.equals(tag, other.tag) && Objects.equals(bodyText, other.bodyText);
    }
}