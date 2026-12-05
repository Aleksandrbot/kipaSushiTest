# Структура проекта Kipa Sushi

## Основные директории и файлы

| Путь | Описание |
|------|----------|
| `pom.xml` | Maven конфигурация проекта |
| **src/main/java/com/kipasushi/** | Исходный код приложения |
| ├─ `KipaSushiApplication.java` | Точка входа в приложение |
| ├─ **config/** | Конфигурационные классы |
| │  ├─ `WebConfig.java` | Настройка ресурсов и CORS |
| │  └─ `SecurityConfig.java` | Настройка Spring Security |
| ├─ **controller/** | Контроллеры MVC |
| │  ├─ `HomeController.java` | Главная страница и меню |
| │  ├─ `CartController.java` | Работа с корзиной |
| │  ├─ `OrderController.java` | Оформление заказов |
| │  └─ `AdminController.java` | Административная панель |
| ├─ **model/** | JPA сущности |
| │  ├─ `Dish.java` | Блюда |
| │  ├─ `Order.java` | Заказы |
| │  ├─ `OrderItem.java` | Позиции заказа |
| │  └─ `User.java` | Пользователи (админ) |
| ├─ **repository/** | JPA репозитории |
| ├─ **service/** | Бизнес-логика |
| │  └─ **impl/** | Реализации сервисов |
| ├─ **dto/** | Data Transfer Objects |
| └─ **util/** | Утилиты и перечисления |
| **src/main/resources/** | Ресурсы приложения |
| ├─ `application.properties` | Конфигурация Spring Boot |
| ├─ **templates/** | Thymeleaf шаблоны |
| │  ├─ `index.html` | Главная страница |
| │  ├─ `cart.html` | Корзина |
| │  ├─ `order-success.html` | Страница успешного заказа |
| │  └─ **admin/** | Шаблоны админ-панели |
| └─ **static/** | Статические ресурсы |
|    ├─ **css/style.css** | Стили |
|    └─ **js/cart.js** | JavaScript для корзины |
| **src/test/** | Тесты |
| **uploads/** | Директория для загруженных изображений |