package br.com.teadescomplica.feature.journey

import android.app.Application
import br.com.teadescomplica.RegressionFixture
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], application = Application::class)
class ExperienceRecordViewModelTest : RegressionFixture() {

    @Test
    fun savingThenRecordingAgainOpensBlankAndDoesNotOverwrite() = runBlocking {
        val vm = keep(ExperienceRecordViewModel(experienceRepo(), strategyRepo()))
        vm.loadOnce(null)
        vm.updateDraftField(ExperienceField.Title, "Primeira")
        var saved = false
        vm.saveExperience { saved = true }
        awaitCondition { saved }

        // Reabrir "Registrar experiência" no mesmo ViewModel: formulário em branco.
        vm.loadOnce(null)
        assertEquals("", vm.uiState.value.draft.title)
        vm.updateDraftField(ExperienceField.Title, "Segunda")
        saved = false
        vm.saveExperience { saved = true }
        awaitCondition { saved }

        val titles = experienceRepo().getAllExperiences().first().map { it.title }.sorted()
        assertEquals(listOf("Primeira", "Segunda"), titles)
    }

    @Test
    fun cancellingDiscardsDraft() = runBlocking {
        val vm = keep(ExperienceRecordViewModel(experienceRepo(), strategyRepo()))
        vm.loadOnce(null)
        vm.updateDraftField(ExperienceField.Title, "Rascunho abandonado")
        vm.resetForm()
        vm.loadOnce(null)
        assertEquals("", vm.uiState.value.draft.title)
        assertTrue(experienceRepo().getAllExperiences().first().isEmpty())
    }

    @Test
    fun loadOnceKeepsDraftAcrossRecreation() = runBlocking {
        val vm = keep(ExperienceRecordViewModel(experienceRepo(), strategyRepo()))
        vm.loadOnce(null)
        vm.updateDraftField(ExperienceField.Title, "Digitando")
        // Rotação/tema recria a composição e chama loadOnce de novo: rascunho fica.
        vm.loadOnce(null)
        assertEquals("Digitando", vm.uiState.value.draft.title)
    }
}
