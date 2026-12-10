# Нумерованный список проблем

+1. **DishServiceImpl, OrderServiceImpl** — пустые классы-заглушки
+2. **Интерфейсы DishService, OrderService** — пустые
+3. **OrderRequestDto** — пустой класс
4. **Нет валидации DTO/форм** — хотя `spring-boot-starter-validation` подключён
+5. **Контроллеры работают напрямую с репозиториями** — нет сервисного слоя
6. **OrderRepository.findAllOrderByStatusAsc/Desc** — `@Query` без `countQuery` (пагинация может падать)
+7. **generateOrderNumber()** — потенциальный race condition, парсинг `substring(1)` хрупкий
8. **Удаление блюда/категории без проверки связей** — каскады
9. **CSRF отключён только для `/cart/**`** — но OrderController использует `_csrf` — ок, но cart AJAX не передаёт токен (и не надо, раз отключено)
+10. **OrderRequestDto не используется** — форма шлёт параметры напрямую
+11. **Нет обработки ошибок** — глобальный `@ControllerAdvice` отсутствует
+12. **AdminController.updateStatus** — `orElseThrow()` без сообщения
13. **В CartController дублируется логика**, нет ограничения на отрицательное количество
14. **Тесты** — только `KipasushiApplicationTests` (пустой контекст), testcontainers подключены но не используются
15. **chat-widget.html** содержит закомментированную копию старой версии (мусор)
16. **application.properties** — пароль в открытом виде, `ddl-auto=update`
17. **Category в ТЗ — VARCHAR**, а в коде — отдельная сущность (это ок, лучше ТЗ)
18. **В index.html/category-dishes.html картинки-заглушки** `/images/placeholder.jpg` — файла нет в структуре

---

**Итого: 18 пунктов.** Наиболее критичные для продакшена: №4, 6, 7, 8, 11, 16.