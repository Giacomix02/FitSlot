package it.univaq.grr.fitslot.unitTest.ui.components

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import it.univaq.grr.fitslot.domain.models.FasciaOraria
import it.univaq.grr.fitslot.ui.components.FasciaOrariaCard
import java.time.LocalDateTime
import kotlin.test.Test

class FasciaOrariaCardTest {

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun `vengono visualizzati gli orari`() = runComposeUiTest {

        setContent {
            FasciaOrariaCard(
                fasciaOraria = FasciaOraria(
                    orarioInizio = LocalDateTime.parse("2027-06-01T15:30"),
                    orarioFine = LocalDateTime.parse("2027-06-01T17:30"),
                )
            )
        }

        onNodeWithText("15 : 30").isDisplayed()
        onNodeWithText("17 : 30").isDisplayed()

    }

}