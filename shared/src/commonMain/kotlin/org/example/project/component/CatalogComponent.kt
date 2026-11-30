// Лаб. работа 5
// Вариант 9
package org.example.project.component

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.essenty.lifecycle.coroutines.coroutineScope
import com.arkivanov.essenty.lifecycle.doOnStart
import io.ktor.client.HttpClient
import kotlinx.coroutines.launch
import kotlinx.serialization.builtins.ListSerializer
import org.example.project.network.endpoints.Product
import org.example.project.network.endpoints.ProductSearchEndpoint
import org.example.project.network.requestEndpoint
import kotlin.math.roundToInt

// Рейтинг товара (0..5, дробный) превращается в оценку: округление до целого,
// результат ограничен диапазоном оценок 1..5
fun ratingToGrade(rating: Double): Int = rating.roundToInt().coerceIn(1, 5)

interface CatalogComponent {
    val searchQuery: String
    val state: CatalogState
    val commonDropDownMenuCallbacks: CommonDropDownMenuCallbacks

    fun onSearchQueryChange(value: String)
    fun search()
    fun retry()

    // переносит округлённую оценку товара в список оценок и возвращает её
    fun addToGrades(product: Product): Int
    fun goBack()

    // тип-сумма: загрузка, ошибка или успех с найденными товарами
    sealed interface CatalogState {
        data object Loading : CatalogState
        data class Success(val products: List<Product>) : CatalogState
        data object Error : CatalogState
    }
}

class CatalogComponentImpl(
    private val httpClient: HttpClient,
    private val onAddGrade: (grade: Int, comment: String) -> Unit,
    private val onGoBack: () -> Unit,
    override val commonDropDownMenuCallbacks: CommonDropDownMenuCallbacks,
    componentContext: ComponentContext,
) : CatalogComponent, ComponentContext by componentContext {

    override var searchQuery by mutableStateOf(DEFAULT_QUERY)
        private set

    override var state: CatalogComponent.CatalogState by mutableStateOf(CatalogComponent.CatalogState.Loading)
        private set

    private val scope = coroutineScope()

    init {
        // сохраняется только успешное состояние: ошибочное восстанавливать не нужно
        stateKeeper.register(KEY_STATE, ListSerializer(Product.serializer())) {
            (state as? CatalogComponent.CatalogState.Success)?.products
        }
        stateKeeper.consume(KEY_STATE, ListSerializer(Product.serializer()))?.let { products ->
            state = CatalogComponent.CatalogState.Success(products)
        }
        // первый запрос выполняется при появлении экрана, если данные уже есть - он не повторяется
        lifecycle.doOnStart {
            if (state !is CatalogComponent.CatalogState.Success) {
                scope.launch { fetchInternal() }
            }
        }
    }

    override fun onSearchQueryChange(value: String) {
        searchQuery = value
    }

    override fun search() {
        if (searchQuery.isNotBlank()) {
            scope.launch { fetchInternal() }
        }
    }

    // повторная попытка доступна только в состоянии ошибки
    override fun retry() {
        if (state is CatalogComponent.CatalogState.Error) {
            scope.launch { fetchInternal() }
        }
    }

    override fun addToGrades(product: Product): Int {
        val grade = ratingToGrade(product.rating)
        // название товара становится комментарием к оценке
        onAddGrade(grade, product.title)
        return grade
    }

    override fun goBack() {
        onGoBack()
    }

    private suspend fun fetchInternal() {
        state = CatalogComponent.CatalogState.Loading
        state = httpClient
            .requestEndpoint(ProductSearchEndpoint(query = searchQuery.trim()))
            .map { CatalogComponent.CatalogState.Success(it.products) }
            .recover { CatalogComponent.CatalogState.Error } // ошибка - получено исключение
            .getOrThrow() // recover гарантирует, что исключение сюда не дойдёт
    }

    private companion object {
        private const val KEY_STATE = "CATALOG_STATE"
        // демо-API содержит названия товаров на английском языке
        private const val DEFAULT_QUERY = "phone"
    }
}
