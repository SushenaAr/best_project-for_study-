package org.example.worstpractices.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Нарушение: God Object - класс делает слишком много и хранит всё
public class Product {
    // Поля продукта
    private Long id;
    private String name;
    private BigDecimal price;
    private String category;

    // Нарушение: Хранит состояние заказа внутри продукта
    private static List<Product> cart = new ArrayList<>();
    private static Map<String, Double> discounts = new HashMap<>();

    // Нарушение: Статические данные о пользователях
    private static Map<String, Boolean> vipUsers = new HashMap<>();

    static {
        discounts.put("DISCOUNT10", 0.1);
        discounts.put("DISCOUNT20", 0.2);
        vipUsers.put("vip@example.com", true);
    }

    public Product() {}

    public Product(Long id, String name, BigDecimal price, String category) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.category = category;
    }

    // Нарушение: Бизнес-логика внутри модели
    public static void addToCart(Product product) {
        cart.add(product);
        System.out.println("🛒 Added to cart: " + product.getName());
    }

    // Нарушение: Еще логика
    public static BigDecimal calculateTotal(String discountCode, String userEmail) {
        BigDecimal total = cart.stream()
                .map(Product::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Применяем скидку если есть
        if (discountCode != null && discounts.containsKey(discountCode)) {
            double discount = discounts.get(discountCode);
            total = total.multiply(BigDecimal.valueOf(1 - discount));
        }

        // Доп скидка для VIP
        if (userEmail != null && vipUsers.containsKey(userEmail)) {
            total = total.multiply(BigDecimal.valueOf(0.95));
        }

        return total;
    }

    // Нарушение: Очистка корзины
    public static void clearCart() {
        cart.clear();
        System.out.println("🧹 Cart cleared");
    }

    // Геттеры и сеттеры
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
}
