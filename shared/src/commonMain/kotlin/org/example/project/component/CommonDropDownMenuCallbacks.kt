package org.example.project.component

// Навигационные события общего выпадающего списка верхней панели.
// Реализация находится в корневом компоненте и передаётся всем остальным компонентам.
interface CommonDropDownMenuCallbacks {
    fun goToSettings()
    fun goToCatalog()
}
