package org.example.worstpractices.service;

import org.example.worstpractices.model.Product;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ShoppingService {

    // Нарушение: Хранит состояние в сервисе (не stateless)
    private List<Product> products = new ArrayList<>();
    private Map<String, Integer> requestCount = new HashMap<>();
    private static int totalRequests = 0;

    // Нарушение: Жестко закодированные данные
    public ShoppingService() {
        // Инициализация тестовыми данными
        products.add(new Product(1L, "Ноутбук", new BigDecimal("75000"), "Электроника"));
        products.add(new Product(2L, "Мышь", new BigDecimal("2500"), "Электроника"));
        products.add(new Product(3L, "Книга Java", new BigDecimal("1500"), "Книги"));
        products.add(new Product(4L, "Кофе", new BigDecimal("500"), "Продукты"));
    }

    // Нарушение: Метод делает слишком много
    public Map<String, Object> processOrder(String productIds, String discountCode, String userEmail) {
        totalRequests++;
        requestCount.put(userEmail, requestCount.getOrDefault(userEmail, 0) + 1);

        Map<String, Object> result = new HashMap<>();
        List<Product> orderedProducts = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        try {
            // Парсим ID продуктов (наивная реализация)
            String[] ids = productIds.split(",");
            for (String idStr : ids) {
                Long id = Long.parseLong(idStr.trim());

                // Линейный поиск - O(n) каждый раз!
                for (Product p : products) {
                    if (p.getId().equals(id)) {
                        orderedProducts.add(p);
                        total = total.add(p.getPrice());
                        Product.addToCart(p); // Нарушение: Используем статический метод модели
                        break;
                    }
                }
            }

            // Применяем скидки (нарушение: логика скидок в сервисе)
            if (discountCode != null && !discountCode.isEmpty()) {
                if (discountCode.equals("DISCOUNT10")) {
                    total = total.multiply(new BigDecimal("0.9"));
                } else if (discountCode.equals("DISCOUNT20")) {
                    total = total.multiply(new BigDecimal("0.8"));
                } else if (discountCode.contains("SALE")) {
                    total = total.multiply(new BigDecimal("0.85"));
                } else {
                    // Нарушение: Магические числа
                    total = total.multiply(new BigDecimal("0.95"));
                }
            }

            // VIP обработка (нарушение: проверка прямо здесь)
            if (userEmail != null && userEmail.contains("vip")) {
                total = total.multiply(new BigDecimal("0.9"));
                result.put("vip_discount_applied", true);
            }

            // Формируем результат
            result.put("status", "success");
            result.put("products", orderedProducts.stream()
                    .map(Product::getName)
                    .collect(Collectors.toList()));
            result.put("total", total);
            result.put("items_count", orderedProducts.size());
            result.put("request_number", totalRequests);
            result.put("user_requests", requestCount.get(userEmail));
            result.put("message", "Заказ оформлен! Спасибо за покупку!");

        } catch (Exception e) {
            // Наружение: Пустое catch
            result.put("status", "error");
            result.put("message", "Ошибка: " + e.getMessage());
        }

        return result;
    }

    // Нарушение: Метод возвращает сырые данные без обработки
    public List<Product> getAllProducts() {
        totalRequests++;
        return products; // Нарушение: Возвращаем прямую ссылку на изменяемый список
    }

    // Нарушение: Магические вычисления
    public Map<String, Object> calculatePrice(double price, int quantity, String code) {
        totalRequests++;

        Map<String, Object> result = new HashMap<>();
        double total = price * quantity;

        // Нарушение: Сложная логика без вынесения в отдельные методы
        if (quantity > 10) {
            total = total * 0.85; // 15% скидка
        } else if (quantity > 5) {
            total = total * 0.9; // 10% скидка
        } else if (quantity > 2) {
            total = total * 0.95; // 5% скидка
        }

        if (code != null) {
            if (code.equals("WELCOME")) {
                total = total * 0.9;
            } else if (code.equals("SUMMER")) {
                total = total * 0.8;
            } else if (code.length() > 5) {
                // Нарушение: Странная логика
                total = total * 0.85;
            }
        }

        // Округление
        total = Math.round(total * 100.0) / 100.0;

        result.put("original_price", price * quantity);
        result.put("final_price", total);
        result.put("discount", (price * quantity) - total);
        result.put("quantity", quantity);

        return result;
    }

    // Нарушение: Синхронизированный метод без необходимости
    public synchronized String getStats() {
        return String.format("Всего запросов: %d, Уникальных пользователей: %d",
                totalRequests, requestCount.size());
    }
}
