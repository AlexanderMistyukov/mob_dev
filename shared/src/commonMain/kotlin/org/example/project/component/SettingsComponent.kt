// Лаб. работа 5
// Вариант 9
package org.example.project.component

import androidx.datastore.core.DataStore
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.essenty.lifecycle.coroutines.coroutineScope
import kotlinx.coroutines.launch
import org.example.project.Platform
import org.example.project.preferences.Preferences

interface SettingsComponent {
    val platformName: String
    val commonDropDownMenuCallbacks: CommonDropDownMenuCallbacks

    fun goBack()

    // единственный способ изменить настройки: создать новый экземпляр с нужным изменением
    fun updatePreferences(block: suspend Preferences.() -> Preferences)
}

class SettingsComponentImpl(
    private val dataStore: DataStore<Preferences>,
    platform: Platform,
    private val onGoBack: () -> Unit,
    override val commonDropDownMenuCallbacks: CommonDropDownMenuCallbacks,
    componentContext: ComponentContext,
) : SettingsComponent, ComponentContext by componentContext {

    // платформенная зависимость получена из платформенного модуля через корневой компонент
    override val platformName: String = platform.name

    private val scope = coroutineScope()

    override fun goBack() {
        onGoBack()
    }

    override fun updatePreferences(block: suspend Preferences.() -> Preferences) {
        scope.launch {
            dataStore.updateData(block)
        }
    }
}
