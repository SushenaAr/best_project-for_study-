package org.example.worstpractices.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.example.worstpractices.model.Product;
import org.example.worstpractices.service.ShoppingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/shop")
public class ShopController {

    // Нарушение: Field injection (не рекомендуется)
    @Autowired
    private ShoppingService shoppingService;

    // Нарушение: Создание зависимости напрямую
    private Random random = new Random();

    // Нарушение: Статическое состояние
    private static List<String> processedOrders = new ArrayList<>();

    // GET - список всех продуктов
    @GetMapping("/products")
    public Map<String, Object> getProducts(HttpServletRequest request) {
        Map<String, Object> response = new HashMap<>();

        // Нарушение: Логика в контроллере
        List<Product> products = shoppingService.getAllProducts();

        // Нарушение: Форматирование данных в контроллере
        List<Map<String, Object>> formattedProducts = new ArrayList<>();
        for (Product p : products) {
            Map<String, Object> productMap = new HashMap<>();
            productMap.put("id", p.getId());
            productMap.put("name", p.getName());
            productMap.put("price", p.getPrice());
            productMap.put("category", p.getCategory());

            // Нарушение: Добавляем случайные данные
            productMap.put("in_stock", random.nextBoolean());
            productMap.put("rating", random.nextInt(5) + 1);

            formattedProducts.add(productMap);
        }

        // Нарушение: Смешение meta-данных с данными
        response.put("data", formattedProducts);
        response.put("count", formattedProducts.size());
        response.put("timestamp", System.currentTimeMillis());
        response.put("path", request.getRequestURI());
        response.put("server_info", "BadPracticeShop v1.0");

        // Нарушение: Логирование в контроллере
        System.out.println("📊 Products requested at " + new Date());

        return response;
    }

    // POST - создание заказа (самый проблемный эндпоинт)
    @PostMapping("/order")
    public String createOrder(@RequestBody Map<String, Object> orderData) {
        try {
            // Нарушение: Валидация в контроллере
            if (orderData == null || orderData.isEmpty()) {
                return "❌ Ошибка: Пустой заказ";
            }

            // Нарушение: Извлечение данных без проверки
            String productIds = orderData.get("productIds").toString();
            String discountCode = orderData.getOrDefault("discountCode", "").toString();
            String userEmail = orderData.getOrDefault("userEmail", "guest@example.com").toString();

            // Нарушение: Вызов сервиса и обработка результата в контроллере
            Map<String, Object> result = shoppingService.processOrder(productIds, discountCode, userEmail);

            // Нарушение: Сохраняем результат в статическом списке
            processedOrders.add(userEmail + " - " + new Date());

            // Нарушение: Формируем HTML прямо в контроллере
            StringBuilder htmlResponse = new StringBuilder();
            htmlResponse.append("<html><body style='font-family: Arial; padding: 20px;'>");
            htmlResponse.append("<h2 style='color: " + (result.get("status").equals("success") ? "green" : "red") + "'>");
            htmlResponse.append(result.get("message")).append("</h2>");

            if (result.get("status").equals("success")) {
                htmlResponse.append("<h3>Детали заказа:</h3>");
                htmlResponse.append("<ul>");
                htmlResponse.append("<li>Товары: ").append(result.get("products")).append("</li>");
                htmlResponse.append("<li>Сумма: ").append(result.get("total")).append(" руб.</li>");
                htmlResponse.append("<li>Количество: ").append(result.get("items_count")).append(" шт.</li>");
                htmlResponse.append("</ul>");
            }

            htmlResponse.append("<p><small>Запрос #").append(result.get("request_number")).append("</small></p>");
            htmlResponse.append("</body></html>");

            return htmlResponse.toString();

        } catch (Exception e) {
            // Нарушение: Возвращаем stack trace пользователю
            return "<html><body><h1>Ошибка:</h1><pre>" +
                    Arrays.toString(e.getStackTrace()) +
                    "</pre></body></html>";
        }
    }

    // GET - калькулятор скидок
    @GetMapping("/calculate")
    public Map<String, Object> calculatePrice(
            @RequestParam double price,
            @RequestParam int quantity,
            @RequestParam(required = false) String code) {

        // Нарушение: Нет валидации входных параметров
        if (price <= 0 || quantity <= 0) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Цена и количество должны быть положительными");
            return error;
        }

        // Нарушение: Прямой вызов сервиса
        Map<String, Object> result = shoppingService.calculatePrice(price, quantity, code);

        // Нарушение: Добавляем дополнительную информацию в контроллере
        result.put("calculated_at", new Date().toString());
        result.put("currency", "RUB");

        return result;
    }

    // GET - статистика (нарушение: эндпоинт отдает внутреннее состояние)
    @GetMapping("/stats")
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("total_processed_orders", processedOrders.size());
        stats.put("recent_orders", processedOrders.subList(
                Math.max(0, processedOrders.size() - 5), processedOrders.size()));
        stats.put("service_stats", shoppingService.getStats());
        stats.put("memory", Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory());
        return stats;
    }

    // GET - поиск (нарушение: множественные проблемы)
    @GetMapping("/search")
    public List<Product> searchProducts(@RequestParam String query) {
        List<Product> all = shoppingService.getAllProducts();
        List<Product> results = new ArrayList<>();

        // Нарушение: Ручной поиск без использования стримов
        for (Product p : all) {
            // Нарушение: Чувствительность к регистру без необходимости
            if (p.getName().toLowerCase().contains(query.toLowerCase())) {
                results.add(p);
            }
        }

        return results; // Нарушение: Возвращаем сущности напрямую
    }
}