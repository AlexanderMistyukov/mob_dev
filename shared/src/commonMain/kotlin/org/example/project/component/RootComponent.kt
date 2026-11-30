// Лаб. работа 5
// Вариант 9
package org.example.project.component

import androidx.compose.runtime.mutableStateListOf
import androidx.datastore.core.DataStore
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.childStack
import com.arkivanov.decompose.router.stack.navigate
import com.arkivanov.decompose.router.stack.pop
import com.arkivanov.decompose.router.stack.pushNew
import com.arkivanov.decompose.value.Value
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.resources.Resources
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.example.project.Platform
import org.example.project.model.GradeItem
import org.example.project.preferences.Preferences
import org.example.project.preferences.createDataStore

interface RootComponent {
    val childStack: Value<ChildStack<*, Child>>

    // настройки приложения (тема, округление среднего, гистограмма) живут на диске
    val dataStore: DataStore<Preferences>

    sealed interface Child {
        class Home(val component: HomeComponent) : Child
        class Details(val component: DetailsComponent) : Child
        class Catalog(val component: CatalogComponent) : Child
        class Media(val component: MediaComponent) : Child
        class Settings(val component: SettingsComponent) : Child
    }
}

@Serializable
sealed interface Config {
    @Serializable
    data object Home : Config

    // экран деталей получает идентификатор оценки как параметр перехода
    @Serializable
    data class Details(val id: Int) : Config

    @Serializable
    data object Catalog : Config

    @Serializable
    data object Settings : Config

    @Serializable
    data object Media : Config
}

class RootComponentImpl(
    private val platform: Platform,
    // значение по умолчанию создаётся вспомогательным объектом: корневой компонент
    // может быть создан несколько раз внутри одного процесса
    override val dataStore: DataStore<Preferences> = Companion.dataStore,
    componentContext: ComponentContext
) : RootComponent, ComponentContext by componentContext {

    private val navigation = StackNavigation<Config>()

    // список оценок живёт в корневом компоненте: он нужен главному экрану,
    // экрану деталей и экрану каталога
    private val items = mutableStateListOf<GradeItem>()

    // реализация общих навигационных событий: один объект на все экраны
    private val commonDropDownMenuCallbacks = object : CommonDropDownMenuCallbacks {
        override fun goToSettings() {
            navigation.navigate { configuration ->
                // если настройки уже открыты где-то в стеке - повторно не открываем
                if (Config.Settings in configuration) configuration else configuration + Config.Settings
            }
        }

        override fun goToCatalog() {
            navigation.navigate { configuration ->
                if (Config.Catalog in configuration) configuration else configuration + Config.Catalog
            }
        }

        override fun goToMedia() {
            navigation.navigate { configuration ->
                if (Config.Media in configuration) configuration else configuration + Config.Media
            }
        }
    }

    init {
        // восстановление состояния после уничтожения компонента (напр. при повороте экрана)
        stateKeeper.consume(KEY_STATE, StateHolder.serializer())?.let { holder ->
            items.addAll(holder.items)
        }
        if (items.isEmpty()) {
            items.addAll(
                listOf(
                    GradeItem(1, 5, "Отличная работа!"),
                    GradeItem(2, 4, "Хорошо, но можно лучше"),
                    GradeItem(3, 3, "Нормально")
                )
            )
        }
        stateKeeper.register(KEY_STATE, StateHolder.serializer()) {
            StateHolder(items = items.toList())
        }
    }

    override val childStack: Value<ChildStack<*, RootComponent.Child>> = childStack(
        source = navigation,
        serializer = Config.serializer(),
        initialConfiguration = Config.Home,
        handleBackButton = true,
        childFactory = ::createChild
    )

    // добавление оценки - общее для главного экрана и каталога
    private fun addGrade(grade: Int, comment: String, imageUrl: String? = null) {
        val newId = (items.maxOfOrNull { it.id } ?: 0) + 1
        items.add(GradeItem(newId, grade, comment, imageUrl))
    }

    private fun createChild(config: Config, context: ComponentContext): RootComponent.Child =
        when (config) {
            is Config.Home -> RootComponent.Child.Home(
                HomeComponentImpl(
                    itemsList = items,
                    onOpenDetails = { id -> navigation.pushNew(Config.Details(id)) },
                    onAddGrade = { grade, comment -> addGrade(grade, comment, null) },
                    commonDropDownMenuCallbacks = commonDropDownMenuCallbacks,
                    componentContext = context
                )
            )

            is Config.Details -> RootComponent.Child.Details(
                DetailsComponentImpl(
                    id = config.id,
                    items = items,
                    onBack = { navigation.pop() },
                    commonDropDownMenuCallbacks = commonDropDownMenuCallbacks,
                    componentContext = context
                )
            )

            is Config.Catalog -> RootComponent.Child.Catalog(
                CatalogComponentImpl(
                    httpClient = Companion.httpClient,
                    onAddGrade = ::addGrade,
                    onGoBack = { navigation.pop() },
                    commonDropDownMenuCallbacks = commonDropDownMenuCallbacks,
                    componentContext = context
                )
            )

            is Config.Media -> RootComponent.Child.Media(
                MediaComponentImpl(
                    averageProvider = {
                        if (items.isEmpty()) null else items.map { it.grade }.average()
                    },
                    onGoBack = { navigation.pop() },
                    commonDropDownMenuCallbacks = commonDropDownMenuCallbacks,
                    componentContext = context
                )
            )

            is Config.Settings -> RootComponent.Child.Settings(
                SettingsComponentImpl(
                    dataStore = dataStore,
                    platform = platform,
                    onGoBack = { navigation.pop() },
                    commonDropDownMenuCallbacks = commonDropDownMenuCallbacks,
                    componentContext = context
                )
            )
        }

    // в StateKeeper - только список оценок; настройки хранятся в DataStore
    @Serializable
    private data class StateHolder(
        val items: List<GradeItem>,
    )

    private companion object {
        private const val KEY_STATE = "STATE"

        // создаётся один раз на весь процесс
        private val httpClient = HttpClient(CIO) {
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true })
            }
            install(Resources)
            defaultRequest {
                // сервис фальшивого API, используется для демонстрации
                url("https://dummyjson.com/")
            }
        }

        // lazy нужен, чтобы createDataStore был вызван только если параметр не передан
        private val dataStore by lazy { createDataStore() }
    }
}
