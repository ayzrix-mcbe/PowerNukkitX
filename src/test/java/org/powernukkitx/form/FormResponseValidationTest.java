package org.powernukkitx.form;

import org.junit.jupiter.api.Test;
import org.powernukkitx.Player;
import org.powernukkitx.form.window.CustomForm;
import org.powernukkitx.form.window.SimpleForm;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class FormResponseValidationTest {

    private final Player player = mock(Player.class);

    @Test
    void rejectsNegativeAndOutOfRangeSimpleSelections() {
        SimpleForm form = new SimpleForm("test").addButton("first");
        assertNull(assertDoesNotThrow(() -> form.respond(player, "-2", null)));
        assertNull(form.respond(player, "1", null));
        assertEquals(0, form.respond(player, "0", null).buttonId());
    }

    @Test
    void rejectsInvalidDropdownAndStepSliderIndexes() {
        CustomForm dropdown = new CustomForm("test").addDropdown("choice", List.of("a", "b"));
        assertRejected(dropdown, "[-1]");
        assertRejected(dropdown, "[2]");
        CustomForm steps = new CustomForm("test").addStepSlider("step", List.of("a", "b"));
        assertRejected(steps, "[2]");
        assertRejected(steps, "[\"bad\"]");
    }

    @Test
    void rejectsInvalidSliderValues() {
        CustomForm form = new CustomForm("test").addSlider("value", 0, 10);
        for (String value : List.of("[-1]", "[11]", "[\"NaN\"]", "[\"Infinity\"]", "[null]")) {
            assertRejected(form, value);
        }
    }

    @Test
    void rejectsMalformedJsonAndWrongResponseShapes() {
        CustomForm form = new CustomForm("test").addSlider("value", 0, 10);
        for (String value : List.of("[", "{}", "[{}]")) {
            assertRejected(form, value);
        }
    }

    @Test
    void preservesValidSliderBoundariesAndSelections() {
        CustomForm form = new CustomForm("test")
                .addDropdown("choice", List.of("a", "b")).addSlider("value", 0, 10);
        var first = form.respond(player, "[0,0]", null);
        assertNotNull(first);
        assertEquals("a", first.getDropdownResponse(0).elementText());
        assertEquals(0f, first.getSliderResponse(1));
        var last = form.respond(player, "[1,10]", null);
        assertNotNull(last);
        assertEquals("b", last.getDropdownResponse(0).elementText());
        assertEquals(10f, last.getSliderResponse(1));
    }

    private void assertRejected(CustomForm form, String data) {
        AtomicBoolean closed = new AtomicBoolean();
        AtomicBoolean submitted = new AtomicBoolean();
        form.onClose(p -> closed.set(true));
        form.onSubmit((p, response) -> submitted.set(true));
        assertNull(assertDoesNotThrow(() -> form.respond(player, data, null)));
        assertTrue(closed.get());
        assertFalse(submitted.get());
    }
}
