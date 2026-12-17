package it.univaq.grr.fitslot.unitTest.ui.components

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import it.univaq.grr.fitslot.ui.components.VisualizzazioneCertificatoMedico
import kotlin.test.Test

class VisualizzazioneCertificatoMedicoTest {

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun `immagine viene correttamente visualizzata`() = runComposeUiTest {
        val bitmap = ImageBitmap(width = 100, height = 100)

        setContent {
            VisualizzazioneCertificatoMedico(
                certificatoImage = bitmap,
                dataScadenza = "2026-12-31",
                inScadenza = false,
            )
        }

        onNodeWithContentDescription("Certificato medico di esempio, dati mock")
            .assertIsDisplayed()
        onNodeWithText("Nessuna immagine per questo certificato")
            .assertDoesNotExist()
        onNodeWithText("Data di scadenza: 2026-12-31")
            .assertIsDisplayed()
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun `visualizza sia scaduto test`() = runComposeUiTest {
        val bitmap = ImageBitmap(width = 100, height = 100)

        setContent {
            VisualizzazioneCertificatoMedico(
                certificatoImage = bitmap,
                dataScadenza = "1970-12-31",
                inScadenza = true,
            )
        }
        onNodeWithText("Certificato medico scaduto: 1970-12-31")
            .assertIsDisplayed()
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun `nessuna scadenza in certificato test`() = runComposeUiTest {
        val bitmap = ImageBitmap(width = 100, height = 100)

        setContent {
            VisualizzazioneCertificatoMedico(
                certificatoImage = bitmap,
                dataScadenza = null,
                inScadenza = false,
            )
        }
        onNodeWithText("Nessuna data di scadenza inserita")
            .assertIsDisplayed()
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun `nessuna immagine per certificato da visualizzare test`() = runComposeUiTest {
        setContent {
            VisualizzazioneCertificatoMedico(
                certificatoImage = null,
                dataScadenza = null,
                inScadenza = false,
            )
        }
        onNodeWithText("Nessuna immagine per questo certificato")
            .assertIsDisplayed()
    }

}