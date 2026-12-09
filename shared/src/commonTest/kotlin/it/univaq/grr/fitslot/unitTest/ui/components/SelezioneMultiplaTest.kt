package it.univaq.grr.fitslot.unitTest.ui.components

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import it.univaq.grr.fitslot.ui.components.SelezioneMultipla
import kotlin.test.Test

class SelezioneMultiplaTest {


    private val elementi = listOf(
        1L to "A",
        2L to "B",
        3L to "C",
    )


    @OptIn(ExperimentalTestApi::class)
    @Test
    fun `apertura e chiusura tendina con selezione abilitata`() = runComposeUiTest{

        setContent {
            SelezioneMultipla(
                label = "test",
                elementi = elementi,
                selezionati = emptySet(),
                inclusi = emptySet(),
                abilitato = true,
                onSeleziona = { }

            )
        }

        // verifico se il dropdown non sia aperto fin dall'inizio
        onNodeWithText("A").assertDoesNotExist()
        onNodeWithText("Fine selezione").assertDoesNotExist()

        // apro dropdown ( la scritta "0 selezionati" dipende dalle logiche interne al componente)
        onNodeWithText("test (0 selezionati)")
            .assertIsDisplayed()
            .performClick()

        // si dovrebbero vedere le voci
        onNodeWithText("A").assertIsDisplayed()
        onNodeWithText("B").assertIsDisplayed()
        onNodeWithText("C").assertIsDisplayed()
        onNodeWithText("Fine selezione").assertIsDisplayed()

        // chiudo dropdown
        onNodeWithText("Fine selezione").performClick()
        onNodeWithText("Fine selezione").assertDoesNotExist()
        onNodeWithText("A").assertDoesNotExist()

    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun `con abilitato false la tendina non si apre`() = runComposeUiTest {
        setContent {
            SelezioneMultipla(
                label = "test",
                elementi = elementi,
                selezionati = emptySet(),
                inclusi = emptySet(),
                abilitato = false,
                onSeleziona = {},
            )
        }

        onNodeWithText("test (0 selezionati)")
            .assertIsNotEnabled()
            .performClick()

        onNodeWithText("Fine selezione").assertDoesNotExist()
        onNodeWithText("A").assertDoesNotExist()
    }

    //TODO: testare anche se la selezione funziona
}