# Cinema Booking System (Lav5) — Clean Architecture

## 1. Опис Use Case
Основний сценарій використання (Use Case) — **Бронювання місця в кінотеатрі**. 
Процес включає:
- Пошук сеансу за ідентифікатором.
- Перевірку валідності місця (чи існує такий ряд та номер у залі).
- Перевірку доступності місця (чи не заброньоване воно вже іншим користувачем).
- Створення та збереження запису про бронювання.
- Оновлення стану сеансу.

## 2. Обрана архітектура
У проєкті використано **Clean Architecture** (Чиста архітектура) Роберта Мартіна. Також простежуються принципи **Hexagonal Architecture** (Ports and Adapters) через чітке виділення інтерфейсів-портів та їх реалізацій-адаптерів.

## 3. Обґрунтування вибору
Обрано саме Clean Architecture, оскільки вона забезпечує:
- **Незалежність від фреймворків**: Ядро системи не залежить від Spring, Spark Java або Swing.
- **Тестованість**: Бізнес-логіку можна тестувати в ізоляції від бази даних та UI (що реалізовано через JUnit та Mockito).
- **Незалежність від UI та БД**: Ми можемо легко змінювати спосіб взаємодії (Консоль -> GUI -> Web) та спосіб зберігання даних (In-Memory -> MySQL), не змінюючи жодного рядка коду в домені.

## 4. Структура проєкту
Проєкт організований за наступними пакетами:
- `domain.model`: Сутності бізнес-логіки (Movie, Session, Seat, Booking).
- `domain.repository`: Порти (інтерфейси) для доступу до даних.
- `application.usecase`: Сценарії використання (BookSeatUseCase).
- `application.dto`: Об'єкти передачі даних для Use Case.
- `infrastructure.repository`: Адаптери для зберігання даних (MySQL, In-Memory).
- `infrastructure.ui`: Адаптери інтерфейсу користувача (Console, GUI/Swing).
- `infrastructure.web`: Адаптер для REST API (Spark Java).

## 5. Розподіл відповідальностей
- **Domain Logic**: Знаходиться в `Session.java` (логіка перевірки та бронювання місця всередині сутності) та інших класах пакету `domain.model`.
- **Use Case**: Клас `BookSeatUseCase` координує потік даних між доменними об'єктами та репозиторіями.
- **Ports / Interfaces**: `SessionRepository` та `BookingRepository` — визначають, які операції потрібні ядру, але не кажуть, як вони реалізовані.
- **Adapters**: `MySqlSessionRepository`, `GuiBookingController`, `WebBookingController` тощо.
- **Технічна реалізація**: SQL-запити в репозиторіях, логіка відображення Swing-компонентів, налаштування HTTP-маршрутів у Spark Java.

## 6. Діаграми (PlantUML)


![Diagram1.png](Prezen/Diagram1.png)



![Diagram.png](Prezen/Diagram.png)

## 7. Інструкція запуску
1. **Вимоги**: JDK 17+ (рекомендовано JDK 25), Maven.
2. **Компіляція**: `mvn clean compile`
3. **Запуск**:
   - **In-Memory режим**: `mvn exec:java -Dexec.mainClass="org.example.Main"`
   - **MySQL режим**: `mvn exec:java -Dexec.mainClass="org.example.Main" -Dexec.args="mysql"`
4. **Web API**: За замовчуванням на порту `4567`.
   - `GET /sessions/session-123` — перегляд стану сеансу.
   - `POST /book` — бронювання місця.
5. **Тести**: `mvn test` — запуск Unit-тестів.
