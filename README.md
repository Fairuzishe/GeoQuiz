# 🌍 GeoQuiz — Географический квиз на Android

Мобильное приложение-викторина для проверки знаний по географии: флаги, языки, столицы стран и режим «Тайм-атака».
Реализовано на **Kotlin** с использованием **Firebase Authentication** и **Cloud Firestore**.


## 📋 Содержание
- [Быстрый старт!]
- [Возможности](#-возможности)
- [Технологии](#-технологии)
- [Структура проекта](#-структура-проекта)
- [Архитектура](#-архитектура)
- [Схема базы данных](#-схема-базы-данных)
- [Примеры API и работы с Firebase](#-примеры-api-и-работы-с-firebase)
- [Настройка и запуск](#-настройка-и-запуск)
- [Тестирование](#-тестирование)
- [Сборка APK](#-сборка-apk)

## 🚀 Настройка и запуск
1. Клонируй репозиторий:
   ```bash
   git clone https://github.com/Fairuzishe/GeoQuiz.git
   ```
2. Открой проект в Android Studio.
3. Создай проект в Firebase Console (или используй существующий), включи **Authentication → Sign-in method → Email/Password** и **Cloud Firestore**.
4. Скачай `google-services.json` из Firebase Console и положи его в папку `app/` (файл не хранится в Git по соображениям безопасности).
5. Примени правила Firestore из раздела выше.
6. Выполни **Sync Gradle** и запусти приложение.

> ⚠️ Без `app/google-services.json` проект не соберётся — это нормально, файл секретный.
---
---

## ✨ Возможности
- Регистрация и авторизация по Email/Password через Firebase Authentication
- 4 игровых режима:
  - 🚩 Угадай флаг
  - 💬 Угадай язык
  - 🏛️ Угадай столицу
  - ⏱️ Тайм-атака
- Выбор региона: Все, Европа, Азия, Америка, Африка, Океан
- 3 уровня сложности: Лёгкая, Средняя, Сложная
- Таймер на вопрос, серия правильных ответов, начисление очков
- Экран результатов: точность, счёт, время, лучшая серия
- Экран статистики по регионам и сложностям
- Сохранение профиля и статистики в Cloud Firestore
- Локальное push-уведомление при входе/запуске
- Unit- и интеграционные тесты (JUnit, Robolectric)

---

## 🧰 Технологии
| Категория | Технологии |
|---|---|
| Язык | Kotlin |
| UI | XML Layouts, Material 3, ViewBinding |
| Навигация | Single Activity + Fragments |
| Архитектура | MVVM (ViewModel + LiveData) |
| Асинхронность | Kotlin Coroutines |
| Аутентификация | Firebase Authentication (Email/Password) |
| База данных | Cloud Firestore |
| Уведомления | NotificationManagerCompat (локальные) |
| Тестирование | JUnit 4, Robolectric, Espresso |
| Сборка | Gradle Kotlin DSL |

---

## 📂 Структура проекта
```text
GeoQuiz/
├── app/
│   ├── build.gradle.kts
│   ├── google-services.json          # НЕ в Git (добавляется локально)
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/example/geoquiz/
│       │   │   ├── MainActivity.kt
│       │   │   ├── AuthViewModel.kt
│       │   │   ├── GameViewModel.kt
│       │   │   ├── LoginFragment.kt
│       │   │   ├── RegisterFragment.kt
│       │   │   ├── MenuFragment.kt
│       │   │   ├── RegionSelectFragment.kt
│       │   │   ├── GameFragment.kt
│       │   │   ├── ResultFragment.kt
│       │   │   ├── StatsFragment.kt
│       │   │   ├── NotificationHelper.kt
│       │   │   ├── StatsCalculator.kt
│       │   │   ├── Data.kt
│       │   │   └── ui/
│       │   └── res/
│       │       ├── layout/           # activity_main, fragment_*
│       │       ├── drawable/
│       │       ├── values/           # colors, strings, themes
│       │       └── xml/
│       ├── test/java/com/example/geoquiz/
│       │   ├── U_StatsCalculatorTest.kt
│       │   ├── U_QuizRulesTest.kt
│       │   ├── I_MainActivityNavigationTest.kt
│       │   ├── I_RegionSelectFragmentIntegrationTest.kt
│       │   └── I_GameFragmentIntegrationTest.kt
│       └── androidTest/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle/
└── README.md
```

---
## 🏗 Архитектура
Проект построен по упрощённой **MVVM-архитектуре** с одной `Activity` и несколькими `Fragment`-экранами.
### Компоненты
- **MainActivity** — контейнер `fragment_container`, слушает `AuthViewModel.currentUser` и переключает экраны Вход ↔ Меню.
- **Fragments** — экраны приложения:
  - `LoginFragment` — вход
  - `RegisterFragment` — регистрация
  - `MenuFragment` — главное меню
  - `RegionSelectFragment` — выбор региона и сложности
  - `GameFragment` — игровой экран
  - `ResultFragment` — результаты игры
  - `StatsFragment` — статистика пользователя
- **AuthViewModel** — авторизация, регистрация, загрузка/обновление профиля пользователя.
- **GameViewModel** — генерация вопросов, состояние текущей игры.
- **StatsCalculator / QuizRules** — вынесенная чистая логика (подсчёт очков, статистики), покрытая unit-тестами.
- **NotificationHelper** — создание канала и показ локального уведомления при входе.
---

## 🗄 Схема базы данных
Пароли и email хранятся в **Firebase Authentication** (пароли хешируются на стороне Firebase, в Firestore не пишутся).  
Профиль и статистика хранятся в **Cloud Firestore** в коллекции `users`.
```text
Firestore
└── users (collection)
    └── {uid} (document)          // uid из FirebaseAuth
        ├── nickname: String
        ├── record: Number
        ├── totalGames: Number
        ├── streak: Number
        ├── regionStats: Map<String, Number>
        ├── regionTotal: Map<String, Number>
        ├── difficultyStats: Map<String, Number>
        └── difficultyTotal: Map<String, Number>
```

### 1. Регистрация пользователя
**Kotlin (`AuthViewModel`):**
```kotlin
val res = auth.createUserWithEmailAndPassword(email, password).await()
val user = res.user
if (user != null) {
    val profile = UserProfile(nickname = nickname)
    usersCollection.document(user.uid).set(profile).await()
    _currentUser.value = user
    _userProfile.value = profile
}
```
### 2. Вход пользователя

**Kotlin:**
```kotlin
val res = auth.signInWithEmailAndPassword(email, password).await()
_currentUser.value = res.user
res.user?.uid?.let { loadProfile(it) }
### 3. Загрузка профиля

**Kotlin:**
```kotlin
val data = usersCollection.document(uid).get().await().data
```

### 4. Обновление статистики после игры

**Kotlin:**
```kotlin
val updated = StatsCalculator.updateProfile(
    profile = profile,
    newRecord = newRecord,
    addGame = addGame,
    newStreak = newStreak,
    sessionRegion = sessionRegion,
    sessionDifficulty = sessionDifficulty,
    sessionCorrect = sessionCorrect,
    questionsAnswered = questionsAnswered
)
usersCollection.document(user.uid).set(updated).await()
_userProfile.value = updated
```

### 5. Выход из аккаунта

**Kotlin:**
```kotlin
auth.signOut()
_currentUser.value = null
_userProfile.value = null
```

---

## 🧪 Тестирование

Запуск unit- и Robolectric-тестов:

```bash
./gradlew testDebugUnitTest
```

Покрытие:
- `U_StatsCalculatorTest` — обновление рекорда, серии, статистики по регионам/сложностям, точность
- `U_QuizRulesTest` — время на вопрос, время тайм-атаки, начисление очков
- `I_MainActivityNavigationTest` — навигация Activity → Fragments
- `I_RegionSelectFragmentIntegrationTest` — переключение сложности/региона
- `I_GameFragmentIntegrationTest` — отображение вопроса и активация кнопки «Далее»

---

## 🔐 Безопасность

- Пароли не хранятся в Firestore — только Firebase Authentication.
- `google-services.json`, `*.jks`, `*.keystore` добавлены в `.gitignore`.
- Доступ к документу `users/{uid}` разрешён только владельцу.
