package org.example.project.preferences

import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.databasesDir
import io.github.vinceglb.filekit.path

// На десктопе FileKit уже инициализирован в main-функции десктопного приложения
actual fun appDatabasesDirPath(): String = FileKit.databasesDir.path
