package org.example.project.preferences

// Путь к папке данных приложения даёт FileKit, но его расширение databasesDir недоступно
// из commonMain, поэтому директория получается через expect/actual-функцию.
expect fun appDatabasesDirPath(): String
